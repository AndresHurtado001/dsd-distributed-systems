import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Donacion implements Donacion_I {
    private final Map<String, Double> donantes;
    private double total;
    // Referencia a la otra réplica
    private Donacion_I otraReplica;

    // --- EXCLUSION MUTUA DISTRIBUIDA POR ANILLO ---
    private int id;
    private Donacion_I siguienteNodo;
    private volatile boolean tengoToken = false;

    private String replicaName;

    public Donacion() throws RemoteException {
        super();
        donantes = new HashMap<>();
        total = 0.0;
    }

    // Permite establecer la referencia a la otra réplica después de crear ambas
    public void setOtraReplica(Donacion_I replica) {
        this.otraReplica = replica;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setSiguienteNodo(Donacion_I siguienteNodo) {
        this.siguienteNodo = siguienteNodo;
    }

    public void setReplicaName(String name) {
        this.replicaName = name;
    }

    @Override
    public String getReplicaName() throws RemoteException {
        return replicaName;
    }

    @Override
    public synchronized boolean registrar(String nombre) throws RemoteException {
        if (donantes.containsKey(nombre)) {
            return false;
        }
        donantes.put(nombre, 0.0);
        return true;
    }

    @Override
    public synchronized boolean donar(String nombre, double cantidad) throws RemoteException {
        while (!tengoToken) {
            try { wait(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }
        // Sección crítica: modificar total y donantes
        boolean resultado = false;
        if (!donantes.containsKey(nombre)) {
            donantes.put(nombre, cantidad);
            resultado = true;
        } else {
            donantes.put(nombre, donantes.get(nombre) + cantidad);
            resultado = true;
        }
        total += cantidad;
        // Pase el token SIEMPRE tras la sección crítica
        new Thread(() -> {
            try {
                pasarToken();
            } catch (Exception e) {
                System.err.println("[Donacion] Error pasando token: " + e.getMessage());
            }
        }).start();
        return resultado;
    }

    @Override
    public synchronized double totalDonado() throws RemoteException {
        double subtotal = total;
        try {
            if (otraReplica != null) {
                subtotal += otraReplica.getSubtotal();
            }
        } catch (Exception e) {
            System.err.println("[Donacion] Error consultando subtotal en otra réplica: " + e.getMessage());
        }
        return subtotal;
    }

    @Override
    public synchronized List<String> listaDonantes() throws RemoteException {
        Set<String> names = new HashSet<>(donantes.keySet());
        try {
            if (otraReplica != null) {
                List<String> otros = otraReplica.getDonantesLocales();
                names.addAll(otros);
            }
        } catch (Exception e) {
            System.err.println("[Donacion] Error consultando donantes en otra réplica: " + e.getMessage());
        }
        return new ArrayList<>(names);
    }

    @Override
    public synchronized double donacionDe(String nombre) throws RemoteException {
        return donantes.get(nombre);
    }

    @Override
    public synchronized List<String> getDonantesLocales() throws RemoteException {
        // Suponiendo que los donantes locales son los mismos que en listaDonantes
        Set<String> names = new HashSet<>(donantes.keySet());
        return new ArrayList<>(names);
    }

    @Override
    public synchronized void recibirToken(Token token) throws RemoteException {
        tengoToken = true;
        notifyAll(); // Despierta hilos esperando el token
        // Si nadie está esperando (no hay hilos bloqueados), pasa el token automáticamente
        new Thread(() -> {
            try {
                Thread.sleep(100); // Pequeña pausa para evitar bucles muy rápidos
                synchronized (Donacion.this) {
                    if (tengoToken) {
                        pasarToken();
                    }
                }
            } catch (Exception e) {
                System.err.println("[Donacion] Error pasando token automáticamente: " + e.getMessage());
            }
        }).start();
    }

    public synchronized void pasarToken() throws RemoteException {
        tengoToken = false;
        if (siguienteNodo != null) {
            try {
                siguienteNodo.recibirToken(new Token("Token circulando"));
            } catch (Exception e) {
                System.err.println("[Donacion] Error enviando token al siguiente nodo: " + e.getMessage());
            }
        }
    }

    @Override
    public synchronized double getSubtotal() throws RemoteException {
        // Devuelve el total local de donaciones
        return total;
    }

    @Override
    public synchronized boolean quiereEntrarEnSC() throws RemoteException {
        // Devuelve true si este nodo quiere entrar en sección crítica
        // En este ejemplo, true si algún hilo está esperando el token
        return !tengoToken;
    }

    @Override
    public synchronized Map<String, Double> rankingDonantes() throws RemoteException {
        Set<String> visitados = new HashSet<>();
        visitados.add(replicaName);
        Map<String, Double> ranking = new HashMap<>(donantes);
        try {
            if (siguienteNodo != null) {
                Map<String, Double> otros = siguienteNodo.rankingDonantesRecursivo(visitados);
                for (Map.Entry<String, Double> entry : otros.entrySet()) {
                    ranking.merge(entry.getKey(), entry.getValue(), Double::sum);
                }
            }
        } catch (Exception e) {
            System.err.println("[Donacion] Error consultando ranking global: " + e.getMessage());
        }
        return ranking;
    }

    @Override
    public synchronized Map<String, Double> rankingDonantesRecursivo(Set<String> visitados) throws RemoteException {
        Map<String, Double> ranking = new HashMap<>(donantes);
        visitados.add(replicaName);
        try {
            if (siguienteNodo != null && !visitados.contains(siguienteNodo.getReplicaName())) {
                Map<String, Double> otros = siguienteNodo.rankingDonantesRecursivo(visitados);
                for (Map.Entry<String, Double> entry : otros.entrySet()) {
                    ranking.merge(entry.getKey(), entry.getValue(), Double::sum);
                }
            }
        } catch (Exception e) {
            System.err.println("[Donacion] Error consultando ranking recursivo: " + e.getMessage());
        }
        return ranking;
    }

    @Override
    public synchronized double totalDonadoPor(String nombre) throws RemoteException {
        double suma = donantes.getOrDefault(nombre, 0.0);
        try {
            if (otraReplica != null) {
                suma += otraReplica.totalDonadoPor(nombre);
            }
        } catch (Exception e) {
            System.err.println("[Donacion] Error consultando totalDonadoPor en otra réplica: " + e.getMessage());
        }
        return suma;
    }

    @Override
    public synchronized boolean eliminarDonante(String nombre) throws RemoteException {
        boolean eliminado = false;
        if (donantes.containsKey(nombre)) {
            total -= donantes.get(nombre);
            donantes.remove(nombre);
            eliminado = true;
        }
        try {
            if (otraReplica != null) {
                eliminado = otraReplica.eliminarDonante(nombre) || eliminado;
            }
        } catch (Exception e) {
            System.err.println("[Donacion] Error eliminando donante en otra réplica: " + e.getMessage());
        }
        return eliminado;
    }

    @Override
    public synchronized int numDonantesLocales() throws RemoteException {
        return donantes.size();
    }

   
    public static void main(String[] args) {
        if (System.getSecurityManager() == null) {
            System.setSecurityManager(new SecurityManager());
        }
        try {
            // Argumentos: <id> <nombre_siguiente> <es_inicial>
            if (args.length < 3) {
                System.out.println("Uso: java Donacion <id> <nombre_siguiente> <es_inicial>");
                return;
            }
            int id = Integer.parseInt(args[0]);
            String nombreSiguiente = args[1]; // Ej: "Donacion1"
            boolean esInicial = Boolean.parseBoolean(args[2]);
    
            Donacion instancia = new Donacion();
            instancia.setId(id);
            instancia.setReplicaName("Donacion" + id);

            Donacion_I stub = (Donacion_I) UnicastRemoteObject.exportObject(instancia, 0);
            Registry registry = LocateRegistry.getRegistry();
    
            String nombreRemoto = "Donacion" + id;
            registry.rebind(nombreRemoto, stub);

    
            // Espera a que el siguiente nodo esté disponible en el registro
            Donacion_I siguiente = null;
            while (siguiente == null) {
                try {
                    siguiente = (Donacion_I) registry.lookup(nombreSiguiente);
                } catch (Exception e) {
                    Thread.sleep(1000); // Espera y reintenta
                }
            }
            instancia.setSiguienteNodo(siguiente);
    
            System.out.println("Donacion " + id + " enlazada a " + nombreSiguiente);
    
            // Solo el nodo inicial crea y envía el primer token
            if (esInicial) {
                System.out.println("Nodo inicial enviando el primer token...");
                instancia.recibirToken(new Token("Nodo_" + id));
                instancia.pasarToken();
            }
    
            System.out.println("Donacion " + id + " lista.");
        } catch (Exception e) {
            System.err.println("Donacion exception:");
            e.printStackTrace();
        }
    }
}

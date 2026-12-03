import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class DonacionReplica {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Uso: java DonacionReplica <nombreReplica> <nombreSiguienteReplica> [hostRegistry]");
            System.exit(1);
        }
        String nombreReplica = args[0];
        String nombreSiguiente = args[1];
        String hostRegistry = (args.length >= 3) ? args[2] : "localhost";
        try {
            // Iniciar el registry si es necesario
            try {
                LocateRegistry.createRegistry(1099);
                System.out.println("[Replica] RMI Registry creado en el puerto 1099");
            } catch (RemoteException e) {
                System.out.println("[Replica] RMI Registry ya estaba iniciado");
            }

            Donacion instancia = new Donacion();
            instancia.setReplicaName(nombreReplica);
            Donacion_I stub = (Donacion_I) UnicastRemoteObject.exportObject(instancia, 0);
            Registry registry = LocateRegistry.getRegistry();
            registry.rebind(nombreReplica, stub);
            System.out.println("[Replica] Réplica registrada: " + nombreReplica);

            // Esperar a que el siguiente nodo esté disponible
            Donacion_I siguiente = null;
            while (siguiente == null) {
                try {
                    Registry regSiguiente = LocateRegistry.getRegistry(hostRegistry, 1099);
                    siguiente = (Donacion_I) regSiguiente.lookup(nombreSiguiente);
                } catch (Exception e) {
                    System.out.println("[Replica] Esperando a que la réplica siguiente '" + nombreSiguiente + "' esté disponible...");
                    Thread.sleep(2000);
                }
            }
            instancia.setSiguienteNodo(siguiente);
            instancia.setOtraReplica(siguiente);
            System.out.println("[Replica] Siguiente nodo configurado: " + nombreSiguiente);

            // Solo la primera réplica lanza el token inicial
            if ("Donacion1".equals(nombreReplica)) {
                instancia.recibirToken(new Token("Token inicial"));
                System.out.println("[Replica] Token inicial entregado a " + nombreReplica);
            }

            System.out.println("[Replica] DonacionReplica lista: " + nombreReplica + " (siguiente: " + nombreSiguiente + ")");
            while (true) {
                Thread.sleep(60000);
            }
        } catch (Exception e) {
            System.err.println("[Replica] Excepción: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

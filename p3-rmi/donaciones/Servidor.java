import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.RemoteException;
import java.rmi.AlreadyBoundException;
import java.util.ArrayList;
import java.util.List;

public class Servidor {
    public static void main(String[] args) {
        int numReplicas = 3; // Puedes cambiar este valor para más réplicas
        if (args.length > 0) {
            try { numReplicas = Integer.parseInt(args[0]); } catch (Exception e) {}
        }
        try {
            // Iniciar el registry en el puerto 1099 si no está ya iniciado
            try {
                LocateRegistry.createRegistry(1099);
                System.out.println("[Servidor] RMI Registry creado en el puerto 1099");
            } catch (RemoteException e) {
                System.out.println("[Servidor] RMI Registry ya estaba iniciado");
            }

            List<Donacion> replicas = new ArrayList<>();
            List<Donacion_I> stubs = new ArrayList<>();
            Registry registry = LocateRegistry.getRegistry();

            // Crear réplicas y stubs
            for (int i = 0; i < numReplicas; i++) {
                Donacion don = new Donacion();
                Donacion_I stub = (Donacion_I) java.rmi.server.UnicastRemoteObject.exportObject(don, 0);
                String name = "Donacion" + (i+1);
                registry.bind(name, stub);
                replicas.add(don);
                stubs.add(stub);
                don.setId(i+1);
                System.out.println("[Servidor] Réplica registrada: " + name);
            }

            // Configurar anillo
            for (int i = 0; i < numReplicas; i++) {
                Donacion don = replicas.get(i);
                Donacion_I siguiente = stubs.get((i+1)%numReplicas);
                Donacion_I otra = stubs.get((i+1)%numReplicas); // Para compatibilidad, la "otra" es la siguiente
                don.setSiguienteNodo(siguiente);
                don.setOtraReplica(otra); // Puedes mejorar esto para más lógica de consulta global
            }

            // Entregar el token inicial a la réplica 1
            replicas.get(0).recibirToken(new Token("Servidor"));
            System.out.println("[Servidor] Réplicas registradas y anillo configurado con " + numReplicas + " nodos");
            System.out.println("[Servidor] Donacion1 ... Donacion" + numReplicas + " disponibles en el registry");

            while (true) {
                Thread.sleep(60000);
            }
        } catch (AlreadyBoundException e) {
            System.err.println("[Servidor] Ya existe una réplica registrada con ese nombre en el registry");
        } catch (Exception e) {
            System.err.println("[Servidor] Excepción: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

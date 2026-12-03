import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Cliente {
    public static void main(String[] args) {
        try {
            Scanner sc = new Scanner(System.in);
            System.out.println("--- SISTEMA DE DONACIONES (MULTIRÉPLICA, ANILLO) ---");
            boolean continuar = true;
            while (continuar) {
                System.out.print("Introduce tu nombre de usuario: ");
                String nombre = sc.nextLine().trim();

                // Mostrar réplicas disponibles
                System.out.print("¿Cuántas réplicas hay? (ej: 3): ");
                int numReplicas = Integer.parseInt(sc.nextLine().trim());
                System.out.println("RÉPLICAS DISPONIBLES:");
                for (int i = 1; i <= numReplicas; i++) {
                    System.out.println("Donacion" + i);
                }
                System.out.print("Elige el servidor (Donacion1 ... Donacion" + numReplicas + "): ");
                String nombre_remoto = sc.nextLine().trim();

                // Conectar con la réplica elegida
                Registry registry = LocateRegistry.getRegistry("localhost", 1099);
                Donacion_I donacion = (Donacion_I) registry.lookup(nombre_remoto);

                // Registrar usuario si no está registrado
                boolean registrado = donacion.registrar(nombre);
                if (registrado) {
                    System.out.println("Usuario registrado correctamente en " + nombre_remoto);
                } else {
                    System.out.println("Ya estabas registrado en " + nombre_remoto);
                }

                boolean salirUsuario = false;
                while (!salirUsuario) {
                    System.out.println("\n¿Qué deseas hacer?");
                    System.out.println("1. Realizar una donación");
                    System.out.println("2. Consultar total donado (global)");
                    System.out.println("3. Consultar lista de donantes (global)");
                    System.out.println("4. Ver ranking de donantes");
                    System.out.println("5. Cambiar de usuario");
                    System.out.println("6. Salir");
                    System.out.print("Elige una opción: ");
                    String opcion = sc.nextLine().trim();
                    switch (opcion) {
                        case "1":
                            System.out.print("Introduce la cantidad a donar: ");
                            double cantidad = Double.parseDouble(sc.nextLine().trim());
                            boolean donado = donacion.donar(nombre, cantidad);
                            if (donado) {
                                System.out.println("¡Gracias por tu donación!");
                            } else {
                                System.out.println("No se pudo realizar la donación. ¿Estás registrado?");
                            }
                            break;
                        case "2":
                            double total = donacion.totalDonado();
                            System.out.println("Total donado en el sistema: " + total);
                            break;
                        case "3":
                            List<String> donantes = donacion.listaDonantes();
                            System.out.println("Donantes en el sistema:");
                            for (String d : donantes) {
                                System.out.println("- " + d);
                            }
                            break;
                        case "4":
                            Map<String, Double> ranking = donacion.rankingDonantes();
                            System.out.println("Ranking de donantes (mayor a menor):");
                            ranking.entrySet().stream()
                                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                                .forEach(e -> System.out.println(e.getKey() + ": " + e.getValue()));
                            break;
                        case "5":
                            salirUsuario = true;
                            break;
                        case "6":
                            salirUsuario = true;
                            continuar = false;
                            System.out.println("¡Hasta pronto!");
                            break;
                        default:
                            System.out.println("Opción no válida");
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Excepción en el cliente: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

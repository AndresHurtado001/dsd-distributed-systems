import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface Donacion_I extends Remote {
    // Registra una entidad (cliente) y devuelve true si el registro fue exitoso
    boolean registrar(String nombre) throws RemoteException;
    // Realiza una donación si el cliente está registrado
    boolean donar(String nombre, double cantidad) throws RemoteException;
    // Devuelve el total donado en esta réplica
    double totalDonado() throws RemoteException;
    // Devuelve el listado de donantes
    List<String> listaDonantes() throws RemoteException;
    // Método auxiliar para que la otra réplica consulte el subtotal local
    double getSubtotal() throws RemoteException;
    // Método auxiliar para que la otra réplica consulte los donantes locales
    List<String> getDonantesLocales() throws RemoteException;
    // Devuelve la donación de un cliente en esta réplica
    double donacionDe(String nombre) throws RemoteException;

    void recibirToken(Token token) throws RemoteException;

    boolean quiereEntrarEnSC() throws RemoteException; // Para saber si la réplica quiere entrar en la sección crítica

    // NUEVAS OPERACIONES
    Map<String, Double> rankingDonantes() throws RemoteException;
    double totalDonadoPor(String nombre) throws RemoteException;
    boolean eliminarDonante(String nombre) throws RemoteException;
    int numDonantesLocales() throws RemoteException;
    // Para ranking global en anillo
    Map<String, Double> rankingDonantesRecursivo(Set<String> visitados) throws RemoteException;
    String getReplicaName() throws RemoteException;
}

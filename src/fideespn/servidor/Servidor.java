package fideespn.servidor;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Punto de entrada del servidor TCP de FidESPN.
 *
 * Se agrega un shutdown hook para cerrar la conexión MySQL
 * limpiamente cuando el proceso termina.
 *
 * @author FidESPN Team
 */
public class Servidor {

    private static final int PUERTO    = 5000;
    private static final int MAX_HILOS = 20;

    public static void main(String[] args) {

        AlmacenDatos almacen = new AlmacenDatos();
        almacen.cargarDatosPrueba();

        ExecutorService pool = Executors.newFixedThreadPool(MAX_HILOS);

        // Cerrar conexión MySQL al apagar el servidor
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            pool.shutdown();
            ConexionDB.cerrar();
            System.out.println("[Servidor] Recursos liberados. ¡Hasta luego!");
        }));

        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║     FidESPN — Servidor TCP           ║");
        System.out.println("║     Puerto: " + PUERTO + "  | Hilos: " + MAX_HILOS + "         ║");
        System.out.println("╚══════════════════════════════════════╝");

        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {
            System.out.println("[Servidor] Escuchando en puerto " + PUERTO + "...\n");
            while (true) {
                Socket clienteSocket = serverSocket.accept();
                pool.execute(new HiloCliente(clienteSocket, almacen));
            }
        } catch (IOException e) {
            System.err.println("[Servidor] Error fatal: " + e.getMessage());
        }
    }
}
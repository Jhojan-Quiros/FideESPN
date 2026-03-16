/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package fideespn;

import fideespn.cliente.ClienteFidESPN;
import fideespn.servidor.AlmacenDatos;
import fideespn.servidor.HiloCliente;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
/**
 *
 * @author Jhojan
 */
public class FideESPN {

    private static final int PUERTO    = 5000;
    private static final int MAX_HILOS = 20;

    public static void main(String[] args) {

        Thread hiloServidor = new Thread(() -> {
            AlmacenDatos almacen = new AlmacenDatos();
            almacen.cargarDatosPrueba();

            ExecutorService pool = Executors.newFixedThreadPool(MAX_HILOS);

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
                System.err.println("[Servidor] Error: " + e.getMessage());
            } finally {
                pool.shutdown();
            }
        });

        hiloServidor.setDaemon(true);
        hiloServidor.start();

        try { Thread.sleep(500); } catch (InterruptedException ignored) {}

        SwingUtilities.invokeLater(() -> new ClienteFidESPN().iniciarDesdeMain());
    }
}

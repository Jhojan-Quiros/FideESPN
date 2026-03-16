/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideespn.cliente;

import fideespn.modelo.Protocolo;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.Socket;
import java.net.ConnectException;

/**
 *
 * @author Jhojan
 */
public class ClienteFidESPN {

    private static final String HOST   = "localhost";
    private static final int    PUERTO = 5000;

    private Socket        socket;
    private BufferedReader entrada;
    private PrintWriter   salida;
    private String        rolActual   = null;
    private String        nombreActual = "";

    private static final Color COLOR_PRIMARIO   = new Color(0, 86, 179);
    private static final Color COLOR_SECUNDARIO = new Color(255, 255, 255);
    private static final Color COLOR_ACENTO     = new Color(220, 30, 30);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClienteFidESPN().iniciar());
    }

    private void iniciar() {
        try {
            socket  = new Socket(HOST, PUERTO);
            entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            salida  = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
            menuInicial();

        } catch (ConnectException e) {
            mostrarError("No se pudo conectar al servidor FidESPN.\n"
                    + "Asegúrese de que el servidor esté corriendo en el puerto " + PUERTO + ".");
        } catch (IOException e) {
            mostrarError("Error de conexión: " + e.getMessage());
        } finally {
            cerrar();
        }
    }
    public void iniciarDesdeMain() {
        iniciar();
    }

    private void menuInicial() throws IOException {
        while (true) {
            String[] opciones = {"Iniciar sesión", "Registrarse", "Salir"};
            int op = JOptionPane.showOptionDialog(
                    null,
                    encabezado("FidESPN — Mundial Qatar 2022\n\nSeleccione una opción:"),
                    "FidESPN",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    iconoFutbol(),
                    opciones, opciones[0]);

            switch (op) {
                case 0: if (login()) menuPorRol(); break;
                case 1: registro(); break;
                case 2:
                default:
                    System.exit(0);
            }
        }
    }

    private boolean login() throws IOException {
        JTextField campoEmail = new JTextField(20);
        JPasswordField campoPass = new JPasswordField(20);

        JPanel panel = new JPanel(new GridLayout(4, 1, 5, 5));
        panel.add(new JLabel("Email:"));
        panel.add(campoEmail);
        panel.add(new JLabel("Contraseña:"));
        panel.add(campoPass);

        int resultado = JOptionPane.showConfirmDialog(
                null, panel, "Iniciar Sesión",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, iconoFutbol());

        if (resultado != JOptionPane.OK_OPTION) return false;

        String email = campoEmail.getText().trim();
        String pass  = new String(campoPass.getPassword()).trim();

        if (email.isEmpty() || pass.isEmpty()) {
            mostrarError("Email y contraseña son obligatorios.");
            return false;
        }

        String resp = enviarYLeer(Protocolo.LOGIN + "|" + email + "|" + pass);
        if (resp.startsWith(Protocolo.OK)) {
            String[] partes = resp.split("\\|");
            rolActual    = partes.length > 1 ? partes[1] : "";
            nombreActual = partes.length > 2 ? partes[2] : "";
            mostrarInfo(nombreActual);
            return true;
        } else {
            mostrarError(extraerMensaje(resp));
            return false;
        }
    }

    private void registro() throws IOException {
        JTextField campoNombre   = new JTextField(15);
        JTextField campoApellido = new JTextField(15);
        JTextField campoEmail    = new JTextField(20);
        JPasswordField campoPass = new JPasswordField(15);

        JPanel panel = new JPanel(new GridLayout(8, 1, 4, 4));
        panel.add(new JLabel("Nombre:"));         panel.add(campoNombre);
        panel.add(new JLabel("Apellido:"));       panel.add(campoApellido);
        panel.add(new JLabel("Email:"));          panel.add(campoEmail);
        panel.add(new JLabel("Contraseña (mín. 4 caracteres):"));
        panel.add(campoPass);

        int res = JOptionPane.showConfirmDialog(null, panel,
                "Registro de Fanático", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE, iconoFutbol());

        if (res != JOptionPane.OK_OPTION) return;

        String nombre   = campoNombre.getText().trim();
        String apellido = campoApellido.getText().trim();
        String email    = campoEmail.getText().trim();
        String pass     = new String(campoPass.getPassword()).trim();

        String cmd  = Protocolo.REGISTRO + "|" + nombre + "|" + apellido + "|" + email + "|" + pass;
        String resp = enviarYLeer(cmd);

        if (resp.startsWith(Protocolo.OK)) mostrarInfo(extraerMensaje(resp));
        else                               mostrarError(extraerMensaje(resp));
    }

    private void menuPorRol() throws IOException {
        switch (rolActual.toUpperCase()) {
            case "ADMINISTRADOR": menuAdministrador(); break;
            case "CORRESPONSAL":  menuCorresponsal();  break;
            case "FANATICO":      menuFanatico();       break;
            default:
                mostrarError("Rol desconocido: " + rolActual);
        }
        enviarYLeer(Protocolo.LOGOUT);
        rolActual    = null;
        nombreActual = "";
    }

    private void menuAdministrador() throws IOException {
        String[] opciones = {"Crear partido", "Asignar corresponsal", "Ver partidos", "Cerrar sesión"};
        while (true) {
            int op = JOptionPane.showOptionDialog(null,
                    encabezado("Menú Administrador"),
                    "FidESPN — Administrador",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    iconoFutbol(), opciones, opciones[0]);

            switch (op) {
                case 0: adminCrearPartido();        break;
                case 1: adminAsignarCorresponsal(); break;
                case 2: adminVerPartidos();          break;
                case 3:
                default: return;
            }
        }
    }

    private void adminCrearPartido() throws IOException {
        JTextField campoLocal = new JTextField(15);
        JTextField campoVisit = new JTextField(15);
        JTextField campoFecha = new JTextField(10);
        JTextField campoHora  = new JTextField(5);

        JPanel panel = new JPanel(new GridLayout(8, 1, 4, 4));
        panel.add(new JLabel("Equipo Local:"));      panel.add(campoLocal);
        panel.add(new JLabel("Equipo Visitante:"));  panel.add(campoVisit);
        panel.add(new JLabel("Fecha (dd/mm/aaaa):")); panel.add(campoFecha);
        panel.add(new JLabel("Hora (hh:mm):"));      panel.add(campoHora);

        int res = JOptionPane.showConfirmDialog(null, panel,
                "Crear Partido", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE, iconoFutbol());
        if (res != JOptionPane.OK_OPTION) return;

        String cmd = Protocolo.CREAR_PARTIDO + "|"
                + campoLocal.getText().trim() + "|"
                + campoVisit.getText().trim() + "|"
                + campoFecha.getText().trim() + "|"
                + campoHora.getText().trim();
        String resp = enviarYLeer(cmd);

        if (resp.startsWith(Protocolo.OK)) mostrarInfo(extraerMensaje(resp));
        else                               mostrarError(extraerMensaje(resp));
    }

    private void adminAsignarCorresponsal() throws IOException {
        String txtPartidos = leerMultilinea(Protocolo.VER_PARTIDOS);
        if (txtPartidos.startsWith(Protocolo.ERROR)) {
            mostrarError(extraerMensaje(txtPartidos));
            return;
        }

        String txtCorresponsales = leerMultilinea(Protocolo.VER_CORRESPONSALES);
        if (txtCorresponsales.startsWith(Protocolo.ERROR)) {
            mostrarError(extraerMensaje(txtCorresponsales));
            return;
        }

        JTextField campoIdx   = new JTextField(5);
        JTextField campoEmail = new JTextField(20);

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JTextArea areaInfo = new JTextArea(txtPartidos + "\n──────────────────\n" + txtCorresponsales);
        areaInfo.setEditable(false);
        areaInfo.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaInfo.setBackground(new Color(245, 245, 245));
        panel.add(new JScrollPane(areaInfo), BorderLayout.CENTER);

        JPanel panelInputs = new JPanel(new GridLayout(4, 1, 4, 4));
        panelInputs.add(new JLabel("ID del partido:"));        panelInputs.add(campoIdx);
        panelInputs.add(new JLabel("Email del corresponsal:")); panelInputs.add(campoEmail);
        panel.add(panelInputs, BorderLayout.SOUTH);

        int res = JOptionPane.showConfirmDialog(null, panel,
                "Asignar Corresponsal", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE, iconoFutbol());
        if (res != JOptionPane.OK_OPTION) return;

        String cmd  = Protocolo.ASIGNAR_CORRESP + "|" + campoIdx.getText().trim()
                + "|" + campoEmail.getText().trim();
        String resp = enviarYLeer(cmd);

        if (resp.startsWith(Protocolo.OK)) mostrarInfo(extraerMensaje(resp));
        else                               mostrarError(extraerMensaje(resp));
    }

    private void adminVerPartidos() throws IOException {
        String txt = leerMultilinea(Protocolo.VER_PARTIDOS);
        mostrarLista("Partidos Registrados", txt);
    }

    private void menuCorresponsal() throws IOException {
        String[] opciones = {"Ver partidos asignados", "Reportar evento", "Cerrar sesión"};
        while (true) {
            int op = JOptionPane.showOptionDialog(null,
                    encabezado("Menú Corresponsal"),
                    "FidESPN — Corresponsal",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    iconoFutbol(), opciones, opciones[0]);

            switch (op) {
                case 0:
                    mostrarLista("Mis Partidos Asignados",
                            leerMultilinea(Protocolo.MIS_PARTIDOS));
                    break;
                case 1: corresponsalReportarEvento(); break;
                case 2:
                default: return;
            }
        }
    }

    private void corresponsalReportarEvento() throws IOException {
        String txtPartidos = leerMultilinea(Protocolo.MIS_PARTIDOS);

        String[] tiposEvento = {"⚽ Gol", "🟨 Tarjeta Amarilla", "🟥 Tarjeta Roja"};
        String tipoSeleccionado = (String) JOptionPane.showInputDialog(
                null,
                "Partidos asignados:\n" + txtPartidos + "\n\nSeleccione el tipo de evento:",
                "Reportar Evento",
                JOptionPane.PLAIN_MESSAGE, iconoFutbol(),
                tiposEvento, tiposEvento[0]);

        if (tipoSeleccionado == null) return;

        JTextField campoIdx    = new JTextField(5);
        JTextField campoEquipo = new JTextField(15);
        JTextField campoMinuto = new JTextField(4);
        JTextField campoDesc   = new JTextField(25);

        JPanel panel = new JPanel(new GridLayout(8, 1, 4, 4));
        panel.add(new JLabel("Índice del partido:"));  panel.add(campoIdx);
        panel.add(new JLabel("Equipo:"));              panel.add(campoEquipo);
        panel.add(new JLabel("Minuto (0–120):"));      panel.add(campoMinuto);
        panel.add(new JLabel("Descripción:"));         panel.add(campoDesc);

        int res = JOptionPane.showConfirmDialog(null, panel,
                "Reportar: " + tipoSeleccionado,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, iconoFutbol());
        if (res != JOptionPane.OK_OPTION) return;

        int minuto;
        try {
            minuto = Integer.parseInt(campoMinuto.getText().trim());
            if (minuto < 0 || minuto > 120) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            mostrarError("El minuto debe ser un número entre 0 y 120.");
            return;
        }

        String idx    = campoIdx.getText().trim();
        String equipo = campoEquipo.getText().trim();
        String desc   = campoDesc.getText().trim();
        String resp;

        if (tipoSeleccionado.contains("Gol")) {
            resp = enviarYLeer(Protocolo.REPORTAR_GOL + "|" + idx + "|" + equipo + "|" + minuto + "|" + desc);
        } else if (tipoSeleccionado.contains("Amarilla")) {
            resp = enviarYLeer(Protocolo.REPORTAR_TARJETA + "|" + idx + "|AMARILLA|" + equipo + "|" + minuto + "|" + desc);
        } else {
            resp = enviarYLeer(Protocolo.REPORTAR_TARJETA + "|" + idx + "|ROJA|" + equipo + "|" + minuto + "|" + desc);
        }

        if (resp.startsWith(Protocolo.OK)) mostrarInfo(extraerMensaje(resp));
        else                               mostrarError(extraerMensaje(resp));
    }

    private void menuFanatico() throws IOException {
        String[] opciones = {"Agregar equipo favorito", "Ver favoritos y partidos", "Cerrar sesión"};
        while (true) {
            int op = JOptionPane.showOptionDialog(null,
                    encabezado("Menú Fanático"),
                    "FidESPN — Fanático",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    iconoFutbol(), opciones, opciones[0]);

            switch (op) {
                case 0: fanaticAgregarFavorito(); break;
                case 1:
                    mostrarLista("Mis Favoritos y Partidos",
                            leerMultilinea(Protocolo.VER_FAVORITOS));
                    break;
                case 2:
                default: return;
            }
        }
    }

    private void fanaticAgregarFavorito() throws IOException {
        String[] equipos = {
            "Argentina", "Brasil", "Francia", "Alemania", "España",
            "Portugal", "Inglaterra", "Croacia", "Marruecos", "Costa Rica",
            "Otro (escribir abajo)"
        };

        String seleccion = (String) JOptionPane.showInputDialog(
                null, "Seleccione un equipo favorito:",
                "Agregar Equipo Favorito",
                JOptionPane.PLAIN_MESSAGE, iconoFutbol(),
                equipos, equipos[0]);

        if (seleccion == null) return;

        String equipo = seleccion;
        if (seleccion.equals("Otro (escribir abajo)")) {
            equipo = JOptionPane.showInputDialog(null,
                    "Escriba el nombre del equipo:",
                    "Equipo personalizado", JOptionPane.PLAIN_MESSAGE);
            if (equipo == null || equipo.trim().isEmpty()) return;
        }

        String resp = enviarYLeer(Protocolo.AGREGAR_FAVORITO + "|" + equipo.trim());
        if (resp.startsWith(Protocolo.OK)) mostrarInfo(extraerMensaje(resp));
        else                               mostrarError(extraerMensaje(resp));
    }

    // Comunicación TCP
    private String enviarYLeer(String comando) throws IOException {
        salida.println(comando);
        String respuesta = entrada.readLine();
        if (respuesta == null) throw new IOException("Conexión cerrada por el servidor.");
        return respuesta;
    }

    private String leerMultilinea(String comando) throws IOException {
        salida.println(comando);
        StringBuilder sb = new StringBuilder();
        String linea;
        while ((linea = entrada.readLine()) != null) {
            if (linea.equals(Protocolo.FIN_LISTA)) break;
            sb.append(linea).append("\n");
        }
        return sb.toString().trim();
    }

    private void cerrar() {
        try { if (socket != null && !socket.isClosed()) socket.close(); }
        catch (IOException ignored) {}
    }

    private void mostrarLista(String titulo, String contenido) {
        JTextArea area = new JTextArea(contenido);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setBackground(new Color(245, 245, 245));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(500, 300));
        JOptionPane.showMessageDialog(null, scroll, titulo,
                JOptionPane.INFORMATION_MESSAGE, iconoFutbol());
    }

    private void mostrarInfo(String mensaje) {
        JOptionPane.showMessageDialog(null, mensaje,
                "FidESPN", JOptionPane.INFORMATION_MESSAGE, iconoFutbol());
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(null, mensaje,
                "Error — FidESPN", JOptionPane.ERROR_MESSAGE);
    }

    private String extraerMensaje(String resp) {
        String[] partes = resp.split("\\|", 2);
        return partes.length > 1 ? partes[1] : resp;
    }

    private String encabezado(String texto) {
        return "╔═══════════════════════════════╗\n"
             + "║  ⚽  FidESPN — Qatar 2022  ⚽  ║\n"
             + "╚═══════════════════════════════╝\n\n"
             + texto;
    }

    private ImageIcon iconoFutbol() {
        return null;
    }
}

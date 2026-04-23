package fideespn.servidor;

import fideespn.modelo.*;
import java.io.*;
import java.net.Socket;
import java.util.List;

/**
 * Hilo que atiende a un cliente TCP conectado al servidor FidESPN.
 *
 * Los cambios respecto a la versión original son mínimos:
 *  - Las operaciones de inserción de eventos y asignación de corresponsal
 *    van directamente al {@link RepositorioDB} (vía {@link AlmacenDatos#getRepo()})
 *    para mantener persistencia en MySQL.
 *  - El resto de la lógica permanece igual.
 *
 * @author FidESPN Team
 */
public class HiloCliente implements Runnable {

    private final Socket       socket;
    private final AlmacenDatos almacen;

    private BufferedReader entrada;
    private PrintWriter    salida;
    private Usuario        usuarioActual;

    public HiloCliente(Socket socket, AlmacenDatos almacen) {
        this.socket  = socket;
        this.almacen = almacen;
    }

    @Override
    public void run() {
        try {
            entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(),  "UTF-8"));
            salida  = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);

            System.out.println("[Servidor] Cliente conectado: " + socket.getInetAddress());

            String linea;
            while ((linea = entrada.readLine()) != null) {
                String respuesta = procesarComando(linea.trim());
                salida.println(respuesta);
            }

        } catch (IOException e) {
            System.out.println("[Servidor] Cliente desconectado: " + socket.getInetAddress());
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    // ══════════════════════════════════════════════════════
    //  DESPACHO DE COMANDOS
    // ══════════════════════════════════════════════════════

    private String procesarComando(String mensaje) {
        if (mensaje.isEmpty()) return err("Mensaje vacío");
        String[] p   = mensaje.split("\\|", -1);
        String   cmd = p[0].toUpperCase();

        try {
            switch (cmd) {
                case Protocolo.LOGIN:             return cmdLogin(p);
                case Protocolo.REGISTRO:          return cmdRegistro(p);
                case Protocolo.LOGOUT:            return cmdLogout();
                case Protocolo.CREAR_PARTIDO:     return cmdCrearPartido(p);
                case Protocolo.ASIGNAR_CORRESP:   return cmdAsignarCorresponsal(p);
                case Protocolo.VER_PARTIDOS:      return cmdVerPartidos();
                case Protocolo.VER_CORRESPONSALES:return cmdVerCorresponsales();
                case Protocolo.MIS_PARTIDOS:      return cmdMisPartidos();
                case Protocolo.REPORTAR_GOL:      return cmdReportarGol(p);
                case Protocolo.REPORTAR_TARJETA:  return cmdReportarTarjeta(p);
                case Protocolo.AGREGAR_FAVORITO:  return cmdAgregarFavorito(p);
                case Protocolo.VER_FAVORITOS:     return cmdVerFavoritos();
                default: return err("Comando desconocido: " + cmd);
            }
        } catch (FidESPNException e) {
            return err(e.getMessage());
        } catch (Exception e) {
            System.err.println("[Servidor] Error inesperado: " + e.getMessage());
            return err("Error interno del servidor.");
        }
    }

    // ══════════════════════════════════════════════════════
    //  AUTENTICACIÓN
    // ══════════════════════════════════════════════════════

    private String cmdLogin(String[] p) throws FidESPNException {
        if (p.length < 3) throw new FidESPNException("Faltan parámetros: email y contraseña.");
        Usuario u = almacen.buscarPorEmail(p[1]);
        if (u == null || !u.verificarContrasena(p[2]))
            throw new FidESPNException("Credenciales incorrectas.");
        usuarioActual = u;
        return Protocolo.OK + "|" + u.getRol() + "|Bienvenido/a, " + u.getNombre() + "!";
    }

    private String cmdRegistro(String[] p) throws FidESPNException {
        if (p.length < 5) throw new FidESPNException("Faltan datos de registro.");
        String nombre   = p[1].trim(), apellido = p[2].trim(),
               email    = p[3].trim(), pass     = p[4].trim();
        if (nombre.isEmpty())   throw new FidESPNException("El nombre no puede estar vacío.");
        if (apellido.isEmpty()) throw new FidESPNException("El apellido no puede estar vacío.");
        if (email.isEmpty() || !email.contains("@"))
            throw new FidESPNException("El email no es válido.");
        if (pass.length() < 4)
            throw new FidESPNException("La contraseña debe tener al menos 4 caracteres.");
        if (almacen.emailExiste(email))
            throw new FidESPNException("El email ya está registrado.");
        almacen.agregarUsuario(new Fanatico(nombre, apellido, email, pass));
        return Protocolo.OK + "|Registro exitoso. ¡Ya puedes iniciar sesión!";
    }

    private String cmdLogout() {
        usuarioActual = null;
        return Protocolo.OK + "|Sesión cerrada.";
    }

    // ══════════════════════════════════════════════════════
    //  ADMINISTRADOR
    // ══════════════════════════════════════════════════════

    private String cmdCrearPartido(String[] p) throws FidESPNException {
        verificarRol("ADMINISTRADOR");
        if (p.length < 5) throw new FidESPNException("Faltan parámetros del partido.");
        Partido partido = new Partido(p[1], p[2], p[3], p[4]);
        almacen.agregarPartido(partido);   // persiste en BD y asigna partido.getId()
        return Protocolo.OK + "|Partido creado (ID " + partido.getId() + "): " + partido.resumen();
    }

    private String cmdAsignarCorresponsal(String[] p) throws FidESPNException {
        verificarRol("ADMINISTRADOR");
        if (p.length < 3) throw new FidESPNException("Faltan parámetros.");

        int idBD;
        try { idBD = Integer.parseInt(p[1]); }
        catch (NumberFormatException e) { throw new FidESPNException("ID de partido inválido."); }

        // Buscar directamente por ID de base de datos
        Partido partido = almacen.getPartidoPorId(idBD);
        if (partido == null) throw new FidESPNException("Partido no encontrado (ID: " + idBD + ").");

        Corresponsal corresp = almacen.buscarCorresponsal(p[2]);
        if (corresp == null) throw new FidESPNException("Corresponsal no encontrado: " + p[2]);

        // Asignar en BD usando el ID del partido
        almacen.getRepo().asignarCorresponsal(idBD, corresp.getEmail());
        partido.setCorresponsal(corresp);

        return Protocolo.OK + "|" + corresp.getNombre() + " asignado a: " + partido.mostrarMarcador();
    }

    private String cmdVerPartidos() throws FidESPNException {
        verificarRol("ADMINISTRADOR");
        List<Partido> lista = almacen.getPartidos();
        if (lista.isEmpty())
            return Protocolo.OK + "|Sin partidos registrados.\n" + Protocolo.FIN_LISTA;
        StringBuilder sb = new StringBuilder(Protocolo.OK + "\n");
        for (Partido p : lista)
            sb.append("[ID:").append(p.getId()).append("] ").append(p.resumen()).append("\n");
        sb.append(Protocolo.FIN_LISTA);
        return sb.toString();
    }

    private String cmdVerCorresponsales() throws FidESPNException {
        verificarRol("ADMINISTRADOR");
        List<Corresponsal> lista = almacen.getCorresponsales();
        if (lista.isEmpty())
            return Protocolo.OK + "|Sin corresponsales registrados.\n" + Protocolo.FIN_LISTA;
        StringBuilder sb = new StringBuilder(Protocolo.OK + "\n");
        for (Corresponsal c : lista)
            sb.append(c.getNombre()).append(" ").append(c.getApellido())
              .append(" | ").append(c.getEmail()).append("\n");
        sb.append(Protocolo.FIN_LISTA);
        return sb.toString();
    }

    // ══════════════════════════════════════════════════════
    //  CORRESPONSAL
    // ══════════════════════════════════════════════════════

    private String cmdMisPartidos() throws FidESPNException {
        verificarRol("CORRESPONSAL");
        List<Partido> lista = almacen.getRepo()
                .getPartidosPorCorresponsal(usuarioActual.getEmail());
        if (lista.isEmpty())
            return Protocolo.OK + "|No tienes partidos asignados.\n" + Protocolo.FIN_LISTA;
        StringBuilder sb = new StringBuilder(Protocolo.OK + "\n");
        for (int i = 0; i < lista.size(); i++)
            sb.append("[").append(i).append("] ").append(lista.get(i).resumen()).append("\n");
        sb.append(Protocolo.FIN_LISTA);
        return sb.toString();
    }

    private String cmdReportarGol(String[] p) throws FidESPNException {
        verificarRol("CORRESPONSAL");
        if (p.length < 5) throw new FidESPNException("Faltan parámetros del gol.");

        List<Partido> misPartidos = almacen.getRepo()
                .getPartidosPorCorresponsal(usuarioActual.getEmail());
        Partido partido = obtenerPartidoDeLista(misPartidos, p[1]);

        int minuto = parsearMinuto(p[3]);
        // Validaciones de negocio (delegar a Corresponsal para reutilizar)
        Corresponsal c = (Corresponsal) usuarioActual;
        Evento e = c.reportarGol(partido, p[2], minuto, p[4]);

        // Persistir evento en BD
        almacen.getRepo().insertarEvento(
            partido.getId(), e, true, p[2].trim(), partido.getEquipoLocal());

        return Protocolo.OK + "|⚽ GOL registrado. Marcador: " + partido.mostrarMarcador();
    }

    private String cmdReportarTarjeta(String[] p) throws FidESPNException {
        verificarRol("CORRESPONSAL");
        if (p.length < 6) throw new FidESPNException("Faltan parámetros de la tarjeta.");

        List<Partido> misPartidos = almacen.getRepo()
                .getPartidosPorCorresponsal(usuarioActual.getEmail());
        Partido partido = obtenerPartidoDeLista(misPartidos, p[1]);

        int minuto = parsearMinuto(p[4]);
        Corresponsal c = (Corresponsal) usuarioActual;
        Evento e = c.reportarTarjeta(partido, p[2], p[3], minuto, p[5]);

        // Persistir evento (no es gol)
        almacen.getRepo().insertarEvento(
            partido.getId(), e, false, null, null);

        return Protocolo.OK + "|Tarjeta " + p[2].toUpperCase() + " registrada (min. " + minuto + ").";
    }

    // ══════════════════════════════════════════════════════
    //  FANÁTICO
    // ══════════════════════════════════════════════════════

    private String cmdAgregarFavorito(String[] p) throws FidESPNException {
        verificarRol("FANATICO");
        if (p.length < 2 || p[1].trim().isEmpty())
            throw new FidESPNException("El nombre del equipo no puede estar vacío.");
        // Persiste en BD (lanza FidESPNException si ya existe)
        almacen.getRepo().agregarFavorito(usuarioActual.getEmail(), p[1].trim());
        return Protocolo.OK + "|Equipo '" + p[1].trim().toUpperCase() + "' agregado a favoritos.";
    }

    private String cmdVerFavoritos() throws FidESPNException {
        verificarRol("FANATICO");
        List<String>  favs   = almacen.getRepo().getFavoritos(usuarioActual.getEmail());
        List<Partido> todos  = almacen.getPartidos();

        StringBuilder sb = new StringBuilder(Protocolo.OK + "\n");
        if (favs.isEmpty()) {
            sb.append("No tienes equipos favoritos aún.\n");
        } else {
            sb.append("Tus equipos favoritos:\n");
            for (String eq : favs) sb.append("  • ").append(eq).append("\n");

            // Filtrar partidos relacionados
            List<Partido> rel = new java.util.ArrayList<>();
            for (Partido pt : todos) {
                for (String eq : favs) {
                    if (pt.getEquipoLocal().toUpperCase().contains(eq) ||
                        pt.getEquipoVisitante().toUpperCase().contains(eq)) {
                        rel.add(pt);
                        break;
                    }
                }
            }
            if (!rel.isEmpty()) {
                sb.append("Partidos de tus favoritos:\n");
                for (int i = 0; i < rel.size(); i++)
                    sb.append("  [").append(i).append("] ").append(rel.get(i).resumen()).append("\n");
            } else {
                sb.append("No hay partidos programados para tus favoritos.\n");
            }
        }
        sb.append(Protocolo.FIN_LISTA);
        return sb.toString();
    }

    // ══════════════════════════════════════════════════════
    //  HELPERS
    // ══════════════════════════════════════════════════════

    private void verificarRol(String rol) throws FidESPNException {
        if (usuarioActual == null)
            throw new FidESPNException("Debe iniciar sesión primero.");
        if (!usuarioActual.getRol().equalsIgnoreCase(rol))
            throw new FidESPNException("Acceso denegado. Se requiere rol: " + rol);
    }

    private Partido obtenerPartidoDeLista(List<Partido> lista, String idxStr)
            throws FidESPNException {
        int idx = parsearMinuto(idxStr);
        if (idx < 0 || idx >= lista.size())
            throw new FidESPNException("Partido no encontrado en tu lista (índice: " + idx + ").");
        return lista.get(idx);
    }

    private int parsearMinuto(String valor) throws FidESPNException {
        try { return Integer.parseInt(valor.trim()); }
        catch (NumberFormatException e) {
            throw new FidESPNException("Valor numérico inválido: '" + valor + "'");
        }
    }

    private String err(String msg) { return Protocolo.ERROR + "|" + msg; }
}
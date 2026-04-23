/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideespn.servidor;

import fideespn.modelo.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RepositorioDB {

    public void insertarUsuario(Usuario u) throws FidESPNException {
        String sql = "INSERT INTO usuarios (nombre, apellido, email, contrasena, rol) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, u.getNombre());
            ps.setString(2, u.getApellido());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getContrasena());
            ps.setString(5, u.getRol());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new FidESPNException("Error al insertar usuario: " + e.getMessage(), e);
        }
    }

    public Usuario buscarPorEmail(String email) throws FidESPNException {
        String sql = "SELECT * FROM usuarios WHERE LOWER(email) = LOWER(?)";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapearUsuario(rs);
            }
        } catch (SQLException e) {
            throw new FidESPNException("Error al buscar usuario: " + e.getMessage(), e);
        }
        return null;
    }

    public boolean emailExiste(String email) throws FidESPNException {
        return buscarPorEmail(email) != null;
    }

    public List<Corresponsal> getCorresponsales() throws FidESPNException {
        String sql = "SELECT * FROM usuarios WHERE rol = 'CORRESPONSAL' ORDER BY nombre";
        List<Corresponsal> lista = new ArrayList<>();
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) lista.add((Corresponsal) mapearUsuario(rs));

        } catch (SQLException e) {
            throw new FidESPNException("Error al obtener corresponsales: " + e.getMessage(), e);
        }
        return lista;
    }

    public int insertarPartido(Partido p) throws FidESPNException {
        String sql = "INSERT INTO partidos (equipo_local, equipo_visitante, fecha, hora) "
                   + "VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, p.getEquipoLocal());
            ps.setString(2, p.getEquipoVisitante());
            ps.setString(3, p.getFecha());
            ps.setString(4, p.getHora());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new FidESPNException("Error al insertar partido: " + e.getMessage(), e);
        }
        throw new FidESPNException("No se obtuvo ID del partido insertado.");
    }


    public List<Partido> getPartidos() throws FidESPNException {
        String sql = "SELECT p.*, "
                   + "u.nombre AS c_nombre, u.apellido AS c_apellido, "
                   + "u.email  AS c_email,  u.contrasena AS c_pass "
                   + "FROM partidos p "
                   + "LEFT JOIN usuarios u ON p.corresponsal_id = u.id "
                   + "ORDER BY p.id";
        List<Partido> lista = new ArrayList<>();
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Partido partido = mapearPartido(rs);
                cargarEventos(con, partido, rs.getInt("id"));
                lista.add(partido);
            }
        } catch (SQLException | FidESPNException e) {
            throw new FidESPNException("Error al obtener partidos: " + e.getMessage(), e);
        }
        return lista;
    }

    public Partido getPartidoPorId(int id) throws FidESPNException {
        String sql = "SELECT p.*, "
                   + "u.nombre AS c_nombre, u.apellido AS c_apellido, "
                   + "u.email  AS c_email,  u.contrasena AS c_pass "
                   + "FROM partidos p "
                   + "LEFT JOIN usuarios u ON p.corresponsal_id = u.id "
                   + "WHERE p.id = ?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Partido partido = mapearPartido(rs);
                    cargarEventos(con, partido, id);
                    return partido;
                }
            }
        } catch (SQLException | FidESPNException e) {
            throw new FidESPNException("Error al obtener partido ID " + id + ": " + e.getMessage(), e);
        }
        return null;
    }

    public List<Partido> getPartidosPorCorresponsal(String emailCorresponsal)
            throws FidESPNException {
        String sql = "SELECT p.*, "
                   + "u.nombre AS c_nombre, u.apellido AS c_apellido, "
                   + "u.email  AS c_email,  u.contrasena AS c_pass "
                   + "FROM partidos p "
                   + "JOIN usuarios u ON p.corresponsal_id = u.id "
                   + "WHERE LOWER(u.email) = LOWER(?) "
                   + "ORDER BY p.id";
        List<Partido> lista = new ArrayList<>();
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, emailCorresponsal);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Partido partido = mapearPartido(rs);
                    cargarEventos(con, partido, rs.getInt("id"));
                    lista.add(partido);
                }
            }
        } catch (SQLException | FidESPNException e) {
            throw new FidESPNException("Error al obtener partidos del corresponsal: " + e.getMessage(), e);
        }
        return lista;
    }

    public void asignarCorresponsal(int idPartido, String emailCorresp) throws FidESPNException {
        String sqlId = "SELECT id FROM usuarios WHERE LOWER(email) = LOWER(?) AND rol = 'CORRESPONSAL'";

        try (Connection con = ConexionDB.getConexion();
             PreparedStatement psId = con.prepareStatement(sqlId)) {

            psId.setString(1, emailCorresp);
            int idCorresp = -1;

            try (ResultSet rs = psId.executeQuery()) {
                if (rs.next()) {
                    idCorresp = rs.getInt("id");
                }
            }

            if (idCorresp == -1) {
                throw new FidESPNException("Corresponsal no encontrado: " + emailCorresp);
            }

            String sqlUpd = "UPDATE partidos SET corresponsal_id = ? WHERE id = ?";
            try (PreparedStatement psUpd = con.prepareStatement(sqlUpd)) {

                psUpd.setInt(1, idCorresp); 
                psUpd.setInt(2, idPartido);

                int filas = psUpd.executeUpdate();

                if (filas == 0) {
                    throw new FidESPNException("No se encontró el partido con ID: " + idPartido);
                }
            }

        } catch (SQLException e) {
            throw new FidESPNException("Error en base de datos: " + e.getMessage(), e);
        }
    }

    public void insertarEvento(int idPartido, Evento evento,
                               boolean esGol, String equipoGol,
                               String equipoLocal) throws FidESPNException {
        String sqlEvento = "INSERT INTO eventos (partido_id, tipo, equipo, minuto, descripcion) "
                         + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionDB.getConexion()) {
            con.setAutoCommit(false);
            try {
                // 1. Insertar evento
                try (PreparedStatement ps = con.prepareStatement(sqlEvento)) {
                    ps.setInt   (1, idPartido);
                    ps.setString(2, evento.getTipo());
                    ps.setString(3, evento.getEquipo());
                    ps.setInt   (4, evento.getMinuto());
                    ps.setString(5, evento.getDescripcion());
                    ps.executeUpdate();
                }

                // 2. Actualizar marcador si es gol
                if (esGol) {
                    String col = equipoGol.equalsIgnoreCase(equipoLocal)
                               ? "goles_local" : "goles_visitante";
                    String sqlGol = "UPDATE partidos SET " + col + " = " + col + " + 1 WHERE id = ?";
                    try (PreparedStatement psGol = con.prepareStatement(sqlGol)) {
                        psGol.setInt(1, idPartido);
                        psGol.executeUpdate();
                    }
                }

                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new FidESPNException("Error al insertar evento: " + e.getMessage(), e);
        }
    }

    public void agregarFavorito(String emailFanatico, String equipo) throws FidESPNException {
        String sqlId = "SELECT id FROM usuarios WHERE LOWER(email) = LOWER(?)";
        String sqlIns = "INSERT INTO equipos_favoritos (usuario_id, equipo) VALUES (?, ?)";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement psId = con.prepareStatement(sqlId)) {

            psId.setString(1, emailFanatico);
            int idFan = -1;
            try (ResultSet rs = psId.executeQuery()) {
                if (rs.next()) idFan = rs.getInt("id");
            }
            if (idFan == -1)
                throw new FidESPNException("Fanático no encontrado: " + emailFanatico);

            try (PreparedStatement psIns = con.prepareStatement(sqlIns)) {
                psIns.setInt   (1, idFan);
                psIns.setString(2, equipo.trim().toUpperCase());
                psIns.executeUpdate();
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new FidESPNException(
                "El equipo '" + equipo.toUpperCase() + "' ya está en tu lista de favoritos.");
        } catch (SQLException e) {
            throw new FidESPNException("Error al agregar favorito: " + e.getMessage(), e);
        }
    }

    public List<String> getFavoritos(String emailFanatico) throws FidESPNException {
        String sql = "SELECT ef.equipo FROM equipos_favoritos ef "
                   + "JOIN usuarios u ON ef.usuario_id = u.id "
                   + "WHERE LOWER(u.email) = LOWER(?) "
                   + "ORDER BY ef.equipo";
        List<String> lista = new ArrayList<>();
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, emailFanatico);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(rs.getString("equipo"));
            }
        } catch (SQLException e) {
            throw new FidESPNException("Error al obtener favoritos: " + e.getMessage(), e);
        }
        return lista;
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        String nombre    = rs.getString("nombre");
        String apellido  = rs.getString("apellido");
        String email     = rs.getString("email");
        String contrasena = rs.getString("contrasena");
        String rol       = rs.getString("rol");

        switch (rol) {
            case "ADMINISTRADOR": return new Administrador(nombre, apellido, email, contrasena);
            case "CORRESPONSAL":  return new Corresponsal (nombre, apellido, email, contrasena);
            case "FANATICO":      return new Fanatico     (nombre, apellido, email, contrasena);
            default: throw new SQLException("Rol desconocido en BD: " + rol);
        }
    }

    private Partido mapearPartido(ResultSet rs) throws SQLException, FidESPNException {
        Partido p = new Partido(
            rs.getString("equipo_local"),
            rs.getString("equipo_visitante"),
            rs.getString("fecha"),
            rs.getString("hora")
        );

        p.setId(rs.getInt("id"));

        int gl = rs.getInt("goles_local");
        int gv = rs.getInt("goles_visitante");
        for (int i = 0; i < gl; i++) p.incrementarGoles(p.getEquipoLocal());
        for (int i = 0; i < gv; i++) p.incrementarGoles(p.getEquipoVisitante());

        String cNombre = rs.getString("c_nombre");
        if (cNombre != null) {
            Corresponsal c = new Corresponsal(
                cNombre,
                rs.getString("c_apellido"),
                rs.getString("c_email"),
                rs.getString("c_pass")
            );
            p.setCorresponsal(c);
        }
        return p;
    }

    private void cargarEventos(Connection con, Partido partido, int idPartido)
            throws SQLException, FidESPNException {
        String sql = "SELECT * FROM eventos WHERE partido_id = ? ORDER BY minuto";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPartido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Evento e = new Evento(
                        rs.getString("tipo"),
                        rs.getString("descripcion"),
                        rs.getInt   ("minuto"),
                        rs.getString("equipo")
                    );
                    partido.agregarEvento(e);
                }
            }
        }
    }
}

package fideespn.servidor;

import fideespn.modelo.*;
import java.util.List;

public class AlmacenDatos {

    private final RepositorioDB repo;

    public AlmacenDatos() {
        this.repo = new RepositorioDB();
    }

    public synchronized void agregarUsuario(Usuario u) {
        try {
            repo.insertarUsuario(u);
        } catch (FidESPNException e) {
            throw new RuntimeException("[DB] Error al agregar usuario: " + e.getMessage(), e);
        }
    }

    public synchronized Usuario buscarPorEmail(String email) {
        try {
            return repo.buscarPorEmail(email);
        } catch (FidESPNException e) {
            System.err.println("[DB] Error buscarPorEmail: " + e.getMessage());
            return null;
        }
    }

    public synchronized boolean emailExiste(String email) {
        try {
            return repo.emailExiste(email);
        } catch (FidESPNException e) {
            System.err.println("[DB] Error emailExiste: " + e.getMessage());
            return false;
        }
    }

    public synchronized void agregarPartido(Partido p) {
        try {
            int id = repo.insertarPartido(p);
            p.setId(id);
        } catch (FidESPNException e) {
            throw new RuntimeException("[DB] Error al agregar partido: " + e.getMessage(), e);
        }
    }

    public synchronized List<Partido> getPartidos() {
        try {
            return repo.getPartidos();
        } catch (FidESPNException e) {
            System.err.println("[DB] Error getPartidos: " + e.getMessage());
            return new java.util.ArrayList<>();
        }
    }

    public synchronized Partido getPartido(int idx) {
        List<Partido> lista = getPartidos();
        if (idx < 0 || idx >= lista.size()) return null;
        return lista.get(idx);
    }

    public synchronized int totalPartidos() {
        return getPartidos().size();
    }

    public synchronized List<Corresponsal> getCorresponsales() {
        try {
            return repo.getCorresponsales();
        } catch (FidESPNException e) {
            System.err.println("[DB] Error getCorresponsales: " + e.getMessage());
            return new java.util.ArrayList<>();
        }
    }

    public synchronized Corresponsal buscarCorresponsal(String email) {
        try {
            Usuario u = repo.buscarPorEmail(email);
            return (u instanceof Corresponsal) ? (Corresponsal) u : null;
        } catch (Exception e) {
            System.err.println("[DB] Error buscarCorresponsal: " + e.getMessage());
            return null;
        }
    }

    public RepositorioDB getRepo() {
        return repo;
    }

    public void cargarDatosPrueba() {
        if (emailExiste("admin@fidespn.com")) {
            System.out.println("[DB] Datos de prueba ya presentes en la BD.");
            return;
        }
        System.out.println("[DB] Cargando datos de prueba iniciales...");
        agregarUsuario(new Administrador("Admin",  "Sistema", "admin@fidespn.com", "admin123"));
        agregarUsuario(new Corresponsal ("Luis",   "Mora",    "luis@fidespn.com",  "pass123"));
        agregarUsuario(new Corresponsal ("Ana",    "Rojas",   "ana@fidespn.com",   "pass123"));
        agregarUsuario(new Fanatico     ("Carlos", "Jimenez", "carlos@gmail.com",  "fan123"));
        System.out.println("[DB] Datos de prueba cargados.");
    }
    
    public synchronized Partido getPartidoPorId(int id) {
        try {
            return repo.getPartidoPorId(id);
        } catch (FidESPNException e) {
            System.err.println("[DB] Error getPartidoPorId: " + e.getMessage());
            return null;
        }
    }
}

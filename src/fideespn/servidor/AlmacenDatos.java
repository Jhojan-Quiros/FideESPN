package fideespn.servidor;

import fideespn.modelo.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 *
 * @author Jhojan
 */
public class AlmacenDatos {

    private final List<Usuario>       usuarios    = Collections.synchronizedList(new ArrayList<>());
    private final List<Partido>       partidos    = Collections.synchronizedList(new ArrayList<>());
    private final List<Corresponsal>  corresponsales = Collections.synchronizedList(new ArrayList<>());


    public synchronized void agregarUsuario(Usuario u) {
        usuarios.add(u);
        if (u instanceof Corresponsal) {
            corresponsales.add((Corresponsal) u);
        }
    }

    public synchronized Usuario buscarPorEmail(String email) {
        for (Usuario u : usuarios) {
            if (u.getEmail().equalsIgnoreCase(email)) return u;
        }
        return null;
    }

    public synchronized boolean emailExiste(String email) {
        return buscarPorEmail(email) != null;
    }


    public synchronized void agregarPartido(Partido p) {
        partidos.add(p);
    }

    public synchronized List<Partido> getPartidos() {
        return new ArrayList<>(partidos);
    }

    public synchronized Partido getPartido(int idx) {
        if (idx < 0 || idx >= partidos.size()) return null;
        return partidos.get(idx);
    }

    public synchronized int totalPartidos() {
        return partidos.size();
    }


    public synchronized List<Corresponsal> getCorresponsales() {
        return new ArrayList<>(corresponsales);
    }

    public synchronized Corresponsal buscarCorresponsal(String email) {
        for (Corresponsal c : corresponsales) {
            if (c.getEmail().equalsIgnoreCase(email)) return c;
        }
        return null;
    }


    // Usuario de prueba con diferentes perfiles
    public void cargarDatosPrueba() {
        Administrador admin = new Administrador("Admin", "Sistema", "admin@fidespn.com", "admin123");
        agregarUsuario(admin);

        Corresponsal c1 = new Corresponsal("Luis", "Mora", "luis@fidespn.com", "pass123");
        Corresponsal c2 = new Corresponsal("Ana", "Rojas", "ana@fidespn.com", "pass123");
        agregarUsuario(c1);
        agregarUsuario(c2);

        Fanatico f1 = new Fanatico("Carlos", "Jimenez", "carlos@gmail.com", "fan123");
        agregarUsuario(f1);
    }
}

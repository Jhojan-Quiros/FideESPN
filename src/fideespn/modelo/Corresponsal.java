package fideespn.modelo;

/**
 *
 * @author Jhojan
 */
import java.util.ArrayList;

public class Corresponsal extends Usuario {
    private static final long serialVersionUID = 1L;

    private ArrayList<Partido> misPartidos;

    public Corresponsal(String nombre, String apellido, String email, String contrasena) {
        super(nombre, apellido, email, contrasena, "CORRESPONSAL");
        this.misPartidos = new ArrayList<>();
    }

    public void agregarPartido(Partido p) throws FidESPNException {
        if (p == null) throw new FidESPNException("El partido no puede ser nulo.");
        if (misPartidos.contains(p))
            throw new FidESPNException("Este partido ya está asignado al corresponsal.");
        misPartidos.add(p);
    }

    public ArrayList<Partido> getMisPartidos() { return misPartidos; }

    @Override
    public void mostrarInfo() {
        System.out.println("Corresponsal: " + nombre + " " + apellido
                + " | " + email + " | Partidos asignados: " + misPartidos.size());
    }

    public Evento reportarGol(Partido p, String equipo,
                               int minuto, String descripcion) throws FidESPNException {
        if (equipo == null || equipo.trim().isEmpty())
            throw new FidESPNException("El equipo no puede estar vacío.");
        if (minuto < 0 || minuto > 120)
            throw new FidESPNException("El minuto debe estar entre 0 y 120.");
        if (descripcion == null || descripcion.trim().isEmpty())
            throw new FidESPNException("La descripción no puede estar vacía.");

        Evento e = new Evento("GOL", descripcion.trim(), minuto, equipo.trim());
        p.agregarEvento(e);
        p.incrementarGoles(equipo.trim());
        return e;
    }

    public Evento reportarTarjeta(Partido p, String tipo, String equipo,
                                   int minuto, String descripcion) throws FidESPNException {
        if (tipo == null || (!tipo.equalsIgnoreCase("AMARILLA") && !tipo.equalsIgnoreCase("ROJA")))
            throw new FidESPNException("Tipo de tarjeta inválido. Use AMARILLA o ROJA.");
        if (equipo == null || equipo.trim().isEmpty())
            throw new FidESPNException("El equipo no puede estar vacío.");
        if (minuto < 0 || minuto > 120)
            throw new FidESPNException("El minuto debe estar entre 0 y 120.");

        Evento e = new Evento(tipo.toUpperCase(), descripcion, minuto, equipo.trim());
        p.agregarEvento(e);
        return e;
    }
}

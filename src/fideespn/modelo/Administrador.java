package fideespn.modelo;

/**
 *
 * @author Jhojan
 */
import java.util.ArrayList;

public class Administrador extends Usuario {
    private static final long serialVersionUID = 1L;

    private ArrayList<Partido> partidos;

    public Administrador(String nombre, String apellido, String email, String contrasena) {
        super(nombre, apellido, email, contrasena, "ADMINISTRADOR");
        this.partidos = new ArrayList<>();
    }

    public Partido crearPartido(String equipoLocal, String equipoVisitante,
                                 String fecha, String hora) throws FidESPNException {
        Partido p = new Partido(equipoLocal, equipoVisitante, fecha, hora);
        partidos.add(p);
        return p;
    }

    public void asignarCorresponsal(Partido partido, Corresponsal corresponsal)
            throws FidESPNException {
        if (partido == null)      throw new FidESPNException("El partido no puede ser nulo.");
        if (corresponsal == null) throw new FidESPNException("El corresponsal no puede ser nulo.");
        partido.setCorresponsal(corresponsal);
        corresponsal.agregarPartido(partido);
    }

    public ArrayList<Partido> getPartidos() { return partidos; }

    @Override
    public void mostrarInfo() {
        System.out.println("Administrador: " + nombre + " " + apellido
                + " | " + email + " | Partidos creados: " + partidos.size());
    }
}

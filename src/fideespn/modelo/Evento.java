package fideespn.modelo;

/**
 *
 * @author Jhojan
 */
import java.io.Serializable;

public class Evento implements Serializable {
    private static final long serialVersionUID = 1L;

    private String tipo;
    private String descripcion;
    private int    minuto;
    private String equipo;

    public Evento(String tipo, String descripcion, int minuto, String equipo) {
        this.tipo        = tipo;
        this.descripcion = descripcion;
        this.minuto      = minuto;
        this.equipo      = equipo;
    }

    public String getTipo()        { return tipo; }
    public String getDescripcion() { return descripcion; }
    public int    getMinuto()      { return minuto; }
    public String getEquipo()      { return equipo; }

    public void mostrarEvento() {
        System.out.println("  [" + minuto + "'] " + tipo + " - " + equipo + ": " + descripcion);
    }

    @Override
    public String toString() {
        return "[" + minuto + "'] " + tipo + " (" + equipo + "): " + descripcion;
    }
}

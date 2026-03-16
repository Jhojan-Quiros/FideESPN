package fideespn.modelo;

import java.io.Serializable;
import java.util.ArrayList;

/**
 *
 * @author Jhojan
 */
public class Partido implements Serializable {
    private static final long serialVersionUID = 1L;

    private String equipoLocal;
    private String equipoVisitante;
    private String fecha;
    private String hora;
    private int golesLocal;
    private int golesVisitante;
    private Corresponsal corresponsal;
    private ArrayList<Evento> eventos;

    public Partido(String equipoLocal, String equipoVisitante,
                   String fecha, String hora) throws FidESPNException {
        if (equipoLocal == null || equipoLocal.trim().isEmpty())
            throw new FidESPNException("El equipo local no puede estar vacío.");
        if (equipoVisitante == null || equipoVisitante.trim().isEmpty())
            throw new FidESPNException("El equipo visitante no puede estar vacío.");
        if (equipoLocal.trim().equalsIgnoreCase(equipoVisitante.trim()))
            throw new FidESPNException("El equipo local y visitante no pueden ser el mismo.");
        if (fecha == null || fecha.trim().isEmpty())
            throw new FidESPNException("La fecha no puede estar vacía.");
        if (hora == null || hora.trim().isEmpty())
            throw new FidESPNException("La hora no puede estar vacía.");

        this.equipoLocal     = equipoLocal.trim();
        this.equipoVisitante = equipoVisitante.trim();
        this.fecha           = fecha.trim();
        this.hora            = hora.trim();
        this.golesLocal      = 0;
        this.golesVisitante  = 0;
        this.eventos         = new ArrayList<>();
    }

    public String getEquipoLocal()        { return equipoLocal; }
    public String getEquipoVisitante()    { return equipoVisitante; }
    public String getFecha()              { return fecha; }
    public String getHora()               { return hora; }
    public int    getGolesLocal()         { return golesLocal; }
    public int    getGolesVisitante()     { return golesVisitante; }
    public Corresponsal getCorresponsal() { return corresponsal; }
    public ArrayList<Evento> getEventos() { return eventos; }

    public void setCorresponsal(Corresponsal c) { this.corresponsal = c; }

    public void agregarEvento(Evento e) throws FidESPNException {
        if (e == null) throw new FidESPNException("El evento no puede ser nulo.");
        eventos.add(e);
    }

    public void incrementarGoles(String equipo) {
        if (equipo.equalsIgnoreCase(equipoLocal))          golesLocal++;
        else if (equipo.equalsIgnoreCase(equipoVisitante)) golesVisitante++;
    }

    public String mostrarMarcador() {
        return equipoLocal + " " + golesLocal + " - " + golesVisitante + " " + equipoVisitante;
    }

    public String resumen() {
        String corr = (corresponsal != null)
                ? corresponsal.getNombre() + " " + corresponsal.getApellido()
                : "Sin corresponsal";
        return fecha + " " + hora + " | " + mostrarMarcador() + " | Corresp: " + corr;
    }
}

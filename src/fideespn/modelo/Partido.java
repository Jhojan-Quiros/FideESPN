package fideespn.modelo;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Representa un partido de fútbol en el sistema FidESPN.
 *
 * Se agrega el campo {@code id} (PK de la BD) y su getter/setter
 * para que {@link fideespn.servidor.RepositorioDB} pueda referenciar
 * la fila correspondiente en MySQL.
 *
 * @author FidESPN Team
 */
public class Partido implements Serializable {
    private static final long serialVersionUID = 1L;

    /** ID de la base de datos (-1 si el partido aún no fue persistido). */
    private int id = -1;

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

    // ── Getters ──────────────────────────────────────────
    public int    getId()               { return id; }
    public String getEquipoLocal()      { return equipoLocal; }
    public String getEquipoVisitante()  { return equipoVisitante; }
    public String getFecha()            { return fecha; }
    public String getHora()             { return hora; }
    public int    getGolesLocal()       { return golesLocal; }
    public int    getGolesVisitante()   { return golesVisitante; }
    public Corresponsal getCorresponsal(){ return corresponsal; }
    public ArrayList<Evento> getEventos(){ return eventos; }

    // ── Setters ──────────────────────────────────────────
    /** Asigna el ID generado por la BD tras la inserción. */
    public void setId(int id)                       { this.id = id; }
    public void setCorresponsal(Corresponsal c)     { this.corresponsal = c; }

    // ── Operaciones ──────────────────────────────────────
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
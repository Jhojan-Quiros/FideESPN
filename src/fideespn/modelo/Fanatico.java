package fideespn.modelo;

/**
 *
 * @author Jhojan
 */
import java.util.ArrayList;

public class Fanatico extends Usuario {
    private static final long serialVersionUID = 1L;

    private ArrayList<String> equiposFavoritos;

    public Fanatico(String nombre, String apellido, String email, String contrasena) {
        super(nombre, apellido, email, contrasena, "FANATICO");
        this.equiposFavoritos = new ArrayList<>();
    }

    public void agregarEquipoFavorito(String equipo) throws FidESPNException {
        if (equipo == null || equipo.trim().isEmpty())
            throw new FidESPNException("El nombre del equipo no puede estar vacío.");
        String eq = equipo.trim().toUpperCase();
        if (equiposFavoritos.contains(eq))
            throw new FidESPNException("El equipo '" + eq + "' ya está en tu lista de favoritos.");
        equiposFavoritos.add(eq);
    }

    public ArrayList<String> getEquiposFavoritos() { return equiposFavoritos; }

    public ArrayList<Partido> verPartidosFavoritos(ArrayList<Partido> todos) {
        ArrayList<Partido> resultado = new ArrayList<>();
        for (Partido p : todos) {
            for (String eq : equiposFavoritos) {
                if (p.getEquipoLocal().toUpperCase().contains(eq) ||
                    p.getEquipoVisitante().toUpperCase().contains(eq)) {
                    resultado.add(p);
                    break;
                }
            }
        }
        return resultado;
    }

    @Override
    public void mostrarInfo() {
        System.out.println("Fanático: " + nombre + " " + apellido
                + " | " + email + " | Favoritos: " + equiposFavoritos);
    }
}

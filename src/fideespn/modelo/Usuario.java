package fideespn.modelo;

import java.io.Serializable;

/**
 * Clase base abstracta para todos los usuarios del sistema FidESPN.
 * Se agrega {@code getContrasena()} para que {@link fideespn.servidor.RepositorioDB}
 * pueda reconstruir objetos desde la BD.
 *
 * @author FidESPN Team
 */
public abstract class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String nombre;
    protected String apellido;
    protected String email;
    protected String contrasena;
    protected String rol;

    public Usuario(String nombre, String apellido, String email, String contrasena, String rol) {
        this.nombre     = nombre;
        this.apellido   = apellido;
        this.email      = email;
        this.contrasena = contrasena;
        this.rol        = rol;
    }

    public String getNombre()    { return nombre; }
    public String getApellido()  { return apellido; }
    public String getEmail()     { return email; }
    public String getRol()       { return rol; }
    /** Necesario para que el repositorio pueda reconstruir objetos desde la BD. */
    public String getContrasena(){ return contrasena; }

    public void setNombre(String n) { this.nombre = n; }
    public void setEmail(String e)  { this.email  = e; }

    public boolean verificarContrasena(String pass) {
        return this.contrasena.equals(pass);
    }

    public abstract void mostrarInfo();
}
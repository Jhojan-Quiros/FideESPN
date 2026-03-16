package fideespn.modelo;

import java.io.Serializable;

/**
 *
 * @author Jhojan
 */
public abstract class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String nombre;
    protected String apellido;
    protected String email;
    protected String contrasena;
    protected String rol;

    public Usuario(String nombre, String apellido, String email, String contrasena, String rol) {
        this.nombre    = nombre;
        this.apellido  = apellido;
        this.email     = email;
        this.contrasena = contrasena;
        this.rol       = rol;
    }

    public String getNombre()   { return nombre; }
    public String getApellido() { return apellido; }
    public String getEmail()    { return email; }
    public String getRol()      { return rol; }

    public void setNombre(String n) { this.nombre = n; }
    public void setEmail(String e)  { this.email  = e; }

    public boolean verificarContrasena(String pass) {
        return this.contrasena.equals(pass);
    }

    public abstract void mostrarInfo();
}

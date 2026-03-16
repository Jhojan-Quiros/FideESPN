package fideespn.modelo;


/**
 *
 * @author Jhojan
 */
public class Protocolo {
    // Login
    public static final String LOGIN = "LOGIN";
    public static final String REGISTRO = "REGISTRO";
    public static final String LOGOUT = "LOGOUT";
    
    // partido
    public static final String CREAR_PARTIDO = "CREAR_PARTIDO";
    public static final String ASIGNAR_CORRESP = "ASIGNAR_CORRESP";
    public static final String VER_PARTIDOS = "VER_PARTIDOS";
    public static final String VER_CORRESPONSALES = "VER_CORRESPONSALES";

    // Corresponsal
    public static final String MIS_PARTIDOS = "MIS_PARTIDOS";
    public static final String REPORTAR_GOL = "REPORTAR_GOL";
    public static final String REPORTAR_TARJETA = "REPORTAR_TARJETA";

    // Fanático
    public static final String AGREGAR_FAVORITO = "AGREGAR_FAVORITO";
    public static final String VER_FAVORITOS = "VER_FAVORITOS";

    // Respuestas del servidor
    public static final String OK = "OK";
    public static final String ERROR = "ERROR";
    public static final String FIN_LISTA = "FIN_LISTA";

    private Protocolo() {}
}

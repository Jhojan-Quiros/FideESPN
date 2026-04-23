/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fideespn.servidor;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {

    private static final String DB_HOST     = "localhost";
    private static final int    DB_PORT     = 3306;
    private static final String DB_NAME     = "fidespn";
    private static final String DB_USER     = "root";
    private static final String DB_PASSWORD = "1234";

    private static final String DB_URL =
            "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME
            + "?useSSL=false"
            + "&serverTimezone=America/Costa_Rica"
            + "&characterEncoding=UTF-8"
            + "&allowPublicKeyRetrieval=true";

    private static Connection conexion;
    

    private ConexionDB() {}

    public static synchronized Connection getConexion() throws SQLException {
        try {
            if (conexion == null || conexion.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                conexion = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                conexion.setAutoCommit(true);
                System.out.println("[DB] Conexión MySQL establecida correctamente.");
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "Driver MySQL no encontrado. Agregue mysql-connector-j al classpath.", e);
        }
        return conexion;
    }

    public static synchronized void cerrar() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
                System.out.println("[DB] Conexión MySQL cerrada.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error al cerrar conexión: " + e.getMessage());
        }
    }
}

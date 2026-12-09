package fidecomproisaacelizondo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/*
 * Universidad Fidélitas / Programación Cliente/Servidor Concurrente
 * 3er Cuatrimestre
 * Proyecto 1: FideCompro
 * Creado por: Isaac Andres Elizondo Corrales
 * Descripcion: Clase de conexión JDBC hacia Apache Derby (FideComproDB).
 */
public class Conexion {//inicio clase Conexion

    private static final String URL =
        "jdbc:derby://localhost:1527/FideComproDB";
    private static final String USUARIO = "isaac";
    private static final String CONTRASENA = "12345";

    public static Connection obtenerConexion() throws SQLException {//inicio obtenerConexion
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }//fin obtenerConexion

}//fin clase Conexion
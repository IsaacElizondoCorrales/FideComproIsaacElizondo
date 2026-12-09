package fidecomproisaacelizondo;

import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/*
 * Universidad Fidélitas / Programación Cliente/Servidor Concurrente
 * 3er Cuatrimestre
 * Avance 3: Proyecto 1 - FideCompro
 * Creado por: Isaac Andres Elizondo Corrales
 * Profesor: Mario Alberto Vargas Montes
 * Fecha: 9 de diciembre 2026
 * Descripcion: Clase modelo Usuario con persistencia JDBC en Derby.
 */
public class Usuario implements Serializable {//inicio clase Usuario

    private static final long serialVersionUID = 1L;

    private int idUsuario;
    private String nombreUsuario;
    private String contrasena;
    private String rol;

    public Usuario() {//inicio método UsuarioVacio
    }//fin método UsuarioVacio

    public Usuario(int idUsuario, String nombreUsuario, String contrasena,
            String rol) {//inicio método UsuarioParametros
        this.idUsuario = idUsuario;
        this.nombreUsuario = nombreUsuario;
        this.contrasena = contrasena;
        this.rol = rol;
    }//fin método UsuarioParametros

    public boolean autenticar(String nombreUsuario, String contrasena) {//inicio método autenticar
        if (this.nombreUsuario != null && this.contrasena != null) {//inicio if validarNulos
            if (this.nombreUsuario.equals(nombreUsuario)
                    && this.contrasena.equals(contrasena)) {//inicio if compararCredenciales
                return true;
            }//fin if compararCredenciales
        }//fin if validarNulos
        return false;
    }//fin método autenticar

    public static boolean existeUsuario(String nombreUsuario) {//inicio método existeUsuario
        if (nombreUsuario == null || nombreUsuario.trim().isEmpty()) {//inicio if validarNombre
            return false;
        }//fin if validarNombre
        String sql = "SELECT 1 FROM usuarios WHERE LOWER(nombre_usuario) = LOWER(?)";
        try (Connection conn = Conexion.obtenerConexion();
                PreparedStatement ps = conn.prepareStatement(sql)) {//inicio try
            ps.setString(1, nombreUsuario.trim());
            try (ResultSet rs = ps.executeQuery()) {//inicio try rs
                return rs.next();
            }//fin try rs
        } catch (SQLException e) {//inicio catch
            e.printStackTrace();
            return false;
        }//fin catch
    }//fin método existeUsuario

    public boolean registrarEnBD() {//inicio método registrarEnBD
        if (nombreUsuario == null || nombreUsuario.trim().isEmpty()) {//inicio if validarVacio
            return false;
        }//fin if validarVacio
        String usuarioLimpio = nombreUsuario.trim();
        if (existeUsuario(usuarioLimpio)) {//inicio if duplicado
            return false;
        }//fin if duplicado
        String sql = "INSERT INTO usuarios (nombre_usuario, contrasena, rol) "
                + "VALUES (?, ?, ?)";
        try (Connection conn = Conexion.obtenerConexion();
                PreparedStatement ps = conn.prepareStatement(sql)) {//inicio try
            ps.setString(1, usuarioLimpio);
            ps.setString(2, this.contrasena);
            ps.setString(3, this.rol);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {//inicio catch
            if ("23505".equals(e.getSQLState())) {//inicio if claveDuplicada
                return false;
            }//fin if claveDuplicada
            e.printStackTrace();
            return false;
        }//fin catch
    }//fin método registrarEnBD

    public static Usuario buscarEnBD(String nombreUsuario,
            String contrasena) {//inicio método buscarEnBD
        String sql = "SELECT id_usuario, nombre_usuario, contrasena, rol "
                + "FROM usuarios WHERE nombre_usuario = ? AND contrasena = ?";
        try (Connection conn = Conexion.obtenerConexion();
                PreparedStatement ps = conn.prepareStatement(sql)) {//inicio try
            ps.setString(1, nombreUsuario);
            ps.setString(2, contrasena);
            try (ResultSet rs = ps.executeQuery()) {//inicio try rs
                if (rs.next()) {//inicio if
                    return new Usuario(
                        rs.getInt("id_usuario"),
                        rs.getString("nombre_usuario"),
                        rs.getString("contrasena"),
                        rs.getString("rol")
                    );
                }//fin if
            }//fin try rs
        } catch (SQLException e) {//inicio catch
            e.printStackTrace();
        }//fin catch
        return null;
    }//fin método buscarEnBD

    // Getters y Setters
    public int getIdUsuario() {//inicio método getIdUsuario
        return idUsuario;
    }//fin método getIdUsuario

    public void setIdUsuario(int idUsuario) {//inicio método setIdUsuario
        this.idUsuario = idUsuario;
    }//fin método setIdUsuario

    public String getNombreUsuario() {//inicio método getNombreUsuario
        return nombreUsuario;
    }//fin método getNombreUsuario

    public void setNombreUsuario(String nombreUsuario) {//inicio método setNombreUsuario
        this.nombreUsuario = nombreUsuario;
    }//fin método setNombreUsuario

    public String getContrasena() {//inicio método getContrasena
        return contrasena;
    }//fin método getContrasena

    public void setContrasena(String contrasena) {//inicio método setContrasena
        this.contrasena = contrasena;
    }//fin método setContrasena

    public String getRol() {//inicio método getRol
        return rol;
    }//fin método getRol

    public void setRol(String rol) {//inicio método setRol
        this.rol = rol;
    }//fin método setRol

    @Override
    public String toString() {//inicio método toString
        return "Usuario: " + nombreUsuario + " | Rol: " + rol;
    }//fin método toString

}//fin clase Usuario
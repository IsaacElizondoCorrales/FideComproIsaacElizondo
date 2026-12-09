package fidecomproisaacelizondo;

import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/*
 * Universidad Fidélitas / Programación Cliente/Servidor Concurrente
 * 3er Cuatrimestre
 * Avance 3 (Final): Proyecto 1 - FideCompro
 * Creado por: Isaac Andres Elizondo Corrales
 * Profesor: Mario Alberto Vargas Montes
 * Fecha: 9 de diciembre del 2026
 * Descripcion: Clase modelo Cliente con persistencia JDBC en Derby.
 */
public class Cliente implements Serializable {//inicio clase Cliente

    private static final long serialVersionUID = 1L;

    private int idCliente;
    private String nombre;
    private String cedula;
    private String telefono;
    private String correo;

    public Cliente() {//inicio método ClienteVacio
    }//fin método ClienteVacio

    public Cliente(int idCliente, String nombre, String cedula, String telefono, String correo) {//inicio método ClienteParametros
        this.idCliente = idCliente;
        this.nombre = nombre;
        this.cedula = cedula;
        this.telefono = telefono;
        this.correo = correo;
    }//fin método ClienteParametros

    public boolean registrarCliente() {//inicio método registrarCliente
        String sql = "INSERT INTO clientes (nombre, cedula, telefono, correo) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection conn = Conexion.obtenerConexion();
                PreparedStatement ps = conn.prepareStatement(sql)) {//inicio try
            ps.setString(1, this.nombre);
            ps.setString(2, this.cedula);
            ps.setString(3, this.telefono);
            ps.setString(4, this.correo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {//inicio catch
            e.printStackTrace();
            return false;
        }//fin catch
    }//fin método registrarCliente

    public static List<Cliente> listarDesdeBD() {//inicio método listarDesdeBD
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT id_cliente, nombre, cedula, telefono, correo "
                + "FROM clientes ORDER BY id_cliente";
        try (Connection conn = Conexion.obtenerConexion();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {//inicio try
            while (rs.next()) {//inicio while
                lista.add(new Cliente(
                    rs.getInt("id_cliente"),
                    rs.getString("nombre"),
                    rs.getString("cedula"),
                    rs.getString("telefono"),
                    rs.getString("correo")
                ));
            }//fin while
        } catch (SQLException e) {//inicio catch
            e.printStackTrace();
        }//fin catch
        return lista;
    }//fin método listarDesdeBD

    // Getters y Setters
    public int getIdCliente() {//inicio método getIdCliente
        return idCliente;
    }//fin método getIdCliente

    public void setIdCliente(int idCliente) {//inicio método setIdCliente
        this.idCliente = idCliente;
    }//fin método setIdCliente

    public String getNombre() {//inicio método getNombre
        return nombre;
    }//fin método getNombre

    public void setNombre(String nombre) {//inicio método setNombre
        this.nombre = nombre;
    }//fin método setNombre

    public String getCedula() {//inicio método getCedula
        return cedula;
    }//fin método getCedula

    public void setCedula(String cedula) {//inicio método setCedula
        this.cedula = cedula;
    }//fin método setCedula

    public String getTelefono() {//inicio método getTelefono
        return telefono;
    }//fin método getTelefono

    public void setTelefono(String telefono) {//inicio método setTelefono
        this.telefono = telefono;
    }//fin método setTelefono

    public String getCorreo() {//inicio método getCorreo
        return correo;
    }//fin método getCorreo

    public void setCorreo(String correo) {//inicio método setCorreo
        this.correo = correo;
    }//fin método setCorreo

    @Override
    public String toString() {//inicio método toString
        return nombre + " (Cédula: " + cedula + ")";
    }//fin método toString

}//fin clase Cliente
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
 * Descripcion: Clase modelo Producto con persistencia JDBC en Derby.
 */
public class Producto implements Serializable {//inicio clase Producto

    private static final long serialVersionUID = 1L;

    private int idProducto;
    private String nombrePro;
    private String tipoProducto;
    private double precioUnitario;
    private int stockActual;

    public Producto() {//inicio método ProductoVacio
    }//fin método ProductoVacio

    public Producto(int idProducto, String nombrePro, String tipoProducto, double precioUnitario, int stockActual) {//inicio método ProductoParametros
        this.idProducto = idProducto;
        this.nombrePro = nombrePro;
        this.tipoProducto = tipoProducto;
        this.precioUnitario = precioUnitario;
        this.stockActual = stockActual;
    }//fin método ProductoParametros

    public void actualizarStock(int cantidadVendida) {//inicio método actualizarStock
        if (cantidadVendida > 0 && cantidadVendida <= this.stockActual) {//inicio if validarCantidadStock
            this.stockActual -= cantidadVendida;
        }//fin if validarCantidadStock
    }//fin método actualizarStock

    public boolean guardarEnBD() {//inicio método guardarEnBD
        String sql = "INSERT INTO productos (nombre_pro, tipo_producto, precio_unitario, stock_actual) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection conn = Conexion.obtenerConexion();
                PreparedStatement ps = conn.prepareStatement(sql)) {//inicio try
            ps.setString(1, this.nombrePro);
            ps.setString(2, this.tipoProducto);
            ps.setDouble(3, this.precioUnitario);
            ps.setInt(4, this.stockActual);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {//inicio catch
            e.printStackTrace();
            return false;
        }//fin catch
    }//fin método guardarEnBD

    public static List<Producto> listarDesdeBD() {//inicio método listarDesdeBD
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT id_producto, nombre_pro, tipo_producto, precio_unitario, stock_actual "
                + "FROM productos ORDER BY id_producto";
        try (Connection conn = Conexion.obtenerConexion();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {//inicio try
            while (rs.next()) {//inicio while
                lista.add(new Producto(
                    rs.getInt("id_producto"),
                    rs.getString("nombre_pro"),
                    rs.getString("tipo_producto"),
                    rs.getDouble("precio_unitario"),
                    rs.getInt("stock_actual")
                ));
            }//fin while
        } catch (SQLException e) {//inicio catch
            e.printStackTrace();
        }//fin catch
        return lista;
    }//fin método listarDesdeBD

    public boolean actualizarStockEnBD() {//inicio método actualizarStockEnBD
        String sql = "UPDATE productos SET stock_actual = ? WHERE id_producto = ?";
        try (Connection conn = Conexion.obtenerConexion();
                PreparedStatement ps = conn.prepareStatement(sql)) {//inicio try
            ps.setInt(1, this.stockActual);
            ps.setInt(2, this.idProducto);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {//inicio catch
            e.printStackTrace();
            return false;
        }//fin catch
    }//fin método actualizarStockEnBD

    // Getters y Setters
    public int getIdProducto() {//inicio método getIdProducto
        return idProducto;
    }//fin método getIdProducto

    public void setIdProducto(int idProducto) {//inicio método setIdProducto
        this.idProducto = idProducto;
    }//fin método setIdProducto

    public String getNombrePro() {//inicio método getNombrePro
        return nombrePro;
    }//fin método getNombrePro

    public void setNombrePro(String nombrePro) {//inicio método setNombrePro
        this.nombrePro = nombrePro;
    }//fin método setNombrePro

    public String getTipoProducto() {//inicio método getTipoProducto
        return tipoProducto;
    }//fin método getTipoProducto

    public void setTipoProducto(String tipoProducto) {//inicio método setTipoProducto
        this.tipoProducto = tipoProducto;
    }//fin método setTipoProducto

    public double getPrecioUnitario() {//inicio método getPrecioUnitario
        return precioUnitario;
    }//fin método getPrecioUnitario

    public void setPrecioUnitario(double precioUnitario) {//inicio método setPrecioUnitario
        this.precioUnitario = precioUnitario;
    }//fin método setPrecioUnitario

    public int getStockActual() {//inicio método getStockActual
        return stockActual;
    }//fin método getStockActual

    public void setStockActual(int stockActual) {//inicio método setStockActual
        this.stockActual = stockActual;
    }//fin método setStockActual

    @Override
    public String toString() {//inicio método toString
        return nombrePro + " ($" + String.format("%.2f", precioUnitario)
                + " | Stock: " + stockActual + ")";
    }//fin método toString
}//fin clase Producto
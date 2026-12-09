package fidecomproisaacelizondo;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
/*
 * Universidad Fidélitas / Programación Cliente/Servidor Concurrente
 * 3er Cuatrimestre
 * Avance 3 (Final): Proyecto 1 - FideCompro
 * Creado por: Isaac Andres Elizondo Corrales
 * Profesor: Mario Alberto Vargas Montes
 * Fecha: 9 de diciembre del 2026
 * Descripcion: Clase Factura con persistencia JDBC en Derby y generación de archivo.
 */
public class Factura implements Serializable {//inicio clase Factura

    private static final long serialVersionUID = 1L;

    private int idFactura;
    private String fecha;
    private Cliente cliente;
    private Usuario usuario;
    private List<DetalleFactura> listaDetalles;
    private double totalPagar;

    public Factura(int idFactura, String fecha, Cliente cliente,
            Usuario usuario, List<DetalleFactura> listaDetalles) {//inicio método FacturaParametros
        this.idFactura = idFactura;
        this.fecha = fecha;
        this.cliente = cliente;
        this.usuario = usuario;
        this.listaDetalles = listaDetalles;
        this.totalPagar = calcularTotal();
    }//fin método FacturaParametros

    public double calcularTotal() {//inicio método calcularTotal
        double subtotalGeneral = 0.0;
        if (listaDetalles != null) {//inicio if validarListaDetalles
            for (int i = 0; i < listaDetalles.size(); i++) {//inicio for recorrerDetallesFactura
                subtotalGeneral += listaDetalles.get(i).getSubtotal();
            }//fin for recorrerDetallesFactura
        }//fin if validarListaDetalles
        double impuestos = subtotalGeneral * 0.13;
        return subtotalGeneral + impuestos;
    }//fin método calcularTotal

    public boolean guardarEnBD() {//inicio método guardarEnBD
        String sqlFactura = "INSERT INTO facturas (fecha, id_cliente, id_usuario, total_pagar) "
                + "VALUES (?, ?, ?, ?)";
        String sqlDetalle = "INSERT INTO detalle_factura (id_factura, id_producto, cantidad, subtotal) "
                + "VALUES (?, ?, ?, ?)";
        String sqlStock = "UPDATE productos SET stock_actual = stock_actual - ? "
                + "WHERE id_producto = ? AND stock_actual >= ?";
        Connection conn = null;
        try {//inicio try transaccion
            conn = Conexion.obtenerConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement psFac = conn.prepareStatement(sqlFactura,
                    Statement.RETURN_GENERATED_KEYS)) {//inicio try factura
                psFac.setString(1, this.fecha);
                psFac.setInt(2, this.cliente.getIdCliente());
                psFac.setInt(3, this.usuario.getIdUsuario());
                psFac.setDouble(4, this.totalPagar);
                psFac.executeUpdate();

                try (ResultSet keys = psFac.getGeneratedKeys()) {//inicio try keys
                    if (keys.next()) {//inicio if key
                        this.idFactura = keys.getInt(1);
                    }//fin if key
                }//fin try keys
            }//fin try factura

            if (this.listaDetalles != null) {//inicio if detalles
                for (DetalleFactura det : this.listaDetalles) {//inicio for detalles
                    try (PreparedStatement psStock = conn.prepareStatement(sqlStock)) {//inicio try stock
                        psStock.setInt(1, det.getCantidad());
                        psStock.setInt(2, det.getProducto().getIdProducto());
                        psStock.setInt(3, det.getCantidad());
                        if (psStock.executeUpdate() == 0) {//inicio if sinStock
                            conn.rollback();
                            return false;
                        }//fin if sinStock
                    }//fin try stock

                    try (PreparedStatement psDet = conn.prepareStatement(sqlDetalle)) {//inicio try detalle
                        psDet.setInt(1, this.idFactura);
                        psDet.setInt(2, det.getProducto().getIdProducto());
                        psDet.setInt(3, det.getCantidad());
                        psDet.setDouble(4, det.getSubtotal());
                        psDet.executeUpdate();
                    }//fin try detalle
                }//inicio for detalles
            }//fin if detalles

            conn.commit();
            return true;
        } catch (SQLException e) {//inicio catch
            if (conn != null) {//inicio if rollback
                try {//inicio try rollback
                    conn.rollback();
                } catch (SQLException ex) {//inicio catch rollback
                    ex.printStackTrace();
                }//fin catch rollback
            }//fin if rollback
            e.printStackTrace();
            return false;
        } finally {//inicio finally
            if (conn != null) {//inicio if cerrar
                try {//inicio try cerrar
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {//inicio catch cerrar
                    e.printStackTrace();
                }//fin catch cerrar
            }//fin if cerrar
        }//fin finally
    }//fin método guardarEnBD

    public boolean generarArchivoFactura() {//inicio método generarArchivoFactura
        String nombreArchivo = "Factura_FideCompro_" + this.idFactura + ".txt";
        double subtotalGeneral = 0.0;
        if (listaDetalles != null) {//inicio if subtotal
            for (DetalleFactura det : listaDetalles) {//inicio for subtotal
                subtotalGeneral += det.getSubtotal();
            }//fin for subtotal
        }//fin if subtotal
        double impuesto = subtotalGeneral * 0.13;

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(nombreArchivo))) {//inicio try archivo
            bw.write("==========================================");
            bw.newLine();
            bw.write("        FIDECOMPRO - FACTURA #" + this.idFactura);
            bw.newLine();
            bw.write("==========================================");
            bw.newLine();
            bw.write("Fecha: " + this.fecha);
            bw.newLine();
            if (this.cliente != null) {//inicio if cliente
                bw.write("Cliente: " + this.cliente.getNombre()
                        + " (" + this.cliente.getCedula() + ")");
                bw.newLine();
            }//fin if cliente
            if (this.usuario != null) {//inicio if usuario
                bw.write("Atendido por: " + this.usuario.getNombreUsuario());
                bw.newLine();
            }//fin if usuario
            bw.write("------------------------------------------");
            bw.newLine();
            if (this.listaDetalles != null) {//inicio if items
                for (DetalleFactura det : this.listaDetalles) {//inicio for items
                    bw.write(det.getProducto().getNombrePro()
                            + " x" + det.getCantidad()
                            + " -> $" + String.format("%.2f", det.getSubtotal()));
                    bw.newLine();
                }//fin for items
            }//fin if items
            bw.write("------------------------------------------");
            bw.newLine();
            bw.write("Subtotal: $" + String.format("%.2f", subtotalGeneral));
            bw.newLine();
            bw.write("IVA (13%): $" + String.format("%.2f", impuesto));
            bw.newLine();
            bw.write("Total a pagar: $" + String.format("%.2f", this.totalPagar));
            bw.newLine();
            bw.write("==========================================");
            return true;
        } catch (IOException e) {//inicio catch archivo
            e.printStackTrace();
            return false;
        }//fin catch archivo
    }//fin método generarArchivoFactura

    // Getters y Setters
    public int getIdFactura() {//inicio método getIdFactura
        return idFactura;
    }//fin método getIdFactura

    public void setIdFactura(int idFactura) {//inicio método setIdFactura
        this.idFactura = idFactura;
    }//fin método setIdFactura

    public String getFecha() {//inicio método getFecha
        return fecha;
    }//fin método getFecha

    public void setFecha(String fecha) {//inicio método setFecha
        this.fecha = fecha;
    }//fin método setFecha

    public Cliente getCliente() {//inicio método getCliente
        return cliente;
    }//fin método getCliente

    public void setCliente(Cliente cliente) {//inicio método setCliente
        this.cliente = cliente;
    }//fin método setCliente

    public Usuario getUsuario() {//inicio método getUsuario
        return usuario;
    }//fin método getUsuario

    public void setUsuario(Usuario usuario) {//inicio método setUsuario
        this.usuario = usuario;
    }//fin método setUsuario

    public List<DetalleFactura> getListaDetalles() {//inicio método getListaDetalles
        return listaDetalles;
    }//fin método getListaDetalles

    public void setListaDetalles(List<DetalleFactura>
            listaDetalles) {//inicio método setListaDetalles
        this.listaDetalles = listaDetalles;
        this.totalPagar = calcularTotal();
    }//fin método setListaDetalles

    public double getTotalPagar() {//inicio método getTotalPagar
        return totalPagar;
    }//fin método getTotalPagar

    public void setTotalPagar(double totalPagar) {//inicio método setTotalPagar
        this.totalPagar = totalPagar;
    }//fin método setTotalPagar

}//fin clase Factura
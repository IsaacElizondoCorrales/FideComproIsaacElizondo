package GUI;

import Redes.ClienteRed;
import Redes.Servidor;
import fidecomproisaacelizondo.Producto;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/*
 * Universidad Fidélitas / Programación Cliente/Servidor Concurrente
 * 3er Cuatrimestre
 * Avance 3 (Final): Proyecto 1 - FideCompro
 * Creado por: Isaac Andres Elizondo Corrales
 * Profesor: Mario Alberto Vargas Montes
 * Fecha: 9 de diciembre del 2026
 * Descripcion: Ventana gráfica para el Registro y Gestión de Productos e Inventario.
 */
public class VentanaProductos extends JFrame {//inicio clase

    private final Color AZUL_PETROLEO = new Color(27, 59, 72);
    private final Color ARENA_CALIDO = new Color(247, 245, 242);
    private final Color AMBAR_OCRE = new Color(217, 155, 38);
    private final Color ESPRESSO = new Color(44, 34, 30);

    private JTextField txtNombreProducto;
    private JTextField txtCodigoProducto;
    private JComboBox<String> cbTipoProducto;
    private JTextField txtStockActual;
    private JTextField txtPrecioUnitario;
    private JTextArea txtDescripcion;
    private JButton btnGuardarProducto;
    private JButton btnLimpiar;
    private JTable tablaProductos;
    private DefaultTableModel modeloTabla;

    public VentanaProductos() {//inicio constructor
        setTitle("FideCompro - Gestión de Productos");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        inicializarComponentes();
        agregarEventos();
        cargarProductos();
    }//fin constructor

    private void inicializarComponentes() {//inicio inicializar
        JPanel panelPrincipal = new JPanel();
        panelPrincipal.setLayout(null);
        panelPrincipal.setBackground(ARENA_CALIDO);

        JLabel lblTitulo = new JLabel("Registro de Productos");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setForeground(AZUL_PETROLEO);
        lblTitulo.setBounds(30, 20, 300, 25);
        panelPrincipal.add(lblTitulo);

        txtNombreProducto = new JTextField();
        txtNombreProducto.setBounds(30, 65, 390, 40);
        txtNombreProducto.setBackground(Color.WHITE);
        txtNombreProducto.setForeground(ESPRESSO);
        txtNombreProducto.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(AZUL_PETROLEO),
                "Nombre del producto"
            )
        );
        panelPrincipal.add(txtNombreProducto);

        txtCodigoProducto = new JTextField();
        txtCodigoProducto.setBounds(440, 65, 390, 40);
        txtCodigoProducto.setBackground(Color.WHITE);
        txtCodigoProducto.setForeground(ESPRESSO);
        txtCodigoProducto.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(AZUL_PETROLEO),
                "Código del producto"
            )
        );
        panelPrincipal.add(txtCodigoProducto);

        String[] tipos = {
            "Seleccionar tipo...", "Alimentos",
            "Bebidas", "Limpieza", "Higiene", "Otros"
        };
        cbTipoProducto = new JComboBox<>(tipos);
        cbTipoProducto.setBounds(30, 120, 390, 40);
        cbTipoProducto.setBackground(Color.WHITE);
        cbTipoProducto.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(AZUL_PETROLEO),
                "Tipo de producto"
            )
        );
        panelPrincipal.add(cbTipoProducto);

        txtStockActual = new JTextField();
        txtStockActual.setBounds(440, 120, 390, 40);
        txtStockActual.setBackground(Color.WHITE);
        txtStockActual.setForeground(ESPRESSO);
        txtStockActual.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(AZUL_PETROLEO),
                "Stock actual"
            )
        );
        panelPrincipal.add(txtStockActual);

        txtPrecioUnitario = new JTextField();
        txtPrecioUnitario.setBounds(30, 175, 390, 40);
        txtPrecioUnitario.setBackground(Color.WHITE);
        txtPrecioUnitario.setForeground(ESPRESSO);
        txtPrecioUnitario.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(AZUL_PETROLEO),
                "Precio unitario"
            )
        );
        panelPrincipal.add(txtPrecioUnitario);

        txtDescripcion = new JTextArea();
        JScrollPane scrollDesc = new JScrollPane(txtDescripcion);
        scrollDesc.setBounds(440, 175, 390, 65);
        scrollDesc.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(AZUL_PETROLEO),
                "Descripción (opcional)"
            )
        );
        panelPrincipal.add(scrollDesc);

        btnLimpiar = new JButton("Limpiar");
        btnLimpiar.setBounds(230, 250, 190, 35);
        btnLimpiar.setBackground(new Color(210, 205, 195));
        btnLimpiar.setForeground(ESPRESSO);
        btnLimpiar.setFont(new Font("Arial", Font.BOLD, 12));
        btnLimpiar.setFocusPainted(false);
        panelPrincipal.add(btnLimpiar);

        btnGuardarProducto = new JButton("Guardar producto");
        btnGuardarProducto.setBounds(440, 250, 390, 35);
        btnGuardarProducto.setBackground(AMBAR_OCRE);
        btnGuardarProducto.setForeground(ESPRESSO);
        btnGuardarProducto.setFont(new Font("Arial", Font.BOLD, 12));
        btnGuardarProducto.setFocusPainted(false);
        panelPrincipal.add(btnGuardarProducto);

        JLabel lblSubLista = new JLabel("Lista de Productos");
        lblSubLista.setFont(new Font("Arial", Font.BOLD, 14));
        lblSubLista.setForeground(AZUL_PETROLEO);
        lblSubLista.setBounds(30, 305, 200, 20);
        panelPrincipal.add(lblSubLista);

        String[] columnas = {
            "ID", "Nombre", "Tipo",
            "Precio unitario", "Stock"
        };
        modeloTabla = new DefaultTableModel(new Object[][]{}, columnas);
        tablaProductos = new JTable(modeloTabla);
        JScrollPane scrollTabla = new JScrollPane(tablaProductos);
        scrollTabla.setBounds(30, 335, 800, 260);
        panelPrincipal.add(scrollTabla);

        add(panelPrincipal, BorderLayout.CENTER);
    }//fin inicializar

    private void agregarEventos() {//inicio agregarEventos
        btnLimpiar.addActionListener(e -> {//inicio limpiar
            txtNombreProducto.setText("");
            txtCodigoProducto.setText("");
            cbTipoProducto.setSelectedIndex(0);
            txtStockActual.setText("");
            txtPrecioUnitario.setText("");
            txtDescripcion.setText("");
        });//fin limpiar

        btnGuardarProducto.addActionListener(e -> {//inicio guardarProducto
            String nombre = txtNombreProducto.getText().trim();
            int tipoIdx = cbTipoProducto.getSelectedIndex();
            String tipo = cbTipoProducto.getSelectedItem().toString();
            String stockTxt = txtStockActual.getText().trim();
            String precioTxt = txtPrecioUnitario.getText().trim();

            if (nombre.isEmpty() || tipoIdx == 0 || stockTxt.isEmpty() || precioTxt.isEmpty()) {//inicio validarCampos
                JOptionPane.showMessageDialog(
                    this,
                    "Complete nombre, tipo, stock y precio.",
                    "Advertencia",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }//fin validarCampos

            int stock;
            double precio;
            try {//inicio parseNums
                stock = Integer.parseInt(stockTxt);
                precio = Double.parseDouble(precioTxt);
            } catch (NumberFormatException ex) {//inicio errorNum
                JOptionPane.showMessageDialog(
                    this,
                    "Stock y precio deben ser numéricos válidos.",
                    "Error de Formato",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }//fin errorNum

            if (!Servidor.isServidorActivo()) {//inicio sinSrv
                JOptionPane.showMessageDialog(
                    this,
                    "El servidor está inactivo.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }//fin sinSrv

            Producto nuevo = new Producto(0, nombre, tipo, precio, stock);
            ClienteRed cliente = new ClienteRed("localhost", 5000);
            if (!cliente.conectar()) {//inicio sinCon
                JOptionPane.showMessageDialog(
                    this,
                    "No se pudo conectar al servidor.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }//fin sinCon

            Object resp = cliente.enviarPeticion(nuevo);
            cliente.desconectar();

            if (Boolean.TRUE.equals(resp)) {//inicio guardadoOk
                JOptionPane.showMessageDialog(
                    this,
                    "Producto guardado correctamente.",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE
                );
                btnLimpiar.doClick();
                cargarProductos();
            } else {//inicio guardadoErr
                JOptionPane.showMessageDialog(
                    this,
                    "No se pudo guardar el producto.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }//fin guardadoErr
        });//fin guardarProducto
    }//fin agregarEventos

    private void cargarProductos() {//inicio cargarProductos
        modeloTabla.setRowCount(0);
        if (!Servidor.isServidorActivo()) {//inicio srvOff
            return;
        }//fin srvOff
        ClienteRed cliente = new ClienteRed("localhost", 5000);
        if (cliente.conectar()) {//inicio conOk
            Object resp = cliente.enviarPeticion("LISTAR_PRODUCTOS");
            cliente.desconectar();
            if (resp instanceof List<?>) {//inicio listaOk
                for (Object obj : (List<?>) resp) {//inicio forProd
                    if (obj instanceof Producto) {//inicio esProd
                        Producto p = (Producto) obj;
                        modeloTabla.addRow(new Object[]{
                            p.getIdProducto(),
                            p.getNombrePro(),
                            p.getTipoProducto(),
                            String.format("%.2f", p.getPrecioUnitario()),
                            p.getStockActual()
                        });
                    }//fin esProd
                }//fin forProd
            }//fin listaOk
        }//fin conOk
    }//fin cargarProductos

    public static void main(String[] args) {//inicio main
        SwingUtilities.invokeLater(() -> {//inicio lambda
            new VentanaProductos().setVisible(true);
        });//fin lambda
    }//fin main

}//fin clase
package GUI;

import Redes.ClienteRed;
import Redes.Servidor;
import fidecomproisaacelizondo.Cliente;
import fidecomproisaacelizondo.DetalleFactura;
import fidecomproisaacelizondo.Factura;
import fidecomproisaacelizondo.Producto;
import fidecomproisaacelizondo.Usuario;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/*
- Universidad Fidélitas / Programación Cliente/Servidor Concurrente
- 3er Cuatrimestre
- Avance 3 (Final): Proyecto 1 - FideCompro
- Creado por: Isaac Andres Elizondo Corrales
- Profesor: Mario Alberto Vargas Montes
- Fecha: 9 de diciembre del 2026
- Descripcion: Ventana gráfica para la Creación y Emisión de Facturas al por mayor.
 */
public class VentanaCrearFactura extends JFrame {//inicio clase VentanaCrearFactura

    private Usuario usuarioActual;
    private List<Cliente> clientesDisponibles = new ArrayList<>();
    private List<Producto> productosDisponibles = new ArrayList<>();
    private List<DetalleFactura> detallesFactura = new ArrayList<>();
    private File ultimoArchivoFactura;

    private JComboBox<Cliente> cbCliente;
    private JTextField txtFecha;
    private JComboBox<Producto> cbProducto;
    private JTextField txtCantidad;
    private JButton btnAgregarProducto;
    private JButton btnVerFactura;
    private JButton btnGenerarFactura;
    private JTable tablaDetalle;
    private DefaultTableModel modeloDetalle;
    private JLabel lblSubtotalValor;
    private JLabel lblImpuestosValor;
    private JLabel lblTotalValor;

    public VentanaCrearFactura() {//inicio constructorVacio
        this(null);
    }//fin constructorVacio

    public VentanaCrearFactura(Usuario usuarioActual) {//inicio método VentanaCrearFacturaConstructor
        this.usuarioActual = usuarioActual;
        setTitle("FideCompro - Crear Factura");
        setSize(950, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        inicializarComponentes();
        agregarEventos();
        cargarDatos();
    }//fin método VentanaCrearFacturaConstructor

    private void inicializarComponentes() {//inicio método inicializarComponentes
        JPanel panelPrincipal = new JPanel();
        panelPrincipal.setLayout(null);
        panelPrincipal.setBackground(new Color(245, 245, 245));

        JLabel lblTitulo = new JLabel("Crear Factura");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setBounds(30, 20, 300, 25);
        panelPrincipal.add(lblTitulo);

        cbCliente = new JComboBox<>();
        cbCliente.setBounds(30, 60, 480, 45);
        cbCliente.setFont(new Font("Arial", Font.PLAIN, 12));
        cbCliente.setBorder(BorderFactory.createTitledBorder("Cliente"));
        panelPrincipal.add(cbCliente);

        txtFecha = new JTextField(LocalDate.now().toString());
        txtFecha.setBounds(530, 60, 370, 45);
        txtFecha.setFont(new Font("Arial", Font.PLAIN, 12));
        txtFecha.setBorder(BorderFactory.createTitledBorder("Fecha de emisión"));
        panelPrincipal.add(txtFecha);

        JLabel lblSubProd = new JLabel("Productos");
        lblSubProd.setFont(new Font("Arial", Font.BOLD, 14));
        lblSubProd.setBounds(30, 115, 200, 20);
        panelPrincipal.add(lblSubProd);

        cbProducto = new JComboBox<>();
        cbProducto.setBounds(30, 138, 580, 48);
        cbProducto.setFont(new Font("Arial", Font.PLAIN, 12));
        cbProducto.setBorder(BorderFactory.createTitledBorder("Seleccionar producto"));
        panelPrincipal.add(cbProducto);

        txtCantidad = new JTextField("1");
        txtCantidad.setBounds(625, 138, 130, 48);
        txtCantidad.setFont(new Font("Arial", Font.PLAIN, 12));
        txtCantidad.setBorder(BorderFactory.createTitledBorder("Cantidad"));
        panelPrincipal.add(txtCantidad);

        btnAgregarProducto = new JButton("Agregar");
        btnAgregarProducto.setBounds(770, 143, 130, 38);
        btnAgregarProducto.setBackground(new Color(110, 110, 110));
        btnAgregarProducto.setForeground(Color.WHITE);
        panelPrincipal.add(btnAgregarProducto);

        String[] columnasDetalle = {
            "ID", "Nombre", "Tipo", "Precio unitario", "Cantidad", "Subtotal"
        };
        modeloDetalle = new DefaultTableModel(new Object[][]{}, columnasDetalle);
        tablaDetalle = new JTable(modeloDetalle);
        JScrollPane scrollDetalle = new JScrollPane(tablaDetalle);
        scrollDetalle.setBounds(30, 196, 870, 160);
        panelPrincipal.add(scrollDetalle);

        JLabel lblSubtotalTexto = new JLabel("Subtotal:");
        lblSubtotalTexto.setBounds(650, 370, 100, 20);
        panelPrincipal.add(lblSubtotalTexto);
        lblSubtotalValor = new JLabel("0.00", JLabel.RIGHT);
        lblSubtotalValor.setBounds(770, 370, 130, 20);
        panelPrincipal.add(lblSubtotalValor);

        JLabel lblImpuestosTexto = new JLabel("Impuestos (13%):");
        lblImpuestosTexto.setBounds(650, 395, 120, 20);
        panelPrincipal.add(lblImpuestosTexto);
        lblImpuestosValor = new JLabel("0.00", JLabel.RIGHT);
        lblImpuestosValor.setBounds(770, 395, 130, 20);
        panelPrincipal.add(lblImpuestosValor);

        JLabel lblTotalTexto = new JLabel("Total:");
        lblTotalTexto.setFont(new Font("Arial", Font.BOLD, 13));
        lblTotalTexto.setBounds(650, 420, 100, 20);
        panelPrincipal.add(lblTotalTexto);
        lblTotalValor = new JLabel("0.00", JLabel.RIGHT);
        lblTotalValor.setFont(new Font("Arial", Font.BOLD, 13));
        lblTotalValor.setBounds(770, 420, 130, 20);
        panelPrincipal.add(lblTotalValor);

        btnVerFactura = new JButton("Ver factura");
        btnVerFactura.setBounds(570, 460, 155, 35);
        btnVerFactura.setBackground(new Color(70, 70, 70));
        btnVerFactura.setForeground(Color.WHITE);
        btnVerFactura.setEnabled(false);
        panelPrincipal.add(btnVerFactura);

        btnGenerarFactura = new JButton("Generar factura");
        btnGenerarFactura.setBounds(740, 460, 160, 35);
        btnGenerarFactura.setBackground(new Color(110, 110, 110));
        btnGenerarFactura.setForeground(Color.WHITE);
        panelPrincipal.add(btnGenerarFactura);

        add(panelPrincipal, BorderLayout.CENTER);
    }//fin método inicializarComponentes

    private void cargarDatos() {//inicio cargarDatos
        localizarUltimoTxt();
        cbCliente.removeAllItems();
        cbProducto.removeAllItems();
        clientesDisponibles.clear();
        productosDisponibles.clear();

        if (!Servidor.isServidorActivo()) {//inicio srvOff
            return;
        }//fin srvOff

        ClienteRed red = new ClienteRed("localhost", 5000);
        if (red.conectar()) {//inicio conOk
            Object respCli = red.enviarPeticion("LISTAR_CLIENTES");
            if (respCli instanceof List<?>) {//inicio cliOk
                for (Object o : (List<?>) respCli) {//inicio forC
                    if (o instanceof Cliente) {//inicio isC
                        Cliente c = (Cliente) o;
                        clientesDisponibles.add(c);
                        cbCliente.addItem(c);
                    }//fin isC
                }//fin forC
            }//fin cliOk

            Object respProd = red.enviarPeticion("LISTAR_PRODUCTOS");
            if (respProd instanceof List<?>) {//inicio prodOk
                for (Object o : (List<?>) respProd) {//inicio forP
                    if (o instanceof Producto) {//inicio isP
                        Producto p = (Producto) o;
                        productosDisponibles.add(p);
                        cbProducto.addItem(p);
                    }//fin isP
                }//fin forP
            }//fin prodOk
            red.desconectar();
        }//fin conOk
    }//fin cargarDatos

    private void agregarEventos() {//inicio agregarEventos
        btnAgregarProducto.addActionListener(e -> {//inicio agregarProd
            Producto sel = (Producto) cbProducto.getSelectedItem();
            if (sel == null) {//inicio sinProd
                return;
            }//fin sinProd

            int cant;
            try {//inicio parseCant
                cant = Integer.parseInt(txtCantidad.getText().trim());
            } catch (NumberFormatException ex) {//inicio errCant
                JOptionPane.showMessageDialog(this, "Cantidad inválida.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }//fin errCant

            if (cant <= 0 || cant > sel.getStockActual()) {//inicio validarStock
                JOptionPane.showMessageDialog(this,
                        "Cantidad sin stock suficiente.",
                        "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }//fin validarStock

            DetalleFactura det = new DetalleFactura(sel, cant);
            detallesFactura.add(det);
            modeloDetalle.addRow(new Object[]{
                sel.getIdProducto(),
                sel.getNombrePro(),
                sel.getTipoProducto(),
                String.format("%.2f", sel.getPrecioUnitario()),
                cant,
                String.format("%.2f", det.getSubtotal())
            });
            actualizarTotales();
        });//fin agregarProd

        btnVerFactura.addActionListener(e -> {//inicio verFactura
            abrirFacturaTxt();
        });//fin verFactura

        btnGenerarFactura.addActionListener(e -> {//inicio generarFac
            Cliente cliSel = (Cliente) cbCliente.getSelectedItem();
            if (cliSel == null || detallesFactura.isEmpty()) {//inicio validarFac
                JOptionPane.showMessageDialog(this,
                        "Seleccione cliente y agregue al menos un producto.",
                        "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }//fin validarFac

            if (!Servidor.isServidorActivo()) {//inicio sinSrv
                JOptionPane.showMessageDialog(this, "El servidor está inactivo.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }//fin sinSrv

            Usuario u = (usuarioActual != null) ? usuarioActual
                    : new Usuario(1, "admin", "", "Administrador");
            Factura factura = new Factura(0, txtFecha.getText().trim(), cliSel,
                    u, new ArrayList<>(detallesFactura));

            ClienteRed red = new ClienteRed("localhost", 5000);
            if (!red.conectar()) {//inicio sinCon
                JOptionPane.showMessageDialog(this,
                        "No se pudo conectar al servidor.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }//fin sinCon

            Object resp = red.enviarPeticion(factura);
            red.desconectar();

            if (Boolean.TRUE.equals(resp)) {//inicio facOk
                JOptionPane.showMessageDialog(this,
                        "Factura guardada y archivo generado.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                detallesFactura.clear();
                modeloDetalle.setRowCount(0);
                actualizarTotales();
                cargarDatos();
            } else {//inicio facErr
                JOptionPane.showMessageDialog(this,
                        "No se pudo generar la factura.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }//fin facErr
        });//fin generarFac
    }//fin agregarEventos

    private void localizarUltimoTxt() {//inicio localizarUltimoTxt
        File dir = new File(".");
        File[] txts = dir.listFiles((d, name)
                -> name.toLowerCase().endsWith(".txt"));
        if (txts != null && txts.length > 0) {//inicio hayTxt
            Arrays.sort(txts,
                    (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
            ultimoArchivoFactura = txts[0];
            btnVerFactura.setEnabled(true);
        }//fin hayTxt
    }//fin localizarUltimoTxt

    private void abrirFacturaTxt() {//inicio abrirFacturaTxt
        try {//inicio tryAbrir
            File archivo = ultimoArchivoFactura;
            if (archivo == null || !archivo.exists()) {//inicio buscarTxt
                JFileChooser chooser = new JFileChooser(".");
                chooser.setFileFilter(new FileNameExtensionFilter(
                        "Archivos de factura (*.txt)", "txt"));
                if (chooser.showOpenDialog(this)
                        != JFileChooser.APPROVE_OPTION) {//inicio cancelar
                    return;
                }//fin cancelar
                archivo = chooser.getSelectedFile();
            }//fin buscarTxt

            if (archivo != null && archivo.exists()
                    && Desktop.isDesktopSupported()) {//inicio desktopOpen
                Desktop.getDesktop().open(archivo);
            } else {//inicio sinArchivo
                JOptionPane.showMessageDialog(this,
                        "No se encontró el archivo de factura.",
                        "Aviso", JOptionPane.WARNING_MESSAGE);
            }//fin sinArchivo
        } catch (Exception ex) {//inicio errAbrir
            JOptionPane.showMessageDialog(this,
                    "No se pudo abrir la factura.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }//fin errAbrir
    }//fin abrirFacturaTxt

    private void actualizarTotales() {//inicio actualizarTotales
        double sub = 0.0;
        for (DetalleFactura d : detallesFactura) {//inicio forTot
            sub += d.getSubtotal();
        }//fin forTot
        double imp = sub * 0.13;
        double tot = sub + imp;
        lblSubtotalValor.setText(String.format("%.2f", sub));
        lblImpuestosValor.setText(String.format("%.2f", imp));
        lblTotalValor.setText(String.format("%.2f", tot));
    }//fin actualizarTotales

    public static void main(String[] args) {//inicio método main
        SwingUtilities.invokeLater(() -> {//inicio lambda mainCrearFactura
            new VentanaCrearFactura().setVisible(true);
        });//fin lambda mainCrearFactura
    }//fin método main

}//fin clase VentanaCrearFactura
package GUI;

import Redes.ClienteRed;
import Redes.Servidor;
import fidecomproisaacelizondo.Cliente;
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
 * Descripcion: Ventana gráfica para el Registro y Gestión de Clientes al por mayor.
 */
public class VentanaClientes extends JFrame {//inicio clase

    private final Color AZUL_PETROLEO = new Color(27, 59, 72);
    private final Color ARENA_CALIDO = new Color(247, 245, 242);
    private final Color AMBAR_OCRE = new Color(217, 155, 38);
    private final Color ESPRESSO = new Color(44, 34, 30);

    private JTextField txtNombre;
    private JTextField txtCedula;
    private JTextField txtCorreo;
    private JTextField txtTelefono;
    private JTextArea txtDireccion;
    private JButton btnGuardarCliente;
    private JTable tablaClientes;
    private DefaultTableModel modeloTabla;

    public VentanaClientes() {//inicio constructor
        setTitle("FideCompro - Gestión de Clientes");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        inicializarComponentes();
        agregarEventos();
        cargarClientes();
    }//fin constructor

    private void inicializarComponentes() {//inicio inicializar
        JPanel panelPrincipal = new JPanel();
        panelPrincipal.setLayout(null);
        panelPrincipal.setBackground(ARENA_CALIDO);

        JLabel lblTitulo = new JLabel("Registro de Clientes");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setForeground(AZUL_PETROLEO);
        lblTitulo.setBounds(30, 20, 300, 25);
        panelPrincipal.add(lblTitulo);

        txtNombre = new JTextField();
        txtNombre.setBounds(30, 65, 390, 40);
        txtNombre.setBackground(Color.WHITE);
        txtNombre.setForeground(ESPRESSO);
        txtNombre.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(AZUL_PETROLEO),
                "Nombre completo"
            )
        );
        panelPrincipal.add(txtNombre);

        txtCedula = new JTextField();
        txtCedula.setBounds(440, 65, 390, 40);
        txtCedula.setBackground(Color.WHITE);
        txtCedula.setForeground(ESPRESSO);
        txtCedula.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(AZUL_PETROLEO),
                "Cédula / Identificación"
            )
        );
        panelPrincipal.add(txtCedula);

        txtCorreo = new JTextField();
        txtCorreo.setBounds(30, 120, 390, 40);
        txtCorreo.setBackground(Color.WHITE);
        txtCorreo.setForeground(ESPRESSO);
        txtCorreo.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(AZUL_PETROLEO),
                "Correo electrónico"
            )
        );
        panelPrincipal.add(txtCorreo);

        txtTelefono = new JTextField();
        txtTelefono.setBounds(440, 120, 390, 40);
        txtTelefono.setBackground(Color.WHITE);
        txtTelefono.setForeground(ESPRESSO);
        txtTelefono.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(AZUL_PETROLEO),
                "Teléfono"
            )
        );
        panelPrincipal.add(txtTelefono);

        txtDireccion = new JTextArea();
        JScrollPane scrollDir = new JScrollPane(txtDireccion);
        scrollDir.setBounds(30, 175, 530, 60);
        scrollDir.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(AZUL_PETROLEO),
                "Dirección"
            )
        );
        panelPrincipal.add(scrollDir);

        btnGuardarCliente = new JButton("Guardar cliente");
        btnGuardarCliente.setBounds(580, 190, 250, 40);
        btnGuardarCliente.setBackground(AMBAR_OCRE);
        btnGuardarCliente.setForeground(ESPRESSO);
        btnGuardarCliente.setFont(new Font("Arial", Font.BOLD, 12));
        btnGuardarCliente.setFocusPainted(false);
        panelPrincipal.add(btnGuardarCliente);

        JLabel lblSubLista = new JLabel("Lista de Clientes");
        lblSubLista.setFont(new Font("Arial", Font.BOLD, 14));
        lblSubLista.setForeground(AZUL_PETROLEO);
        lblSubLista.setBounds(30, 255, 200, 20);
        panelPrincipal.add(lblSubLista);

        String[] columnas = {
            "ID", "Nombre", "Cédula", "Teléfono", "Correo"
        };
        modeloTabla = new DefaultTableModel(new Object[][]{}, columnas);
        tablaClientes = new JTable(modeloTabla);
        JScrollPane scrollTabla = new JScrollPane(tablaClientes);
        scrollTabla.setBounds(30, 285, 800, 260);
        panelPrincipal.add(scrollTabla);

        add(panelPrincipal, BorderLayout.CENTER);
    }//fin inicializar

    private void agregarEventos() {//inicio agregarEventos
        btnGuardarCliente.addActionListener(e -> {//inicio guardarCliente
            String nombre = txtNombre.getText().trim();
            String cedula = txtCedula.getText().trim();
            String correo = txtCorreo.getText().trim();
            String telefono = txtTelefono.getText().trim();

            if (nombre.isEmpty() || cedula.isEmpty()) {//inicio validarCampos
                JOptionPane.showMessageDialog(
                    this,
                    "Ingrese al menos nombre y cédula.",
                    "Advertencia",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }//fin validarCampos

            if (!Servidor.isServidorActivo()) {//inicio sinSrv
                JOptionPane.showMessageDialog(
                    this,
                    "El servidor está inactivo.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }//fin sinSrv

            Cliente nuevo = new Cliente(0, nombre, cedula, telefono, correo);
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
                    "Cliente registrado correctamente.",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE
                );
                txtNombre.setText("");
                txtCedula.setText("");
                txtCorreo.setText("");
                txtTelefono.setText("");
                txtDireccion.setText("");
                cargarClientes();
            } else {//inicio guardadoErr
                JOptionPane.showMessageDialog(
                    this,
                    "No se pudo guardar el cliente.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }//fin guardadoErr
        });//fin guardarCliente
    }//fin agregarEventos

    private void cargarClientes() {//inicio cargarClientes
        modeloTabla.setRowCount(0);
        if (!Servidor.isServidorActivo()) {//inicio srvOff
            return;
        }//fin srvOff
        ClienteRed cliente = new ClienteRed("localhost", 5000);
        if (cliente.conectar()) {//inicio conOk
            Object resp = cliente.enviarPeticion("LISTAR_CLIENTES");
            cliente.desconectar();
            if (resp instanceof List<?>) {//inicio listaOk
                for (Object obj : (List<?>) resp) {//inicio forCli
                    if (obj instanceof Cliente) {//inicio esCli
                        Cliente c = (Cliente) obj;
                        modeloTabla.addRow(new Object[]{
                            c.getIdCliente(),
                            c.getNombre(),
                            c.getCedula(),
                            c.getTelefono(),
                            c.getCorreo()
                        });
                    }//fin esCli
                }//fin forCli
            }//fin listaOk
        }//fin conOk
    }//fin cargarClientes

    public static void main(String[] args) {//inicio main
        SwingUtilities.invokeLater(() -> {//inicio lambda
            new VentanaClientes().setVisible(true);
        });//fin lambda
    }//fin main

}//fin clase
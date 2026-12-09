package Redes;

import fidecomproisaacelizondo.Cliente;
import fidecomproisaacelizondo.Factura;
import fidecomproisaacelizondo.Producto;
import fidecomproisaacelizondo.Usuario;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;

/*
 * Universidad Fidélitas / Programación Cliente/Servidor Concurrente
 * 3er Cuatrimestre
 * Avance 3 (Final): Proyecto 1 - FideCompro
 * Creado por: Isaac Andres Elizondo Corrales
 * Profesor: Mario Alberto Vargas Montes
 * Fecha: 9 de diciembre del 2026
 * Descripcion: Clase ManejadorCliente para procesar peticiones concurrentes y persistencia JDBC.
 */
public class ManejadorCliente implements Runnable {//inicio clase ManejadorCliente

    private Socket socket;
    private ObjectOutputStream salida;
    private ObjectInputStream entrada;

    public ManejadorCliente(Socket socket) {//inicio método ManejadorClienteConstructor
        this.socket = socket;
    }//fin método ManejadorClienteConstructor

    @Override
    public void run() {//inicio método run
        try {//inicio try comunicacionCliente
            salida = new ObjectOutputStream(socket.getOutputStream());
            salida.flush();
            entrada = new ObjectInputStream(socket.getInputStream());

            boolean conectado = true;
            while (conectado) {//inicio while procesarPeticiones
                Object peticion = entrada.readObject();
                if (peticion == null) {//inicio if nulo
                    continue;
                }//fin if nulo

                if (peticion instanceof String) {//inicio if comando
                    String comando = ((String) peticion).trim();

                    if ("LISTAR_PRODUCTOS".equals(comando)) {//inicio listarProductos
                        List<Producto> lista = Producto.listarDesdeBD();
                        salida.writeObject(lista);
                        salida.flush();
                    } else if ("LISTAR_CLIENTES".equals(comando)) {//inicio listarClientes
                        List<Cliente> lista = Cliente.listarDesdeBD();
                        salida.writeObject(lista);
                        salida.flush();
                    } else if (comando.startsWith("LOGIN;")) {//inicio login
                        String[] partes = comando.split(";");
                        if (partes.length >= 3) {//inicio validarPartes
                            Usuario u = Usuario.buscarEnBD(partes[1], partes[2]);
                            salida.writeObject(u);
                        } else {//inicio partesInvalidas
                            salida.writeObject(null);
                        }//fin partesInvalidas
                        salida.flush();
                    } else if ("SALIR".equals(comando)) {//inicio salir
                        conectado = false;
                        salida.writeObject("DESCONECTADO");
                        salida.flush();
                    } else {//inicio comandoDesconocido
                        salida.writeObject("Comando no reconocido: " + comando);
                        salida.flush();
                    }//fin comandoDesconocido

                } else if (peticion instanceof Usuario) {//inicio registrarUsuario
                    Usuario u = (Usuario) peticion;
                    boolean ok = u.registrarEnBD();
                    salida.writeObject(ok);
                    salida.flush();

                } else if (peticion instanceof Cliente) {//inicio registrarCliente
                    Cliente c = (Cliente) peticion;
                    boolean ok = c.registrarCliente();
                    salida.writeObject(ok);
                    salida.flush();

                } else if (peticion instanceof Producto) {//inicio guardarProducto
                    Producto p = (Producto) peticion;
                    boolean ok = p.guardarEnBD();
                    salida.writeObject(ok);
                    salida.flush();

                } else if (peticion instanceof Factura) {//inicio crearFactura
                    Factura f = (Factura) peticion;
                    boolean guardado = f.guardarEnBD();
                    boolean archivoOk = guardado && f.generarArchivoFactura();
                    salida.writeObject(guardado && archivoOk);
                    salida.flush();

                } else {//inicio otroObjeto
                    salida.writeObject("Petición no soportada");
                    salida.flush();
                }//fin otroObjeto
            }//fin while procesarPeticiones

        } catch (Exception e) {//inicio catch errorManejador
            System.out.println("Cliente desconectado o error en hilo: " + e.getMessage());
        } finally {//inicio finally cerrarConexion
            try {//inicio try cerrarSockets
                if (entrada != null) {//inicio cerrarEntrada
                    entrada.close();
                }//fin cerrarEntrada
                if (salida != null) {//inicio cerrarSalida
                    salida.close();
                }//fin cerrarSalida
                if (socket != null) {//inicio if cerrarSocket
                    socket.close();
                }//fin if cerrarSocket
            } catch (Exception ex) {//inicio catch errorCierre
                ex.printStackTrace();
            }//fin catch errorCierre
        }//fin finally cerrarConexion
    }//fin método run

}//fin clase ManejadorCliente
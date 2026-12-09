package fidecomproisaacelizondo;

import GUI.VentanaServidor;
import GUI.VentanaInicioSesion;
import javax.swing.SwingUtilities;
/*
 * Universidad Fidélitas / Programación Cliente/Servidor Concurrente
 * 3er Cuatrimestre
 * Avance 3 (Final): Proyecto 1 - FideCompro
 * Creado por: Isaac Andres Elizondo Corrales
 * Profesor: Mario Alberto Vargas Montes
 * Fecha: 9 de diciembre del 2026
 * Descripcion: Clase Main ejecutable para iniciar la consola del servidor y el login del sistema.
 */
public class Main {//inicio clase Main

    public static void main(String[] args) {//inicio método main
        SwingUtilities.invokeLater(() -> {//inicio lambda ejecutarGUI
            VentanaServidor ventana = new VentanaServidor();
            ventana.setVisible(true);
        });//fin lambda ejecutarGUI
        SwingUtilities.invokeLater(() -> {//inicio lambda ejecutarLogin
            VentanaInicioSesion login = new VentanaInicioSesion();
            login.setVisible(true);
        });//fin lambda ejecutarLogin
    }//fin método main

}//fin clase Main
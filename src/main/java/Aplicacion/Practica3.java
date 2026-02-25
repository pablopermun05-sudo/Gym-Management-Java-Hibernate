package Aplicacion;

import Controlador.ControladorConexion;

public class Practica3 {

    public static void main(String[] args) {
        try {
            javax.swing.UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("Error al cargar Look and Feel");
        }
        new ControladorConexion();
    }
}

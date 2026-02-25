/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Actividad;
import Vista.VistaInscripcionesSocio;
import java.util.ArrayList;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Pablo Pérez Muñoz
 */
public class GestionTablasInscripcionesSocio {
    static DefaultTableModel modeloTablaInscripcionesSocio;

    public static void inicializarTablaInscripcionesSocio(VistaInscripcionesSocio vInsSocio) {
        modeloTablaInscripcionesSocio = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vInsSocio.jTablaInscripcionesSocio.setModel(modeloTablaInscripcionesSocio);
    }

    public static void dibujarTablaInscripcionesSocio(VistaInscripcionesSocio vInsSocio) {
        String[] columnasTabla = {"Nombre", "Día", "Hora", "Precio"};
        modeloTablaInscripcionesSocio.setColumnIdentifiers(columnasTabla);

        vInsSocio.jTablaInscripcionesSocio.getTableHeader().setResizingAllowed(false);
        vInsSocio.jTablaInscripcionesSocio.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS); // ponemos AUTO_RESIZE_ALL_COLUMNS para que las columnas estén equilibradas

        vInsSocio.jTablaInscripcionesSocio.getColumnModel().getColumn(0).setPreferredWidth(100);
        vInsSocio.jTablaInscripcionesSocio.getColumnModel().getColumn(1).setPreferredWidth(75);
        vInsSocio.jTablaInscripcionesSocio.getColumnModel().getColumn(2).setPreferredWidth(75);
        vInsSocio.jTablaInscripcionesSocio.getColumnModel().getColumn(3).setPreferredWidth(100);
    }
    
    public static void rellenarTablaInscripcionesSocio(ArrayList<Actividad> actividades) {
        Object[] fila = new Object[7];
        for (Actividad actividad : actividades) {
            fila[0] = actividad.getNombre();
            fila[1] = actividad.getDia();
            fila[2] = actividad.getHora();
            fila[3] = actividad.getPrecioBaseMes();

            modeloTablaInscripcionesSocio.addRow(fila);
        }
    }

    public static void vaciarTablaInscripcionesSocio() {
        while (modeloTablaInscripcionesSocio.getRowCount() > 0) {
            modeloTablaInscripcionesSocio.removeRow(0);
        }
    }
}

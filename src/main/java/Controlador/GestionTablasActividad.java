package Controlador;

import Modelo.Actividad;
import Vista.VistaActividad;
//import Vista.VistaHorarios;
import java.util.ArrayList;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * GestionTablasActividad
 * ---------------------
 * Clase utilitaria encargada de la gestión de las tablas relacionadas
 * con las actividades del gimnasio.
 * 
 * Proporciona métodos estáticos para inicializar, dibujar, rellenar
 * y vaciar las tablas de actividades.
 * 
 * Se encarga exclusivamente del aspecto visual de las tablas,
 * separando la lógica de presentación del resto de la aplicación.
 * 
 * @author Pablo Pérez Muñoz
 */
public class GestionTablasActividad {

    static DefaultTableModel modeloTablaActividades;

    /**
     * Inicializa la tabla de actividades asociada a la vista de actividades.
     * 
     * Define un modelo de tabla no editable y lo asigna a la tabla
     * visual correspondiente.
     * 
     * @param vActividad vista de actividades que contiene la tabla
     */
    public static void inicializarTablaActividades(VistaActividad vActividad) {
        modeloTablaActividades = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vActividad.jTablaActividades.setModel(modeloTablaActividades);
    }

    /**
     * Configura la estructura visual de la tabla de actividades.
     * 
     * Define los nombres de las columnas, ajusta el comportamiento
     * del redimensionado y establece el ancho preferido de cada columna.
     * 
     * @param vActividad vista de actividades que contiene la tabla
     */
    public static void dibujarTablaActividades(VistaActividad vActividad) {

        String[] columnasTabla = {"Código", "Nombre", "Día", "Hora", "Descripción", "Precio", "Monitor Responsable"};
        modeloTablaActividades.setColumnIdentifiers(columnasTabla);

        vActividad.jTablaActividades.getTableHeader().setResizingAllowed(false);
        vActividad.jTablaActividades.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS); // ponemos AUTO_RESIZE_ALL_COLUMNS para que las columnas estén equilibradas

        vActividad.jTablaActividades.getColumnModel().getColumn(0).setPreferredWidth(60);
        vActividad.jTablaActividades.getColumnModel().getColumn(1).setPreferredWidth(175);
        vActividad.jTablaActividades.getColumnModel().getColumn(2).setPreferredWidth(70);
        vActividad.jTablaActividades.getColumnModel().getColumn(3).setPreferredWidth(40);
        vActividad.jTablaActividades.getColumnModel().getColumn(4).setPreferredWidth(300);
        vActividad.jTablaActividades.getColumnModel().getColumn(5).setPreferredWidth(40);
        vActividad.jTablaActividades.getColumnModel().getColumn(6).setPreferredWidth(240);

    }
    
    /**
     * Rellena la tabla de actividades con los datos proporcionados.
     * 
     * Cada fila representa una actividad del sistema, mostrando
     * su información básica y el monitor responsable si existe.
     * 
     * @param actividades lista de actividades a mostrar en la tabla
     */
    public static void rellenarTablaActividades(ArrayList<Actividad> actividades) {

        Object[] fila = new Object[7];
        for (Actividad actividad : actividades) {
            fila[0] = actividad.getIdActividad();
            fila[1] = actividad.getNombre();
            fila[2] = actividad.getDia();
            fila[3] = actividad.getHora();
            fila[4] = actividad.getDescripcion();
            fila[5] = actividad.getPrecioBaseMes();
            if(actividad.getMonitorResponsable() != null)
                fila[6] = actividad.getMonitorResponsable().getNombre();
            else
                fila[6] = "";

            modeloTablaActividades.addRow(fila);
        }
    }

     /**
     * Vacía completamente la tabla de actividades.
     * 
     * Elimina todas las filas existentes del modelo de la tabla.
     */
    public static void vaciarTablaActividades() {
        while (modeloTablaActividades.getRowCount() > 0) {
            modeloTablaActividades.removeRow(0);
        }
    }
}

package Controlador;

import Modelo.Monitor;
import Vista.VistaMonitor;
import java.util.ArrayList;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * GestionTablasMonitor
 * -------------------
 * Clase utilitaria encargada de la gestión visual de la tabla
 * de monitores del sistema.
 * 
 * Proporciona métodos estáticos para inicializar, configurar,
 * rellenar y vaciar la tabla de monitores dentro de la vista
 * correspondiente.
 * 
 * Se centra exclusivamente en la presentación de datos,
 * separando la lógica de negocio de la interfaz gráfica.
 * 
 * @author Pablo Pérez Muñoz
 */
public class GestionTablasMonitor {
    
    static DefaultTableModel modeloTablaMonitores;
    
    /**
     * Inicializa la tabla de monitores asociada a la vista de monitores.
     * 
     * Define un modelo de tabla no editable y lo asigna
     * a la tabla visual correspondiente.
     * 
     * @param vMonitor vista de monitores que contiene la tabla
     */
    public static void inicializarTablaMonitores(VistaMonitor vMonitor){
        modeloTablaMonitores = new DefaultTableModel(){
            @Override
            public boolean isCellEditable(int row, int column){
                return false;
            }
        };
        vMonitor.jTablaMonitores.setModel(modeloTablaMonitores);
    }
    
    /**
     * Configura la estructura visual de la tabla de monitores.
     * 
     * Define los nombres de las columnas, ajusta el comportamiento
     * del redimensionado y establece el ancho preferido de cada columna.
     * 
     * @param vMonitor vista de monitores que contiene la tabla
     */
    public static void dibujarTablaMonitores(VistaMonitor vMonitor){
        
        String [] columnasTabla = {"Código","Nombre","DNI","Teléfono","Correo","Fecha Incorporación","Nick"};
        modeloTablaMonitores.setColumnIdentifiers(columnasTabla);
        
        vMonitor.jTablaMonitores.getTableHeader().setResizingAllowed(false);
        vMonitor.jTablaMonitores.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS); // ponemos AUTO_RESIZE_ALL_COLUMNS para que las columnas estén equilibradas
        
        vMonitor.jTablaMonitores.getColumnModel().getColumn(0).setPreferredWidth(60);
        vMonitor.jTablaMonitores.getColumnModel().getColumn(1).setPreferredWidth(220);
        vMonitor.jTablaMonitores.getColumnModel().getColumn(2).setPreferredWidth(70);
        vMonitor.jTablaMonitores.getColumnModel().getColumn(3).setPreferredWidth(70);
        vMonitor.jTablaMonitores.getColumnModel().getColumn(4).setPreferredWidth(200);
        vMonitor.jTablaMonitores.getColumnModel().getColumn(5).setPreferredWidth(150);
        vMonitor.jTablaMonitores.getColumnModel().getColumn(6).setPreferredWidth(60);
        
    }
    
    /**
     * Rellena la tabla de monitores con los datos proporcionados.
     * 
     * Cada fila representa un monitor del sistema con su información
     * básica de identificación y contacto.
     * 
     * @param monitores lista de monitores a mostrar en la tabla
     */
    public static void rellenarTablaMonitores(ArrayList<Monitor> monitores){
        
        Object [] fila = new Object[7];
        for (Monitor monitor : monitores) {
            fila[0] = monitor.getCodMonitor();
            fila[1] = monitor.getNombre();
            fila[2] = monitor.getDni();
            fila[3] = monitor.getTelefono();
            fila[4] = monitor.getCorreo();
            fila[5] = monitor.getFechaEntrada();
            fila[6] = monitor.getNick();
            
            modeloTablaMonitores.addRow(fila);
        }
    }
    
    /**
     * Vacía completamente la tabla de monitores.
     * 
     * Elimina todas las filas existentes del modelo de la tabla.
     */
    public static void vaciarTablaMonitores(){
        while(modeloTablaMonitores.getRowCount() > 0){
            modeloTablaMonitores.removeRow(0);
        }
    }
    
    
}

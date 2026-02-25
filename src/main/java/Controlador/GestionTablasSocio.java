package Controlador;  // Declara que esta clase pertenece al paquete Controlador

import Modelo.Socio;  // Importa la clase Socio del modelo
import Vista.VistaSocio;  // Importa la vista de socios
import java.util.ArrayList;  // Importa ArrayList para manejar listas dinámicas
import javax.swing.JTable;  // Importa JTable para la tabla gráfica
import javax.swing.table.DefaultTableModel;  // Importa DefaultTableModel para el modelo de tabla

/**
 * GestionTablasSocio
 * ------------------
 * Clase utilitaria encargada de la gestión visual de la tabla
 * de socios dentro de la interfaz gráfica.
 * 
 * Proporciona métodos estáticos para inicializar, configurar,
 * rellenar y vaciar la tabla de socios, separando la lógica
 * de presentación de la lógica de negocio.
 * 
 * @author Pablo Pérez Muñoz
 */
public class GestionTablasSocio {  // Clase para gestionar la tabla de socios en la interfaz
    
    static DefaultTableModel modeloTablaSocios;  // Modelo de tabla estático para socios
    
    /**
     * Inicializa la tabla de socios asociada a la vista de socios.
     * 
     * Crea un modelo de tabla no editable y lo asigna
     * a la tabla correspondiente de la vista.
     * 
     * @param vSocio vista que contiene la tabla de socios
     */
    public static void inicializarTablaSocios(VistaSocio vSocio){  // Método para inicializar la tabla de socios
        modeloTablaSocios = new DefaultTableModel(){  // Crea un nuevo modelo de tabla
            @Override
            public boolean isCellEditable(int row, int column){  // Sobrescribe el método para hacer celdas no editables
                return false;  // Retorna false para que ninguna celda sea editable
            }
        };
        vSocio.jTablaSocios.setModel(modeloTablaSocios);  // Asigna el modelo de tabla a la tabla de la vista
    }
    
    /**
     * Configura la estructura visual de la tabla de socios.
     * 
     * Define los nombres de las columnas, ajusta el comportamiento
     * de redimensionado y establece el ancho preferido de cada columna.
     * 
     * @param vSocio vista que contiene la tabla de socios
     */
    public static void dibujarTablaSocios(VistaSocio vSocio){  // Método para configurar la apariencia de la tabla
        
        String [] columnasTabla = {"Código","Nombre","DNI","Fecha de Nacimiento","Teléfono","Correo","Fecha de Alta","Cat"};  // Define los nombres de las columnas
        modeloTablaSocios.setColumnIdentifiers(columnasTabla);  // Establece los identificadores de columnas en el modelo
        
        vSocio.jTablaSocios.getTableHeader().setResizingAllowed(false);  // Desactiva el redimensionamiento de columnas arrastrando
        vSocio.jTablaSocios.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS); // ponemos AUTO_RESIZE_ALL_COLUMNS para que las columnas estén equilibradas        
        vSocio.jTablaSocios.getColumnModel().getColumn(0).setPreferredWidth(60);  // Ancho preferido para columna Código
        vSocio.jTablaSocios.getColumnModel().getColumn(1).setPreferredWidth(220);  // Ancho preferido para columna Nombre
        vSocio.jTablaSocios.getColumnModel().getColumn(2).setPreferredWidth(70);  // Ancho preferido para columna DNI
        vSocio.jTablaSocios.getColumnModel().getColumn(3).setPreferredWidth(150);  // Ancho preferido para columna Fecha de Nacimiento
        vSocio.jTablaSocios.getColumnModel().getColumn(4).setPreferredWidth(150);  // Ancho preferido para columna Teléfono
        vSocio.jTablaSocios.getColumnModel().getColumn(5).setPreferredWidth(200);  // Ancho preferido para columna Correo
        vSocio.jTablaSocios.getColumnModel().getColumn(6).setPreferredWidth(150);  // Ancho preferido para columna Fecha de Alta
        vSocio.jTablaSocios.getColumnModel().getColumn(7).setPreferredWidth(30);  // Ancho preferido para columna Cat (Categoría)
        
    }
    
    /**
     * Rellena la tabla de socios con los datos proporcionados.
     * 
     * Cada fila representa un socio con su información básica
     * de identificación y contacto.
     * 
     * @param socios lista de socios a mostrar en la tabla
     */
    public static void rellenarTablaSocios(ArrayList<Socio> socios){  // Método para llenar la tabla con datos de socios
        
        Object [] fila = new Object[8];  // Crea un array de objetos para una fila con 8 columnas
        for (Socio socio : socios) {  // Itera sobre cada socio en la lista
            fila[0] = socio.getNumeroSocio();  // Asigna el número de socio a la columna 0
            fila[1] = socio.getNombre();  // Asigna el nombre a la columna 1
            fila[2] = socio.getDni();  // Asigna el DNI a la columna 2
            fila[3] = socio.getFechaNacimiento();  // Asigna la fecha de nacimiento a la columna 3
            fila[4] = socio.getTelefono();  // Asigna el teléfono a la columna 4
            fila[5] = socio.getCorreo();  // Asigna el correo a la columna 5
            fila[6] = socio.getFechaEntrada();  // Asigna la fecha de alta a la columna 6
            fila[7] = socio.getCategoria();  // Asigna la categoría a la columna 7
            
            modeloTablaSocios.addRow(fila);  // Añade la fila al modelo de tabla
        }
    }
    
    /**
     * Vacía completamente la tabla de socios.
     * 
     * Elimina todas las filas existentes del modelo de la tabla.
     */
    public static void vaciarTablaSocios(){  // Método para limpiar toda la tabla
        while(modeloTablaSocios.getRowCount() > 0){  // Mientras haya filas en la tabla
            modeloTablaSocios.removeRow(0);  // Elimina la primera fila
        }
    }
    
}

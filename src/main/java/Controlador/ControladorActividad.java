package Controlador;

import Modelo.Actividad;
import Modelo.ActividadDAO;
import Modelo.Monitor;
import Modelo.MonitorDAO;
import Vista.VistaActividad;
import Vista.VistaCRUDActividad;
import Vista.VistaMensajes;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.swing.JOptionPane;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * ControladorActividad
 * --------------------
 * Clase controladora encargada de gestionar todas las acciones relacionadas
 * con las Actividades dentro de la aplicación.
 * 
 * Sigue el patrón MVC, actuando como intermediaria entre:
 * - El modelo (Actividad, Monitor y sus DAOs)
 * - Las vistas relacionadas con actividades y estadísticas
 * 
 * Implementa ActionListener para responder a los eventos de la interfaz gráfica.
 * 
 * Funcionalidades principales:
 * - Alta, baja y modificación de actividades
 * - Validación de datos introducidos por el usuario
 * - Asignación y comprobación de disponibilidad de monitores
 * - Cálculo de cuotas mensuales con descuentos
 * - Visualización de estadísticas de actividades
 * - Actualización dinámica de tablas en las vistas
 * 
 * Utiliza Hibernate para la gestión de la persistencia mediante sesiones
 * y transacciones.
 * 
 * @author Pablo Pérez Muñoz
 */
public class ControladorActividad implements ActionListener {

    private final SessionFactory sessionFactory;
    private Session sesion;

    private final ActividadDAO actividadDAO;
    private Actividad actividad;
    private final MonitorDAO monitorDAO;

    private final VistaActividad vActividad;
    private final VistaCRUDActividad vCRUDActividad;
    private final VistaMensajes vMensajes;

    // Arrays con valores posibles para días y horas
    String[] dias = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
    Integer[] horas = {7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23};

    /**
     * Constructor del controlador de actividades.
     * 
     * Inicializa DAOs, vistas, combos de selección y tablas,
     * además de registrar los listeners de eventos.
     * 
     * @param sessionFactory factoría de sesiones Hibernate
     * @param vActividad vista principal de actividades
     */
    public ControladorActividad(SessionFactory sessionFactory, VistaActividad vActividad/*, VistaHorarios vHorarios, VistaConsultaActividad vConsulta*/) {
        this.sessionFactory = sessionFactory;

        actividadDAO = new ActividadDAO();
        monitorDAO = new MonitorDAO();
        actividad = new Actividad();

        vMensajes = new VistaMensajes();

        this.vActividad = vActividad;

        vCRUDActividad = new VistaCRUDActividad();
        vCRUDActividad.setLocationRelativeTo(null);
        vCRUDActividad.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vCRUDActividad.setResizable(false);
        vCRUDActividad.IdentificadorInput.setEditable(false);

        // Rellenar combos de Días y Horas
        vCRUDActividad.DiaInput.removeAllItems();
        for (String dia : dias) {
            vCRUDActividad.DiaInput.addItem(dia);
        }

        vCRUDActividad.HoraInput.removeAllItems();
        for (Integer hora : horas) {
            vCRUDActividad.HoraInput.addItem(hora);
        }

        // Cargar Monitores en el ComboBox
        cargarMonitoresEnCombo();

        addListeners();

        GestionTablasActividad.inicializarTablaActividades(vActividad);
        GestionTablasActividad.dibujarTablaActividades(vActividad);
    }
    
    private void addListeners() {
        vCRUDActividad.BotonInsertaroActualizar.addActionListener(this);
        vCRUDActividad.BotonCancelar.addActionListener(this);

        vActividad.BotonBuscar.addActionListener(this);
        vActividad.BotonNuevaActividad.addActionListener(this);
        vActividad.BotonEliminarActividad.addActionListener(this);
        vActividad.BotonActualizarActividad.addActionListener(this);
        vActividad.BotonVerEstadisticas.addActionListener(this);
    }

    private void cargarMonitoresEnCombo() {
        vCRUDActividad.MonitorResponsableInput.removeAllItems();
        sesion = sessionFactory.openSession();
        try {
            List<Monitor> monitores = monitorDAO.listaMonitores(sesion);
            for (Monitor m : monitores) {
                vCRUDActividad.MonitorResponsableInput.addItem(m.getCodMonitor() + " - " + m.getNombre());
            }
        } catch (Exception ex) {
            vMensajes.Mensaje(vCRUDActividad, "error", "Error al cargar la lista de monitores");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    // método auxiliar para validar todos los datos de la Actividad
    private boolean validarDatos() {

        if (vCRUDActividad.NombreInput.getText().isEmpty()) {
            vMensajes.Mensaje(vCRUDActividad, "error", "El campo Nombre está vacío");
            return false;
        }

        if (vCRUDActividad.DiaInput.getSelectedIndex() == -1) {
            vMensajes.Mensaje(vCRUDActividad, "error", "Debe seleccionar un Día");
            return false;
        }

        if (vCRUDActividad.HoraInput.getSelectedIndex() == -1) {
            vMensajes.Mensaje(vCRUDActividad, "error", "Debe seleccionar una Hora");
            return false;
        }

        if (vCRUDActividad.DescripcionInput.getText().isEmpty()) {
            vMensajes.Mensaje(vCRUDActividad, "error", "El campo Descripcion está vacío");
            return false;
        }

        if (vCRUDActividad.PrecioInput.getText().isEmpty()) {
            vMensajes.Mensaje(vCRUDActividad, "error", "El campo Precio está vacío");
            return false;
        } else {
            try {
                int precio = Integer.parseInt(vCRUDActividad.PrecioInput.getText());
                if (precio < 0) {
                    vMensajes.Mensaje(vCRUDActividad, "error", "El precio no puede ser negativo");
                    return false;
                }
            } catch (NumberFormatException e) {
                vMensajes.Mensaje(vCRUDActividad, "error", "El campo Precio debe ser un número entero válido (ej. 20)");
                return false;
            }
        }

        if (vCRUDActividad.MonitorResponsableInput.getSelectedIndex() == -1) {
            vMensajes.Mensaje(vCRUDActividad, "error", "Debe seleccionar un Monitor Responsable");
            return false;
        }

        return true;
    }

    /**
     * Maneja todos los eventos producidos por los botones
     * de las diferentes vistas.
     * 
     * @param e evento de acción capturado
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            Transaction tr = null;
            switch (e.getActionCommand()) {
                case "Nueva Actividad":
                    actividad = null;
                    abrirCrearActividad();
                    break;
                case "Eliminar Actividad":
                    actividad = obtenerActividadSeleccionada();
                    if (actividad != null) {
                        eliminarActividad();
                        actualizarTablaActividades();
                    }
                    break;
                case "Actualización de Actividad":
                    actividad = obtenerActividadSeleccionada();
                    if (actividad != null) {
                        abrirActualizarActividad();
                    }
                    break;
                case "Ver Estadísticas de Actividad":
                    actividad = obtenerActividadSeleccionada();
                    if (actividad != null) {
                        verEstadisticasActividad();
                        actualizarTablaActividades();
                    }
                    break;
                case "Insertar o Actualizar Actividad":
                    int tipo = (actividad == null) ? 1 : 2;

                    if (validarDatos()) {
                        String nombreMonitor = (String) vCRUDActividad.MonitorResponsableInput.getSelectedItem();
                        String dia = (String) vCRUDActividad.DiaInput.getSelectedItem();
                        int hora = (Integer) vCRUDActividad.HoraInput.getSelectedItem();
                        String idActividadActual = vCRUDActividad.IdentificadorInput.getText();

                        sesion = sessionFactory.openSession();
                        tr = sesion.beginTransaction();

                        try {
                            // Buscamos el objeto Monitor seleccionado
                            Monitor monitorSeleccionado = null;
                            List<Monitor> listaMonitores = monitorDAO.listaMonitores(sesion);

                            for (Monitor m : listaMonitores) {
                                String formatoCombo = m.getCodMonitor() + " - " + m.getNombre();
                                if (formatoCombo.equals(nombreMonitor)) {
                                    monitorSeleccionado = m;
                                    break;
                                }
                            }

                            if (monitorSeleccionado != null) {

                                String idActividad = (tipo == 2) ? idActividadActual : "";

                                // Comprobamos que no haya una actividad en el mismo dia y hora para el mismo monitor
                                boolean esValido = monitorValido(monitorSeleccionado.getActividadesResponsable(), dia, hora, idActividad);

                                if (esValido) {
                                    actividad = new Actividad(
                                            idActividadActual,
                                            vCRUDActividad.NombreInput.getText(),
                                            dia,
                                            hora,
                                            vCRUDActividad.DescripcionInput.getText(),
                                            Integer.parseInt(vCRUDActividad.PrecioInput.getText()),
                                            monitorSeleccionado
                                    );

                                    switch (tipo) {
                                        case 1: // Insertar
                                            actividadDAO.insertaActividad(sesion, actividad);
                                            break;
                                        case 2: // Actualizar
                                            actividadDAO.actualizaActividad(sesion, actividad);
                                            break;
                                    }
                                    tr.commit();
                                    actualizarTablaActividades();

                                    if (sesion != null && sesion.isOpen()) {
                                        sesion.close();
                                    }
                                    vCRUDActividad.setVisible(false);

                                } else {
                                    vMensajes.Mensaje(vCRUDActividad, "error", "El monitor ya tiene una actividad asignada el " + dia + " a las " + hora + "h.");
                                    if (tr != null) {
                                        tr.rollback();
                                    }
                                }

                            } else {
                                vMensajes.Mensaje(vCRUDActividad, "error", "Error al localizar el monitor seleccionado en la BD");
                                if (tr != null) {
                                    tr.rollback();
                                }
                            }

                        } catch (Exception ex) {
                            if (tr != null) {
                                tr.rollback();
                            }
                            String accion = (tipo == 1) ? "inserción" : "actualización";
                            vMensajes.Mensaje(vCRUDActividad, "error", "Error en la " + accion + ": " + ex.getMessage());
                        } finally {
                            if (sesion != null && sesion.isOpen()) {
                                sesion.close();
                            }
                        }
                    }
                    break;

                case "Cancelar":
                    vCRUDActividad.setVisible(false);
                    break;
                case "Buscar Actividades":
                    if (vActividad.BuscarInput.getText().isEmpty()) {
                        vMensajes.Mensaje(vActividad, "error", "El campo de búsqueda está vacío");
                    } else {
                        String codigoMonitor = vActividad.BuscarInput.getText();
                        actualizarTablaActividadesPorMonitor(codigoMonitor);
                    }
                    break;
            }
        } catch (Exception ex) {
            System.getLogger(ControladorActividad.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    private void abrirCrearActividad() {
        // Limpiar campos
        vCRUDActividad.IdentificadorInput.setText("");
        vCRUDActividad.NombreInput.setText("");
        vCRUDActividad.DescripcionInput.setText("");
        vCRUDActividad.PrecioInput.setText("");
        vCRUDActividad.DiaInput.setSelectedIndex(-1);
        vCRUDActividad.HoraInput.setSelectedIndex(-1);
        vCRUDActividad.MonitorResponsableInput.setSelectedIndex(-1);

        sesion = sessionFactory.openSession();
        try {
            String nuevoId;
            if (pideActividades().isEmpty()) {
                nuevoId = "AC01"; // ID Inicial
            } else {
                nuevoId = siguienteActividad(actividadDAO.ultimaActividad(sesion));
            }
            vCRUDActividad.IdentificadorInput.setText(nuevoId);

        } catch (Exception ex) {
            vMensajes.Mensaje(vCRUDActividad, "error", "Error al generar ID de actividad");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        vCRUDActividad.BotonInsertaroActualizar.setText("Insertar");
        vCRUDActividad.setVisible(true);
    }

    private void abrirActualizarActividad() {
        // Cargar datos en la vista
        vCRUDActividad.IdentificadorInput.setText(actividad.getIdActividad());
        vCRUDActividad.NombreInput.setText(actividad.getNombre());
        vCRUDActividad.DescripcionInput.setText(actividad.getDescripcion());
        vCRUDActividad.PrecioInput.setText(String.valueOf(actividad.getPrecioBaseMes()));
        vCRUDActividad.DiaInput.setSelectedItem(actividad.getDia());
        vCRUDActividad.HoraInput.setSelectedItem(actividad.getHora());
        vCRUDActividad.MonitorResponsableInput.setSelectedItem(actividad.getMonitorResponsable().getNombre());

        vCRUDActividad.BotonInsertaroActualizar.setText("Actualizar");
        vCRUDActividad.setVisible(true);
    }

    private void eliminarActividad() {
        int confirmar = JOptionPane.showConfirmDialog(vCRUDActividad,
                "¿Seguro que quieres eliminar la actividad " + actividad.getNombre() + "?",
                "Confirmación de baja", JOptionPane.YES_NO_OPTION);

        if (confirmar == JOptionPane.YES_OPTION) {
            sesion = this.sessionFactory.openSession();
            Transaction tr = sesion.beginTransaction();
            try {
                actividadDAO.eliminaActividad(sesion, actividad);
                tr.commit();
            } catch (Exception ex) {
                if (tr != null) {
                    tr.rollback();
                }
                vMensajes.Mensaje(null, "error", "Error al eliminar la actividad: " + ex.getMessage());
            } finally {
                if (sesion != null && sesion.isOpen()) {
                    sesion.close();
                }
            }
        }
    }

    /**
     * Comprueba si un monitor está disponible en un día y hora concretos.
     * 
     * @param actividades conjunto de actividades del monitor
     * @param dia día a comprobar
     * @param hora hora a comprobar
     * @param idActual identificador de la actividad actual (para edición)
     * @return true si el monitor está disponible, false si está ocupado
     */
    public boolean monitorValido(Set<Actividad> actividades, String dia, int hora, String idActual) {
        for (Actividad a : actividades) {
            // Si coincide día y hora, Y NO es la misma actividad que estamos editando
            if (a.getDia().equals(dia) && a.getHora() == hora && !a.getIdActividad().equals(idActual)) {
                return false; // El monitor está ocupado
            }
        }
        return true; // El monitor está libre
    }

    private String siguienteActividad(String ultimaActividad) {
        String parteNumerica = ultimaActividad.substring(2);
        int num = Integer.parseInt(parteNumerica);
        num++;
        return String.format("AC%02d", num);
    }

    private List<Actividad> pideActividades() throws Exception {
        return actividadDAO.listaActividades(sesion);
    }

    private void verEstadisticasActividad() {
        // Abrimos una sesión nueva
        sesion = sessionFactory.openSession();

        try {
            // Llamamos al método del DAO que ejecuta el procedimiento y muestra el JOptionPane
            // Usamos 'actividad.getIdActividad()' porque 'actividad' ya fue pasada al constructor por ControladorPrincipal
            actividadDAO.verEstadisticas(sesion, actividad.getIdActividad());

        } catch (Exception ex) {
            // Manejo de errores
            vMensajes.Mensaje(null, "error", "Error al calcular estadísticas: " + ex.getMessage());
            System.out.println("Error detalle: " + ex.getMessage());
            ex.printStackTrace();
        } finally {
            // Cerramos la sesión
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    private Actividad obtenerActividadSeleccionada() {
        int fila = vActividad.jTablaActividades.getSelectedRow();
        if (fila == -1) {
            vMensajes.Mensaje(null, "error", "No se ha seleccionado ninguna actividad");
            return null;
        }
        String idActividad = (String) vActividad.jTablaActividades.getValueAt(fila, 0);
        Session s = sessionFactory.openSession();
        try {
            return actividadDAO.idActividad(s, idActividad);
        } catch (Exception ex) {
            vMensajes.Mensaje(null, "error", "Error al buscar la actividad");
            return null;
        } finally {
            if (s != null && s.isOpen()) {
                s.close();
            }
        }
    }

    /**
     * Actualiza la tabla de actividades con todas las actividades
     * existentes en la base de datos.
     */
    void actualizarTablaActividades() {
        Session s = sessionFactory.openSession();
        try {
            List<Actividad> actividades = actividadDAO.listaActividades(s);
            GestionTablasActividad.vaciarTablaActividades();
            GestionTablasActividad.rellenarTablaActividades(new ArrayList<>(actividades));
        } catch (Exception ex) {
            vMensajes.Mensaje(null, "error", "Error en la petición de actividades");
        } finally {
            if (s != null && s.isOpen()) {
                s.close();
            }
        }
    }
    
    private void actualizarTablaActividadesPorMonitor(String codigoMonitor) {
        Session s = sessionFactory.openSession();
        try {
            Monitor m = monitorDAO.codMonitor(s, codigoMonitor);
            if (m == null) {
                vMensajes.Mensaje(vActividad, "error", "El monitor con el codigo " + codigoMonitor + " no existe");
            } else {
                List<Actividad> actividades = actividadDAO.actividadesMonitorResponsable(s, m);
                GestionTablasActividad.vaciarTablaActividades();
                GestionTablasActividad.rellenarTablaActividades(new ArrayList<>(actividades));
            }
        } catch (Exception ex) {
            vMensajes.Mensaje(null, "error", "Error en la petición de actividades");
        } finally {
            if (s != null && s.isOpen()) {
                s.close();
            }
        }
    }
}

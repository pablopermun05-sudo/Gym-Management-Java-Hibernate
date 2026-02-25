package Controlador;

import Modelo.Actividad;
import Modelo.Monitor;
import Modelo.MonitorDAO;
import Vista.VistaActividadesMonitor;
import Vista.VistaCRUDMonitor;
import Vista.VistaMensajes;
import Vista.VistaMonitor;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * ControladorMonitor
 * -----------------
 * Clase controladora encargada de gestionar las operaciones relacionadas
 * con los monitores dentro de la aplicación.
 * 
 * Actúa como intermediaria entre el modelo Monitor, su DAO y las vistas
 * asociadas, siguiendo el patrón MVC.
 * 
 * Implementa ActionListener para gestionar las acciones del usuario
 * desde la interfaz gráfica.
 * 
 * @author Pablo Pérez Muñoz
 */
public class ControladorMonitor implements ActionListener {

    private SessionFactory sessionFactory;
    private Session sesion;

    private final MonitorDAO monitorDAO;
    private Monitor monitor;

    private final VistaMonitor vMonitor;
    private final VistaCRUDMonitor vCRUDMonitor;
    private final VistaActividadesMonitor vActMonitor;
    private final VistaMensajes vMensajes;

    SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy");

    /**
     * Constructor de la clase ControladorMonitor.
     * 
     * Inicializa el DAO de monitores, las vistas necesarias y
     * configura la ventana CRUD como modal.
     * 
     * Además, inicializa y dibuja la tabla de monitores.
     * 
     * @param sessionFactory factoría de sesiones de Hibernate
     * @param vMonitor vista principal de gestión de monitores
     */
    public ControladorMonitor(SessionFactory sessionFactory, VistaMonitor vMonitor, VistaActividadesMonitor vActMonitor) {
        this.sessionFactory = sessionFactory;

        monitorDAO = new MonitorDAO();

        vMensajes = new VistaMensajes();

        this.vMonitor = vMonitor;
        this.vActMonitor = vActMonitor;
        
        vCRUDMonitor = new VistaCRUDMonitor();
        vCRUDMonitor.setLocationRelativeTo(null);
        vCRUDMonitor.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vCRUDMonitor.setResizable(false);
        vCRUDMonitor.CodigoInput.setEditable(false);

        addListeners();

        GestionTablasMonitor.inicializarTablaMonitores(vMonitor);
        GestionTablasMonitor.dibujarTablaMonitores(vMonitor);
    }

    private void addListeners() {
        vCRUDMonitor.BotonInsertaroActualizar.addActionListener(this);
        vCRUDMonitor.BotonCancelar.addActionListener(this);
        
        vMonitor.BotonNuevoMonitor.addActionListener(this);
        vMonitor.BotonBajaMonitor.addActionListener(this);
        vMonitor.BotonActualizarMonitor.addActionListener(this);
        
        vActMonitor.BotonBuscar.addActionListener(this);
    }

    // método auxiliar para validar todos los datos del Monitor
    private boolean validarDatos() {
        Date fechaActual = new Date();

        if (vCRUDMonitor.NombreInput.getText().isEmpty()) {
            vMensajes.Mensaje(vCRUDMonitor, "error", "El campo Nombre está vacío");
            return false;
        }

        if (vCRUDMonitor.DNIInput.getText().isEmpty()) {
            vMensajes.Mensaje(vCRUDMonitor, "error", "El campo DNI está vacío");
            return false;
        } else {
            String dni = vCRUDMonitor.DNIInput.getText();
            boolean dniOk = false;
            if (dni.length() == 9) {
                int j = 0;
                for (int i = 0; i < 8; i++) {
                    if (!Character.isDigit(dni.charAt(i))) {
                        j++;
                    }
                }
                if (j == 0) {
                    char letra = dni.charAt(8);
                    if (Character.isLetter(letra) && Character.isUpperCase(letra)) {
                        dniOk = true;
                    }
                }
            }
            if (!dniOk) {
                vMensajes.Mensaje(vCRUDMonitor, "error", "El campo DNI no tiene 8 dígitos y una letra mayúscula");
                return false;
            }
        }

        if (vCRUDMonitor.TelefonoInput.getText().isEmpty()) {
            vMensajes.Mensaje(vCRUDMonitor, "error", "El campo Teléfono está vacío");
            return false;
        } else {
            String telefono = vCRUDMonitor.TelefonoInput.getText();
            boolean telefonoOk = false;
            int j = 0;
            if (telefono.length() == 9) {
                for (int i = 0; i < telefono.length(); i++) {
                    if (!Character.isDigit(telefono.charAt(i))) {
                        j++;
                    }
                }
                if (j == 0) {
                    telefonoOk = true;
                }
            }
            if (!telefonoOk) {
                vMensajes.Mensaje(vCRUDMonitor, "error", "El campo Teléfono no tiene 9 dígitos");
                return false;
            }
        }

        if (vCRUDMonitor.CorreoInput.getText().isEmpty()) {
            vMensajes.Mensaje(vCRUDMonitor, "error", "El campo Correo está vacío");
            return false;
        } else {
            String correo = vCRUDMonitor.CorreoInput.getText();
            boolean correoOk = false;
            if (correo.contains("@")) {
                String[] partes = correo.split("@");
                if (partes.length == 2 && partes[0].length() > 2 && partes[1].length() > 2) {
                    correoOk = true;
                }
            }
            if (!correoOk) {
                vMensajes.Mensaje(vCRUDMonitor, "error", "El campo Correo no sigue el patrón xxx@xxx");
                return false;
            }
        }

        if (vCRUDMonitor.NickInput.getText().isEmpty()) {
            vMensajes.Mensaje(vCRUDMonitor, "error", "El campo Nick está vacío");
            return false;
        }

        Date fechaEntrada = vCRUDMonitor.FEntradaInput.getDate();
        if (fechaEntrada == null) {
            vMensajes.Mensaje(vCRUDMonitor, "error", "El campo Fecha de Entrada está vacío");
            return false;
        } else if (fechaActual.before(fechaEntrada)) {
            vMensajes.Mensaje(vCRUDMonitor, "error", "La fecha de entrada no puede ser posterior al día hoy");
            return false;
        }

        return true;
    }
    
    /**
     * Método que gestiona los eventos producidos por los botones
     * de la interfaz gráfica relacionados con los monitores.
     * 
     * Controla acciones como:
     * - Alta de un nuevo monitor
     * - Baja de un monitor existente
     * - Actualización de los datos de un monitor
     * - Inserción o modificación en la base de datos
     * - Cancelación de operaciones
     * 
     * @param e evento de acción generado por la vista
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        Transaction tr = null;

        switch (e.getActionCommand()) {
            case "Buscar Monitor":
                String dni = vActMonitor.dniInput.getText();
                if (dni.isEmpty()) {
                        vMensajes.Mensaje(vActMonitor, "error", "Introduce un dni");
                        break;
                    }

                    sesion = sessionFactory.openSession();
                    try {
                        // Obtener la actividad y validar existencia
                        Monitor m = monitorDAO.dniMonitor(sesion, dni);
                        if (m == null) {
                            throw new Exception("El monitor con el dni " + dni + " no existe.");
                        }

                        int nActividades = 0;
                        int nSociosInscritos = 0;
                        List<Actividad> actividades = new ArrayList<>(m.getActividadesResponsable());
                        for(Actividad a : actividades){
                            nSociosInscritos += a.getSocios().size();
                            nActividades++;
                        }

                        // Actualizar etiquetas de la VistaConsultaActividad
                        vActMonitor.nombre.setText(m.getNombre());
                        vActMonitor.nActividades.setText(String.valueOf(nActividades));
                        vActMonitor.nSocios.setText(String.valueOf(nSociosInscritos));

                    } catch (Exception ex) {
                        vMensajes.Mensaje(vActMonitor, "error", ex.getMessage());
                        // Limpiar campos en caso de error
                        vActMonitor.nombre.setText("");
                        vActMonitor.nActividades.setText("");
                        vActMonitor.nSocios.setText("");
                    } finally {
                        if (sesion != null && sesion.isOpen()) {
                            sesion.close();
                        }
                    }
                break;
            case "Nuevo Monitor":
                monitor = null;
                abrirCrearMonitor();
                break;
            case "Baja de Monitor":
                monitor = obtenerMonitorSeleccionado();
                if (monitor != null) {
                    eliminarMonitor();
                    actualizarTablaMonitores();
                }
                break;
            case "Actualización de Monitor":
                monitor = obtenerMonitorSeleccionado();
                if (monitor != null) {
                    abrirActualizarMonitor();
                }
                break;
            case "Insertar o Actualizar Monitor":
                int tipo = (monitor == null) ? 1 : 2;
                
                if (validarDatos()) {

                    Date fecha = vCRUDMonitor.FEntradaInput.getDate();

                    sesion = sessionFactory.openSession();
                    tr = sesion.beginTransaction();

                    try {
                        String fechaString = formatoFecha.format(fecha);

                        monitor = new Monitor(
                                vCRUDMonitor.CodigoInput.getText(),
                                vCRUDMonitor.NombreInput.getText(),
                                vCRUDMonitor.DNIInput.getText(),
                                vCRUDMonitor.TelefonoInput.getText(),
                                vCRUDMonitor.CorreoInput.getText(),
                                fechaString,
                                vCRUDMonitor.NickInput.getText()
                        );

                        switch (tipo) {
                            case 1: // Insertar
                                monitorDAO.insertaMonitor(sesion, monitor);
                                break;
                            case 2: // Actualizar
                                monitorDAO.actualizaMonitor(sesion, monitor);
                                break;
                        }

                        tr.commit();
                        actualizarTablaMonitores();

                    } catch (Exception ex) {
                        tr.rollback();
                        if (tipo == 1) {
                            vMensajes.Mensaje(vCRUDMonitor, "error", "Error en la inserción del monitor");
                        } else if (tipo == 2) {
                            vMensajes.Mensaje(vCRUDMonitor, "error", "Error en la actualización del monitor");
                        }
                    } finally {
                        if (sesion != null && sesion.isOpen()) {
                            sesion.close();
                        }
                        vCRUDMonitor.setVisible(false);
                    }
                }
                break;

            case "Cancelar":
                vCRUDMonitor.setVisible(false);
                break;
        }
    }

    private void abrirCrearMonitor() {
        // Limpiamos los campos
        vCRUDMonitor.CodigoInput.setText("");
        vCRUDMonitor.TelefonoInput.setText("");
        vCRUDMonitor.DNIInput.setText("");
        vCRUDMonitor.CorreoInput.setText("");
        vCRUDMonitor.NickInput.setText("");
        vCRUDMonitor.NombreInput.setText("");
        vCRUDMonitor.FEntradaInput.setDate(null);

        sesion = sessionFactory.openSession();
        try {
            String nuevoCodigo;
            if (pideMonitores().isEmpty()) {
                nuevoCodigo = "M001";
            } else {
                nuevoCodigo = siguienteMonitor(monitorDAO.ultimoMonitor(sesion));
            }
            vCRUDMonitor.CodigoInput.setText(nuevoCodigo);

        } catch (Exception ex) {
            vMensajes.Mensaje(vCRUDMonitor, "error", "Error al generar código de monitor");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        vCRUDMonitor.BotonInsertaroActualizar.setText("Insertar");
        vCRUDMonitor.setVisible(true);
    }

    private void abrirActualizarMonitor() {
        // Rellenamos los campos con los datos del monitor
        vCRUDMonitor.CodigoInput.setText(monitor.getCodMonitor());
        vCRUDMonitor.NombreInput.setText(monitor.getNombre());
        vCRUDMonitor.DNIInput.setText(monitor.getDni());
        vCRUDMonitor.TelefonoInput.setText(monitor.getTelefono());
        vCRUDMonitor.CorreoInput.setText(monitor.getCorreo());
        vCRUDMonitor.NickInput.setText(monitor.getNick());

        try {
            vCRUDMonitor.FEntradaInput.setDate(formatoFecha.parse(monitor.getFechaEntrada()));
        } catch (ParseException ex) {
            vMensajes.Mensaje(vCRUDMonitor, "error", "Error en la fecha de entrada");
        }

        vCRUDMonitor.BotonInsertaroActualizar.setText("Actualizar");
        vCRUDMonitor.setVisible(true);
    }

    private void eliminarMonitor() {
        int confirmar = JOptionPane.showConfirmDialog(vCRUDMonitor,
                "¿Seguro que quieres dar de baja al monitor " + monitor.getNombre() + "?",
                "Confirmación de baja", JOptionPane.YES_NO_OPTION);

        if (confirmar == JOptionPane.YES_OPTION) {
            sesion = this.sessionFactory.openSession();
            Transaction tr = sesion.beginTransaction();
            int p2;
            try {
                // Recuperar objeto persistente
                monitor = monitorDAO.codMonitor(sesion, monitor.getCodMonitor());

                if (monitor.getActividadesResponsable().isEmpty()) {
                    monitorDAO.bajaMonitor(sesion, monitor);
                    p2 = 1; // Éxito
                } else {
                    p2 = 2; // Tiene actividades
                }

                if (p2 == 1) {
                    tr.commit();
                } else {
                    tr.rollback(); // Si tiene actividades no hacemos commit
                }

                if (p2 == 2) {
                    vMensajes.Mensaje(null, "error", "No se puede dar de baja porque es responsable de alguna actividad");
                }

            } catch (Exception ex) {
                if (tr.getStatus().toString().equals("ACTIVE")) {
                    tr.rollback();
                }
                vMensajes.Mensaje(null, "error", "Error en la baja del monitor");
            } finally {
                if (sesion != null && sesion.isOpen()) {
                    sesion.close();
                }
            }
        }
    }

    /**
     * Generación segura de ID para Monitor. Usa String.format para evitar
     * errores si pasa de M099 a M100.
     */
    private String siguienteMonitor(String ultimoMonitor) {
        // Asume formato "M001". Quitamos la 'M'
        String parteNumerica = ultimoMonitor.substring(1);
        int num = Integer.parseInt(parteNumerica);
        num++;
        // Formatea con "M" + 3 dígitos (M001, M099, M100)
        return String.format("M%03d", num);
    }

    private List<Monitor> pideMonitores() throws Exception {
        return monitorDAO.listaMonitores(sesion);
    }
    
    private Monitor obtenerMonitorSeleccionado() {
        int fila = vMonitor.jTablaMonitores.getSelectedRow();
        if (fila == -1) {
            vMensajes.Mensaje(null, "error", "No se ha seleccionado ningún monitor");
            return null;
        }
        String codMonitor = (String) vMonitor.jTablaMonitores.getValueAt(fila, 0);
        Session s = sessionFactory.openSession();
        try {
            return monitorDAO.codMonitor(s, codMonitor);
        } catch (Exception ex) {
            vMensajes.Mensaje(null, "error", "Error al buscar al monitor");
            return null;
        } finally {
            if (s != null && s.isOpen()) {
                s.close();
            }
        }
    }

    void actualizarTablaMonitores() {
        Session s = sessionFactory.openSession();
        try {
            List<Monitor> monitores = monitorDAO.listaMonitores(s);
            GestionTablasMonitor.vaciarTablaMonitores();
            GestionTablasMonitor.rellenarTablaMonitores(new ArrayList<>(monitores));
        } catch (Exception ex) {
            vMensajes.Mensaje(null, "error", "Error en la petición de monitores");
        } finally {
            if (s != null && s.isOpen()) {
                s.close();
            }
        }
    }
}

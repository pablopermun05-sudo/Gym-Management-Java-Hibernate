package Controlador;

import Modelo.Actividad;
import Modelo.Socio;
import Modelo.SocioDAO;
import Vista.VistaCRUDSocio;
import Vista.VistaInscripcionesSocio;
import Vista.VistaMensajes;
import Vista.VistaSocio;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * ControladorSocio ---------------- Clase controladora encargada de gestionar
 * las operaciones relacionadas con la entidad Socio.
 *
 * Se encarga de coordinar la comunicación entre las vistas de gestión de socios
 * y la capa de acceso a datos, controlando las acciones de alta, baja,
 * actualización y consulta de socios.
 *
 * Implementa ActionListener para responder a los eventos generados por la
 * interfaz gráfica.
 *
 * @author Pablo Pérez Muñoz
 */
public class ControladorSocio implements ActionListener {

    private SessionFactory sessionFactory;
    private Session sesion;

    private final SocioDAO socioDAO;
    private Socio socio;

    private final VistaSocio vSocio;
    private final VistaCRUDSocio vCRUDSocio;
    private final VistaInscripcionesSocio vInsSocio;
    private final VistaMensajes vMensajes;

    // Atributos específicos de Socio
    Character[] categorias = {'A', 'B', 'C', 'D', 'E', 'F'};
    SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy");

    /**
     * Constructor de la clase ControladorSocio.
     *
     * Inicializa el controlador, crea las vistas necesarias, configura los
     * componentes gráficos y establece los listeners asociados a las acciones
     * del usuario.
     *
     * Además, inicializa y dibuja la tabla de socios.
     *
     * @param sessionFactory factoría de sesiones de Hibernate
     * @param vSocio vista principal de gestión de socios
     */
    public ControladorSocio(SessionFactory sessionFactory, VistaSocio vSocio, VistaInscripcionesSocio vInsSocio) {
        this.sessionFactory = sessionFactory;

        socioDAO = new SocioDAO();

        vMensajes = new VistaMensajes();

        this.vSocio = vSocio;
        this.vInsSocio = vInsSocio;

        vCRUDSocio = new VistaCRUDSocio();
        vCRUDSocio.setLocationRelativeTo(null);
        vCRUDSocio.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vCRUDSocio.setResizable(false);
        vCRUDSocio.NumeroInput.setEditable(false);

        // Rellenar el combo de categorías
        vCRUDSocio.CategoriaInput.removeAllItems();
        for (Character categoria : categorias) {
            vCRUDSocio.CategoriaInput.addItem(categoria);
        }

        addListeners();

        GestionTablasSocio.inicializarTablaSocios(vSocio);
        GestionTablasSocio.dibujarTablaSocios(vSocio);
        GestionTablasInscripcionesSocio.inicializarTablaInscripcionesSocio(vInsSocio);
        GestionTablasInscripcionesSocio.dibujarTablaInscripcionesSocio(vInsSocio);
    }

    private void addListeners() {
        vCRUDSocio.BotonInsertaroActualizar.addActionListener(this);
        vCRUDSocio.BotonCancelar.addActionListener(this);

        vSocio.BotonNuevoSocio.addActionListener(this);
        vSocio.BotonBajaSocio.addActionListener(this);
        vSocio.BotonActualizarSocio.addActionListener(this);

        vInsSocio.BotonBuscar.addActionListener(this);
    }

    // método auxiliar para validar todos los datos del Socio
    private boolean validarDatos() {
        Date fechaActual = new Date();

        if (vCRUDSocio.NombreInput.getText().isEmpty()) {
            vMensajes.Mensaje(vCRUDSocio, "error", "El campo Nombre está vacío");
            return false;
        }

        if (vCRUDSocio.DNIInput.getText().isEmpty()) {
            vMensajes.Mensaje(vCRUDSocio, "error", "El campo DNI está vacío");
            return false;
        } else {
            String dni = vCRUDSocio.DNIInput.getText();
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
                vMensajes.Mensaje(vCRUDSocio, "error", "El campo DNI no tiene 8 dígitos y una letra mayúscula");
                return false;
            }
        }

        if (vCRUDSocio.CategoriaInput.getSelectedIndex() == -1) {
            vMensajes.Mensaje(vCRUDSocio, "error", "El campo Categoría está vacío");
            return false;
        }

        if (vCRUDSocio.TelefonoInput.getText().isEmpty()) {
            vMensajes.Mensaje(vCRUDSocio, "error", "El campo Teléfono está vacío");
            return false;
        } else {
            String telefono = vCRUDSocio.TelefonoInput.getText();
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
                vMensajes.Mensaje(vCRUDSocio, "error", "El campo Teléfono no tiene 9 dígitos");
                return false;
            }
        }

        if (vCRUDSocio.CorreoInput.getText().isEmpty()) {
            vMensajes.Mensaje(vCRUDSocio, "error", "El campo Correo está vacío");
            return false;
        } else {
            String correo = vCRUDSocio.CorreoInput.getText();
            boolean correoOk = false;
            if (correo.contains("@")) {
                String[] partes = correo.split("@");
                if (partes.length == 2 && partes[0].length() > 2 && partes[1].length() > 2) {
                    correoOk = true;
                }
            }
            if (!correoOk) {
                vMensajes.Mensaje(vCRUDSocio, "error", "El campo Correo no sigue el patrón xxx@xxx");
                return false;
            }
        }

        Date fechaEntrada = vCRUDSocio.fEntradaInput.getDate();
        if (fechaEntrada == null) {
            vMensajes.Mensaje(vCRUDSocio, "error", "El campo Fecha de Entrada está vacío");
            return false;
        } else if (fechaActual.before(fechaEntrada)) {
            vMensajes.Mensaje(vCRUDSocio, "error", "La fecha de entrada no puede ser posterior al día hoy");
            return false;
        }

        Date fechaNac = vCRUDSocio.fNacInput.getDate();
        if (fechaNac == null) {
            vMensajes.Mensaje(vCRUDSocio, "error", "El campo Fecha de Nacimiento es necesario");
            return false;
        } else {
            int edad = fechaActual.getYear() - fechaNac.getYear();
            if (fechaActual.getMonth() < fechaNac.getMonth()
                    || (fechaActual.getMonth() == fechaNac.getMonth() && fechaActual.getDate() < fechaNac.getDate())) {
                edad--;
            }
            if (edad < 18) {
                vMensajes.Mensaje(vCRUDSocio, "error", "El Socio debe ser mayor de 18 años");
                return false;
            }
        }

        if (fechaEntrada.before(fechaNac)) {
            vMensajes.Mensaje(vCRUDSocio, "error", "La fecha de entrada es anterior a la fecha de nacimiento");
            return false;
        }

        return true;
    }

    /**
     * Gestiona los eventos producidos por los distintos botones relacionados
     * con la gestión de socios.
     *
     * Permite realizar las siguientes acciones: - Alta de un nuevo socio - Baja
     * de un socio existente - Actualización de los datos de un socio -
     * Inserción o modificación de un socio en la base de datos - Cancelación de
     * la operación actual
     *
     * Controla también la validación de los datos y la gestión de transacciones
     * con Hibernate.
     *
     * @param e evento de acción generado por la interfaz gráfica
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        Transaction tr = null;

        switch (e.getActionCommand()) {
            case "Buscar Socio":
                String id = vInsSocio.codigoInput.getText();
                if (id.isEmpty()) {
                    vMensajes.Mensaje(vInsSocio, "error", "Introduce un codigo");
                    break;
                }

                sesion = sessionFactory.openSession();
                try {
                    // Obtener la actividad y validar existencia
                    Socio s = socioDAO.numSocio(sesion, id);
                    if (s == null) {
                        throw new Exception("El socio con el codigo " + id + " no existe.");
                    }

                    List<Actividad> actividades = socioDAO.actividadesInscritasPorSocio(sesion, s);
                    actualizarTablaInscripcionesSocio(actividades);

                    String categoria = s.getCategoria().toString();
                    char c = categoria.charAt(0);
                    float costeMensual = 0;
                    float costeMensualDesc = 0;
                    for (Actividad a : actividades) {
                        costeMensual += a.getPrecioBaseMes();
                        
                        switch(c){
                                case 'A':
                                    costeMensualDesc += a.getPrecioBaseMes();
                                    break;
                                case 'B':
                                    costeMensualDesc += a.getPrecioBaseMes()-0.1*a.getPrecioBaseMes();
                                    break;
                                case 'C':
                                    costeMensualDesc += a.getPrecioBaseMes()-0.2*a.getPrecioBaseMes();
                                    break;
                                case 'D':
                                    costeMensualDesc += a.getPrecioBaseMes()-0.3*a.getPrecioBaseMes();
                                    break;
                                case 'E':
                                    costeMensualDesc += a.getPrecioBaseMes()-0.4*a.getPrecioBaseMes();
                                    break;
                        }
                    }

                    // Actualizar etiquetas de la VistaConsultaActividad
                    vInsSocio.nombre.setText(s.getNombre());
                    vInsSocio.categoria.setText(categoria);
                    vInsSocio.CosteMensualActividades.setText(String.valueOf(costeMensual));
                    vInsSocio.CosteMensualSocio.setText(String.valueOf(costeMensualDesc));

                } catch (Exception ex) {
                    vMensajes.Mensaje(vInsSocio, "error", ex.getMessage());
                    // Limpiar campos en caso de error
                    vInsSocio.nombre.setText("");
                    vInsSocio.categoria.setText("");
                    vInsSocio.CosteMensualActividades.setText("");
                    vInsSocio.CosteMensualSocio.setText("");
                } finally {
                    if (sesion != null && sesion.isOpen()) {
                        sesion.close();
                    }
                }

                break;
            case "Nuevo Socio":
                socio = null;
                abrirCrearSocio();
                break;
            case "Baja de Socio":
                socio = obtenerSocioSeleccionado();
                if (socio != null) {
                    eliminarSocio();
                    actualizarTablaSocios();
                }
                break;
            case "Actualización de Socio":
                socio = obtenerSocioSeleccionado();
                if (socio != null) {
                    abrirActualizarSocio();
                }
                break;
            case "Insertar o Actualizar Socio":
                int tipo = (socio == null) ? 1 : 2;
                if (validarDatos()) {

                    Date fechaEntrada = vCRUDSocio.fEntradaInput.getDate();
                    Date fechaNac = vCRUDSocio.fNacInput.getDate();

                    sesion = sessionFactory.openSession();
                    tr = sesion.beginTransaction();

                    try {
                        String fechaStringE = formatoFecha.format(fechaEntrada);
                        String fechaStringN = formatoFecha.format(fechaNac);

                        socio = new Socio(
                                vCRUDSocio.NumeroInput.getText(),
                                vCRUDSocio.NombreInput.getText(),
                                vCRUDSocio.DNIInput.getText(),
                                fechaStringN,
                                vCRUDSocio.TelefonoInput.getText(),
                                vCRUDSocio.CorreoInput.getText(),
                                fechaStringE,
                                (Character) vCRUDSocio.CategoriaInput.getSelectedItem()
                        );

                        switch (tipo) {
                            case 1:
                                socioDAO.insertaSocio(sesion, socio);
                                break;
                            case 2:
                                socioDAO.actualizaSocio(sesion, socio);
                                break;
                        }

                        tr.commit();
                        actualizarTablaSocios();

                    } catch (Exception ex) {
                        tr.rollback();
                        if (tipo == 1) {
                            vMensajes.Mensaje(vCRUDSocio, "error", "Error en la inserción del socio");
                        } else if (tipo == 2) {
                            vMensajes.Mensaje(vCRUDSocio, "error", "Error en la actualización del socio");
                        }
                    } finally {
                        if (sesion != null && sesion.isOpen()) {
                            sesion.close();
                        }
                        vCRUDSocio.setVisible(false);
                    }
                }
                break;

            case "Cancelar":
                vCRUDSocio.setVisible(false);
                break;
        }
    }

    private void abrirCrearSocio() {
        // Limpiar campos
        vCRUDSocio.NumeroInput.setText("");
        vCRUDSocio.TelefonoInput.setText("");
        vCRUDSocio.DNIInput.setText("");
        vCRUDSocio.CorreoInput.setText("");
        vCRUDSocio.CategoriaInput.setSelectedIndex(-1);
        vCRUDSocio.NombreInput.setText("");
        vCRUDSocio.fEntradaInput.setDate(null);
        vCRUDSocio.fNacInput.setDate(null);

        sesion = sessionFactory.openSession();
        try {
            String nuevoNum;
            if (pideSocios().isEmpty()) {
                nuevoNum = "S001";
            } else {
                nuevoNum = siguienteSocio(socioDAO.ultimoSocio(sesion));
            }
            vCRUDSocio.NumeroInput.setText(nuevoNum);

        } catch (Exception ex) {
            vMensajes.Mensaje(vCRUDSocio, "error", "Error al generar número de socio");
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

        vCRUDSocio.BotonInsertaroActualizar.setText("Insertar");
        vCRUDSocio.setVisible(true);
    }

    private void abrirActualizarSocio() {
        // Rellenar campos con datos del socio
        vCRUDSocio.NumeroInput.setText(socio.getNumeroSocio());
        vCRUDSocio.NombreInput.setText(socio.getNombre());
        vCRUDSocio.DNIInput.setText(socio.getDni());
        vCRUDSocio.TelefonoInput.setText(socio.getTelefono());
        vCRUDSocio.CorreoInput.setText(socio.getCorreo());
        vCRUDSocio.CategoriaInput.setSelectedItem(socio.getCategoria());

        try {
            vCRUDSocio.fEntradaInput.setDate(formatoFecha.parse(socio.getFechaEntrada()));
            vCRUDSocio.fNacInput.setDate(formatoFecha.parse(socio.getFechaNacimiento()));
        } catch (ParseException ex) {
            vMensajes.Mensaje(vCRUDSocio, "error", "Error al cargar las fechas");
        }

        vCRUDSocio.BotonInsertaroActualizar.setText("Actualizar");
        vCRUDSocio.setVisible(true);
    }

    private void eliminarSocio() {
        int confirmar = JOptionPane.showConfirmDialog(vCRUDSocio,
                "¿Seguro que quieres dar de baja al socio " + socio.getNombre() + "?",
                "Confirmación de baja", JOptionPane.YES_NO_OPTION);

        if (confirmar == JOptionPane.YES_OPTION) {
            sesion = this.sessionFactory.openSession();
            Transaction tr = sesion.beginTransaction();
            try {
                socioDAO.bajaSocio(sesion, socio);
                tr.commit();
            } catch (Exception ex) {
                tr.rollback();
                vMensajes.Mensaje(null, "error", "Error en la baja del socio: " + ex.getMessage());
            } finally {
                if (sesion != null && sesion.isOpen()) {
                    sesion.close();
                }
            }
        }
    }

    private String siguienteSocio(String ultimoSocio) {
        // Asumimos formato S001. Quitamos la 'S' inicial.
        String parteNumerica = ultimoSocio.substring(1);
        int num = Integer.parseInt(parteNumerica);
        num++;

        // Formateamos: "S" + numero rellenado con ceros a la izquierda hasta 3 cifras (o más si crece)
        return String.format("S%03d", num);
    }

    private List<Socio> pideSocios() throws Exception {
        return socioDAO.listaSocios(sesion);
    }

    private Socio obtenerSocioSeleccionado() {
        int fila = vSocio.jTablaSocios.getSelectedRow();
        if (fila == -1) {
            vMensajes.Mensaje(null, "error", "No se ha seleccionado ningún socio");
            return null;
        }
        String codSocio = (String) vSocio.jTablaSocios.getValueAt(fila, 0);
        Session s = sessionFactory.openSession();
        try {
            return socioDAO.numSocio(s, codSocio);
        } catch (Exception ex) {
            vMensajes.Mensaje(null, "error", "Error al buscar al socio");
            return null;
        } finally {
            if (s != null && s.isOpen()) {
                s.close();
            }
        }
    }

    /**
     * Actualiza el contenido de la tabla de socios.
     *
     * Obtiene la lista actualizada de socios desde la base de datos, vacía la
     * tabla existente y la rellena de nuevo con los datos actualizados.
     *
     * En caso de error durante la consulta, se muestra un mensaje informativo
     * al usuario.
     */
    void actualizarTablaSocios() {
        Session s = sessionFactory.openSession();
        try {
            List<Socio> socios = socioDAO.listaSocios(s);
            GestionTablasSocio.vaciarTablaSocios();
            GestionTablasSocio.rellenarTablaSocios(new ArrayList<>(socios));
        } catch (Exception ex) {
            vMensajes.Mensaje(null, "error", "Error en la petición de socios");
        } finally {
            if (s != null && s.isOpen()) {
                s.close();
            }
        }
    }

    void actualizarTablaInscripcionesSocio(List<Actividad> actividades) {
        Session s = sessionFactory.openSession();
        try {
            GestionTablasInscripcionesSocio.vaciarTablaInscripcionesSocio();
            GestionTablasInscripcionesSocio.rellenarTablaInscripcionesSocio(new ArrayList<>(actividades));
        } catch (Exception ex) {
            vMensajes.Mensaje(null, "error", "Error en la petición de actividades");
        } finally {
            if (s != null && s.isOpen()) {
                s.close();
            }
        }
    }
}

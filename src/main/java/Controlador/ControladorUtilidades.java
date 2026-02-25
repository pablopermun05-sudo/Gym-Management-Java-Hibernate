package Controlador;

import Modelo.Actividad;
import Modelo.ActividadDAO;
import Modelo.Socio;
import Modelo.SocioDAO;
import Vista.VistaInscripciones;
import Vista.VistaMensajes;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Set;
import javax.swing.DefaultListModel;
import javax.swing.JOptionPane;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * ControladorUtilidades
 * --------------------
 * Clase controladora encargada de gestionar las utilidades relacionadas
 * con las inscripciones de socios en actividades.
 * 
 * Permite mostrar las actividades en las que un socio está inscrito
 * y aquellas en las que no lo está, gestionando las altas y bajas
 * mediante una interfaz gráfica basada en listas.
 * 
 * Actúa como intermediario entre la vista de inscripciones y la
 * capa de acceso a datos, utilizando Hibernate para la persistencia.
 * 
 * Implementa ActionListener para gestionar los eventos de la interfaz.
 * 
 * @author Pablo Pérez Muñoz
 */
public class ControladorUtilidades implements ActionListener {

    private final SessionFactory sessionFactory;
    private final VistaInscripciones vInscripciones;
    private final VistaMensajes vMensajes;

    // Modelos para gestionar los datos visuales de las dos listas (JList)
    private DefaultListModel<Actividad> modeloInscritas;
    private DefaultListModel<Actividad> modeloNoInscritas;

    /**
     * Constructor de la clase ControladorUtilidades.
     * 
     * Inicializa el controlador de inscripciones, configura los modelos
     * de datos de las listas visuales y asocia los listeners necesarios
     * para gestionar las acciones del usuario.
     * 
     * @param sessionFactory factoría de sesiones de Hibernate
     * @param vInscripciones vista encargada de la gestión de inscripciones
     */
    public ControladorUtilidades(SessionFactory sessionFactory, VistaInscripciones vInscripciones) {
        this.sessionFactory = sessionFactory;
        this.vInscripciones = vInscripciones;
        
        vMensajes = new VistaMensajes();

        // Inicializamos los modelos de datos vacíos
        modeloInscritas = new DefaultListModel<>();
        modeloNoInscritas = new DefaultListModel<>();

        // Conectamos esos modelos a las listas visuales de la ventana
        this.vInscripciones.listaActividadesInscritas.setModel(modeloInscritas);
        this.vInscripciones.listaActividadesNoInscritas.setModel(modeloNoInscritas);

        addListeners();
    }

    private void addListeners() {
        vInscripciones.BotonAlta.addActionListener(this);
        vInscripciones.BotonBaja.addActionListener(this);
        vInscripciones.BotonCerrar.addActionListener(this);

        // Listener especial para el Desplegable de Socios
        // Cuando el usuario cambia de socio, recargamos las listas automáticamente
        vInscripciones.sociosInput.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarListas();
            }
        });
    }

    /**
     * Gestiona los eventos producidos por los botones de la vista
     * de inscripciones.
     * 
     * Permite:
     * - Dar de alta a un socio en una actividad
     * - Dar de baja a un socio de una actividad
     * - Cerrar la ventana de inscripciones
     * 
     * @param e evento de acción generado por la interfaz gráfica
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "Dar de Alta":
                moverActividad(true); // true = Mover de Derecha a Izquierda (Inscribir)
                break;
            case "Dar de Baja":
                moverActividad(false); // false = Mover de Izquierda a Derecha (Borrar)
                break;
            case "Cerrar":
                vInscripciones.dispose();
                break;
        }
    }

    private void cargarSocios() {
        // Borramos lo que hubiera antes para no duplicar
        vInscripciones.sociosInput.removeAllItems();

        Session sesion = sessionFactory.openSession();
        try {
            List<Socio> socios = new SocioDAO().listaSocios(sesion);

            // Añadimos cada objeto Socio al desplegable
            for (Socio s : socios) {
                vInscripciones.sociosInput.addItem(s);
            }
        } catch (Exception ex) {
            System.out.println("Error al cargar socios: " + ex.getMessage());
        } finally {
            sesion.close();
        }
    }

    private void cargarListas() {
        // Limpiamos las listas visuales
        modeloInscritas.clear();
        modeloNoInscritas.clear();

        // Obtenemos qué socio está seleccionado en el desplegable
        Socio socioSeleccionado = (Socio) vInscripciones.sociosInput.getSelectedItem();

        // Si no hay socio seleccionado (ej: lista vacía), no hacemos nada
        if (socioSeleccionado == null) {
            return;
        }

        Session sesion = sessionFactory.openSession();
        try {
            // Recuperamos al socio CON sus actividades
            Socio socioCompleto = new SocioDAO().numSocio(sesion, socioSeleccionado.getNumeroSocio());

            // Obtenemos el conjunto de actividades en las que YA está apuntado
            Set<Actividad> misActividades = socioCompleto.getActividades();

            // Recuperamos TODAS las actividades que existen en el gimnasio
            List<Actividad> todasLasActividades = new ActividadDAO().listaActividades(sesion);

            // Clasificación: ¿Dónde va cada actividad?
            for (Actividad a : todasLasActividades) {
                if (contieneActividad(misActividades, a)) {
                    // Si ya la tiene --> A la lista de INSCRITAS (Izquierda)
                    modeloInscritas.addElement(a);
                } else {
                    // Si no la tiene --> A la lista de NO INSCRITAS (Derecha)
                    modeloNoInscritas.addElement(a);
                }
            }
        } catch (Exception ex) {
            System.out.println("Error al cargar listas: " + ex.getMessage());
            ex.printStackTrace();
        } finally {
            sesion.close();
        }
    }

    // Método auxiliar para comparar actividades por ID (evita problemas de referencias de objetos)
    private boolean contieneActividad(Set<Actividad> set, Actividad a) {
        for (Actividad act : set) {
            if (act.getIdActividad().equals(a.getIdActividad())) {
                return true;
            }
        }
        return false;
    }

    // Mover Actividad (Alta o Baja)
    private void moverActividad(boolean esAlta) {
        Actividad actividadSeleccionada = null;

        // Averiguar qué actividad ha seleccionado el usuario
        if (esAlta) {
            // Si es ALTA, cogemos de la lista de la DERECHA (No Inscritas)
            actividadSeleccionada = (Actividad) vInscripciones.listaActividadesNoInscritas.getSelectedValue();
        } else {
            // Si es BAJA, cogemos de la lista de la IZQUIERDA (Inscritas)
            actividadSeleccionada = (Actividad) vInscripciones.listaActividadesInscritas.getSelectedValue();
        }

        if (actividadSeleccionada == null) {
            vMensajes.Mensaje(null, "error", "Por favor, selecciona una actividad de la lista correspondiente.");
            return;
        } else if(esAlta) {
            JOptionPane.showMessageDialog(vInscripciones, "La actividad " + actividadSeleccionada.getNombre() + " ha sido dada de alta");
        } else {
            JOptionPane.showMessageDialog(vInscripciones, "La actividad " + actividadSeleccionada.getNombre() + " ha sido dada de baja");
        }

        Socio socioSeleccionado = (Socio) vInscripciones.sociosInput.getSelectedItem();

        Session sesion = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = sesion.beginTransaction();

            // Usamos merge para asegurar que los objetos están conectados a esta sesión
            Socio s = (Socio) sesion.merge(socioSeleccionado);
            Actividad a = (Actividad) sesion.merge(actividadSeleccionada);

            SocioDAO dao = new SocioDAO();

            if (esAlta) {
                // Llamamos al método de INSCRIBIR
                dao.inscribirSocio(sesion, s, a);
            } else {
                // Llamamos al método de DESINSCRIBIR
                dao.desinscribirSocio(sesion, s, a);
            }

            tx.commit();

            // Recargamos las listas para ver el cambio visualmente
            cargarListas();

        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            JOptionPane.showMessageDialog(vInscripciones, "Error al guardar cambios: " + e.getMessage());
        } finally {
            sesion.close();
        }
    }
    
    /**
     * Muestra la ventana de gestión de inscripciones.
     * 
     * Carga previamente el listado de socios disponible,
     * centra la ventana en pantalla y la hace visible
     * para el usuario.
     */
    void inscripciones() {
        cargarSocios();
        vInscripciones.setLocationRelativeTo(null);
        vInscripciones.setVisible(true);
    }
}

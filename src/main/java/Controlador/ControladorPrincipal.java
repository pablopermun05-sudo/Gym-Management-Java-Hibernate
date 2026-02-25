package Controlador;

import Vista.VistaActividad;
import Vista.VistaActividadesMonitor;
import Vista.VistaInicio;
import Vista.VistaInscripciones;
import Vista.VistaInscripcionesSocio;
import Vista.VistaMensajes;
import Vista.VistaMonitor;
import Vista.VistaPrincipal;
import Vista.VistaSocio;
import java.awt.CardLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import org.hibernate.SessionFactory;

/**
 * ControladorPrincipal
 * -------------------
 * Clase principal del controlador de la aplicación.
 * 
 * Se encarga de inicializar las vistas principales y sus controladores
 * asociados, así como de gestionar la navegación entre las distintas
 * secciones de la aplicación mediante un CardLayout.
 * 
 * Implementa ActionListener para responder a las acciones del menú
 * principal de la aplicación.
 * 
 * @author Pablo Pérez Muñoz
 */
public class ControladorPrincipal implements ActionListener {
    
    ControladorSocio cSocio;
    ControladorMonitor cMonitor;
    ControladorActividad cActividad;
    ControladorUtilidades cUtilidades;

    private final VistaMensajes vMensajes;
    private final VistaPrincipal vPrincipal;
    private final VistaInicio vInicio;
    private final VistaMonitor vMonitor;
    private final VistaSocio vSocio;
    private final VistaActividad vActividad;
    private final VistaInscripciones vInscripciones;
    private final VistaActividadesMonitor vActMonitor;
    private final VistaInscripcionesSocio vInsSocio;

     /**
     * Constructor de la clase ControladorPrincipal.
     * 
     * Inicializa todas las vistas principales de la aplicación,
     * crea los controladores correspondientes y configura la
     * ventana principal.
     * 
     * También establece el panel inicial visible al usuario.
     * 
     * @param sessionFactory factoría de sesiones de Hibernate
     */
    public ControladorPrincipal(SessionFactory sessionFactory) {

        vMensajes = new VistaMensajes();
        vPrincipal = new VistaPrincipal();
        vInicio = new VistaInicio();
        vMonitor = new VistaMonitor();
        vSocio = new VistaSocio();
        vActividad = new VistaActividad();
        vInscripciones = new VistaInscripciones(vPrincipal, true);
        vActMonitor = new VistaActividadesMonitor();
        vInsSocio = new VistaInscripcionesSocio();
        
        cSocio = new ControladorSocio(sessionFactory, vSocio, vInsSocio);
        cMonitor = new ControladorMonitor(sessionFactory, vMonitor, vActMonitor);
        cActividad = new ControladorActividad(sessionFactory, vActividad);
        cUtilidades = new ControladorUtilidades(sessionFactory, vInscripciones);

        addListeners();

        vPrincipal.setBounds(400, 300, 1200, 600);
        vPrincipal.getContentPane().setLayout(new CardLayout());
        vPrincipal.setLocationRelativeTo(null);

        vPrincipal.add(vInicio, "Inicio");
        vPrincipal.add(vMonitor, "Monitor");
        vPrincipal.add(vSocio, "Socio");
        vPrincipal.add(vActividad, "Actividad");

        muestraPanel("Inicio");
        vPrincipal.setVisible(true);
    }

    private void addListeners() {
        vPrincipal.pag_principal.addActionListener(this);
        vPrincipal.mon.addActionListener(this);
        vPrincipal.soc.addActionListener(this);
        vPrincipal.act.addActionListener(this);
        vPrincipal.ins.addActionListener(this);
        vPrincipal.sal.addActionListener(this);
        vPrincipal.infoActividadesMonitor.addActionListener(this);
        vPrincipal.infoInscripcionesSocio.addActionListener(this);
    }

    /**
     * Método que gestiona los eventos producidos por los botones
     * del menú principal de la aplicación.
     * 
     * Permite:
     * - Navegar entre los distintos paneles (Inicio, Monitor, Socio, Actividad)
     * - Acceder a la gestión de inscripciones
     * - Salir de la aplicación de forma controlada
     * 
     * @param e evento de acción generado por la interfaz gráfica
     */
    @Override
    public void actionPerformed(ActionEvent e) {

        switch (e.getActionCommand()) {
            case "Volver a la pag principal":
                muestraPanel("Inicio");
                break;
            case "Gestion de Monitores":
                muestraPanel("Monitor");
                cMonitor.actualizarTablaMonitores();
                break;
            case "Gestion de Socios":
                muestraPanel("Socio");
                cSocio.actualizarTablaSocios();
                break;
            case "Gestion de Actividades":
                muestraPanel("Actividad");
                cActividad.actualizarTablaActividades();
                break;
            case "Inscripciones":
                cUtilidades.inscripciones();
                break;
            case "InformacionActMon":
                vActMonitor.setLocationRelativeTo(vPrincipal);
                vActMonitor.setVisible(true);
                break;
                
            case "InformacionInsSoc":
                vInsSocio.setLocationRelativeTo(vPrincipal);
                vInsSocio.setVisible(true);
                break;
            case "Salir":
                vMensajes.Mensaje(null, "info", "Salida correcta de la aplicación");
                vPrincipal.dispose();
                System.exit(0);
                break;
        }
    }

    private void muestraPanel(String panel) {
        switch (panel) {
            case "Inicio":
                vInicio.setVisible(true);
                vMonitor.setVisible(false);
                vSocio.setVisible(false);
                vActividad.setVisible(false);
                break;

            case "Monitor":
                vInicio.setVisible(false);
                vMonitor.setVisible(true);
                vSocio.setVisible(false);
                vActividad.setVisible(false);
                break;

            case "Socio":
                vInicio.setVisible(false);
                vMonitor.setVisible(false);
                vSocio.setVisible(true);
                vActividad.setVisible(false);
                break;

            case "Actividad":
                vInicio.setVisible(false);
                vMonitor.setVisible(false);
                vSocio.setVisible(false);
                vActividad.setVisible(true);
                break;
        }
    }
}

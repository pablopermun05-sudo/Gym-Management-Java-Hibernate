package Controlador; // El paquete al que pertenece esta clase (organización del proyecto)

import Config.HibernateUtil;          // Clase que contiene la configuración de Hibernate (crear SessionFactory)
import Vista.VistaConexion;           // Vista gráfica para introducir usuario y contraseña
import Vista.VistaMensajeTexto;
import java.awt.event.ActionEvent;    // Clase para representar un evento de acción (ej: clic en botón)
import java.awt.event.ActionListener; // Interfaz que se implementa para manejar eventos de acción
import org.hibernate.SessionFactory;  // Clase de Hibernate para gestionar las conexiones (fábrica de sesiones)

/**
 * ControladorConexion
 * ------------------
 * Clase controladora encargada de gestionar el proceso de conexión
 * a la base de datos mediante Hibernate a través de una interfaz gráfica.
 * 
 * Implementa ActionListener para responder a las acciones del usuario
 * (botones de entrar y cancelar).
 * 
 * Se encarga de:
 * - Recoger las credenciales introducidas por el usuario
 * - Intentar establecer la conexión con Hibernate
 * - Lanzar el controlador principal si la conexión es correcta
 * - Finalizar la aplicación si el usuario cancela
 * 
 * @author Pablo Pérez Muñoz
 */
public class ControladorConexion implements ActionListener {

    // Atributo que almacenará la fábrica de sesiones de Hibernate
    private SessionFactory sessionFactory = null;

    // Vista de la ventana de conexión (login)
    private final VistaConexion vConexion;
    // Vista para mostrar mensajes de alerta, error o información
    private final VistaMensajeTexto vMensaje;

    // Variables estáticas para almacenar las credenciales introducidas por el usuario
    public static String user;
    public static String pass;

    /**
     * Constructor de la clase ControladorConexion.
     * 
     * Inicializa las vistas necesarias y muestra la ventana
     * de conexión al usuario.
     */
    public ControladorConexion() {
        vConexion = new VistaConexion();  // Se crea la vista de conexión (login)
        vMensaje = new VistaMensajeTexto();  // Se crea la vista de mensajes

        addListeners();                   // Se añaden los listeners a los botones

        vConexion.pack();
        vConexion.setLocationRelativeTo(null); // Centra la ventana en la pantalla
        vConexion.setResizable(false);
        vConexion.setVisible(true);            // Hace visible la ventana
    }

    // Método privado que registra este controlador como oyente de los botones
    private void addListeners() {
        vConexion.BotonEntrar.addActionListener(this);   // El botón "BotonEntrar" será escuchado por este controlador
        vConexion.BotonCancelar.addActionListener(this); // El botón "BotonCancelar" también será escuchado
    }

    /**
     * Método que gestiona los eventos producidos por la interfaz gráfica,
     * como la pulsación de los botones "Entrar" y "Cancelar".
     * 
     * @param e evento de acción generado por la vista
     */
    @Override
    public void actionPerformed(ActionEvent e) {

        // Dependiendo del comando del evento (texto asociado al botón) se decide qué hacer
        switch (e.getActionCommand()) {

            // Caso cuando se pulsa el botón "BotonEntrar"
            case "Entrar": {
                // Se recoge el usuario introducido en la vista
                user = vConexion.textoUsuario.getText().trim();
                // Se recoge la contraseña introducida y se convierte a String
                pass = new String(vConexion.textoPassword.getPassword());
                // Se intenta establecer la conexión con la base de datos
                try {
                    sessionFactory = conectarBD(user, pass);
                    // Si la conexión no se estableció correctamente
                    if (sessionFactory == null || sessionFactory.isClosed()) {
                        vMensaje.Mensaje(null, "Error al introducir las crendenciales", null, "error");
                    } else {
                        // Si la conexión fue correcta, se muestra mensaje informativo
                        vMensaje.Mensaje(null, "Conexión correcta con Hibernate \nVa a acceder a la aplicación", null, "info");
                        // Se cierra la ventana de conexión
                        vConexion.dispose();
                        // Se crea el controlador principal
                        new ControladorPrincipal(sessionFactory);
                    }
                } catch (Exception ex) {
                    HibernateUtil.close();
                    vMensaje.Mensaje(vConexion, "No se pudo conectar con la base d edatos. \nDetalle. " + ex.getMessage(), null, "error");
                }
            }

            break;
            // Caso cuando se pulsa el botón "BotonCancelar"
            case "Cancelar": {
                // Se muestra mensaje de salida
                vMensaje.Mensaje(vConexion, "Salida correcta de la aplicacion", null, "info");
                // Se cierra la ventana de conexión
                vConexion.dispose();
                // Se cierra completamente la aplicación
                System.exit(0);
            }

        }
    }

    /**
     * Intenta establecer la conexión con la base de datos utilizando
     * Hibernate y las credenciales proporcionadas.
     * 
     * @param user nombre de usuario de la base de datos
     * @param pass contraseña del usuario
     * @return SessionFactory creada si la conexión es correcta,
     *         o null si ocurre algún error
     */
    public SessionFactory conectarBD(String user, String pass) {
        return HibernateUtil.buildSessionFactory(user, pass);
    }

}

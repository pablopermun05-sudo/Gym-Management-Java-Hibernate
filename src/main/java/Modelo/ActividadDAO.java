package Modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.hibernate.Session;
import org.hibernate.query.Query;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import javax.swing.JOptionPane;

/**
 * ActividadDAO
 * ------------
 * Clase DAO encargada del acceso a datos relacionado con la entidad Actividad.
 * 
 * Proporciona métodos para realizar operaciones CRUD, consultas específicas,
 * obtención de estadísticas mediante procedimientos almacenados y gestión
 * de relaciones entre actividades, socios y monitores.
 * 
 * Utiliza Hibernate para la persistencia y la gestión de sesiones.
 * 
 * @author Pablo Pérez Muñoz
 */
public class ActividadDAO {

    /**
     * Constructor por defecto de ActividadDAO.
     */
    public ActividadDAO() {
    }

    /**
     * Obtiene la lista de socios inscritos en una actividad concreta.
     * 
     * @param sesion sesión activa de Hibernate
     * @param idActividad identificador de la actividad
     * @return lista de socios inscritos en la actividad
     * @throws Exception si ocurre un error durante la consulta
     */
    public ArrayList<Socio> sociosInscritosEnActividad(Session sesion, String idActividad) throws Exception {
        try {
            // Buscar la actividad
            Actividad actividad = idActividad(sesion, idActividad);

            if (actividad == null) {
                throw new Exception("Actividad no encontrada");
            }

            // Como tenemos una relación ManyToMany, los socios están en la colección
            Set<Socio> sociosSet = actividad.getSocios();

            if (sociosSet == null) {
                return new ArrayList<>(); // Devolvemos la lista vacía si no hay socios
            }

            // Convertir Set a ArrayList
            return new ArrayList<>(sociosSet);

        } catch (Exception ex) {
            throw new Exception("Error al obtener socios inscritos: " + ex.getMessage());
        }
    }

    /**
     * Muestra las estadísticas de una actividad mediante un procedimiento almacenado.
     * 
     * Recupera datos como número de socios inscritos, edad media,
     * categoría más frecuente e ingresos mensuales, y los muestra
     * en una ventana informativa.
     * 
     * @param session sesión activa de Hibernate
     * @param idActividad identificador de la actividad
     * @throws Exception si ocurre un error durante la ejecución
     */
    public void verEstadisticas(Session session, String idActividad) throws Exception {
        // Creamos la query para el procedimiento almacenado
        StoredProcedureQuery query = session.createStoredProcedureQuery("EstadisticasActividad");

        // Registramos los parámetros (1 de entrada y 4 de salida)
        query.registerStoredProcedureParameter("p_idActividad", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("p_numSocios", Integer.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("p_edadMedia", Double.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("p_catFrecuente", Character.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("p_ingresos", Double.class, ParameterMode.OUT);

        // Pasamos el valor de entrada (el código de la actividad seleccionada)
        query.setParameter("p_idActividad", idActividad);

        query.execute();

        // Leemos los resultados
        Integer numSocios = (Integer) query.getOutputParameterValue("p_numSocios");
        Double edadMedia = (Double) query.getOutputParameterValue("p_edadMedia");
        Character catFrecuente = (Character) query.getOutputParameterValue("p_catFrecuente");
        Double ingresos = (Double) query.getOutputParameterValue("p_ingresos");

        // Preparamos el mensaje para la ventana
        String categoriaTexto = (catFrecuente != null) ? catFrecuente.toString() : "Ninguna";

        String mensaje = String.format("""
                     ESTADÍSTICAS DE LA ACTIVIDAD: %s
                     --------------------------------------------------
                     Socios inscritos:     %d
                     Edad media:           %.0f años
                     Categoría frecuente:  %s
                     Ingresos mensuales:   %.2f €
                     """,
                idActividad, numSocios, edadMedia, categoriaTexto, ingresos);

        // Mostramos la ventana modal
        JOptionPane.showMessageDialog(null, mensaje, "Estadísticas", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Inserta una nueva actividad en la base de datos.
     * 
     * @param sesion sesión activa de Hibernate
     * @param actividad actividad a insertar
     * @throws Exception si ocurre un error durante la inserción
     */
    public void insertaActividad(Session sesion, Actividad actividad) throws Exception {
        sesion.persist(actividad);
    }

    /**
     * Actualiza una actividad existente en la base de datos.
     * 
     * @param sesion sesión activa de Hibernate
     * @param actividad actividad a actualizar
     * @throws Exception si ocurre un error durante la actualización
     */
    public void actualizaActividad(Session sesion, Actividad actividad) throws Exception {
        sesion.merge(actividad);
    }

    /**
     * Elimina una actividad de la base de datos.
     * 
     * @param sesion sesión activa de Hibernate
     * @param actividad actividad a eliminar
     * @throws Exception si ocurre un error durante la eliminación
     */
    public void eliminaActividad(Session sesion, Actividad actividad) throws Exception {
        sesion.remove(actividad);
    }

    /**
     * Obtiene una actividad a partir de su identificador.
     * 
     * @param sesion sesión activa de Hibernate
     * @param idAct identificador de la actividad
     * @return actividad encontrada o null si no existe
     * @throws Exception si ocurre un error durante la búsqueda
     */
    public Actividad idActividad(Session sesion, String idAct) throws Exception {
        return sesion.get(Actividad.class, idAct);
    }

    /**
     * Obtiene las actividades que se imparten en un día concreto.
     * 
     * @param sesion sesión activa de Hibernate
     * @param dia día de la semana
     * @return lista de actividades del día indicado
     * @throws Exception si ocurre un error durante la consulta
     */
    public ArrayList<Actividad> diaActividad(Session sesion, String dia) throws Exception {
        Query consulta = sesion.createQuery("FROM Actividad a WHERE a.dia = :dia", Actividad.class);
        consulta.setParameter("dia", dia);
        return (ArrayList<Actividad>) consulta.getResultList(); 
    }

    /**
     * Busca una actividad por su nombre.
     * 
     * @param sesion sesión activa de Hibernate
     * @param nombre nombre de la actividad
     * @return actividad encontrada o null si no existe
     * @throws Exception si ocurre un error durante la búsqueda
     */
    public Actividad nombreActividad(Session sesion, String nombre) throws Exception {
        try {
            Query consulta = sesion.createQuery("FROM Actividad a WHERE a.nombre = :nombre", Actividad.class);
            consulta.setParameter("nombre", nombre);
            return (Actividad) consulta.uniqueResult(); // Cambiado de getSingleResult() a uniqueResult()
        } catch (Exception ex) {
            // Si no se encuentra la actividad, uniqueResult() retorna null en lugar de lanzar excepción
            return null;
        }
    }

    /**
     * Obtiene el listado completo de actividades registradas.
     * 
     * @param sesion sesión activa de Hibernate
     * @return lista de todas las actividades
     * @throws Exception si ocurre un error durante la consulta
     */
    public List<Actividad> listaActividades(Session sesion) throws Exception {
        Query consulta = sesion.createNamedQuery("Actividad.findAll", Actividad.class);
        return ((ArrayList<Actividad>) consulta.getResultList());
    }

    /**
     * Obtiene las actividades de las que un monitor es responsable.
     * 
     * @param sesion sesión activa de Hibernate
     * @param m monitor responsable
     * @return lista de actividades del monitor
     * @throws Exception si ocurre un error durante la consulta
     */
    public List<Actividad> actividadesMonitorResponsable(Session sesion, Monitor m) throws Exception {
        // Verificamos si es null para evitar errores
        if (m.getActividadesResponsable() == null) {
            return new ArrayList<>();
        }
        // Creamos un ArrayList nuevo pasando la colección dentro del paréntesis
        return new ArrayList<>(m.getActividadesResponsable());
    }

    /**
     * Obtiene el identificador de la última actividad registrada.
     * 
     * @param sesion sesión activa de Hibernate
     * @return identificador de la última actividad
     * @throws Exception si ocurre un error durante la consulta
     */
    public String ultimaActividad(Session sesion) throws Exception {
        Query consulta = sesion.createNativeQuery("SELECT MAX(a.idActividad) FROM ACTIVIDAD a");
        Object result = consulta.getSingleResult();
        return result != null ? result.toString() : "ACT000"; // Manejar el caso de cuando no hay actividades
    }
/*
    public void intercambiarHorasPorId(Session sesion, String id1, String id2) throws Exception {
        Transaction tr = null;
        try {
            tr = sesion.beginTransaction();

            // Buscar actividades por ID
            Actividad a1 = idActividad(sesion, id1);
            Actividad a2 = idActividad(sesion, id2);

            // Validar que se encontraron ambas actividades
            if (a1 == null && a2 == null) {
                throw new Exception("No se encontraron las actividades: " + id1 + " y " + id2);
            } else if (a1 == null) {
                throw new Exception("No se encontró la actividad: " + id1);
            } else if (a2 == null) {
                throw new Exception("No se encontró la actividad: " + id2);
            }

            // Intercambiar horas
            int horaTemp = a1.getHora();
            a1.setHora(a2.getHora());
            a2.setHora(horaTemp);

            sesion.merge(a1);
            sesion.merge(a2);

            tr.commit();

        } catch (Exception ex) {
            if (tr != null) {
                tr.rollback();
            }
            throw new Exception("Error intercambiando horas: " + ex.getMessage(), ex);
        }
    }*/
}
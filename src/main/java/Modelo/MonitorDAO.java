package Modelo;

import java.util.ArrayList;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;

/**
 * MonitorDAO
 * -----------
 * Clase DAO encargada del acceso a datos relacionado con la entidad Monitor.
 * 
 * Proporciona métodos para insertar, actualizar, eliminar, buscar
 * y listar monitores en la base de datos usando Hibernate.
 * 
 * @author Pablo Pérez Muñoz
 */
public class MonitorDAO {
    
    /**
     * Constructor por defecto de MonitorDAO.
     */
    public MonitorDAO(){}

    /**
     * Inserta un nuevo monitor en la base de datos.
     * 
     * @param sesion sesión activa de Hibernate
     * @param monitor monitor a insertar
     * @throws Exception si ocurre un error durante la inserción
     */
    public void insertaMonitor(Session sesion, Monitor monitor) throws Exception{
        sesion.persist(monitor);
    }
    
    /**
     * Actualiza un monitor existente en la base de datos.
     * 
     * @param sesion sesión activa de Hibernate
     * @param monitor monitor a actualizar
     * @throws Exception si ocurre un error durante la actualización
     */
    public void actualizaMonitor(Session sesion, Monitor monitor) throws Exception{
        sesion.merge(monitor);
    }

    /**
     * Elimina un monitor de la base de datos.
     * 
     * @param sesion sesión activa de Hibernate
     * @param monitor monitor a eliminar
     * @throws Exception si ocurre un error durante la eliminación
     */
    public void bajaMonitor(Session sesion, Monitor monitor) throws Exception {
        sesion.remove(monitor);
    }

    /**
     * Obtiene un monitor por su código identificador.
     * 
     * @param sesion sesión activa de Hibernate
     * @param cod código del monitor
     * @return monitor encontrado o null si no existe
     * @throws Exception si ocurre un error durante la búsqueda
     */
    public Monitor codMonitor(Session sesion, String cod) throws Exception{
        return sesion.get(Monitor.class, cod);
    }
    
    public Monitor dniMonitor(Session sesion, String dni) throws Exception{
        Query consulta = sesion.createQuery("FROM Monitor m WHERE m.dni = :dni",Monitor.class).setParameter("dni", dni);
        return ((Monitor) consulta.getSingleResult());
    }

    /**
     * Devuelve la lista completa de monitores registrados.
     * 
     * @param sesion sesión activa de Hibernate
     * @return lista de monitores
     * @throws Exception si ocurre un error durante la consulta
     */
    public List<Monitor> listaMonitores(Session sesion) throws Exception{
        Query consulta = sesion.createNamedQuery("Monitor.findAll",Monitor.class);
        return ((ArrayList<Monitor>) consulta.getResultList());
    }

    /**
     * Obtiene el código del último monitor registrado.
     * 
     * @param sesion sesión activa de Hibernate
     * @return código del último monitor
     * @throws Exception si ocurre un error durante la consulta
     */
    public String ultimoMonitor(Session sesion) throws Exception {
        Query consulta = sesion.createNativeQuery("SELECT MAX(m.codMonitor) FROM MONITOR m");
        return consulta.getSingleResult().toString();
    }
    
}

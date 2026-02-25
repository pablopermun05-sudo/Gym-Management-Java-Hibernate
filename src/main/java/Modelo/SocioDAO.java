package Modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.hibernate.Session;
import org.hibernate.query.Query;

/**
 * SocioDAO
 * ---------
 * Clase DAO encargada del acceso a datos relacionado con la entidad Socio.
 * 
 * Proporciona métodos para insertar, actualizar, eliminar, buscar, listar,
 * inscribir y desinscribir socios en actividades usando Hibernate.
 * 
 * @author Pablo Pérez Muñoz
 */
public class SocioDAO {
    
    /**
     * Constructor por defecto de SocioDAO.
     */
    public SocioDAO(){}

    /**
     * Inserta un nuevo socio en la base de datos.
     * 
     * @param sesion sesión activa de Hibernate
     * @param socio socio a insertar
     * @throws Exception si ocurre un error durante la inserción
     */
    public void insertaSocio(Session sesion, Socio socio) throws Exception{
        sesion.persist(socio);
    }
    
    /**
     * Actualiza un socio existente en la base de datos.
     * 
     * @param sesion sesión activa de Hibernate
     * @param socio socio a actualizar
     * @throws Exception si ocurre un error durante la actualización
     */
    public void actualizaSocio(Session sesion, Socio socio) throws Exception{
        sesion.merge(socio);
    }
    
    /**
     * Elimina un socio de la base de datos.
     * 
     * @param sesion sesión activa de Hibernate
     * @param socio socio a eliminar
     * @throws Exception si ocurre un error durante la eliminación
     */
    public void bajaSocio(Session sesion, Socio socio) throws Exception {
        sesion.remove(socio);
    }

    /**
     * Obtiene un socio por su número identificador.
     * 
     * @param sesion sesión activa de Hibernate
     * @param numSocio número de socio
     * @return socio encontrado o null si no existe
     * @throws Exception si ocurre un error durante la búsqueda
     */
    public Socio numSocio(Session sesion, String numSocio) throws Exception{
        return sesion.get(Socio.class, numSocio);
    }
    
    /**
     * Inscribe un socio en una actividad.
     * 
     * @param sesion sesión activa de Hibernate
     * @param s socio a inscribir
     * @param a actividad en la que inscribir al socio
     */
    public void inscribirSocio(org.hibernate.Session sesion, Modelo.Socio s, Modelo.Actividad a) {
        s.getActividades().add(a); // Añadimos la actividad al socio
        a.getSocios().add(s);      // Añadimos el socio a la actividad (bidireccional)
        sesion.merge(s);           // Guardamos el cambio
    }

    /**
     * Desinscribe un socio de una actividad.
     * 
     * @param sesion sesión activa de Hibernate
     * @param s socio a desinscribir
     * @param a actividad de la que desinscribir al socio
     */
    public void desinscribirSocio(org.hibernate.Session sesion, Modelo.Socio s, Modelo.Actividad a) {
        s.getActividades().remove(a);
        a.getSocios().remove(s);
        sesion.merge(s);
    }

    /**
     * Obtiene un socio por su DNI.
     * 
     * @param sesion sesión activa de Hibernate
     * @param dni DNI del socio
     * @return socio encontrado
     * @throws Exception si ocurre un error durante la búsqueda
     */
    public Socio dniSocio(Session sesion, String dni) throws Exception{
        Query consulta = sesion.createQuery("FROM Socio s WHERE s.dni = :dni",Socio.class).setParameter("dni", dni);
        return ((Socio) consulta.getSingleResult());
    }

    /**
     * Obtiene un socio por su nombre.
     * 
     * @param sesion sesión activa de Hibernate
     * @param nombre nombre del socio
     * @return socio encontrado
     * @throws Exception si ocurre un error durante la búsqueda
     */
    public Socio nombreSocio(Session sesion, String nombre) throws Exception{
        Query consulta = sesion.createQuery("FROM Socio s WHERE s.nombre = :nombre",Socio.class).setParameter("nombre", nombre);
        return ((Socio) consulta.getSingleResult());
    }

    /**
     * Devuelve la lista completa de socios registrados.
     * 
     * @param sesion sesión activa de Hibernate
     * @return lista de socios
     * @throws Exception si ocurre un error durante la consulta
     */
    public List<Socio> listaSocios(Session sesion) throws Exception{
        Query consulta = sesion.createNamedQuery("Socio.findAll",Socio.class);
        return ((ArrayList<Socio>) consulta.getResultList());
    }

    /**
     * Obtiene el número del último socio registrado.
     * 
     * @param sesion sesión activa de Hibernate
     * @return número del último socio
     * @throws Exception si ocurre un error durante la consulta
     */
    public String ultimoSocio(Session sesion) throws Exception {
        Query consulta = sesion.createNativeQuery("SELECT MAX(s.numeroSocio) FROM SOCIO s");
        return consulta.getSingleResult().toString();
    }
    
    public ArrayList<Actividad> actividadesInscritasPorSocio(Session sesion, Socio s) throws Exception {
        try {
            // Como tenemos una relación ManyToMany, los socios están en la colección
            Set<Actividad> actividadesSet = s.getActividades();

            if (actividadesSet == null) {
                return new ArrayList<>(); // Devolvemos la lista vacía si no hay socios
            }

            // Convertir Set a ArrayList
            return new ArrayList<>(actividadesSet);

        } catch (Exception ex) {
            throw new Exception("Error al obtener socios inscritos: " + ex.getMessage());
        }
    }
    
}

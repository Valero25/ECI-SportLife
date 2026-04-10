package com.eci.sportlife.persistence.repository;

import java.util.List;
import java.util.Optional;

/**
 * REPOSITORY PATTERN - GenericRepository
 * 
 * Interface genérica que abstrae operaciones CRUD comunes.
 * Todos los repositorios específicos extienden esta.
 * 
 * POR QUÉ ES NECESARIO:
 * - Abstrae la capa de persistencia (JPA, SQL, NoSQL, etc.)
 * - Service no conoce detalles de cómo se guardan los datos
 * - Facilita cambiar de tecnología de BD sin afectar lógica de negocio
 * - Centraliza consultas comunes
 * 
 * BENEFICIOS:
 * ✓ Independencia de la tecnología de persistencia
 * ✓ Fácil de testear (mockear repository)
 * ✓ Reutilización de código
 * ✓ Cumple con DIP (Dependency Inversion)
 * 
 * @param <T> Tipo de entidad
 * @param <ID> Tipo del identificador
 */
public interface GenericRepository<T, ID> {
    
    /**
     * Guarda una entidad (INSERT o UPDATE).
     */
    T save(T entity);

    /**
     * Encuentra una entidad por su ID.
     */
    Optional<T> findById(ID id);

    /**
     * Obtiene todas las entidades.
     */
    List<T> findAll();

    /**
     * Obtiene una página de entidades.
     */
    List<T> findAll(int page, int size);

    /**
     * Actualiza una entidad.
     */
    T update(T entity);

    /**
     * Elimina una entidad por su ID.
     */
    void deleteById(ID id);

    /**
     * Elimina una entidad.
     */
    void delete(T entity);

    /**
     * Cuenta el total de entidades.
     */
    long count();

    /**
     * Verifica si existe una entidad con el ID especificado.
     */
    boolean existsById(ID id);
}

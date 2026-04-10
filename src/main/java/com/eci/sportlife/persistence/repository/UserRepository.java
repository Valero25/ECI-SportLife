package com.eci.sportlife.persistence.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * UserRepository - Abstrae la persistencia de usuarios.
 */
public interface UserRepository extends GenericRepository<String, String> {
    
    /**
     * Busca un usuario por email.
     */
    Optional<String> findByEmail(String email);

    /**
     * Busca usuarios por nombre.
     */
    List<String> findByNameContaining(String name);

    /**
     * Busca usuarios registrados después de una fecha.
     */
    List<String> findRecentUsers(int daysAgo);

    /**
     * Verifica si ya existe un usuario con ese email.
     */
    boolean existsByEmail(String email);
}

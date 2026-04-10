package com.eci.sportlife.repository.jpa;

import com.eci.sportlife.domain.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Repositorio JPA para User
 */
@Repository
public interface UserJpaRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    @Query("SELECT u FROM User u WHERE u.fullName ILIKE %:name% AND u.status = 'ACTIVE'")
    Page<User> searchByName(@Param("name") String name, Pageable pageable);
    
    @Query("SELECT u FROM User u WHERE u.role = :roleEnum AND u.status = 'ACTIVE'")
    Page<User> findByRole(@Param("roleEnum") User.UserRole role, Pageable pageable);
    
    boolean existsByEmail(String email);
}

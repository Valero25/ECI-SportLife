package com.eci.sportlife.repository.jpa;

import com.eci.sportlife.domain.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Repositorio JPA para Supplier
 */
@Repository
public interface SupplierJpaRepository extends JpaRepository<Supplier, Long> {
    
    Optional<Supplier> findBySupplierCode(String supplierCode);
    
    Optional<Supplier> findByEmail(String email);
}

package apap.ti._5.flight_2306213136_be.repository;

import apap.ti._5.flight_2306213136_be.model.auth.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, UUID> {
    
    Optional<Customer> findByUsername(String username);
    
    Optional<Customer> findByEmail(String email);
    
    List<Customer> findByIsDeletedFalse();
    
    Optional<Customer> findByUsernameAndIsDeletedFalse(String username);
}


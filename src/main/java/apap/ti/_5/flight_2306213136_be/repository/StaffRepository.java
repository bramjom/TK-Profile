package apap.ti._5.flight_2306213136_be.repository;

import apap.ti._5.flight_2306213136_be.model.auth.Staff;
import apap.ti._5.flight_2306213136_be.model.auth.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StaffRepository extends JpaRepository<Staff, UUID> {
    
    Optional<Staff> findByUsername(String username);
    
    Optional<Staff> findByEmail(String email);
    
    List<Staff> findByRole(Role role);
    
    List<Staff> findByIsDeletedFalse();
    
    Optional<Staff> findByUsernameAndIsDeletedFalse(String username);
}


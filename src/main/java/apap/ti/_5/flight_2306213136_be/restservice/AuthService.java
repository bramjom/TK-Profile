package apap.ti._5.flight_2306213136_be.restservice;

import apap.ti._5.flight_2306213136_be.model.auth.Customer;
import apap.ti._5.flight_2306213136_be.model.auth.Staff;
import apap.ti._5.flight_2306213136_be.model.auth.Role;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AuthService {
    // Staff services
    Staff createStaff(Staff staff);
    Optional<Staff> getStaffById(UUID id);
    Optional<Staff> getStaffByUsername(String username);
    List<Staff> getAllStaff();
    List<Staff> getStaffByRole(Role role);
    Staff updateStaff(Staff staff);
    void deleteStaff(UUID id);
    
    // Customer services
    Customer createCustomer(Customer customer);
    Optional<Customer> getCustomerById(UUID id);
    Optional<Customer> getCustomerByUsername(String username);
    List<Customer> getAllCustomers();
    Customer updateCustomer(Customer customer);
    void deleteCustomer(UUID id);
    
    // Utility
    boolean usernameExists(String username);
    boolean emailExists(String email);
}


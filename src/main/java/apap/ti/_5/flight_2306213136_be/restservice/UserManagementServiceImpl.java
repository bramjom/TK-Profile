package apap.ti._5.flight_2306213136_be.restservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import apap.ti._5.flight_2306213136_be.dto.auth.RegisterUserRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.auth.UpdateUserRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.auth.UserInfoResponseDTO;
import apap.ti._5.flight_2306213136_be.model.auth.Customer;
import apap.ti._5.flight_2306213136_be.model.auth.Role;
import apap.ti._5.flight_2306213136_be.model.auth.Staff;
import apap.ti._5.flight_2306213136_be.repository.CustomerRepository;
import apap.ti._5.flight_2306213136_be.repository.StaffRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserManagementServiceImpl implements UserManagementService {

    private static final Logger logger = LoggerFactory.getLogger(UserManagementServiceImpl.class);

    @Autowired
    private StaffRepository staffRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public List<UserInfoResponseDTO> getAllEndUsers(String roleFilter, String searchQuery) {
        logger.info("Service: getAllEndUsers - role: {}, search: {}", roleFilter, searchQuery);
        
        List<UserInfoResponseDTO> users = new ArrayList<>();

        // Get all staff
        List<Staff> staffList = staffRepository.findByIsDeletedFalse();
        for (Staff staff : staffList) {
            if (roleFilter != null && !staff.getRole().name().equalsIgnoreCase(roleFilter)) {
                continue;
            }
            if (searchQuery != null && !matchesSearch(staff.getName(), staff.getEmail(), searchQuery)) {
                continue;
            }
            users.add(mapStaffToDTO(staff));
        }

        // Get all customers
        List<Customer> customerList = customerRepository.findByIsDeletedFalse();
        for (Customer customer : customerList) {
            if (roleFilter != null && !roleFilter.equalsIgnoreCase("CUSTOMER")) {
                continue;
            }
            if (searchQuery != null && !matchesSearch(customer.getName(), customer.getEmail(), searchQuery)) {
                continue;
            }
            users.add(mapCustomerToDTO(customer));
        }

        return users;
    }

    @Override
    public List<UserInfoResponseDTO> getAllCustomers(String searchQuery) {
        logger.info("Service: getAllCustomers - search: {}", searchQuery);
        
        List<Customer> customers = customerRepository.findByIsDeletedFalse();
        
        return customers.stream()
            .filter(c -> searchQuery == null || matchesSearch(c.getName(), c.getEmail(), searchQuery))
            .map(this::mapCustomerToDTO)
            .collect(Collectors.toList());
    }

    @Override
    public UserInfoResponseDTO registerUser(RegisterUserRequestDTO request) {
        logger.info("Service: registerUser - username: {}, userType: {}", 
            request.getUsername(), request.getUserType());

        // Validate unique username
        if (staffRepository.findByUsername(request.getUsername()).isPresent() ||
            customerRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username already exists");
        }

        // Validate unique email
        if (staffRepository.findByEmail(request.getEmail()).isPresent() ||
            customerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already exists");
        }

        // Prevent SUPERADMIN creation from client
        if ("STAFF".equalsIgnoreCase(request.getUserType()) && 
            request.getRole() == Role.SUPERADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot create Superadmin from client");
        }

        String hashedPassword = passwordEncoder.encode(request.getPassword());

        if ("STAFF".equalsIgnoreCase(request.getUserType())) {
            return createStaff(request, hashedPassword);
        } else {
            return createCustomer(request, hashedPassword);
        }
    }

    @Override
    public UserInfoResponseDTO getUserById(UUID id) {
        logger.info("Service: getUserById - id: {}", id);

        // Try staff first
        var staffOpt = staffRepository.findById(id);
        if (staffOpt.isPresent() && !staffOpt.get().getIsDeleted()) {
            return mapStaffToDTO(staffOpt.get());
        }

        // Try customer
        var customerOpt = customerRepository.findById(id);
        if (customerOpt.isPresent() && !customerOpt.get().getIsDeleted()) {
            return mapCustomerToDTO(customerOpt.get());
        }

        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
    }

    @Override
    public UserInfoResponseDTO getUserByUsername(String username) {
        logger.info("Service: getUserByUsername - username: {}", username);

        // Try staff first
        var staffOpt = staffRepository.findByUsernameAndIsDeletedFalse(username);
        if (staffOpt.isPresent()) {
            return mapStaffToDTO(staffOpt.get());
        }

        // Try customer
        var customerOpt = customerRepository.findByUsernameAndIsDeletedFalse(username);
        if (customerOpt.isPresent()) {
            return mapCustomerToDTO(customerOpt.get());
        }

        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
    }

    @Override
    public UserInfoResponseDTO getUserByEmail(String email) {
        logger.info("Service: getUserByEmail - email: {}", email);

        // Try staff first
        var staffOpt = staffRepository.findByEmail(email);
        if (staffOpt.isPresent() && !staffOpt.get().getIsDeleted()) {
            return mapStaffToDTO(staffOpt.get());
        }

        // Try customer
        var customerOpt = customerRepository.findByEmail(email);
        if (customerOpt.isPresent() && !customerOpt.get().getIsDeleted()) {
            return mapCustomerToDTO(customerOpt.get());
        }

        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
    }

    @Override
    public UserInfoResponseDTO updateUser(UUID id, UpdateUserRequestDTO request, 
                                         String currentUsername, boolean isSuperadmin) {
        logger.info("Service: updateUser - id: {}, currentUser: {}, isSuperadmin: {}", 
            id, currentUsername, isSuperadmin);

        // Try to find and update staff
        var staffOpt = staffRepository.findById(id);
        if (staffOpt.isPresent() && !staffOpt.get().getIsDeleted()) {
            return updateStaff(staffOpt.get(), request, currentUsername, isSuperadmin);
        }

        // Try customer
        var customerOpt = customerRepository.findById(id);
        if (customerOpt.isPresent() && !customerOpt.get().getIsDeleted()) {
            return updateCustomer(customerOpt.get(), request, currentUsername, isSuperadmin);
        }

        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
    }

    // ==================== Private Helper Methods ====================

    private boolean matchesSearch(String name, String email, String searchQuery) {
        String query = searchQuery.toLowerCase();
        return name.toLowerCase().contains(query) || email.toLowerCase().contains(query);
    }

    private UserInfoResponseDTO createStaff(RegisterUserRequestDTO request, String hashedPassword) {
        Staff staff = Staff.builder()
            .username(request.getUsername())
            .password(hashedPassword)
            .name(request.getName())
            .email(request.getEmail())
            .gender(request.getGender())
            .role(request.getRole())
            .isDeleted(false)
            .build();
        
        staff = staffRepository.save(staff);
        logger.info("Staff created: {}", staff.getUsername());
        
        return mapStaffToDTO(staff);
    }

    private UserInfoResponseDTO createCustomer(RegisterUserRequestDTO request, String hashedPassword) {
        Customer customer = Customer.builder()
            .username(request.getUsername())
            .password(hashedPassword)
            .name(request.getName())
            .email(request.getEmail())
            .gender(request.getGender())
            .saldo(0L)
            .isDeleted(false)
            .build();
        
        customer = customerRepository.save(customer);
        logger.info("Customer created: {}", customer.getUsername());
        
        return mapCustomerToDTO(customer);
    }

    private UserInfoResponseDTO updateStaff(Staff staff, UpdateUserRequestDTO request, 
                                           String currentUsername, boolean isSuperadmin) {
        // Check authorization - user can only update themselves unless superadmin
        if (!staff.getUsername().equals(currentUsername) && !isSuperadmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only update your own data");
        }

        // Update fields
        if (request.getUsername() != null) staff.setUsername(request.getUsername());
        if (request.getName() != null) staff.setName(request.getName());
        if (request.getEmail() != null) staff.setEmail(request.getEmail());
        if (request.getGender() != null) staff.setGender(request.getGender());
        if (request.getPassword() != null) {
            staff.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        staff = staffRepository.save(staff);
        logger.info("Staff updated: {}", staff.getUsername());

        return mapStaffToDTO(staff);
    }

    private UserInfoResponseDTO updateCustomer(Customer customer, UpdateUserRequestDTO request, 
                                              String currentUsername, boolean isSuperadmin) {
        // Check authorization
        if (!customer.getUsername().equals(currentUsername) && !isSuperadmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only update your own data");
        }

        // Check saldo update - only superadmin can update
        if (request.getSaldo() != null && !isSuperadmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only Superadmin can update saldo");
        }

        // Update fields
        if (request.getUsername() != null) customer.setUsername(request.getUsername());
        if (request.getName() != null) customer.setName(request.getName());
        if (request.getEmail() != null) customer.setEmail(request.getEmail());
        if (request.getGender() != null) customer.setGender(request.getGender());
        if (request.getPassword() != null) {
            customer.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        if (request.getSaldo() != null && isSuperadmin) {
            customer.setSaldo(request.getSaldo());
        }

        customer = customerRepository.save(customer);
        logger.info("Customer updated: {}", customer.getUsername());

        return mapCustomerToDTO(customer);
    }

    private UserInfoResponseDTO mapStaffToDTO(Staff staff) {
        return UserInfoResponseDTO.builder()
            .id(staff.getId())
            .username(staff.getUsername())
            .email(staff.getEmail())
            .name(staff.getName())
            .gender(staff.getGender())
            .userType("STAFF")
            .role(staff.getRole().name())
            .saldo(null)
            .createdAt(staff.getCreatedAt())
            .updatedAt(staff.getUpdatedAt())
            .build();
    }

    private UserInfoResponseDTO mapCustomerToDTO(Customer customer) {
        return UserInfoResponseDTO.builder()
            .id(customer.getId())
            .username(customer.getUsername())
            .email(customer.getEmail())
            .name(customer.getName())
            .gender(customer.getGender())
            .userType("CUSTOMER")
            .role("CUSTOMER")
            .saldo(customer.getSaldo())
            .createdAt(customer.getCreatedAt())
            .updatedAt(customer.getUpdatedAt())
            .build();
    }
}


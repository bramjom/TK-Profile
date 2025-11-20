package apap.ti._5.flight_2306213136_be.restcontroller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import apap.ti._5.flight_2306213136_be.dto.BaseResponseDTO;
import apap.ti._5.flight_2306213136_be.dto.auth.LoginJwtRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.auth.LoginJwtResponseDTO;
import apap.ti._5.flight_2306213136_be.dto.auth.VerifyTokenRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.auth.VerifyTokenResponseDTO;
import apap.ti._5.flight_2306213136_be.dto.auth.UserInfoResponseDTO;
import apap.ti._5.flight_2306213136_be.model.auth.Customer;
import apap.ti._5.flight_2306213136_be.model.auth.Staff;
import apap.ti._5.flight_2306213136_be.repository.CustomerRepository;
import apap.ti._5.flight_2306213136_be.repository.StaffRepository;
import apap.ti._5.flight_2306213136_be.security.jwt.JwtUtils;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private StaffRepository staffRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @GetMapping("/test-password")
    public ResponseEntity<String> testPassword() {
        // Test password encoding
        String testPassword = "superadmin123";
        String encoded = passwordEncoder.encode(testPassword);
        
        // Check a staff from DB
        var staffOpt = staffRepository.findByUsername("superadmin");
        if (staffOpt.isPresent()) {
            String dbPassword = staffOpt.get().getPassword();
            boolean matches = passwordEncoder.matches(testPassword, dbPassword);
            
            return ResponseEntity.ok(String.format(
                "Test Password: %s%nEncoded: %s%nDB Password: %s%nMatches: %s",
                testPassword, encoded, dbPassword, matches
            ));
        }
        return ResponseEntity.ok("Staff not found");
    }

    @PostMapping("/login")
    public ResponseEntity<BaseResponseDTO<LoginJwtResponseDTO>> login(@RequestBody LoginJwtRequestDTO loginRequest) {
        logger.info("=== LOGIN REQUEST RECEIVED === Username: {}", loginRequest.getUsername());
        BaseResponseDTO<LoginJwtResponseDTO> response = new BaseResponseDTO<>();

        try {
            logger.info("Attempting authentication for user: {}", loginRequest.getUsername());
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
            );

            // Check if user is Staff
            var staffOpt = staffRepository.findByUsernameAndIsDeletedFalse(loginRequest.getUsername());
            if (staffOpt.isPresent()) {
                Staff staff = staffOpt.get();
                
                String token = jwtUtils.generateJwtToken(
                    staff.getId().toString(),
                    staff.getUsername(),
                    staff.getEmail(),
                    staff.getName(),
                    "STAFF",
                    staff.getRole().name()
                );

                LoginJwtResponseDTO loginResponse = new LoginJwtResponseDTO();
                loginResponse.setToken(token);
                loginResponse.setId(staff.getId());
                loginResponse.setUsername(staff.getUsername());
                loginResponse.setEmail(staff.getEmail());
                loginResponse.setName(staff.getName());
                loginResponse.setUserType("STAFF");
                loginResponse.setRole(staff.getRole().name());

                response.setData(loginResponse);
                response.setStatus(200);
                response.setMessage("Login Berhasil");
                response.setTimestamp(LocalDateTime.now());
                return ResponseEntity.ok(response);
            }

            // Check if user is Customer
            var customerOpt = customerRepository.findByUsernameAndIsDeletedFalse(loginRequest.getUsername());
            if (customerOpt.isPresent()) {
                Customer customer = customerOpt.get();
                
                String token = jwtUtils.generateJwtToken(
                    customer.getId().toString(),
                    customer.getUsername(),
                    customer.getEmail(),
                    customer.getName(),
                    "CUSTOMER",
                    "CUSTOMER"
                );

                LoginJwtResponseDTO loginResponse = new LoginJwtResponseDTO();
                loginResponse.setToken(token);
                loginResponse.setId(customer.getId());
                loginResponse.setUsername(customer.getUsername());
                loginResponse.setEmail(customer.getEmail());
                loginResponse.setName(customer.getName());
                loginResponse.setUserType("CUSTOMER");
                loginResponse.setRole("CUSTOMER");
                loginResponse.setSaldo(customer.getSaldo());

                response.setData(loginResponse);
                response.setStatus(200);
                response.setMessage("Login Berhasil");
                response.setTimestamp(LocalDateTime.now());
                return ResponseEntity.ok(response);
            }

            // User not found or deleted
            response.setStatus(401);
            response.setMessage("Username atau Password salah!");
            response.setTimestamp(LocalDateTime.now());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);

        } catch (AuthenticationException e) {
            logger.error("Authentication failed for user: {} - Error: {}", loginRequest.getUsername(), e.getMessage());
            response.setStatus(401);
            response.setMessage("Username atau Password salah!");
            response.setTimestamp(LocalDateTime.now());
            response.setData(null);

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    /**
     * Endpoint for other microservices to verify JWT token validity
     * POST /api/auth/verify
     */
    @PostMapping("/verify")
    public ResponseEntity<BaseResponseDTO<VerifyTokenResponseDTO>> verifyToken(@RequestBody VerifyTokenRequestDTO request) {
        BaseResponseDTO<VerifyTokenResponseDTO> response = new BaseResponseDTO<>();
        
        try {
            String token = request.getToken();
            
            // Validate token
            if (!jwtUtils.validateJwtToken(token)) {
                VerifyTokenResponseDTO verifyResponse = VerifyTokenResponseDTO.builder()
                    .valid(false)
                    .message("Invalid or expired token")
                    .build();
                
                response.setData(verifyResponse);
                response.setStatus(401);
                response.setMessage("Token tidak valid");
                response.setTimestamp(LocalDateTime.now());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            // Extract claims from token
            String userId = jwtUtils.getIdFromJwtToken(token);
            String username = jwtUtils.getUserNameFromJwtToken(token);
            String email = jwtUtils.getEmailFromJwtToken(token);
            String name = jwtUtils.getNameFromJwtToken(token);
            String userType = jwtUtils.getUserTypeFromJwtToken(token);
            String role = jwtUtils.getRoleFromJwtToken(token);
            
            VerifyTokenResponseDTO verifyResponse = VerifyTokenResponseDTO.builder()
                .valid(true)
                .userId(UUID.fromString(userId))
                .username(username)
                .email(email)
                .name(name)
                .userType(userType)
                .role(role)
                .message("Token valid")
                .build();
            
            response.setData(verifyResponse);
            response.setStatus(200);
            response.setMessage("Token valid");
            response.setTimestamp(LocalDateTime.now());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            VerifyTokenResponseDTO verifyResponse = VerifyTokenResponseDTO.builder()
                .valid(false)
                .message("Error validating token: " + e.getMessage())
                .build();
            
            response.setData(verifyResponse);
            response.setStatus(401);
            response.setMessage("Token tidak valid");
            response.setTimestamp(LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    /**
     * Endpoint for other microservices to get user information by user ID
     * GET /api/auth/user/{id}
     */
    @GetMapping("/user/{id}")
    public ResponseEntity<BaseResponseDTO<UserInfoResponseDTO>> getUserById(@PathVariable UUID id) {
        BaseResponseDTO<UserInfoResponseDTO> response = new BaseResponseDTO<>();
        
        // Check if user is Staff
        var staffOpt = staffRepository.findById(id);
        if (staffOpt.isPresent() && !staffOpt.get().getIsDeleted()) {
            Staff staff = staffOpt.get();
            
            UserInfoResponseDTO userInfo = UserInfoResponseDTO.builder()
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
            
            response.setData(userInfo);
            response.setStatus(200);
            response.setMessage("User ditemukan");
            response.setTimestamp(LocalDateTime.now());
            return ResponseEntity.ok(response);
        }
        
        // Check if user is Customer
        var customerOpt = customerRepository.findById(id);
        if (customerOpt.isPresent() && !customerOpt.get().getIsDeleted()) {
            Customer customer = customerOpt.get();
            
            UserInfoResponseDTO userInfo = UserInfoResponseDTO.builder()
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
            
            response.setData(userInfo);
            response.setStatus(200);
            response.setMessage("User ditemukan");
            response.setTimestamp(LocalDateTime.now());
            return ResponseEntity.ok(response);
        }
        
        // User not found
        response.setData(null);
        response.setStatus(404);
        response.setMessage("User tidak ditemukan");
        response.setTimestamp(LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    /**
     * Endpoint for other microservices to get user information by username
     * GET /api/auth/user/username/{username}
     */
    @GetMapping("/user/username/{username}")
    public ResponseEntity<BaseResponseDTO<UserInfoResponseDTO>> getUserByUsername(@PathVariable String username) {
        BaseResponseDTO<UserInfoResponseDTO> response = new BaseResponseDTO<>();
        
        // Check if user is Staff
        var staffOpt = staffRepository.findByUsernameAndIsDeletedFalse(username);
        if (staffOpt.isPresent()) {
            Staff staff = staffOpt.get();
            
            UserInfoResponseDTO userInfo = UserInfoResponseDTO.builder()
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
            
            response.setData(userInfo);
            response.setStatus(200);
            response.setMessage("User ditemukan");
            response.setTimestamp(LocalDateTime.now());
            return ResponseEntity.ok(response);
        }
        
        // Check if user is Customer
        var customerOpt = customerRepository.findByUsernameAndIsDeletedFalse(username);
        if (customerOpt.isPresent()) {
            Customer customer = customerOpt.get();
            
            UserInfoResponseDTO userInfo = UserInfoResponseDTO.builder()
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
            
            response.setData(userInfo);
            response.setStatus(200);
            response.setMessage("User ditemukan");
            response.setTimestamp(LocalDateTime.now());
            return ResponseEntity.ok(response);
        }
        
        // User not found
        response.setData(null);
        response.setStatus(404);
        response.setMessage("User tidak ditemukan");
        response.setTimestamp(LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
}

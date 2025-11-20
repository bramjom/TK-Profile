package apap.ti._5.flight_2306213136_be.restcontroller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import apap.ti._5.flight_2306213136_be.dto.BaseResponseDTO;
import apap.ti._5.flight_2306213136_be.dto.auth.*;
import apap.ti._5.flight_2306213136_be.restservice.UserManagementService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/users")
public class UserManagementController {

    private static final Logger logger = LoggerFactory.getLogger(UserManagementController.class);

    @Autowired
    private UserManagementService userManagementService;

    // 1. GET All EndUser (Superadmin only)
    @GetMapping
    public ResponseEntity<BaseResponseDTO<List<UserInfoResponseDTO>>> getAllEndUsers(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String search) {
        
        logger.info("GET /api/users - role filter: {}, search: {}", role, search);

        try {
            List<UserInfoResponseDTO> users = userManagementService.getAllEndUsers(role, search);
            
            BaseResponseDTO<List<UserInfoResponseDTO>> response = BaseResponseDTO.<List<UserInfoResponseDTO>>builder()
                .status(200)
                .message("Success")
                .timestamp(LocalDateTime.now())
                .data(users)
                .build();

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error getting all users: {}", e.getMessage());
            return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    // 2. GET All Customers
    @GetMapping("/customers")
    public ResponseEntity<BaseResponseDTO<List<UserInfoResponseDTO>>> getAllCustomers(
            @RequestParam(required = false) String search) {
        
        logger.info("GET /api/users/customers - search: {}", search);

        try {
            List<UserInfoResponseDTO> customers = userManagementService.getAllCustomers(search);
            
            BaseResponseDTO<List<UserInfoResponseDTO>> response = BaseResponseDTO.<List<UserInfoResponseDTO>>builder()
                .status(200)
                .message("Success")
                .timestamp(LocalDateTime.now())
                .data(customers)
                .build();

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error getting customers: {}", e.getMessage());
            return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    // 3. POST Register/Add EndUser
    @PostMapping("/register")
    public ResponseEntity<BaseResponseDTO<UserInfoResponseDTO>> registerUser(
            @RequestBody RegisterUserRequestDTO request) {
        
        logger.info("POST /api/users/register - username: {}, userType: {}", 
            request.getUsername(), request.getUserType());

        try {
            UserInfoResponseDTO user = userManagementService.registerUser(request);
            
            BaseResponseDTO<UserInfoResponseDTO> response = BaseResponseDTO.<UserInfoResponseDTO>builder()
                .status(201)
                .message("User created successfully")
                .timestamp(LocalDateTime.now())
                .data(user)
                .build();

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (ResponseStatusException e) {
            logger.error("Error registering user: {}", e.getReason());
            return buildErrorResponse(e.getStatusCode(), e.getReason());
        } catch (Exception e) {
            logger.error("Error registering user: {}", e.getMessage());
            return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    // 4. GET Detail EndUser by ID
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<UserInfoResponseDTO>> getUserDetail(@PathVariable UUID id) {
        
        logger.info("GET /api/users/{}", id);

        try {
            UserInfoResponseDTO user = userManagementService.getUserById(id);
            
            BaseResponseDTO<UserInfoResponseDTO> response = BaseResponseDTO.<UserInfoResponseDTO>builder()
                .status(200)
                .message("Success")
                .timestamp(LocalDateTime.now())
                .data(user)
                .build();

            return ResponseEntity.ok(response);
        } catch (ResponseStatusException e) {
            logger.error("Error getting user detail: {}", e.getReason());
            return buildErrorResponse(e.getStatusCode(), e.getReason());
        } catch (Exception e) {
            logger.error("Error getting user detail: {}", e.getMessage());
            return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    // 4b. GET Detail EndUser by Username
    @GetMapping("/username/{username}")
    public ResponseEntity<BaseResponseDTO<UserInfoResponseDTO>> getUserDetailByUsername(@PathVariable String username) {
        
        logger.info("GET /api/users/username/{}", username);

        try {
            UserInfoResponseDTO user = userManagementService.getUserByUsername(username);
            
            BaseResponseDTO<UserInfoResponseDTO> response = BaseResponseDTO.<UserInfoResponseDTO>builder()
                .status(200)
                .message("Success")
                .timestamp(LocalDateTime.now())
                .data(user)
                .build();

            return ResponseEntity.ok(response);
        } catch (ResponseStatusException e) {
            logger.error("Error getting user detail by username: {}", e.getReason());
            return buildErrorResponse(e.getStatusCode(), e.getReason());
        } catch (Exception e) {
            logger.error("Error getting user detail by username: {}", e.getMessage());
            return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    // 4c. GET Detail EndUser by Email
    @GetMapping("/email/{email}")
    public ResponseEntity<BaseResponseDTO<UserInfoResponseDTO>> getUserDetailByEmail(@PathVariable String email) {
        
        logger.info("GET /api/users/email/{}", email);

        try {
            UserInfoResponseDTO user = userManagementService.getUserByEmail(email);
            
            BaseResponseDTO<UserInfoResponseDTO> response = BaseResponseDTO.<UserInfoResponseDTO>builder()
                .status(200)
                .message("Success")
                .timestamp(LocalDateTime.now())
                .data(user)
                .build();

            return ResponseEntity.ok(response);
        } catch (ResponseStatusException e) {
            logger.error("Error getting user detail by email: {}", e.getReason());
            return buildErrorResponse(e.getStatusCode(), e.getReason());
        } catch (Exception e) {
            logger.error("Error getting user detail by email: {}", e.getMessage());
            return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    // 5. PUT Update EndUser
    @PutMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<UserInfoResponseDTO>> updateUser(
            @PathVariable UUID id, 
            @RequestBody UpdateUserRequestDTO request) {
        
        logger.info("PUT /api/users/{}", id);

        try {
            // Get current authenticated user
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String currentUsername = auth.getName();
            boolean isSuperadmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("SUPERADMIN"));

            UserInfoResponseDTO user = userManagementService.updateUser(id, request, currentUsername, isSuperadmin);
            
            BaseResponseDTO<UserInfoResponseDTO> response = BaseResponseDTO.<UserInfoResponseDTO>builder()
                .status(200)
                .message("User updated successfully")
                .timestamp(LocalDateTime.now())
                .data(user)
                .build();

            return ResponseEntity.ok(response);
        } catch (ResponseStatusException e) {
            logger.error("Error updating user: {}", e.getReason());
            return buildErrorResponse(e.getStatusCode(), e.getReason());
        } catch (Exception e) {
            logger.error("Error updating user: {}", e.getMessage());
            return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    // Helper method to build error responses
    private <T> ResponseEntity<BaseResponseDTO<T>> buildErrorResponse(HttpStatusCode statusCode, String message) {
        BaseResponseDTO<T> response = BaseResponseDTO.<T>builder()
            .status(statusCode.value())
            .message(message)
            .timestamp(LocalDateTime.now())
            .data(null)
            .build();
        
        return ResponseEntity.status(statusCode).body(response);
    }
}


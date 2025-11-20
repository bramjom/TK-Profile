package apap.ti._5.flight_2306213136_be.restservice;

import apap.ti._5.flight_2306213136_be.dto.auth.RegisterUserRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.auth.UpdateUserRequestDTO;
import apap.ti._5.flight_2306213136_be.dto.auth.UserInfoResponseDTO;

import java.util.List;
import java.util.UUID;

public interface UserManagementService {
    
    List<UserInfoResponseDTO> getAllEndUsers(String roleFilter, String searchQuery);
    
    List<UserInfoResponseDTO> getAllCustomers(String searchQuery);
    
    UserInfoResponseDTO registerUser(RegisterUserRequestDTO request);
    
    UserInfoResponseDTO getUserById(UUID id);
    
    UserInfoResponseDTO getUserByUsername(String username);
    
    UserInfoResponseDTO getUserByEmail(String email);
    
    UserInfoResponseDTO updateUser(UUID id, UpdateUserRequestDTO request, String currentUsername, boolean isSuperadmin);
}


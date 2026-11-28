package com.shelfies.backend.auth;

import com.shelfies.backend.auth.DTO.LoginRequestDTO;
import com.shelfies.backend.auth.DTO.LoginResponseDTO;
import com.shelfies.backend.auth.DTO.UserRegisterRequestDTO;
import com.shelfies.backend.user.UserService;
import com.shelfies.backend.user.dto.FullNameResponseDTO;
import com.shelfies.backend.user.dto.UserResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationService authService;
    private final UserService userService;

    @PostMapping("/register-user")
    public ResponseEntity<UserResponseDTO> registerUser(@Valid @RequestBody UserRegisterRequestDTO dto) {
        return ResponseEntity.ok(authService.registerUser(dto));
    }


    //---------------------------------------------------------------------------------

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.loginUser(request));
    }

    //---------------------------------------------------------------------------------------


    //ME -> full name of the logged-in user
    @GetMapping("/me")
    public ResponseEntity<FullNameResponseDTO> currentUser() {
        return ResponseEntity.ok(
                userService.getUserFullName()
        );
    }

}

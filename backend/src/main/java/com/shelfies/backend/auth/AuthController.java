package com.shelfies.backend.auth;

import com.shelfies.backend.auth.DTO.LoginRequestDTO;
import com.shelfies.backend.auth.DTO.LoginResponseDTO;
import com.shelfies.backend.auth.DTO.UserRegisterRequestDTO;
import com.shelfies.backend.user.UserService;
import com.shelfies.backend.user.dto.FullNameResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationService authService;
    private final UserService userService;

    @PostMapping("/register-user")
    public ResponseEntity<?> registerUser(@Valid @RequestBody UserRegisterRequestDTO dto) {
        return ResponseEntity.ok(authService.registerUser(dto));
    }


    //---------------------------------------------------------------------------------

    //LOGIN
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.loginUser(request));
    }

    //LOGOUT is already implemented by LOGOUT HANDLER

    //---------------------------------------------------------------------------------------



    @GetMapping("/me")
    public ResponseEntity<FullNameResponseDTO> currentUser() {
        return ResponseEntity.ok(
                userService.getUserFullName()
        );
    }

}

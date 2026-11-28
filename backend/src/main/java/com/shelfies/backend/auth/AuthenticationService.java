package com.shelfies.backend.auth;

import com.shelfies.backend.Security.JwtService;
import com.shelfies.backend.auth.DTO.LoginRequestDTO;
import com.shelfies.backend.auth.DTO.LoginResponseDTO;
import com.shelfies.backend.auth.DTO.UserRegisterRequestDTO;
import com.shelfies.backend.entity.Role;
import com.shelfies.backend.exception.EmailAlreadyExistsException;
import com.shelfies.backend.exception.UserNameAlreadyExists;
import com.shelfies.backend.user.User;
import com.shelfies.backend.user.UserRepository;
import com.shelfies.backend.user.dto.UserResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;

    //creates a new user with role USER, after checking username and email are free
    public UserResponseDTO registerUser(UserRegisterRequestDTO userRegisterDTO){

        //was existsByEmail(username) before, so duplicate usernames were never caught
        if(userRepository.existsByUsername(userRegisterDTO.getUsername())){
            throw new UserNameAlreadyExists("username already exists");
        }

        if(userRepository.existsByEmail(userRegisterDTO.getEmail())){
            throw new EmailAlreadyExistsException("User with this email already exists");
        }

        User user = new User();
        user.setFullName(userRegisterDTO.getFullName());
        user.setUsername(userRegisterDTO.getUsername());
        user.setEmail(userRegisterDTO.getEmail());
        user.setPassword(passwordEncoder.encode(userRegisterDTO.getPassword()));
        user.setRole(Role.USER);

        userRepository.save(user);

        //return a DTO, not the entity, so the password hash is never sent back
        return UserResponseDTO.from(user);
    }

    //checks username or email and password, then gives the user a fresh JWT, revoking older tokens
    public LoginResponseDTO loginUser(LoginRequestDTO loginRequestDTO){

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequestDTO.getUsernameOrEmail(), loginRequestDTO.getPassword())
        );

        User user = (User) authentication.getPrincipal();

        var jwtToken = jwtService.generateToken(user);
        revokeAllUserToken(user);
        saveUserToken(jwtToken, user);

        return new LoginResponseDTO(
                jwtToken,
                "Login Successful"
        );

    }

    private void revokeAllUserToken(User user){
        List<Token> validToken = tokenRepository.getAllValidTokensByUser(user.getId());

        if(validToken.isEmpty()){
            return;
        }

        validToken.forEach(token -> {
                    token.setRevoked(true);
                    token.setExpired(true);
                }
        );

        tokenRepository.saveAll(validToken);

    }

    //stores the new token in the DB so the filter can check it isn't revoked
    private void saveUserToken(String jwtToken, User user) {
        var token = Token.builder()
                .token(jwtToken)
                .tokenType(TokenType.BEARER)
                .expired(false)
                .revoked(false)
                .user(user)
                .build();
        tokenRepository.save(token);
    }
}

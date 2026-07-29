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
import com.shelfies.backend.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;

    public Optional<User> registerUser(UserRegisterRequestDTO userRegisterDTO){
        //create new user
        User user = new User();

        user.setFullName(userRegisterDTO.getFullName());
        //set its credentials
        if(userRepository.existsByEmail(userRegisterDTO.getUsername())){
            throw new UserNameAlreadyExists("username already exists");
        }
        else{
            user.setUsername(userRegisterDTO.getUsername());
        }



        if(userRepository.existsByEmail(userRegisterDTO.getEmail())){
            throw new EmailAlreadyExistsException("User with this email already exists");
        }else{
            user.setEmail(userRegisterDTO.getEmail());
        }

        user.setPassword(passwordEncoder.encode(userRegisterDTO.getPassword()));

        user.setRole(Role.USER);

        //save user to repository
        userRepository.save(user);
        return Optional.of(user);
    }

    public LoginResponseDTO loginUser(LoginRequestDTO loginRequestDTO){

        //authenticate user password
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequestDTO.getUsernameOrEmail(), loginRequestDTO.getPassword())
        );


        //get that user
        User user = userService.getUserByUsernameOrEmail(loginRequestDTO.getUsernameOrEmail());

        //get that user if it exists
        var userDetails =
                loadUserByUsername(
                        loginRequestDTO.getUsernameOrEmail()
                );


        //provide user with jwt token
        var jwtToken = jwtService.generateToken(userDetails);
        revokeAllUserToken(user);
        saveUserToken(jwtToken, user);

        return new LoginResponseDTO(
                jwtToken,
                "Login Successful"
        );

    }

    public UserDetails loadUserByUsername(String usernameOrEmail) {
        //fetch the user from the repository
        return userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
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

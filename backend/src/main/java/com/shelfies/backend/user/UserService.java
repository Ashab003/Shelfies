package com.shelfies.backend.user;


import com.shelfies.backend.user.dto.FullNameResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    public User getUserById(Long id){
        return userRepository.findById(id).orElseThrow(
                () -> new RuntimeException("User not found by id: " + id)
        );
    }

    public User getUserByUsername(String username){
        return userRepository.findByUsername(username).orElseThrow(
                ()-> new RuntimeException(("User Not found with the Username: " + username))
        );
    }


    public List<User> getAllUsers(){
        return userRepository.findAll();
    }


    public User getCurrentUser() {

        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }


    public User getUserByUsernameOrEmail(String usernameOrEmail) {

        return userRepository.findByUsername(usernameOrEmail)
                .or(() -> userRepository.findByEmail(usernameOrEmail))
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found: " + usernameOrEmail
                        ));
    }

    public FullNameResponseDTO getUserFullName() {
        return new FullNameResponseDTO(
                getCurrentUser().getUsername()
        );
    }
}


package com.shelfies.backend.user;


import com.shelfies.backend.auth.TokenRepository;
import com.shelfies.backend.exception.UserNotFoundException;
import com.shelfies.backend.history.ScanHistoryRepository;
import com.shelfies.backend.user.dto.FullNameResponseDTO;
import com.shelfies.backend.user.dto.UserResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final ScanHistoryRepository scanHistoryRepository;


    public User getUserById(Long id){
        return userRepository.findById(id).orElseThrow(
                () -> new UserNotFoundException("User not found by id: " + id)
        );
    }

    public User getUserByUsername(String username){
        return userRepository.findByUsername(username).orElseThrow(
                ()-> new UserNotFoundException("User Not found with the Username: " + username)
        );
    }


    public List<UserResponseDTO> getAllUsers(){
        return userRepository.findAll()
                .stream()
                .map(UserResponseDTO::from)
                .toList();
    }


    public User getCurrentUser() {
        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return getUserByUsername(username);
    }


    public User getUserByUsernameOrEmail(String usernameOrEmail) {

        return userRepository.findByUsername(usernameOrEmail)
                .or(() -> userRepository.findByEmail(usernameOrEmail))
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User not found: " + usernameOrEmail
                        ));
    }

    public FullNameResponseDTO getUserFullName() {
        return new FullNameResponseDTO(
                getCurrentUser().getFullName()
        );
    }

    @Transactional
    public void deleteUser(Long userId) {
        User user = getUserById(userId);

        tokenRepository.deleteByUserId(userId);
        scanHistoryRepository.unlinkUser(userId);
        userRepository.delete(user);
    }
}

package com.university_maintenance.university.service;
import com.university_maintenance.university.dto.AuthRequest;
import com.university_maintenance.university.dto.AuthResponse;
import com.university_maintenance.university.model.User;
import com.university_maintenance.university.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder;

    public AuthResponse register(AuthRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(encoder.encode(request.getPassword()));
        String role = request.getRole();
        if (!"STAFF".equals(role)) role = "STUDENT";
        user.setRole(role);
        user = userRepository.save(user);
        return new AuthResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Email or password is incorrect"));
        if (!encoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Email or password is incorrect");
        }
        return new AuthResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}

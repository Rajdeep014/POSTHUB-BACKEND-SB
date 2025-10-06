package com.posthub.service;

import com.posthub.dto.JwtResponse;
import com.posthub.dto.LoginRequest;
import com.posthub.dto.SignupRequest;
import com.posthub.entity.User;
import com.posthub.repository.UserRepository;
import com.posthub.security.JwtUtil;
import com.posthub.security.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private CustomUserDetailsService userDetailsService;
    
    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtil.generateToken(userDetailsService.loadUserByUsername(loginRequest.getEmail()));
        
        User user = userRepository.findByEmail(loginRequest.getEmail()).orElse(null);
        
        return new JwtResponse(jwt, user.getId(), user.getEmail(), user.getName());
    }
    
    public User registerUser(SignupRequest signupRequest) {
        if (userRepository.existsByEmail(signupRequest.getEmail())) {
            throw new RuntimeException("Error: Email is already taken!");
        }
        
        if (userRepository.existsByName(signupRequest.getName())) {
            throw new RuntimeException("Error: Username is already taken!");
        }
        
        User user = new User();
        user.setName(signupRequest.getName());
        user.setEmail(signupRequest.getEmail());
        user.setPassword(passwordEncoder.encode(signupRequest.getPassword()));
        user.setBio(signupRequest.getBio());
        user.setPhone(signupRequest.getPhone());
        user.setLocation(signupRequest.getLocation());
        user.setWebsite(signupRequest.getWebsite());
        user.setDateOfBirth(signupRequest.getDateOfBirth());
        
        return userRepository.save(user);
    }
    
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}

package com.authservice.service.impl;

import com.authservice.dto.APIResponse;
import com.authservice.dto.UserDto;
import com.authservice.entity.User;
import com.authservice.repository.UserRepository;
import com.authservice.service.AuthService;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public APIResponse<String> register(UserDto userDto) {

        // Check wether username exists

        if(userRepository.existsByUsername(userDto.getUsername())) {
            APIResponse<String> response = new APIResponse<>();
            response.setMessage("Registration Failed");
            response.setStatus(500);
            response.setData("User with username exists");
            return response;
        }

        // Check whether Email Exits

        if(userRepository.existsByEmail(userDto.getEmail())) {
            APIResponse<String> response = new APIResponse<>();
            response.setMessage("Registration Failed");
            response.setStatus(500);
            response.setData("User with Email Id exists");
            return response;
        }

        // Encode the password before saving that to the database

        String encryptedPassword = passwordEncoder.encode(userDto.getPassword());
        User user = new User();
        BeanUtils.copyProperties(userDto, user);
        user.setPassword(encryptedPassword);
        //  user.setRole("ROLE_USER");
        //user.setRole("ROLE_ADMIN");
        User savedUser = userRepository.save(user);
//        if (savedUser==null) {
//            // custom exception


        // Handle if saving fails
        if (savedUser == null) {
            throw new RuntimeException("User registration failed"); // Or use a custom exception
        }




        // finaliy save the user and return response as APIResponse


        APIResponse<String> response = new APIResponse<>();
        response.setMessage("Registration Done");
        response.setStatus(201);
        response.setData("User is registered");

        return response;

    }
}

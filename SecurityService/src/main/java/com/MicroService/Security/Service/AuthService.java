package com.MicroService.Security.Service;

import com.MicroService.Security.Entity.User;
import com.MicroService.Security.Payload.UserDto;
import com.MicroService.Security.Repository.UserRepository;
import com.MicroService.Security.Response.ApiResponse;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class AuthService {

    @Autowired
    private PasswordEncoder encoder;    // TO ENCODE THE PASSWORD

    @Autowired
    private UserRepository userRepository;

    public ApiResponse<String> registerUser(UserDto userDto) {

        if (userRepository.existsByUsername(userDto.getUsername())) {
            ApiResponse<String> response = new ApiResponse<>();
            response.setMessage("Registration Failed");
            response.setStatus(400);
            response.setData("User with this username already exists");
            return response;
        }

        if (userRepository.existsByEmail(userDto.getEmail())) {
            ApiResponse<String> response = new ApiResponse<>();
            response.setMessage("Registration Failed");
            response.setStatus(400);
            response.setData("User with this email already exists");
            return response;
        }

        User user = new User();
        BeanUtils.copyProperties(userDto, user);   //  ACT SAME AS MODELMAPPER
        user.setPassword(encoder.encode(userDto.getPassword()));  // SET THE ENCODED PASSWORD TO USER OBJECT
        user.setRole("ROLE_USER");
        userRepository.save(user);

        ApiResponse<String> response = new ApiResponse<>();
        response.setMessage("Registration Successful");
        response.setStatus(201);
        response.setData("User Registered");

        return response;
    }
}

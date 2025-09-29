package com.MicroService.Security.Controller;

import com.MicroService.Security.Entity.User;
import com.MicroService.Security.Payload.LoginDto;
import com.MicroService.Security.Payload.UserDto;
import com.MicroService.Security.Repository.UserRepository;
import com.MicroService.Security.Response.ApiResponse;
import com.MicroService.Security.Service.AuthService;
import com.MicroService.Security.Service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtService jwtService;

    @Autowired
      private UserRepository userRepository;

    @Autowired
    private AuthenticationManager authenticationManager;



    // http://localhost:8080/swagger-ui.html
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> createUser(@RequestBody UserDto userDto) {
        ApiResponse<String> response = authService.registerUser(userDto);
        return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getStatus()));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<String>> login(@RequestBody LoginDto loginDto) {
        ApiResponse<String> response = new ApiResponse<>();
        UsernamePasswordAuthenticationToken token =
                new UsernamePasswordAuthenticationToken(loginDto.getUsername(), loginDto.getPassword());

        try {
            Authentication authentication = authenticationManager.authenticate(token);
            if (authentication.isAuthenticated()) {

                String jwtToken = jwtService.getToken
                        (loginDto.getUsername(), authentication.getAuthorities().iterator().next().getAuthority());

                response.setMessage("Login Successful");
                response.setStatus(200);
                response.setData(jwtToken);
                return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getStatus()));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        response.setMessage("Login Failed");
        response.setStatus(401);

        response.setData("Unauthorized Access");
        return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getStatus()));
    }



    @GetMapping("/get-user")
    public User getUser(@RequestParam String username) {
        return userRepository.findByUsername(username);
    }
}

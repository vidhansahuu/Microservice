package com.MicroService.Security.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/api/v1/welcome")
@RestController
public class WelcomeController {
  @GetMapping("/message")
    public String message(){

        return "Welcome";
    }


}

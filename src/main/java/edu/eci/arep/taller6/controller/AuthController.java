package edu.eci.arep.taller6.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {
    @GetMapping("/login")
    public String login(){
        return "login";
    }
    @GetMapping("/")
    public String main(){
        return "index";
    }
    @GetMapping("/home")
    public String home(){
        return "index";
    }
    @GetMapping("/register")
    public String register(){
        return "register";
    }
}

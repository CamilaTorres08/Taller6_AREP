package edu.eci.arep.taller6.controller;

import edu.eci.arep.taller6.model.DTO.NewUserDTO;
import edu.eci.arep.taller6.model.DTO.UserDTO;
import edu.eci.arep.taller6.service.RegisterService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/register")
@CrossOrigin("*")
public class RegisterController {
    private RegisterService registerService;

    @Autowired
    public RegisterController(RegisterService service){
        this.registerService = service;
    }

    @PostMapping
    public ResponseEntity<NewUserDTO> register(@Valid @RequestBody UserDTO dto){
        return ResponseEntity.ok(registerService.register(dto));
    }
    @GetMapping("/me")
    public Map<String, Object> me(Authentication auth) {
        return Map.of(
                "username", auth.getName(),
                "authorities", auth.getAuthorities().stream().map(a -> a.getAuthority()).toList()
        );
    }
}

package com.project.fitness.Controller;

import com.project.fitness.DTO.LoginRequest;
import com.project.fitness.DTO.LoginResponse;
import com.project.fitness.DTO.RequestUser;
import com.project.fitness.DTO.ResponseUser;
import com.project.fitness.Security.JwtUtils;
import com.project.fitness.Service.UserService;
import com.project.fitness.model.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    private final JwtUtils jwtUtils;

    @GetMapping("/")
    public String Test(){
        return "Hello";
    }
    @PostMapping("/register")
    public ResponseEntity<ResponseUser> register(@Valid @RequestBody RequestUser user){
        return ResponseEntity.ok(userService.register(user));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> Login(@RequestBody LoginRequest loginRequest){
        try{
            User user =userService.authentigate(loginRequest);
            String token =jwtUtils.generateToken(user.getId(),user.getRole().name());

            return ResponseEntity.ok(new LoginResponse(userService.mapToResponse(user), token));

        } catch (AuthenticationException e){
            e.printStackTrace();
            return ResponseEntity.status(401).build();
        }
    }


}

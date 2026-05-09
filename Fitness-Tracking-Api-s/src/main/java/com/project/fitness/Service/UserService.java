package com.project.fitness.Service;

import com.project.fitness.DTO.LoginRequest;
import com.project.fitness.DTO.RequestUser;
import com.project.fitness.DTO.ResponseUser;
import com.project.fitness.Repository.UserRepository;
import com.project.fitness.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    public ResponseUser register(RequestUser register) {
        User user=User.builder()
                .email(register.getEmail())
                .password(passwordEncoder.encode(register.getPassword()))
                .firstName(register.getFirstName())
                .lastName(register.getLastName())
                .role(register.getRole())
                .build();

//        User user= new User(
//                null,
//                register.getEmail(),
//                register.getPassword(),
//                register.getFirstName(),
//                register.getLastName(),
//                Instant.parse("2007-12-03T10:15:30Z").atZone(ZoneOffset.UTC).toLocalDateTime(),
//                Instant.parse("2007-12-03T10:15:30Z").atZone(ZoneOffset.UTC).toLocalDateTime(),
//                List.of(),
//                List.of()
//        );
        User saveUser=userRepository.save(user);
       return mapToResponse(saveUser);
    }

    public ResponseUser mapToResponse(User saveUser) {
        ResponseUser response=new ResponseUser();
        response.setId(saveUser.getId());
        response.setEmail(saveUser.getEmail());
        response.setPassword(saveUser.getPassword());
        response.setFirstName(saveUser.getFirstName());
        response.setLastName(saveUser.getLastName());
        response.setRole(saveUser.getRole());
        response.setCreatedAt(saveUser.getCreatedAt());
        response.setUpdatedAt(saveUser.getUpdatedAt());

        return response;
    }


    public User authentigate(LoginRequest loginRequest) {
        User user =userRepository.findByEmail(loginRequest.getEmail());
        if(user==null) throw new RuntimeException("invaild Credential");

        if(!passwordEncoder.matches(loginRequest.getPassword(),user.getPassword())) {
            throw new RuntimeException("invaild Credential");
        }
        return user;
    }
}

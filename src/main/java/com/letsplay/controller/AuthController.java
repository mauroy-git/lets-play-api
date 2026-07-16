package com.letsplay.controller;



import com.letsplay.dto.AuthResponse;
import com.letsplay.dto.LoginRequest;
import com.letsplay.dto.RegisterRequest;
import com.letsplay.service.AuthService;



import jakarta.validation.Valid;



import lombok.RequiredArgsConstructor;



import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;



import org.springframework.web.bind.annotation.*;





@RestController

@RequestMapping("/auth")

@RequiredArgsConstructor

public class AuthController {




    private final AuthService authService;









    @PostMapping("/register")

    public ResponseEntity<AuthResponse> register(



            @Valid

            @RequestBody RegisterRequest request



    ){





        return ResponseEntity



                .status(HttpStatus.CREATED)



                .body(

                        authService.register(request)

                );



    }









    @PostMapping("/login")

    public ResponseEntity<AuthResponse> login(



            @Valid

            @RequestBody LoginRequest request



    ){





        return ResponseEntity.ok(



                authService.login(request)



        );



    }




}
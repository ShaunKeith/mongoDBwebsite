package com.parkshare.controller;

import com.parkshare.model.UserAccount;
import com.parkshare.repository.UserRepository;
import com.parkshare.security.JwtService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository users;
    private final BCryptPasswordEncoder enc;
    private final JwtService jwt;
    private final AuthenticationManager am;

    public AuthController(UserRepository users, BCryptPasswordEncoder enc, JwtService jwt, AuthenticationManager am){
        this.users = users; this.enc = enc; this.jwt = jwt; this.am = am;
    }

    @PostMapping("/register")
    public Map<String,Object> register(@RequestBody Map<String,String> body){
        var email = body.get("email");
        var password = body.get("password");
        if (email == null || password == null) throw new IllegalArgumentException("Email and password required");

        users.findByEmail(email).ifPresent(u -> { throw new IllegalArgumentException("Email already registered");});

        var u = new UserAccount();
        u.setName(body.getOrDefault("name","User"));
        u.setEmail(email);
        u.setPassword(enc.encode(password));
        u.setRole("USER");
        users.save(u);

        var token = jwt.generate(u.getEmail(), u.getRole());
        return Map.of("token", token, "user", Map.of("email", u.getEmail(), "name", u.getName()));
    }

    @PostMapping("/login")
    public Map<String,Object> login(@RequestBody Map<String,@NotBlank String> body){
        var email = body.get("email"); var pwd = body.get("password");
        am.authenticate(new UsernamePasswordAuthenticationToken(email, pwd));
        var role = users.findByEmail(email).map(UserAccount::getRole).orElse("USER");
        var token = jwt.generate(email, role);
        return Map.of("token", token, "user", Map.of("email", email));
    }
}

package com.societysync.controller;
import com.societysync.model.*;
import com.societysync.repo.UserRepo;
import com.societysync.security.JwtService;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final UserRepo users; private final PasswordEncoder encoder; private final JwtService jwt;
 public AuthController(UserRepo u,PasswordEncoder e,JwtService j){users=u;encoder=e;jwt=j;}
 @PostMapping("/login") public ResponseEntity<?> login(@RequestBody Map<String,String> b){
  AppUser u=users.findByEmail(b.get("email")).orElse(null);
  if(u==null || !encoder.matches(b.getOrDefault("password",""),u.password))return ResponseEntity.status(401).body(Map.of("message","Invalid email or password"));
  return ResponseEntity.ok(Map.of("token",jwt.create(u.email,u.role.name()),"name",u.name,"email",u.email,"role",u.role.name()));
 }
 @PostMapping("/register") public ResponseEntity<?> register(@RequestBody Map<String,String> b){
  if(b.get("name")==null||b.get("email")==null||b.get("password")==null||b.get("password").length()<6)return ResponseEntity.badRequest().body(Map.of("message","Name, email and password (minimum 6 characters) are required"));
  if(users.findByEmail(b.get("email")).isPresent())return ResponseEntity.badRequest().body(Map.of("message","Email already registered"));
  users.save(new AppUser(b.get("name"),b.get("email"),encoder.encode(b.get("password")),Role.RESIDENT,b.get("phone")));
  return ResponseEntity.ok(Map.of("message","Resident account created"));
 }
}

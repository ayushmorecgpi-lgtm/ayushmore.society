package com.societysync.config;
import com.societysync.model.*;
import com.societysync.repo.UserRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class DataSeeder {
 @Bean CommandLineRunner seed(UserRepo users,PasswordEncoder encoder){return args->{
  add(users,encoder,"Society Admin","admin@society.com","Admin@123",Role.ADMIN);
  add(users,encoder,"Demo Resident","resident@society.com","Resident@123",Role.RESIDENT);
  add(users,encoder,"Security Staff","security@society.com","Security@123",Role.SECURITY);
  add(users,encoder,"Maintenance Staff","maintenance@society.com","Staff@123",Role.MAINTENANCE);
 };}
 private void add(UserRepo r,PasswordEncoder e,String n,String email,String pass,Role role){
  if(r.findByEmail(email).isEmpty())r.save(new AppUser(n,email,e.encode(pass),role,"9999999999"));
 }
}

package com.societysync.repo;
import com.societysync.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface UserRepo extends JpaRepository<AppUser,Long> { Optional<AppUser> findByEmail(String email); }

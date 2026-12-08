package com.societysync.security;
import com.societysync.repo.UserRepo;
import com.societysync.model.AppUser;
import jakarta.servlet.*; import jakarta.servlet.http.*;
import org.springframework.stereotype.Component; import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.io.IOException; import java.util.List;
@Component
public class JwtFilter extends OncePerRequestFilter {
 private final JwtService jwt; private final UserRepo users;
 public JwtFilter(JwtService j,UserRepo u){jwt=j;users=u;}
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
  String h=req.getHeader("Authorization");
  if(h!=null && h.startsWith("Bearer ")){try{
   AppUser u=users.findByEmail(jwt.email(h.substring(7))).orElse(null);
   if(u!=null) SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(u.email,null,List.of(new SimpleGrantedAuthority("ROLE_"+u.role.name()))));
  }catch(Exception ignored){}}
  chain.doFilter(req,res);
 }
}

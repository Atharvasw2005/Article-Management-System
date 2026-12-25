package com.example.ArticalManagementSystem.config;

import com.example.ArticalManagementSystem.Services.JwtService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Configuration
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
               String authHeader = request.getHeader("Authorization");
                String token = null;
               if(authHeader != null && authHeader.startsWith("Bearer ")){
                   token = authHeader.substring(7);

                   if(SecurityContextHolder.getContext().getAuthentication() == null) {
                       Claims claim = jwtService.verifyTokenAndExtractAllClaim(token);
                       if (!jwtService.isTokenExpired(token)) {
                           UsernamePasswordAuthenticationToken authToken
                                   = new UsernamePasswordAuthenticationToken(claim.getSubject(),null,List.of(
                                   new SimpleGrantedAuthority(
                                           "ROLE_" + claim.get("roles", String.class)
                                   )));
                           System.out.println(authToken);

                           authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                           SecurityContextHolder.getContext()
                                   .setAuthentication(authToken);
                       }
                   }

               }
               filterChain.doFilter(request, response);
    }
}

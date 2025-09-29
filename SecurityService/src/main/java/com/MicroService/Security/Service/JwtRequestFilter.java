package com.MicroService.Security.Service;

import com.MicroService.Security.Config.CustomUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Service
public class JwtRequestFilter extends OncePerRequestFilter {


    @Autowired
     private JwtService jwtService;
    
    @Autowired 
     private CustomUserDetailsService customUserDetailsService;


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
     String BearerToken =  request.getHeader("Authorization");

      if(BearerToken!=null&& BearerToken.startsWith("Bearer ")){
          String JwtToken = BearerToken.substring(7);

          String username = jwtService.verifytokenToGetUsername(JwtToken);

          if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
              var userObject = customUserDetailsService.loadUserByUsername(username);
              var authToken = new UsernamePasswordAuthenticationToken(
                      userObject, null, userObject.getAuthorities());

              authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
              SecurityContextHolder.getContext().setAuthentication(authToken);
          }

      }

           filterChain.doFilter(request,response);

    }
}

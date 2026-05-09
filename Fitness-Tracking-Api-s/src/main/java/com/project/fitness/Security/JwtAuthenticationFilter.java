package com.project.fitness.Security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils;
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        System.out.println("Authentication filter called ");
        try{
            String jwt = parseJwt(request);
            if(jwt !=null && jwtUtils.validToken(jwt)){
                System.out.println("Token 3 :"+jwt);
                String UserId=jwtUtils.getUserIdFromToken(jwt);
                Claims claims=jwtUtils.getClaim(jwt);
                List<?> roles = claims.get("roles", List.class);
                System.out.println("Roles: " + roles);
                List<GrantedAuthority> authorities = new java.util.ArrayList<>();
                if(roles != null){
                    for (Object roleObj : roles) {
                        String roleStr = "";
                        if (roleObj instanceof String) {
                            roleStr = (String) roleObj;
                        } else if (roleObj instanceof java.util.Map) {
                            roleStr = (String) ((java.util.Map<?, ?>) roleObj).get("authority");
                        }
                        if (roleStr != null && !roleStr.isEmpty()) {
                            authorities.add(new SimpleGrantedAuthority(roleStr));
                        }
                    }
                }
                UsernamePasswordAuthenticationToken authenticationToken=
                        new UsernamePasswordAuthenticationToken(UserId,null,authorities);
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        filterChain.doFilter(request,response);
    }

    private String parseJwt(HttpServletRequest request) {
        String jwt =jwtUtils.getJwtFromHeader(request);
        return jwt;
    }
}

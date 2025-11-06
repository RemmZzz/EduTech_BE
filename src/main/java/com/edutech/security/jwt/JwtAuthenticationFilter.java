package com.edutech.security.jwt;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil; private final UserDetailsService uds;
    public JwtAuthenticationFilter(JwtUtil j, UserDetailsService u){ this.jwtUtil=j; this.uds=u; }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
        String h=req.getHeader(HttpHeaders.AUTHORIZATION);
        if(h!=null && h.startsWith("Bearer ")){ String t=h.substring(7);
            try{ String email=jwtUtil.getSubject(t);
                if(email!=null && SecurityContextHolder.getContext().getAuthentication()==null){
                    UserDetails d=uds.loadUserByUsername(email);
                    var at=new UsernamePasswordAuthenticationToken(d,null,d.getAuthorities());
                    at.setDetails(new WebAuthenticationDetailsSource().buildDetails(req)); SecurityContextHolder.getContext().setAuthentication(at);
                } }catch(Exception ignored){}
        } chain.doFilter(req,res);
    }
}

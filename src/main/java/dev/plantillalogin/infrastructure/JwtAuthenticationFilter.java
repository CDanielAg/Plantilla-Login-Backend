package dev.plantillalogin.infrastructure;

import io.jsonwebtoken.Jwts;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final SecurityAdapters keys;
    JwtAuthenticationFilter(SecurityAdapters keys){this.keys=keys;}
    protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
        String header=req.getHeader("Authorization");
        if(header!=null&&header.startsWith("Bearer "))try{
            var claims=Jwts.parser().verifyWith(keys.publicKey()).requireIssuer(keys.issuer()).requireAudience(keys.audience()).build().parseSignedClaims(header.substring(7)).getPayload();
            var auth=new UsernamePasswordAuthenticationToken(UUID.fromString(claims.getSubject()),null,List.of());
            SecurityContextHolder.getContext().setAuthentication(auth);
        }catch(Exception ignored){SecurityContextHolder.clearContext();}
        chain.doFilter(req,res);
    }
}


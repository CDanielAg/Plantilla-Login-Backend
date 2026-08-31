package dev.plantillalogin.infrastructure;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.context.annotation.*;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.*;
import org.springframework.security.web.csrf.*;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Configuration
class SecurityConfig {
    @Bean SecurityFilterChain security(HttpSecurity http,JwtAuthenticationFilter jwt)throws Exception{
        var csrf=CookieCsrfTokenRepository.withHttpOnlyFalse(); csrf.setCookiePath("/");
        http.csrf(c->c.csrfTokenRepository(csrf).ignoringRequestMatchers("/api/v1/auth/register","/api/v1/auth/verify-email","/api/v1/auth/resend-verification","/api/v1/auth/login","/api/v1/auth/forgot-password","/api/v1/auth/reset-password"))
          .authorizeHttpRequests(a->a.requestMatchers("/api/v1/auth/**","/actuator/health/**").permitAll().anyRequest().authenticated())
          .sessionManagement(s->s.sessionCreationPolicy(org.springframework.security.config.http.SessionCreationPolicy.STATELESS))
          .httpBasic(b->b.disable()).formLogin(f->f.disable())
          .headers(h->h.contentSecurityPolicy(c->c.policyDirectives("default-src 'none'; frame-ancestors 'none'")))
          .addFilterBefore(jwt,UsernamePasswordAuthenticationFilter.class).addFilterAfter(new CsrfCookieFilter(),JwtAuthenticationFilter.class);
        return http.build();
    }
    static class CsrfCookieFilter extends OncePerRequestFilter {
        protected void doFilterInternal(HttpServletRequest r,HttpServletResponse s,FilterChain c)throws ServletException,IOException{var token=(CsrfToken)r.getAttribute(CsrfToken.class.getName());if(token!=null)token.getToken();c.doFilter(r,s);}
    }
}


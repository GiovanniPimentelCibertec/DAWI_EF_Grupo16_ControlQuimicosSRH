package com.cibertec.quimicos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/api/usuarios/**").hasRole("SISTEMAS")
                        .requestMatchers("/api/historial/**").hasAnyRole("LOGISTICA", "PLANTA", "SISTEMAS")
                        .requestMatchers(HttpMethod.GET, "/api/operarios/dni/*").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/operarios/**", "/api/ingresos/**")
                        .hasAnyRole("LOGISTICA", "PLANTA", "SISTEMAS")
                        .requestMatchers(HttpMethod.GET, "/api/**").authenticated()
                        .requestMatchers("/api/quimicos/**", "/api/operarios/**").hasRole("SISTEMAS")
                        .requestMatchers(HttpMethod.POST, "/api/consumos").authenticated()
                        .requestMatchers("/api/consumos/**").hasAnyRole("PLANTA", "SISTEMAS")
                        .requestMatchers("/api/ingresos/**").hasAnyRole("LOGISTICA", "SISTEMAS")
                        .anyRequest().authenticated())
                .httpBasic(basic -> basic.authenticationEntryPoint((request, response, ex) ->
                        responder(response, 401, "Debe iniciar sesión")))
                .exceptionHandling(errores -> errores.accessDeniedHandler((request, response, ex) ->
                        responder(response, 403, "Su rol no tiene permiso para esta operación")));
        return http.build();
    }

    private void responder(jakarta.servlet.http.HttpServletResponse response, int estado, String detalle)
            throws java.io.IOException {
        response.setStatus(estado);
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"status\":" + estado + ",\"detail\":\"" + detalle + "\"}");
    }
}

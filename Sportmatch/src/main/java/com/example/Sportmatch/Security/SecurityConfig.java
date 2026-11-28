package com.example.Sportmatch.Security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Autowired
    private JwtUtil jwtUtil;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(error -> error.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**", "/error").permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/usuarios/registrar", "/usuarios/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/deportes/**", "/ubicaciones/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/actividades/organizador/**").hasRole("ORGANIZADOR")
                        .requestMatchers(HttpMethod.GET, "/actividades/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/actividades/**").hasRole("ORGANIZADOR")
                        .requestMatchers(HttpMethod.PUT, "/actividades/**").hasRole("ORGANIZADOR")
                        .requestMatchers("/jugadores/**").hasRole("JUGADOR")
                        .requestMatchers(HttpMethod.POST, "/participaciones/unirse").hasRole("JUGADOR")
                        .requestMatchers(HttpMethod.GET, "/participaciones/mis_participaciones").hasRole("JUGADOR")
                        .requestMatchers(HttpMethod.DELETE, "/participaciones/actividad/**").hasRole("JUGADOR")
                        .requestMatchers(HttpMethod.PUT, "/participaciones/**").hasRole("ORGANIZADOR")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(new JwtFiltro(jwtUtil), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}

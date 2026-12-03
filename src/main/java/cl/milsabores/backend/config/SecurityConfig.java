package cl.milsabores.backend.config;

import cl.milsabores.backend.security.JwtFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtFilter jwtFilter) throws Exception {
                return http
                                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                                .csrf(csrf -> csrf.disable())
                                .sessionManagement(
                                                sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .exceptionHandling(errores -> errores
                                                .authenticationEntryPoint(
                                                                (request, response, error) -> response.sendError(401))
                                                .accessDeniedHandler(
                                                                (request, response, error) -> response.sendError(403)))
                                .authorizeHttpRequests(reglas -> reglas
                                                .requestMatchers("/error", "/swagger-ui/**", "/swagger-ui.html",
                                                                "/v3/api-docs/**")
                                                .permitAll()
                                                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                                                .requestMatchers(HttpMethod.POST, "/api/v1/auth/registro",
                                                                "/api/v1/auth/login")
                                                .permitAll()
                                                .requestMatchers("/api/v1/auth/renovar", "/api/v1/usuarios/mi-perfil")
                                                .authenticated()
                                                .requestMatchers("/api/v1/usuarios", "/api/v1/usuarios/**")
                                                .hasRole("ADMIN")
                                                .requestMatchers(HttpMethod.GET, "/api/v1/productos",
                                                                "/api/v1/productos/**",
                                                                "/api/v1/categorias", "/api/v1/categorias/**")
                                                .permitAll()
                                                .requestMatchers("/api/v1/productos", "/api/v1/productos/**",
                                                                "/api/v1/categorias", "/api/v1/categorias/**")
                                                .hasRole("ADMIN")
                                                .requestMatchers(HttpMethod.GET, "/api/v1/recetas").permitAll()
                                                .requestMatchers(HttpMethod.POST, "/api/v1/recetas", "/api/v1/mensajes")
                                                .permitAll()
                                                .requestMatchers( "/api/v1/cuenta/**", "/api/v1/cuenta")
                                                .hasRole("CLIENTE")
                                                .requestMatchers(HttpMethod.GET, "/api/v1/pedidos/clientes")
                                                .hasAnyRole("ADMIN", "VENDEDOR")
                                                .requestMatchers(HttpMethod.POST, "/api/v1/pedidos/mostrador")
                                                .hasAnyRole("ADMIN", "VENDEDOR")
                                                .requestMatchers(HttpMethod.GET, "/api/v1/pedidos",
                                                                "/api/v1/pedidos/**")
                                                .hasAnyRole("ADMIN", "VENDEDOR", "CLIENTE")
                                                .requestMatchers(HttpMethod.POST, "/api/v1/pedidos").hasRole("CLIENTE")
                                                .requestMatchers("/api/v1/pedidos/**", "/api/v1/mensajes",
                                                                "/api/v1/mensajes/**")
                                                .hasRole("ADMIN")
                                                .requestMatchers(HttpMethod.GET, "/api/v1/boletas", "/api/v1/boletas/**")
                                                .hasAnyRole("ADMIN", "VENDEDOR", "CLIENTE")
                                                .anyRequest().denyAll())
                                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                                .build();
        }

        @Bean
        public CorsConfigurationSource corsConfigurationSource() {
                CorsConfiguration cors = new CorsConfiguration();
                cors.setAllowedOrigins(List.of("http://localhost:5173", "http://127.0.0.1:5173",
                                "http://localhost:5174", "http://127.0.0.1:5174"));
                cors.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
                cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));
                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", cors);
                return source;
        }
}

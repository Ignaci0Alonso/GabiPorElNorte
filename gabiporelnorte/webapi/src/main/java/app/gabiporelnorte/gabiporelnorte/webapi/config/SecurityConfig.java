package app.gabiporelnorte.gabiporelnorte.webapi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            // Cookie XSRF-TOKEN legible por el front, que la reenvia en la cabecera X-XSRF-TOKEN
            .csrf(csrf -> csrf.spa())
            .formLogin(form -> form
                .loginProcessingUrl("/webapi/auth/login")
                .usernameParameter("login")
                .successHandler((request, response, authentication) -> response.setStatus(HttpStatus.OK.value()))
                // 403: credenciales correctas pero email sin confirmar
                .failureHandler((request, response, exception) -> response.sendError(exception instanceof DisabledException
                        ? HttpStatus.FORBIDDEN.value()
                        : HttpStatus.UNAUTHORIZED.value())))
            .logout(logout -> logout
                .logoutUrl("/webapi/auth/logout")
                .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler()))
            .exceptionHandling(exception -> exception.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            // El orden importa: las rutas /me antes que las de administrador
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/error").permitAll()
                .requestMatchers("/webapi/auth/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/webapi/experiencias/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/webapi/personalizar").permitAll()
                .requestMatchers("/webapi/usuarios/me/**", "/webapi/reservas/me").authenticated()
                .requestMatchers("/webapi/experiencias/**", "/webapi/reservas/**", "/webapi/usuarios/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}

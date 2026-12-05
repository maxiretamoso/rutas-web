package ar.rutas.web.seguridad;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class AccesoWeb {
    @Bean
    SecurityFilterChain seguridad(HttpSecurity http) throws Exception {
        return http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/gestion", "/gestion/**").hasRole("OPERACIONES")
                .requestMatchers(HttpMethod.GET, "/api/v1/viajes", "/interfaz/cartelera.js",
                                 "/interacciones.js", "/busqueda.js", "/rutas.svg").permitAll()
                .requestMatchers("/", "/informes", "/acceso", "/salud", "/estilos.css", "/error").permitAll()
                .anyRequest().denyAll())
            .formLogin(form -> form.loginPage("/acceso").loginProcessingUrl("/acceso").defaultSuccessUrl("/gestion", true))
            .logout(form -> form.logoutUrl("/salir").logoutSuccessUrl("/"))
            .headers(headers -> headers.contentSecurityPolicy(policy -> policy.policyDirectives(
                "default-src 'self'; script-src 'self'; style-src 'self'; object-src 'none'; base-uri 'self'; frame-ancestors 'none'; form-action 'self'")))
            .build();
    }

    @Bean
    BCryptPasswordEncoder contrasenias() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    UserDetailsService operadores(@Value("${rutas.admin.usuario}") String usuario,
                                  @Value("${rutas.admin.hash}") String hash) {
        return solicitado -> {
            if (hash.isBlank() || !usuario.equals(solicitado)) {
                throw new UsernameNotFoundException("Usuario no disponible.");
            }
            return User.withUsername(usuario).password(hash).roles("OPERACIONES").build();
        };
    }
}

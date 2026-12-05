package ar.rutas.web;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class RutasWeb {
    public static void main(String[] args) {
        SpringApplication.run(RutasWeb.class, args);
    }

    @Bean
    Clock reloj() {
        return Clock.system(ZoneId.of("America/Argentina/Buenos_Aires"));
    }
}

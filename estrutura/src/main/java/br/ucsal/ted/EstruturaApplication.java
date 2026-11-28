package br.ucsal.ted;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * MS Estrutura - IES (/api/ies), Centros Acadêmicos (/api/centros-academicos) e Cursos (/api/cursos).
 * Registra-se no Eureka com o nome "ms-estrutura".
 */
@SpringBootApplication
public class EstruturaApplication {

    public static void main(String[] args) {
        SpringApplication.run(EstruturaApplication.class, args);
    }
}

package br.ucsal.ted;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * MS Disciplinas - CRUD, listagem, inativação e reativação de disciplinas (/api/disciplinas).
 * Registra-se no Eureka com o nome "ms-disciplinas".
 */
@SpringBootApplication
public class DisciplinasApplication {

    public static void main(String[] args) {
        SpringApplication.run(DisciplinasApplication.class, args);
    }
}

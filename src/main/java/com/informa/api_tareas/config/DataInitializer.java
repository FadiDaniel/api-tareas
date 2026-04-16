package com.informa.api_tareas.config;

import com.informa.api_tareas.entity.Tarea;
import com.informa.api_tareas.entity.enums.EstadoTarea;
import com.informa.api_tareas.repository.TareaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Componente que se ejecuta al iniciar la aplicación para poblar la base de datos con datos de prueba.
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final TareaRepository repository;

    @Override
    public void run(String... args) throws Exception {
        if (repository.count() == 0) {
            OffsetDateTime ahora = OffsetDateTime.now();

            Tarea tarea1 = new Tarea(
                    null,
                    "Poblar base de datos",
                    "Agregar tareas de ejemplo para pruebas",
                    EstadoTarea.PENDIENTE,
                    ahora,
                    ahora);

            Tarea tarea2 = new Tarea(
                    null,
                    "Entregar prueba técnica",
                    "Enviar el repositorio de GitHub con el README",
                    EstadoTarea.COMPLETADA,
                    ahora,
                    ahora
            );

            Tarea tarea3 = new Tarea(
                    null,
                    "Revisar código",
                    "Revisar el código enviado para la prueba técnica",
                    EstadoTarea.PENDIENTE,
                    ahora,
                    ahora
            );

            repository.saveAll(List.of(tarea1, tarea2, tarea3));

            System.out.println(">> Base de datos inicializada con datos de prueba.");
        }
    }
}

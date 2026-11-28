package com.example.demo.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

// Exibe no terminal os endereços úteis quando a aplicação termina de subir.
@Component
public class StartupInfo {
    private static final Logger log = LoggerFactory.getLogger(StartupInfo.class);

    private final Environment env;

    public StartupInfo(Environment env) {
        this.env = env;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void exibirEnderecos() {
        String porta = env.getProperty("local.server.port", env.getProperty("server.port", "8080"));
        String base = "http://localhost:" + porta;
        log.info("""

                ----------------------------------------------------------
                  API de Controle de Frotas no ar!
                  API:        {}
                  Swagger UI: {}/swagger-ui.html
                ----------------------------------------------------------""", base, base);
    }
}

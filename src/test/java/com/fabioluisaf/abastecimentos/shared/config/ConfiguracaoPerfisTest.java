package com.fabioluisaf.abastecimentos.shared.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.core.env.Environment;

class ConfiguracaoPerfisTest {

  private static ApplicationContextRunner contextRunner(final String... perfis) {
    return new ApplicationContextRunner()
        .withInitializer(contexto -> contexto.getEnvironment().setActiveProfiles(perfis))
        .withInitializer(new ConfigDataApplicationContextInitializer());
  }

  @Test
  void padraoSeguroSemDocumentacaoEComTailscale() {
    contextRunner()
        .run(contexto -> {
          final Environment ambiente = contexto.getEnvironment();

          assertEquals("false", ambiente.getProperty("springdoc.api-docs.enabled"));
          assertEquals("false", ambiente.getProperty("springdoc.swagger-ui.enabled"));
          assertEquals("tailscale", ambiente.getProperty("api.identidade.provedor"));
          assertNull(ambiente.getProperty("logging.level.org.hibernate.SQL"));
        });
  }

  @Test
  void desenvolvimentoComDocumentacaoSqlEUsuarioFixo() {
    contextRunner("dev")
        .run(contexto -> {
          final Environment ambiente = contexto.getEnvironment();

          assertEquals("true", ambiente.getProperty("springdoc.swagger-ui.enabled"));
          assertEquals("DEBUG", ambiente.getProperty("logging.level.org.hibernate.SQL"));
          assertEquals("fixo", ambiente.getProperty("api.identidade.provedor"));
          assertEquals("dev@local", ambiente.getProperty("api.identidade.fixo.sujeito"));
        });
  }

  @Test
  void producaoSemDocumentacaoESemSql() {
    contextRunner("prod")
        .run(contexto -> {
          final Environment ambiente = contexto.getEnvironment();

          assertEquals("false", ambiente.getProperty("springdoc.swagger-ui.enabled"));
          assertEquals("WARN", ambiente.getProperty("logging.level.org.hibernate.SQL"));
          assertEquals("tailscale", ambiente.getProperty("api.identidade.provedor"));
        });
  }
}

package local.genesis.starter;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class StarterTest {
  @Test
  void containsAutoConfigurationAndWebRuntimeWithoutConfiguringAuthentication() throws Exception {
    var loader = getClass().getClassLoader();
    try (var imports =
        loader.getResourceAsStream(
            "META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports")) {
      assertNotNull(imports);
      assertTrue(
          new String(imports.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8)
              .contains("local.genesis.boot.GenesisUiAutoConfiguration"));
    }
    assertNotNull(Class.forName("org.springframework.web.servlet.DispatcherServlet"));
    assertNotNull(Class.forName("local.genesis.boot.MetadataController"));
    assertThrows(
        ClassNotFoundException.class,
        () ->
            Class.forName(
                "org.springframework.security.config.annotation.web.configuration.EnableWebSecurity"));
  }
}

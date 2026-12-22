package local.genesis.demo;

import static org.junit.jupiter.api.Assertions.*;

import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import local.genesis.boot.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.context.*;
import org.springframework.context.annotation.*;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;

class DemoTest {
  private static final AtomicReference<ConfigurableApplicationContext> captured =
      new AtomicReference<>();

  @Configuration(proxyBeanMethods = false)
  public static class Capture {
    @Bean
    ApplicationListener<ContextRefreshedEvent> listener() {
      return event -> captured.set((ConfigurableApplicationContext) event.getApplicationContext());
    }
  }

  @Test
  void runsRealHttpServerWithStandardAuthenticationAndAutoConfiguredStarter() throws Exception {
    DemoApplication.main(
        new String[] {
          "--server.port=0",
          "--spring.main.banner-mode=off",
          "--spring.main.sources=" + Capture.class.getName(),
          "--GENESIS_DEMO_PASSWORD=integration-password"
        });
    try (var context = captured.get()) {
      assertNotNull(context);
      assertInstanceOf(
          org.springframework.security.web.SecurityFilterChain.class, context.getBean("security"));
      var port = ((WebServerApplicationContext) context).getWebServer().getPort();
      var base = "http://127.0.0.1:" + port + "/api/ui/v1/resources";
      var client = HttpClient.newHttpClient();
      var unauthorized =
          client.send(
              HttpRequest.newBuilder(URI.create(base + "?role=METADATA"))
                  .header("X-Roles", "METADATA")
                  .build(),
              HttpResponse.BodyHandlers.ofString());
      assertEquals(401, unauthorized.statusCode());
      assertFalse(unauthorized.body().contains("Exception"));
      var authorization =
          "Basic "
              + Base64.getEncoder()
                  .encodeToString("demo:integration-password".getBytes(StandardCharsets.UTF_8));
      for (var suffix : List.of("", "/customer", "/customer/views/form")) {
        var result =
            client.send(
                HttpRequest.newBuilder(URI.create(base + suffix))
                    .header("Authorization", authorization)
                    .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, result.statusCode());
        if (!suffix.isEmpty()) {
          var mapper = tools.jackson.databind.json.JsonMapper.builder().build();
          assertEquals(
              mapper.readTree(getClass().getResourceAsStream("/customer.json")),
              mapper.readTree(result.body()));
        }

        assertEquals(
            "no-store, private", result.headers().firstValue("Cache-Control").orElseThrow());
        assertFalse(result.body().contains("password"));
        assertFalse(result.body().contains("local.genesis"));
        assertTrue(result.body().contains("customer"));
      }
      var missing =
          client.send(
              HttpRequest.newBuilder(URI.create(base + "/private"))
                  .header("Authorization", authorization)
                  .build(),
              HttpResponse.BodyHandlers.ofString());
      assertEquals(404, missing.statusCode());
      assertTrue(missing.body().contains("metadata.not-found"));
      var users = context.getBean(UserDetailsService.class);
      var user = users.loadUserByUsername("demo");
      assertTrue(
          PasswordEncoderFactories.createDelegatingPasswordEncoder()
              .matches("integration-password", user.getPassword()));
      assertEquals("ROLE_METADATA", user.getAuthorities().iterator().next().getAuthority());
      var policy = context.getBean(MetadataAccessPolicy.class);
      assertFalse(
          policy.isAllowed(
              UsernamePasswordAuthenticationToken.authenticated("other", "", List.of()),
              "customer"));
      assertFalse(
          policy.isAllowed(
              UsernamePasswordAuthenticationToken.authenticated(
                  "other", "", List.of(new SimpleGrantedAuthority("ROLE_OTHER"))),
              "customer"));
      assertTrue(
          policy.isAllowed(
              UsernamePasswordAuthenticationToken.authenticated("demo", "", user.getAuthorities()),
              "customer"));
      var contributor =
          context.getBean(
              "currencyContributor", local.genesis.core.metadata.MetadataContributor.class);
      assertEquals(
          "currency",
          contributor
              .contribute(DemoApplication.Customer.class, "creditLimit", java.math.BigDecimal.class)
              .orElseThrow()
              .component());
      assertTrue(
          contributor.contribute(DemoApplication.Customer.class, "name", String.class).isEmpty());
      assertEquals(
          List.of("ACTIVE", "INACTIVE"),
          Arrays.stream(DemoApplication.Status.values()).map(Enum::name).toList());
      assertEquals(DemoApplication.Status.ACTIVE, DemoApplication.Status.valueOf("ACTIVE"));
      var customer =
          new DemoApplication.Customer(
              java.math.BigDecimal.TEN, "Name", "secret", DemoApplication.Status.ACTIVE);
      assertEquals(java.math.BigDecimal.TEN, customer.creditLimit());
      assertEquals("Name", customer.name());
      assertEquals("secret", customer.password());
      assertEquals(DemoApplication.Status.ACTIVE, customer.status());
      assertThrows(
          IllegalStateException.class,
          () ->
              new DemoApplication()
                  .demoUsers(new org.springframework.core.env.StandardEnvironment()));
    }
  }
}

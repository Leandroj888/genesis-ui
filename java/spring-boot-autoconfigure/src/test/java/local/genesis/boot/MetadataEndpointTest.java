package local.genesis.boot;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.util.*;
import java.util.concurrent.*;
import local.genesis.contract.SchemaGenerator;
import local.genesis.core.metadata.*;
import local.genesis.json.MetadataJsonCodec;
import org.junit.jupiter.api.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class MetadataEndpointTest {
  record Customer(String name, String password, long creditLimit) {}

  private final ResourceRegistry registry = new ResourceRegistry();
  private final MetadataJsonCodec codec = new MetadataJsonCodec();

  MetadataEndpointTest() {
    registry.register("customer", Customer.class, Set.of("password"));
  }

  private void login(String user) {
    SecurityContextHolder.getContext()
        .setAuthentication(
            UsernamePasswordAuthenticationToken.authenticated(user, "secret", List.of()));
  }

  private MetadataEndpointService service(MetadataAccessPolicy policy) {
    return new MetadataEndpointService(
        registry,
        new SchemaGenerator(),
        codec,
        policy,
        auth -> Map.of("user", auth.getName()),
        List.of(
            (metadata, context) ->
                new ResourceMetadata(
                    metadata.id(),
                    metadata.properties().stream()
                        .filter(
                            field ->
                                context.get("user").equals("admin")
                                    || !field.name().equals("creditLimit"))
                        .toList())),
        MetadataObserver.none());
  }

  @AfterEach
  void clear() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void requiresTrustedAuthenticationAndConcealsDeniedOrUnknownResources() {
    var service = service((a, r) -> true);
    assertEquals(401, assertThrows(MetadataAccessException.class, service::resources).status());
    SecurityContextHolder.getContext()
        .setAuthentication(UsernamePasswordAuthenticationToken.unauthenticated("admin", "secret"));
    assertEquals(
        401,
        assertThrows(MetadataAccessException.class, () -> service.resource("customer")).status());
    SecurityContextHolder.getContext()
        .setAuthentication(
            new AnonymousAuthenticationToken(
                "key", "admin", List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
    assertEquals(401, assertThrows(MetadataAccessException.class, service::resources).status());
    login("admin");
    assertEquals(
        404,
        assertThrows(MetadataAccessException.class, () -> service.resource("unknown")).status());
    assertEquals(
        404,
        assertThrows(MetadataAccessException.class, () -> service.view("customer", "grid"))
            .status());
    var denied = service((a, r) -> false);
    assertEquals(
        404,
        assertThrows(MetadataAccessException.class, () -> denied.resource("customer")).status());
    assertEquals(codec.writeCatalog(List.of()), denied.resources());
    assertTrue(service.resources().contains("customer"));
  }

  @Test
  void servesAllThreeRoutesAndSanitizesFailures() throws Exception {
    var mvc =
        MockMvcBuilders.standaloneSetup(new MetadataController(service((a, r) -> true)))
            .setControllerAdvice(new MetadataErrorHandler(codec))
            .build();
    var unauthorized =
        mvc.perform(get("/api/ui/v1/resources").header("X-Roles", "ADMIN").param("user", "admin"))
            .andReturn()
            .getResponse();
    assertEquals(401, unauthorized.getStatus());
    assertEquals(codec.writeProblem(401), unauthorized.getContentAsString());
    login("reader");
    for (var path :
        List.of(
            "/api/ui/v1/resources",
            "/api/ui/v1/resources/customer",
            "/api/ui/v1/resources/customer/views/form")) {
      var response =
          mvc.perform(get(path).header("X-Roles", "ADMIN").param("user", "admin"))
              .andReturn()
              .getResponse();
      assertEquals(200, response.getStatus());
      assertEquals("application/json", response.getContentType());
      assertEquals("no-store, private", response.getHeader("Cache-Control"));
      assertEquals(List.of("Authorization", "Cookie"), response.getHeaders("Vary"));
      assertEquals("nosniff", response.getHeader("X-Content-Type-Options"));
      assertFalse(response.getContentAsString().contains("password"));
      assertFalse(response.getContentAsString().contains("creditLimit"));
    }
    var missing = mvc.perform(get("/api/ui/v1/resources/missing")).andReturn().getResponse();
    assertEquals(404, missing.getStatus());
    assertEquals("application/problem+json", missing.getContentType());
    assertEquals(codec.writeProblem(404), missing.getContentAsString());
    var broken =
        MockMvcBuilders.standaloneSetup(
                new MetadataController(
                    service(
                        (a, r) -> {
                          throw new IllegalStateException("private.Secret");
                        })))
            .setControllerAdvice(new MetadataErrorHandler(codec))
            .build();
    var failure = broken.perform(get("/api/ui/v1/resources/customer")).andReturn().getResponse();
    assertEquals(500, failure.getStatus());
    assertEquals(codec.writeProblem(500), failure.getContentAsString());
    assertEquals("Metadados indisponíveis.", new MetadataAccessException(404).getMessage());
  }

  @Test
  void isolatesConcurrentServerContextsAndSharedMetadata() throws Exception {
    var service = service((a, r) -> true);
    try (var executor = Executors.newFixedThreadPool(6)) {
      var jobs = new ArrayList<Callable<Void>>();
      for (int i = 0; i < 60; i++) {
        final var user = i % 2 == 0 ? "admin" : "reader";
        jobs.add(
            () -> {
              try {
                login(user);
                var value = service.resource("customer");
                assertEquals(user.equals("admin"), value.contains("creditLimit"));
                assertFalse(value.contains("password"));
                return null;
              } finally {
                clear();
              }
            });
      }
      for (var future : executor.invokeAll(jobs)) future.get();
    }
    assertEquals(
        List.of("creditLimit", "name"),
        registry.metadata("customer").properties().stream().map(PropertyMetadata::name).toList());
  }
}

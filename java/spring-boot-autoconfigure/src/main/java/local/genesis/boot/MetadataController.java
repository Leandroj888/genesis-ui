package local.genesis.boot;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ui/v1/resources")
public final class MetadataController {
  private final MetadataEndpointService service;

  public MetadataController(MetadataEndpointService service) {
    this.service = service;
  }

  @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<String> resources() {
    return response(service.resources(), MediaType.APPLICATION_JSON, 200);
  }

  @GetMapping(value = "/{resource}", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<String> resource(@PathVariable("resource") String resource) {
    return response(service.resource(resource), MediaType.APPLICATION_JSON, 200);
  }

  @GetMapping(value = "/{resource}/views/{view}", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<String> view(
      @PathVariable("resource") String resource, @PathVariable("view") String view) {
    return response(service.view(resource, view), MediaType.APPLICATION_JSON, 200);
  }

  static ResponseEntity<String> response(String body, MediaType type, int status) {
    return ResponseEntity.status(status)
        .contentType(type)
        .header("Cache-Control", "no-store, private")
        .header("Vary", "Authorization", "Cookie")
        .header("X-Content-Type-Options", "nosniff")
        .body(body);
  }
}

package local.genesis.boot;

import local.genesis.json.MetadataJsonCodec;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = MetadataController.class)
public final class MetadataErrorHandler {
  private final MetadataJsonCodec codec;

  public MetadataErrorHandler(MetadataJsonCodec codec) {
    this.codec = codec;
  }

  @ExceptionHandler(MetadataAccessException.class)
  public ResponseEntity<String> access(MetadataAccessException failure) {
    return MetadataController.response(
        codec.writeProblem(failure.status()), MediaType.APPLICATION_PROBLEM_JSON, failure.status());
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<String> unavailable(Exception failure) {
    return MetadataController.response(
        codec.writeProblem(500), MediaType.APPLICATION_PROBLEM_JSON, 500);
  }
}

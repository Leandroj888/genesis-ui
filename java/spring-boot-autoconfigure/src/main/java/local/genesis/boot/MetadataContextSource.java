package local.genesis.boot;

import java.util.Map;
import org.springframework.security.core.Authentication;

@FunctionalInterface
public interface MetadataContextSource {
  Map<String, String> context(Authentication authentication);
}

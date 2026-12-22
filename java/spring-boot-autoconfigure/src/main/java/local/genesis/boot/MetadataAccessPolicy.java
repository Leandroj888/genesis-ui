package local.genesis.boot;

import org.springframework.security.core.Authentication;

@FunctionalInterface
public interface MetadataAccessPolicy {
  boolean isAllowed(Authentication authentication, String resource);
}

package local.genesis.boot;

import local.genesis.core.metadata.ResourceRegistry;

@FunctionalInterface
public interface ResourceRegistration {
  void register(ResourceRegistry registry);
}

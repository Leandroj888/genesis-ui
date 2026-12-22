package local.genesis.core.metadata;

import java.util.Map;

@FunctionalInterface
public interface MetadataConfigurator {
  ResourceMetadata configure(ResourceMetadata metadata, Map<String, String> context);
}

package local.genesis.core.metadata;

import java.util.Optional;

@FunctionalInterface
public interface MetadataContributor {
  Optional<PropertyMetadata> contribute(Class<?> resourceType, String name, Class<?> propertyType);
}

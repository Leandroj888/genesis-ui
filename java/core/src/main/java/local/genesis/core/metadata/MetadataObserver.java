package local.genesis.core.metadata;

@FunctionalInterface
public interface MetadataObserver {
  void record(String operation, long durationNanos, boolean successful);

  static MetadataObserver none() {
    return (operation, durationNanos, successful) -> {};
  }
}

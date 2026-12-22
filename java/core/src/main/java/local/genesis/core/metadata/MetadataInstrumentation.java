package local.genesis.core.metadata;

import java.util.Objects;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

public final class MetadataInstrumentation {
  private final MetadataObserver observer;
  private final LongSupplier clock;

  public MetadataInstrumentation(MetadataObserver observer) {
    this(observer, System::nanoTime);
  }

  MetadataInstrumentation(MetadataObserver observer, LongSupplier clock) {
    this.observer = Objects.requireNonNull(observer);
    this.clock = Objects.requireNonNull(clock);
  }

  public void run(String operation, Runnable action) {
    measure(
        operation,
        () -> {
          action.run();
          return null;
        });
  }

  public <T> T measure(String operation, Supplier<T> action) {
    long started = clock.getAsLong();
    try {
      T result = action.get();
      notifyObserver(operation, started, true);
      return result;
    } catch (RuntimeException failure) {
      notifyObserver(operation, started, false);
      throw failure;
    }
  }

  private void notifyObserver(String operation, long started, boolean successful) {
    try {
      observer.record(operation, clock.getAsLong() - started, successful);
    } catch (RuntimeException ignored) {
      // Falhas da instrumentação não alteram a operação funcional.
    }
  }
}

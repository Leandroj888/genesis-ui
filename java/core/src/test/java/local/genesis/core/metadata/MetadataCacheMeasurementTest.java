package local.genesis.core.metadata;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class MetadataCacheMeasurementTest {
  record Sample(String name) {}

  @Test
  void measuresColdAndWarmLookupsWithoutAnAbsolutePerformanceBudget() {
    var builds = new AtomicInteger();
    var lookups = new ArrayList<Long>();
    MetadataObserver observer =
        (operation, nanos, successful) -> {
          if (operation.equals("genesis.metadata.build")) builds.incrementAndGet();
          if (operation.equals("genesis.metadata.lookup")) lookups.add(nanos);
        };
    var registry = new ResourceRegistry(List.of(), List.of(), observer);
    registry.register(Sample.class);
    var shared = registry.metadata("Sample");
    for (int index = 0; index < 100; index++) assertSame(shared, registry.metadata("Sample"));
    assertEquals(1, builds.get());
    assertEquals(101, lookups.size());
    var warm = lookups.subList(1, lookups.size()).stream().sorted().toList();
    System.out.printf(
        "Cache instrumentado (ns): cold=%d warm.p50=%d warm.p95=%d warm.p99=%d%n",
        lookups.getFirst(), warm.get(49), warm.get(94), warm.get(98));
  }
}

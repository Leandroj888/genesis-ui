package local.genesis.core.metadata;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

class MetadataInstrumentationTest {
  record Event(String operation, long duration, boolean successful) {}

  @Test
  void reportsDeterministicDurationsAndOriginalResults() {
    var clock = new AtomicLong(100);
    var events = new ArrayList<Event>();
    var instrumentation =
        new MetadataInstrumentation(
            (operation, nanos, success) -> events.add(new Event(operation, nanos, success)),
            clock::getAndIncrement);
    assertEquals("result", instrumentation.measure("operation", () -> "result"));
    var count = new AtomicLong();
    instrumentation.run("void", count::incrementAndGet);
    assertEquals(1, count.get());
    var failure = new IllegalArgumentException("original");
    assertSame(
        failure,
        assertThrows(
            IllegalArgumentException.class,
            () ->
                instrumentation.measure(
                    "failure",
                    () -> {
                      throw failure;
                    })));
    assertEquals(
        List.of(
            new Event("operation", 1, true),
            new Event("void", 1, true),
            new Event("failure", 1, false)),
        events);
  }

  @Test
  void isolatesObserverFailuresOnSuccessAndFailure() {
    var instrumentation =
        new MetadataInstrumentation(
            (op, nanos, success) -> {
              throw new IllegalStateException("Observador indisponível.");
            },
            () -> 100);
    assertEquals("original", instrumentation.measure("success", () -> "original"));
    var failure = new IllegalArgumentException("original");
    assertSame(
        failure,
        assertThrows(
            IllegalArgumentException.class,
            () ->
                instrumentation.measure(
                    "failure",
                    () -> {
                      throw failure;
                    })));
    assertThrows(NullPointerException.class, () -> new MetadataInstrumentation(null, () -> 1));
    assertThrows(
        NullPointerException.class,
        () -> new MetadataInstrumentation(MetadataObserver.none(), null));
    MetadataObserver.none().record("disabled", 0, true);
  }
}

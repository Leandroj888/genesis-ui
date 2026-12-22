package local.genesis.boot;

import static org.junit.jupiter.api.Assertions.*;

import io.opentelemetry.api.*;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.trace.*;
import io.opentelemetry.sdk.*;
import io.opentelemetry.sdk.metrics.*;
import io.opentelemetry.sdk.testing.exporter.*;
import io.opentelemetry.sdk.trace.*;
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor;
import org.junit.jupiter.api.Test;

class TelemetryTest {
  @Test
  void exportsCorrelatedSpansAndMetricsWithoutSensitiveAttributes() {
    var spans = InMemorySpanExporter.create();
    var metrics = InMemoryMetricReader.create();
    try (var traces =
            SdkTracerProvider.builder()
                .addSpanProcessor(SimpleSpanProcessor.create(spans))
                .build();
        var meter = SdkMeterProvider.builder().registerMetricReader(metrics).build()) {
      var telemetry =
          OpenTelemetrySdk.builder().setTracerProvider(traces).setMeterProvider(meter).build();
      var observer = new OpenTelemetryMetadataObserver(telemetry);
      var parent = telemetry.getTracer("host").spanBuilder("request").startSpan();
      try (var scope = parent.makeCurrent()) {
        assertNotNull(scope);
        observer.record("genesis.metadata.rest", 250_000_000L, true);
        observer.record("genesis.metadata.rest", 500_000_000L, false);
      } finally {
        parent.end();
      }
      var data = spans.getFinishedSpanItems();
      assertEquals(3, data.size());
      for (int i = 0; i < 2; i++) {
        var span = data.get(i);
        assertEquals("genesis.metadata.rest", span.getName());
        assertEquals(parent.getSpanContext().getSpanId(), span.getParentSpanId());
        assertEquals(2, span.getAttributes().size());
        assertEquals(
            "genesis.metadata.rest", span.getAttributes().get(AttributeKey.stringKey("operation")));
        assertEquals(i == 0, span.getAttributes().get(AttributeKey.booleanKey("successful")));
        assertEquals(
            i == 0 ? StatusCode.UNSET : StatusCode.ERROR, span.getStatus().getStatusCode());
        assertEquals(
            i == 0 ? 250_000_000L : 500_000_000L,
            span.getEndEpochNanos() - span.getStartEpochNanos());
      }
      var metric = metrics.collectAllMetrics().iterator().next();
      assertEquals("genesis.metadata.duration", metric.getName());
      assertEquals("s", metric.getUnit());
      var points = metric.getHistogramData().getPoints();
      assertEquals(2, points.size());
      assertEquals(0.75, points.stream().mapToDouble(point -> point.getSum()).sum());
      assertTrue(
          points.stream()
              .allMatch(point -> point.getCount() == 1 && point.getAttributes().size() == 2));
    }
    assertDoesNotThrow(
        () ->
            new OpenTelemetryMetadataObserver(OpenTelemetry.noop())
                .record("genesis.metadata.rest", 0, true));
  }
}

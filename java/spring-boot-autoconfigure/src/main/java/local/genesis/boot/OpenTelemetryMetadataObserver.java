package local.genesis.boot;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.metrics.DoubleHistogram;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import java.time.Instant;
import local.genesis.core.metadata.MetadataObserver;

public final class OpenTelemetryMetadataObserver implements MetadataObserver {
  private final DoubleHistogram histogram;
  private final Tracer tracer;

  public OpenTelemetryMetadataObserver(OpenTelemetry telemetry) {
    histogram =
        telemetry
            .getMeter("genesis-ui")
            .histogramBuilder("genesis.metadata.duration")
            .setUnit("s")
            .build();
    tracer = telemetry.getTracer("genesis-ui");
  }

  @Override
  public void record(String operation, long durationNanos, boolean successful) {
    var attributes =
        Attributes.of(
            AttributeKey.stringKey("operation"),
            operation,
            AttributeKey.booleanKey("successful"),
            successful);
    histogram.record(durationNanos / 1_000_000_000.0, attributes);
    var finished = Instant.now();
    var span =
        tracer
            .spanBuilder(operation)
            .setStartTimestamp(finished.minusNanos(durationNanos))
            .startSpan();
    span.setAllAttributes(attributes);
    if (!successful) span.setStatus(StatusCode.ERROR);
    span.end(finished);
  }
}

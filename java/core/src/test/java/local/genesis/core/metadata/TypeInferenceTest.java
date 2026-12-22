package local.genesis.core.metadata;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class TypeInferenceTest {
  private final TypeInference inference = new TypeInference();

  static Stream<Arguments> supportedTypes() {
    return Stream.of(
        Arguments.of(String.class, ValueType.TEXT, "text"),
        Arguments.of(char.class, ValueType.TEXT, "text"),
        Arguments.of(Character.class, ValueType.TEXT, "text"),
        Arguments.of(UUID.class, ValueType.TEXT, "text"),
        Arguments.of(boolean.class, ValueType.BOOLEAN, "boolean"),
        Arguments.of(Boolean.class, ValueType.BOOLEAN, "boolean"),
        Arguments.of(byte.class, ValueType.INTEGER, "integer"),
        Arguments.of(Byte.class, ValueType.INTEGER, "integer"),
        Arguments.of(short.class, ValueType.INTEGER, "integer"),
        Arguments.of(Short.class, ValueType.INTEGER, "integer"),
        Arguments.of(int.class, ValueType.INTEGER, "integer"),
        Arguments.of(Integer.class, ValueType.INTEGER, "integer"),
        Arguments.of(long.class, ValueType.INTEGER, "integer"),
        Arguments.of(Long.class, ValueType.INTEGER, "integer"),
        Arguments.of(BigInteger.class, ValueType.INTEGER, "integer"),
        Arguments.of(float.class, ValueType.DECIMAL, "decimal"),
        Arguments.of(Float.class, ValueType.DECIMAL, "decimal"),
        Arguments.of(double.class, ValueType.DECIMAL, "decimal"),
        Arguments.of(Double.class, ValueType.DECIMAL, "decimal"),
        Arguments.of(BigDecimal.class, ValueType.DECIMAL, "decimal"),
        Arguments.of(LocalDate.class, ValueType.DATE, "date"),
        Arguments.of(LocalTime.class, ValueType.TIME, "time"),
        Arguments.of(OffsetTime.class, ValueType.TIME, "time"),
        Arguments.of(Instant.class, ValueType.DATE_TIME, "datetime"),
        Arguments.of(LocalDateTime.class, ValueType.DATE_TIME, "datetime"),
        Arguments.of(OffsetDateTime.class, ValueType.DATE_TIME, "datetime"),
        Arguments.of(ZonedDateTime.class, ValueType.DATE_TIME, "datetime"),
        Arguments.of(Date.class, ValueType.DATE_TIME, "datetime"));
  }

  @ParameterizedTest
  @MethodSource("supportedTypes")
  void infersCanonicalTypesAndNullability(Class<?> javaType, ValueType expected, String component) {
    assertEquals(
        new PropertyMetadata("value", expected, component, !javaType.isPrimitive(), List.of()),
        inference.infer("value", javaType));
  }

  @Test
  void rejectsUnknownTypesInsteadOfExpandingThem() {
    for (var type : List.of(Object.class, Number.class, String[].class, List.class, void.class)) {
      assertThrows(IllegalArgumentException.class, () -> inference.infer("value", type));
    }
  }

  static final class Initializations {
    static int count;
  }

  enum Status {
    Z_LAST,
    A_FIRST;

    static {
      Initializations.count++;
    }

    @Override
    public String toString() {
      throw new AssertionError("Não executar.");
    }
  }

  enum Empty {}

  @Test
  void readsEnumNamesWithoutInitializationOrToString() {
    assertEquals(0, Initializations.count);
    assertEquals(
        new PropertyMetadata(
            "status", ValueType.ENUM, "select", true, List.of("A_FIRST", "Z_LAST")),
        inference.infer("status", Status.class));
    assertEquals(0, Initializations.count);
    assertEquals(List.of(), inference.infer("empty", Empty.class).options());
  }
}

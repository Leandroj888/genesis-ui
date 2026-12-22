package local.genesis.core.metadata;

import static java.util.Map.entry;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class TypeInference {
  private static final Map<Class<?>, ValueType> TYPES =
      Map.ofEntries(
          entry(String.class, ValueType.TEXT),
          entry(char.class, ValueType.TEXT),
          entry(Character.class, ValueType.TEXT),
          entry(UUID.class, ValueType.TEXT),
          entry(boolean.class, ValueType.BOOLEAN),
          entry(Boolean.class, ValueType.BOOLEAN),
          entry(byte.class, ValueType.INTEGER),
          entry(Byte.class, ValueType.INTEGER),
          entry(short.class, ValueType.INTEGER),
          entry(Short.class, ValueType.INTEGER),
          entry(int.class, ValueType.INTEGER),
          entry(Integer.class, ValueType.INTEGER),
          entry(long.class, ValueType.INTEGER),
          entry(Long.class, ValueType.INTEGER),
          entry(BigInteger.class, ValueType.INTEGER),
          entry(float.class, ValueType.DECIMAL),
          entry(Float.class, ValueType.DECIMAL),
          entry(double.class, ValueType.DECIMAL),
          entry(Double.class, ValueType.DECIMAL),
          entry(BigDecimal.class, ValueType.DECIMAL),
          entry(LocalDate.class, ValueType.DATE),
          entry(LocalTime.class, ValueType.TIME),
          entry(OffsetTime.class, ValueType.TIME),
          entry(Instant.class, ValueType.DATE_TIME),
          entry(LocalDateTime.class, ValueType.DATE_TIME),
          entry(OffsetDateTime.class, ValueType.DATE_TIME),
          entry(ZonedDateTime.class, ValueType.DATE_TIME),
          entry(Date.class, ValueType.DATE_TIME));

  public PropertyMetadata infer(String name, Class<?> javaType) {
    if (javaType.isEnum()) {
      var options =
          Arrays.stream(javaType.getDeclaredFields())
              .filter(Field::isEnumConstant)
              .map(Field::getName)
              .sorted()
              .toList();
      return new PropertyMetadata(name, ValueType.ENUM, "select", true, options);
    }
    var type = TYPES.get(javaType);
    if (type == null) {
      throw new IllegalArgumentException("Tipo de propriedade não suportado.");
    }
    return new PropertyMetadata(name, type, type.component(), !javaType.isPrimitive(), List.of());
  }
}

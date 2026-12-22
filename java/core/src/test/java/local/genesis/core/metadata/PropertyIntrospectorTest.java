package local.genesis.core.metadata;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PropertyIntrospectorTest {
  record Sample(int zeta, String alpha) {
    @Override
    public String alpha() {
      throw new AssertionError("Não executar getter.");
    }
  }

  public static class Parent {
    public long getInherited() {
      throw new AssertionError("Não executar getter.");
    }
  }

  public static class Bean extends Parent {
    public String getName() {
      throw new AssertionError("Não executar getter.");
    }

    public boolean isEnabled() {
      throw new AssertionError("Não executar getter.");
    }

    public void setWriteOnly(String ignored) {
      throw new AssertionError("Não executar setter.");
    }

    public static String getStaticValue() {
      throw new AssertionError("Não executar getter.");
    }

    public String getWithArgument(int ignored) {
      throw new AssertionError("Não executar método.");
    }
  }

  @Test
  void discoversRecordsWithoutCallingAccessors() {
    var properties = new PropertyIntrospector().discover(Sample.class);
    assertEquals(Map.of("zeta", int.class, "alpha", String.class), properties);
    assertEquals(List.of("alpha", "zeta"), List.copyOf(properties.keySet()));
  }

  @Test
  void discoversReadableInheritedBeanPropertiesWithoutCallingMethods() {
    var properties = new PropertyIntrospector().discover(Bean.class);
    assertEquals(
        Map.of("enabled", boolean.class, "inherited", long.class, "name", String.class),
        properties);
    assertEquals(List.of("enabled", "inherited", "name"), List.copyOf(properties.keySet()));
  }

  @Test
  void ignoresCustomBeanInfoWithoutConstructingAnything() {
    assertEquals(
        Map.of("value", String.class), new PropertyIntrospector().discover(IgnoredBean.class));
  }

  @Test
  void classifiesMissingStaticAndInstanceReaders() throws NoSuchMethodException {
    assertFalse(PropertyIntrospector.isInstanceReader(null));
    assertFalse(PropertyIntrospector.isInstanceReader(Bean.class.getMethod("getStaticValue")));
    assertTrue(PropertyIntrospector.isInstanceReader(Bean.class.getMethod("getName")));
  }

  @Test
  void reportsIntrospectionFailure() {
    var failure =
        assertThrows(
            IllegalArgumentException.class,
            () -> new PropertyIntrospector().discover(Object.class));
    assertInstanceOf(java.beans.IntrospectionException.class, failure.getCause());
  }
}

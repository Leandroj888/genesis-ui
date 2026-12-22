package local.genesis.core.metadata;

import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.TreeMap;

final class PropertyIntrospector {
  Map<String, Class<?>> discover(Class<?> type) {
    var properties = new TreeMap<String, Class<?>>();
    if (type.isRecord()) {
      for (var component : type.getRecordComponents()) {
        properties.put(component.getName(), component.getType());
      }
    } else {
      discoverBean(type, properties);
    }
    return properties;
  }

  static boolean isInstanceReader(Method reader) {
    return reader != null && !Modifier.isStatic(reader.getModifiers());
  }

  private void discoverBean(Class<?> type, Map<String, Class<?>> properties) {
    try {
      var bean = Introspector.getBeanInfo(type, Object.class, Introspector.IGNORE_ALL_BEANINFO);
      for (var descriptor : bean.getPropertyDescriptors()) {
        var reader = descriptor.getReadMethod();
        if (isInstanceReader(reader)) {
          properties.put(descriptor.getName(), reader.getReturnType());
        }
      }
    } catch (IntrospectionException failure) {
      throw new IllegalArgumentException("Tipo não introspectável.", failure);
    }
  }
}

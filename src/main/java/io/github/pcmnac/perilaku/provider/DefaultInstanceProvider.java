package io.github.pcmnac.perilaku.provider;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Calls a public constructor. If the class has a single-argument constructor that accepts the
 * domain object it is used (constructor injection, works with final fields); otherwise the
 * no-argument constructor is used and the domain object goes into the {@code @Domain} fields.
 * Constructor lookups are cached per class.
 */
public class DefaultInstanceProvider implements InstanceProvider {

  private final Map<Class<?>, List<Constructor<?>>> singleArgConstructors =
      new ConcurrentHashMap<>();

  @Override
  public Object get(Class<?> type) throws Exception {
    return type.getDeclaredConstructor().newInstance();
  }

  @Override
  public Object get(Class<?> type, Object domainObject) throws Exception {
    for (Constructor<?> constructor :
        singleArgConstructors.computeIfAbsent(type, DefaultInstanceProvider::singleArgOf)) {
      if (constructor.getParameterTypes()[0].isInstance(domainObject)) {
        return constructor.newInstance(domainObject);
      }
    }
    return get(type);
  }

  private static List<Constructor<?>> singleArgOf(Class<?> type) {
    List<Constructor<?>> result = new ArrayList<>();
    for (Constructor<?> constructor : type.getConstructors()) {
      if (constructor.getParameterCount() == 1) {
        result.add(constructor);
      }
    }
    return List.copyOf(result);
  }
}

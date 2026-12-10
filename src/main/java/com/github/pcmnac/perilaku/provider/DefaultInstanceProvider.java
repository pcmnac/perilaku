package com.github.pcmnac.perilaku.provider;

import java.lang.reflect.Constructor;

/**
 * Calls a public constructor. If the class has a single-argument constructor that accepts the
 * domain object it is used (constructor injection, works with final fields); otherwise the
 * no-argument constructor is used and the domain object goes into the {@code @Domain} fields.
 */
public class DefaultInstanceProvider implements InstanceProvider {

  @Override
  public Object get(Class<?> type) throws Exception {
    return type.getDeclaredConstructor().newInstance();
  }

  @Override
  public Object get(Class<?> type, Object domainObject) throws Exception {
    for (Constructor<?> constructor : type.getConstructors()) {
      if (constructor.getParameterCount() == 1
          && constructor.getParameterTypes()[0].isInstance(domainObject)) {
        return constructor.newInstance(domainObject);
      }
    }
    return get(type);
  }
}

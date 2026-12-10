package com.github.pcmnac.perilaku.provider;

/** Creates behavior instances. The extension point for dependency injection containers. */
public interface InstanceProvider {

  /** Creates an instance of {@code type}. */
  Object get(Class<?> type) throws Exception;

  /**
   * Creates an instance of {@code type} for {@code domainObject}. The default ignores the domain
   * object; {@link DefaultInstanceProvider} uses it for constructor injection.
   */
  default Object get(Class<?> type, Object domainObject) throws Exception {
    return get(type);
  }
}

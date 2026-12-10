package com.github.pcmnac.perilaku;

import com.github.pcmnac.perilaku.provider.DefaultInstanceProvider;
import com.github.pcmnac.perilaku.provider.InstanceProvider;
import java.util.ServiceLoader;

/**
 * Process-wide facade over a default {@link BehaviorRegistry}. Convenient for applications with a
 * single context; use {@link BehaviorRegistry} directly when you need isolation.
 *
 * @author pcmnac@gmail.com
 */
public class Perilaku {

  public static class Enhanced {
    private Object domainObject;

    public Enhanced(Object domainObject) {
      this.domainObject = domainObject;
    }

    public <T> T get(Class<? extends T> behaviorInterfaceType) {
      return Perilaku.get(domainObject, behaviorInterfaceType);
    }
  }

  public static Enhanced $(Object domainObject) {
    return new Enhanced(domainObject);
  }

  private static final class Holder {
    static final BehaviorRegistry REGISTRY = new BehaviorRegistry(defaultProvider());
  }

  /** The registry behind the static methods. */
  public static BehaviorRegistry registry() {
    return Holder.REGISTRY;
  }

  /** The first {@link InstanceProvider} found by {@link ServiceLoader}, else the default one. */
  private static InstanceProvider defaultProvider() {
    return ServiceLoader.load(InstanceProvider.class)
        .findFirst()
        .orElseGet(DefaultInstanceProvider::new);
  }

  public static <T> T get(Object domainObject, Class<? extends T> behaviorInterfaceType) {
    return registry().get(domainObject, behaviorInterfaceType);
  }

  public static void register(
      Class<?> domainClass, Class<?> behaviorInterfaceType, Class<?> behaviorImplementationType) {
    registry().register(domainClass, behaviorInterfaceType, behaviorImplementationType);
  }

  /** Scans a package; needs the optional reflections dependency. */
  public static void registerAnnotated(String packageName) {
    registry().registerAnnotated(packageName);
  }

  public static void registerAll(Class<?>... behaviorImplementations) {
    registry().registerAll(behaviorImplementations);
  }

  public static void registerModules() {
    registry().registerModules();
  }
}

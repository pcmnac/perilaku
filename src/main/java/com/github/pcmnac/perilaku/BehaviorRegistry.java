package com.github.pcmnac.perilaku;

import com.github.pcmnac.perilaku.annotation.Behavior;
import com.github.pcmnac.perilaku.annotation.BehaviorOf;
import com.github.pcmnac.perilaku.annotation.Domain;
import com.github.pcmnac.perilaku.provider.InstanceProvider;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A registry of behavior implementations, independent of any other registry. Use one per context
 * (tests, tenants, modules) instead of the process-wide {@link Perilaku} facade. Thread-safe: it
 * can be filled and queried concurrently.
 *
 * <p>Lookup order for a domain object: its class, then each superclass (below {@code Object}), then
 * its interfaces, nearest first. The first registered implementation wins, so the most specific one
 * is used.
 */
public final class BehaviorRegistry {

  private static final Logger LOG = System.getLogger(BehaviorRegistry.class.getName());

  private final Map<Class<?>, Map<Class<?>, Class<?>>> implementations = new ConcurrentHashMap<>();
  private final Map<Class<?>, List<Field>> domainFields = new ConcurrentHashMap<>();
  private final InstanceProvider provider;

  /** Creates a registry that builds behavior instances with the given provider. */
  public BehaviorRegistry(InstanceProvider provider) {
    this.provider = Objects.requireNonNull(provider, "provider");
  }

  /** Registers {@code implementation} as the {@code behavior} of {@code domainClass}. */
  public void register(Class<?> domainClass, Class<?> behavior, Class<?> implementation) {
    Objects.requireNonNull(domainClass, "domainClass");
    Objects.requireNonNull(behavior, "behavior");
    Objects.requireNonNull(implementation, "implementation");
    if (!behavior.isAssignableFrom(implementation)) {
      throw new IllegalArgumentException(
          String.format("%s does not implement behavior %s", implementation, behavior));
    }
    LOG.log(
        Level.DEBUG,
        "Registering behavior implementation ({0}) for domain ({1}) and behavior ({2}).",
        implementation,
        domainClass,
        behavior);
    implementations
        .computeIfAbsent(behavior, key -> new ConcurrentHashMap<>())
        .put(domainClass, implementation);
  }

  /**
   * Registers explicit {@link BehaviorOf} classes, with no classpath scanning. Each class is
   * registered for every {@link Behavior} interface it implements.
   */
  public void registerAll(Class<?>... behaviorImplementations) {
    for (Class<?> implementation : behaviorImplementations) {
      BehaviorOf domain = implementation.getAnnotation(BehaviorOf.class);
      if (domain == null) {
        throw new IllegalArgumentException(
            String.format("%s is not annotated with @BehaviorOf", implementation));
      }
      for (Class<?> type : superTypes(implementation)) {
        if (type.isAnnotationPresent(Behavior.class)) {
          register(domain.value(), type, implementation);
        }
      }
    }
  }

  /** Runs every {@link BehaviorModule} found through {@link ServiceLoader}. */
  public void registerModules() {
    for (BehaviorModule module : ServiceLoader.load(BehaviorModule.class)) {
      module.register(this);
    }
  }

  /**
   * Scans {@code packageName} for {@link BehaviorOf} classes. Needs the optional {@code
   * org.reflections:reflections} dependency on the classpath; prefer {@link #registerAll} or {@link
   * #registerModules()} to avoid scanning.
   *
   * @throws BehaviorException if reflections is not on the classpath
   */
  public void registerAnnotated(String packageName) {
    try {
      registerAll(ClasspathScanner.annotated(packageName));
    } catch (NoClassDefFoundError e) {
      throw new BehaviorException(
          "registerAnnotated needs org.reflections:reflections on the classpath; "
              + "add it or use registerAll / registerModules",
          e);
    }
  }

  /**
   * Returns a new instance of the implementation registered for {@code domainObject}, bound to it.
   *
   * @throws BehaviorException if there is no implementation or the instance cannot be created
   */
  public <T> T get(Object domainObject, Class<? extends T> behavior) {
    Objects.requireNonNull(domainObject, "domainObject");
    Map<Class<?>, Class<?>> byDomain = implementations.get(behavior);
    if (byDomain == null) {
      throw new BehaviorException(
          String.format("No implementations found for behavior: %s", behavior));
    }
    Class<?> implementation = lookup(byDomain, domainObject.getClass());
    if (implementation == null) {
      throw new BehaviorException(
          String.format(
              "No implementation found for domain: %s and behavior: %s",
              domainObject.getClass(), behavior));
    }
    return cast(create(implementation, domainObject));
  }

  /** Like {@link #get} but returns empty when the domain object has no such behavior. */
  public <T> Optional<T> find(Object domainObject, Class<? extends T> behavior) {
    Objects.requireNonNull(domainObject, "domainObject");
    Map<Class<?>, Class<?>> byDomain = implementations.get(behavior);
    if (byDomain == null) {
      return Optional.empty();
    }
    Class<?> implementation = lookup(byDomain, domainObject.getClass());
    return implementation == null
        ? Optional.empty()
        : Optional.of(cast(create(implementation, domainObject)));
  }

  /** Whether {@code domainObject} has an implementation of {@code behavior}. */
  public boolean supports(Object domainObject, Class<?> behavior) {
    Objects.requireNonNull(domainObject, "domainObject");
    Map<Class<?>, Class<?>> byDomain = implementations.get(behavior);
    return byDomain != null && lookup(byDomain, domainObject.getClass()) != null;
  }

  private static Class<?> lookup(Map<Class<?>, Class<?>> byDomain, Class<?> domainType) {
    for (Class<?> type = domainType;
        type != null && type != Object.class;
        type = type.getSuperclass()) {
      Class<?> implementation = byDomain.get(type);
      if (implementation != null) {
        return implementation;
      }
    }
    for (Class<?> type : superTypes(domainType)) {
      if (type.isInterface()) {
        Class<?> implementation = byDomain.get(type);
        if (implementation != null) {
          return implementation;
        }
      }
    }
    return null;
  }

  @SuppressWarnings("unchecked")
  private static <T> T cast(Object instance) {
    return (T) instance;
  }

  private Object create(Class<?> implementation, Object domainObject) {
    try {
      Object instance = provider.get(implementation, domainObject);
      for (Field field : fieldsOf(implementation)) {
        field.set(instance, domainObject);
      }
      return instance;
    } catch (Exception e) {
      throw new BehaviorException("Error creating behavior instance", e);
    }
  }

  private List<Field> fieldsOf(Class<?> implementation) {
    return domainFields.computeIfAbsent(
        implementation,
        type -> {
          List<Field> fields = new ArrayList<>();
          for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
              if (field.isAnnotationPresent(Domain.class)) {
                field.setAccessible(true);
                fields.add(field);
              }
            }
          }
          return List.copyOf(fields);
        });
  }

  /** The type itself, then its superclasses and all interfaces, nearest first. */
  private static Set<Class<?>> superTypes(Class<?> type) {
    Set<Class<?>> result = new LinkedHashSet<>();
    Deque<Class<?>> queue = new ArrayDeque<>();
    queue.add(type);
    while (!queue.isEmpty()) {
      Class<?> current = queue.poll();
      if (current == Object.class || !result.add(current)) {
        continue;
      }
      if (current.getSuperclass() != null) {
        queue.add(current.getSuperclass());
      }
      queue.addAll(List.of(current.getInterfaces()));
    }
    return result;
  }
}

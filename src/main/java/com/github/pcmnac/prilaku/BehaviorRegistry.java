package com.github.pcmnac.prilaku;

import com.github.pcmnac.prilaku.annotation.Behavior;
import com.github.pcmnac.prilaku.annotation.BehaviorOf;
import com.github.pcmnac.prilaku.annotation.Domain;
import com.github.pcmnac.prilaku.provider.InstanceProvider;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import org.reflections.ReflectionUtils;
import org.reflections.Reflections;

/**
 * A registry of behavior implementations, independent of any other registry. Use one per context
 * (tests, tenants, modules) instead of the process-wide {@link Pku} facade. Thread-safe: it can be
 * filled and queried concurrently.
 */
public final class BehaviorRegistry {

  private static final Logger LOG = System.getLogger(BehaviorRegistry.class.getName());

  private static final Predicate<Class<?>> BEHAVIOR_PREDICATE =
      type -> type.isAnnotationPresent(Behavior.class);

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
      for (Class<?> behavior :
          ReflectionUtils.getAllSuperTypes(implementation, BEHAVIOR_PREDICATE)) {
        register(domain.value(), behavior, implementation);
      }
    }
  }

  /**
   * Scans {@code packageName} (classpath scanning through org.reflections) for {@link BehaviorOf}.
   */
  public void registerAnnotated(String packageName) {
    Set<Class<?>> annotated = new Reflections(packageName).getTypesAnnotatedWith(BehaviorOf.class);
    registerAll(annotated.toArray(Class<?>[]::new));
  }

  /**
   * Returns a new instance of the implementation registered for the class of {@code domainObject}
   * (or its closest superclass below {@code Object}), with the object injected into its {@link
   * Domain} fields.
   *
   * @throws BehaviorException if there is no implementation or the instance cannot be created
   */
  @SuppressWarnings("unchecked")
  public <T> T get(Object domainObject, Class<? extends T> behavior) {
    Objects.requireNonNull(domainObject, "domainObject");
    Map<Class<?>, Class<?>> byDomain = implementations.get(behavior);
    if (byDomain == null) {
      throw new BehaviorException(
          String.format("No implementations found for behavior: %s", behavior));
    }
    Class<?> domainType = domainObject.getClass();
    for (Class<?> type = domainType;
        type != null && type != Object.class;
        type = type.getSuperclass()) {
      Class<?> implementation = byDomain.get(type);
      if (implementation != null) {
        return (T) create(implementation, domainObject);
      }
    }
    throw new BehaviorException(
        String.format(
            "No implementation found for domain: %s and behavior: %s", domainType, behavior));
  }

  private Object create(Class<?> implementation, Object domainObject) {
    try {
      Object instance = provider.get(implementation);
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
          for (Field field :
              ReflectionUtils.getAllFields(type, f -> f.isAnnotationPresent(Domain.class))) {
            field.setAccessible(true);
            fields.add(field);
          }
          return List.copyOf(fields);
        });
  }
}

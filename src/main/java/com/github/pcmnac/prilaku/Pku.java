package com.github.pcmnac.prilaku;

import com.github.pcmnac.prilaku.annotation.Behavior;
import com.github.pcmnac.prilaku.annotation.BehaviorOf;
import com.github.pcmnac.prilaku.annotation.Domain;
import com.github.pcmnac.prilaku.provider.DefaultInstanceProvider;
import com.github.pcmnac.prilaku.provider.InstanceProvider;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import org.reflections.ReflectionUtils;
import org.reflections.Reflections;

/**
 * @author pcmnac@gmail.com
 */
public class Pku {

  public static class Enhanced {
    private Object domainObject;

    public Enhanced(Object domainObject) {
      this.domainObject = domainObject;
    }

    public <T> T get(Class<? extends T> behaviorInterfaceType) {
      return Pku.get(domainObject, behaviorInterfaceType);
    }
  }

  public static Enhanced $(Object domainObject) {
    return new Enhanced(domainObject);
  }

  private static final Logger LOG = System.getLogger(Pku.class.getName());

  private static final Map<Class<?>, Map<Class<?>, Class<?>>> map = new ConcurrentHashMap<>();

  private static volatile InstanceProvider provider;

  private static final Predicate<Field> DOMAIN_FIELD_PREDICATE =
      input -> input.isAnnotationPresent(Domain.class);

  private static final Predicate<Class<?>> BEHAVIOR_PREDICATE =
      type -> type.isAnnotationPresent(Behavior.class);

  @SuppressWarnings("unchecked")
  public static <T> T get(Object domainObject, Class<? extends T> behaviorInterfaceType) {
    Class<?> domainType = domainObject.getClass();
    Object behaviorImpl = null;

    try {
      Map<Class<?>, Class<?>> implementations = map.get(behaviorInterfaceType);

      if (implementations == null) {
        throw new RuntimeException(
            String.format("No implementations found for behavior: %s", behaviorInterfaceType));
      }

      // Scans domain class and its super classes looking for an behavior implementation of required
      // interface.
      Class<?> treeDomainClass = domainType;
      do {
        Class<?> behaviorClass = implementations.get(treeDomainClass);

        // if is there a valid behavior implementation...
        if (behaviorClass != null) {
          // gets the instance by using the instance provider.
          behaviorImpl = provider().get(behaviorClass);

          // Injects the domain object on annotated field(s).
          Set<Field> fields = ReflectionUtils.getAllFields(behaviorClass, DOMAIN_FIELD_PREDICATE);

          for (Field field : fields) {
            field.setAccessible(true);
            field.set(behaviorImpl, domainObject);
          }
        }
        // if is there no valid behavior implementation...
        else {
          // Looks at its super class...
          treeDomainClass = treeDomainClass.getSuperclass();
        }
      }
      // repeats the process until find a valid behavior implementation or reaches Object class on
      // the
      // hierarchy.
      while (!treeDomainClass.equals(Object.class) && behaviorImpl == null);

      // If there's no behavior implementation for requested domain object and interface...
      if (behaviorImpl == null) {
        // Throws an exception.
        throw new RuntimeException(
            String.format(
                "No implementation found for domain: %s and behavior: %s",
                domainType, behaviorInterfaceType));
      }

    } catch (Exception e) {
      throw new RuntimeException("Error creating behavior instance", e);
    }

    return (T) behaviorImpl;
  }

  /**
   * Returns the instance provider: the first {@link InstanceProvider} found through {@link
   * ServiceLoader}, or a {@link DefaultInstanceProvider} when there is none.
   */
  private static InstanceProvider provider() {
    InstanceProvider current = provider;
    if (current == null) {
      synchronized (Pku.class) {
        current = provider;
        if (current == null) {
          current =
              ServiceLoader.load(InstanceProvider.class)
                  .findFirst()
                  .orElseGet(DefaultInstanceProvider::new);
          provider = current;
        }
      }
    }
    return current;
  }

  public static void register(
      Class<?> domainClass, Class<?> behaviorInterfaceType, Class<?> behaviorImplementationType) {
    Map<Class<?>, Class<?>> implementations = map.get(behaviorInterfaceType);

    LOG.log(
        Level.DEBUG,
        "Registering behavior implementation ({0}) for domain ({1}) and behavior ({2}).",
        behaviorImplementationType,
        domainClass,
        behaviorInterfaceType);

    if (implementations == null) {
      implementations = new ConcurrentHashMap<>();
      map.put(behaviorInterfaceType, implementations);
    }

    implementations.put(domainClass, behaviorImplementationType);
  }

  @SuppressWarnings("unchecked")
  public static void registerAnnotated(String packageName) {
    Reflections reflections = new Reflections(packageName);

    Set<Class<?>> annotated = reflections.getTypesAnnotatedWith(BehaviorOf.class);

    for (Class<?> behaviorImplType : annotated) {
      BehaviorOf domain = behaviorImplType.getAnnotation(BehaviorOf.class);

      Set<Class<?>> behaviors =
          ReflectionUtils.getAllSuperTypes(behaviorImplType, BEHAVIOR_PREDICATE);

      for (Class<?> behaviorType : behaviors) {
        LOG.log(
            Level.DEBUG,
            "Behavior implementation detected: ({0}) for domain ({1}) and behavior ({2}).",
            behaviorImplType,
            domain.value(),
            behaviorType);
        register(domain.value(), behaviorType, behaviorImplType);
      }
    }
  }
}

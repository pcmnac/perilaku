package com.github.pcmnac.perilaku.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a class as the implementation of every {@link Behavior} interface it implements, for the
 * domain class given in {@link #value()}. Subclasses (and implementers, for interfaces) of that
 * domain class use it too, unless they have a more specific implementation.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface BehaviorOf {
  /** The domain class (or interface) this implementation is for. */
  Class<?> value();
}

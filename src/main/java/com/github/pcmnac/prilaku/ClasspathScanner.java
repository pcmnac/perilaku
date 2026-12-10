package com.github.pcmnac.prilaku;

import com.github.pcmnac.prilaku.annotation.BehaviorOf;
import org.reflections.Reflections;

/** Isolates the optional org.reflections dependency so the core loads without it. */
final class ClasspathScanner {
  private ClasspathScanner() {}

  static Class<?>[] annotated(String packageName) {
    return new Reflections(packageName)
        .getTypesAnnotatedWith(BehaviorOf.class)
        .toArray(Class<?>[]::new);
  }
}

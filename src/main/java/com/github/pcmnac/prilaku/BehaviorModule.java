package com.github.pcmnac.prilaku;

/**
 * Registers behaviors without classpath scanning. List implementations in {@code
 * META-INF/services/com.github.pcmnac.prilaku.BehaviorModule} and call {@link
 * BehaviorRegistry#registerModules()}.
 */
public interface BehaviorModule {
  /** Registers this module's behaviors in {@code registry}. */
  void register(BehaviorRegistry registry);
}

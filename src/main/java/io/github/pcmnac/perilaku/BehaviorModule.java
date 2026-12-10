package io.github.pcmnac.perilaku;

/**
 * Registers behaviors without classpath scanning. List implementations in {@code
 * META-INF/services/io.github.pcmnac.perilaku.BehaviorModule} and call {@link
 * BehaviorRegistry#registerModules()}.
 */
public interface BehaviorModule {
  /** Registers this module's behaviors in {@code registry}. */
  void register(BehaviorRegistry registry);
}

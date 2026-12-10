package io.github.pcmnac.perilaku.bench;

import io.github.pcmnac.perilaku.BehaviorRegistry;
import io.github.pcmnac.perilaku.annotation.Behavior;
import io.github.pcmnac.perilaku.annotation.BehaviorOf;
import io.github.pcmnac.perilaku.annotation.Domain;
import io.github.pcmnac.perilaku.provider.DefaultInstanceProvider;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;

/** Cost of {@code registry.get(...)} compared with a plain {@code new}. */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
public class BehaviorBenchmark {

  public static class Base {
    public final long value = 7;
  }

  public static class Middle extends Base {}

  public static class Leaf extends Middle {}

  @Behavior
  public interface Calc {
    long calc();
  }

  @BehaviorOf(Base.class)
  public static class FieldCalc implements Calc {
    @Domain private Base base;

    @Override
    public long calc() {
      return base.value * 2;
    }
  }

  @BehaviorOf(Base.class)
  public static class CtorCalc implements Calc {
    private final Base base;

    public CtorCalc(Base base) {
      this.base = base;
    }

    @Override
    public long calc() {
      return base.value * 2;
    }
  }

  private BehaviorRegistry fieldRegistry;
  private BehaviorRegistry ctorRegistry;
  private final Base base = new Base();
  private final Leaf leaf = new Leaf();

  @Setup
  public void setup() {
    fieldRegistry = new BehaviorRegistry(new DefaultInstanceProvider());
    fieldRegistry.registerAll(FieldCalc.class);
    ctorRegistry = new BehaviorRegistry(new DefaultInstanceProvider());
    ctorRegistry.registerAll(CtorCalc.class);
  }

  /** Baseline: construct the object directly. */
  @Benchmark
  public long plainNew() {
    return new CtorCalc(base).calc();
  }

  @Benchmark
  public long getWithDomainField() {
    return fieldRegistry.get(base, Calc.class).calc();
  }

  @Benchmark
  public long getWithConstructorInjection() {
    return ctorRegistry.get(base, Calc.class).calc();
  }

  /** The implementation is two superclasses up: three lookups instead of one. */
  @Benchmark
  public long getThroughTwoSuperclasses() {
    return fieldRegistry.get(leaf, Calc.class).calc();
  }
}

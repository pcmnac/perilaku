package shop.after;

import io.github.pcmnac.perilaku.BehaviorModule;
import io.github.pcmnac.perilaku.BehaviorRegistry;
import io.github.pcmnac.perilaku.annotation.BehaviorOf;

/** One small class per kind of order and capability; adding a kind adds a class, not a branch. */
public final class Behaviors implements BehaviorModule {

  @BehaviorOf(Order.class)
  public static class StandardPricing implements Pricing {
    private final Order order;

    public StandardPricing(Order order) {
      this.order = order;
    }

    @Override
    public long totalCents() {
      return order.linesTotal();
    }
  }

  @BehaviorOf(ExpressOrder.class)
  public static class ExpressPricing implements Pricing {
    private final ExpressOrder order;

    public ExpressPricing(ExpressOrder order) {
      this.order = order;
    }

    @Override
    public long totalCents() {
      return order.linesTotal() + 1500;
    }
  }

  @BehaviorOf(GiftOrder.class)
  public static class GiftPricing implements Pricing {
    private final GiftOrder order;

    public GiftPricing(GiftOrder order) {
      this.order = order;
    }

    @Override
    public long totalCents() {
      return order.linesTotal() + 300;
    }
  }

  @BehaviorOf(Order.class)
  public static class PostShipping implements Shipping {
    @Override
    public String description() {
      return "post, 5 days";
    }
  }

  @BehaviorOf(ExpressOrder.class)
  public static class CourierShipping implements Shipping {
    @Override
    public String description() {
      return "courier, next day";
    }
  }

  @Override
  public void register(BehaviorRegistry registry) {
    registry.registerAll(
        StandardPricing.class,
        ExpressPricing.class,
        GiftPricing.class,
        PostShipping.class,
        CourierShipping.class);
  }
}

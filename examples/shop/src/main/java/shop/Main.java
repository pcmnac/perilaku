package shop;

import io.github.pcmnac.perilaku.BehaviorRegistry;
import io.github.pcmnac.perilaku.provider.DefaultInstanceProvider;
import java.util.List;
import shop.after.Behaviors;
import shop.after.ExpressOrder;
import shop.after.GiftOrder;
import shop.after.Order;
import shop.after.Pricing;
import shop.after.Shipping;

public final class Main {
  private Main() {}

  public static void main(String[] args) {
    BehaviorRegistry registry = new BehaviorRegistry(new DefaultInstanceProvider());
    new Behaviors().register(registry);

    for (Order order :
        List.of(
            new Order(List.of(1000L, 2500L)),
            new ExpressOrder(List.of(1000L, 2500L)),
            new GiftOrder(List.of(1000L, 2500L)))) {
      System.out.printf(
          "%-12s total %5d cents, shipping: %s%n",
          order.getClass().getSimpleName(),
          registry.get(order, Pricing.class).totalCents(),
          registry.find(order, Shipping.class).map(Shipping::description).orElse("n/a"));
    }
  }
}

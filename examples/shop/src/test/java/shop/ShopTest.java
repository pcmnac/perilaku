package shop;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.pcmnac.perilaku.BehaviorRegistry;
import io.github.pcmnac.perilaku.provider.DefaultInstanceProvider;
import java.util.List;
import org.junit.jupiter.api.Test;
import shop.after.Behaviors;
import shop.after.ExpressOrder;
import shop.after.GiftOrder;
import shop.after.Order;
import shop.after.Pricing;
import shop.after.Shipping;
import shop.before.OrderServices;

class ShopTest {

  private final BehaviorRegistry registry = new BehaviorRegistry(new DefaultInstanceProvider());

  ShopTest() {
    new Behaviors().register(registry);
  }

  @Test
  void theBehaviorVersionGivesTheSameAnswersAsTheServiceVersion() {
    List<Long> lines = List.of(1000L, 2500L);

    assertThat(registry.get(new Order(lines), Pricing.class).totalCents())
        .isEqualTo(OrderServices.total(new shop.before.Order(lines, false, false)));
    assertThat(registry.get(new ExpressOrder(lines), Pricing.class).totalCents())
        .isEqualTo(OrderServices.total(new shop.before.Order(lines, true, false)));
    assertThat(registry.get(new GiftOrder(lines), Pricing.class).totalCents())
        .isEqualTo(OrderServices.total(new shop.before.Order(lines, false, true)));
    assertThat(registry.get(new ExpressOrder(lines), Shipping.class).description())
        .isEqualTo(OrderServices.shipping(new shop.before.Order(lines, true, false)));
  }

  @Test
  void aGiftOrderInheritsPostShippingFromOrder() {
    assertThat(registry.get(new GiftOrder(List.of(1L)), Shipping.class).description())
        .isEqualTo("post, 5 days");
  }
}

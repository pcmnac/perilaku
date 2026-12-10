package shop.before;

/** Every new kind of order adds another flag and another branch to each method. */
public final class OrderServices {
  private OrderServices() {}

  public static long total(Order order) {
    long sum = order.lineCents.stream().mapToLong(Long::longValue).sum();
    if (order.express) {
      sum += 1500;
    }
    if (order.gift) {
      sum += 300;
    }
    return sum;
  }

  public static String shipping(Order order) {
    return order.express ? "courier, next day" : "post, 5 days";
  }
}

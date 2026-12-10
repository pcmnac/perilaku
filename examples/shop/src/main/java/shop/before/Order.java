package shop.before;

import java.util.List;

/** A data holder: the rules live in the services below. */
public class Order {
  public final List<Long> lineCents;
  public final boolean express;
  public final boolean gift;

  public Order(List<Long> lineCents, boolean express, boolean gift) {
    this.lineCents = List.copyOf(lineCents);
    this.express = express;
    this.gift = gift;
  }
}

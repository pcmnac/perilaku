package shop.after;

import java.util.List;

/** Data and invariants only; it does not know about pricing or shipping. */
public class Order {
  public final List<Long> lineCents;

  public Order(List<Long> lineCents) {
    this.lineCents = List.copyOf(lineCents);
  }

  public long linesTotal() {
    return lineCents.stream().mapToLong(Long::longValue).sum();
  }
}

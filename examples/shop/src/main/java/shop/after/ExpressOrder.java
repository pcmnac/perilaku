package shop.after;

import java.util.List;

public class ExpressOrder extends Order {
  public ExpressOrder(List<Long> lineCents) {
    super(lineCents);
  }
}

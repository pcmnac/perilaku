package jpa;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.pcmnac.perilaku.BehaviorRegistry;
import io.github.pcmnac.perilaku.annotation.Behavior;
import io.github.pcmnac.perilaku.annotation.BehaviorOf;
import io.github.pcmnac.perilaku.provider.DefaultInstanceProvider;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.proxy.HibernateProxy;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** perilaku on real Hibernate entities, and on the proxies Hibernate hands out for lazy references. */
class JpaProxyTest {

  @Entity
  @Inheritance(strategy = InheritanceType.SINGLE_TABLE)
  @DiscriminatorColumn(name = "kind")
  public static class Order {
    @Id @GeneratedValue public Long id;

    @ElementCollection(fetch = FetchType.EAGER)
    public List<Long> lineCents = new ArrayList<>();

    public Order() {}

    public Order(List<Long> lineCents) {
      this.lineCents.addAll(lineCents);
    }

    public long linesTotal() {
      return lineCents.stream().mapToLong(Long::longValue).sum();
    }
  }

  @Entity
  public static class ExpressOrder extends Order {
    public ExpressOrder() {}

    public ExpressOrder(List<Long> lineCents) {
      super(lineCents);
    }
  }

  @Behavior
  public interface Pricing {
    long totalCents();
  }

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
    private final Order order;

    public ExpressPricing(Order order) {
      this.order = order;
    }

    @Override
    public long totalCents() {
      return order.linesTotal() + 1500;
    }
  }

  private static SessionFactory sessions;
  private static final BehaviorRegistry REGISTRY = new BehaviorRegistry(new DefaultInstanceProvider());
  private static long standardId;
  private static long expressId;

  @BeforeAll
  static void start() {
    REGISTRY.registerAll(StandardPricing.class, ExpressPricing.class);
    sessions =
        new Configuration()
            .addAnnotatedClass(Order.class)
            .addAnnotatedClass(ExpressOrder.class)
            .setProperty("hibernate.connection.url", "jdbc:h2:mem:perilaku;DB_CLOSE_DELAY=-1")
            .setProperty("hibernate.hbm2ddl.auto", "create-drop")
            .buildSessionFactory();
    try (Session session = sessions.openSession()) {
      session.beginTransaction();
      Order standard = new Order(List.of(1000L, 2500L));
      Order express = new ExpressOrder(List.of(1000L, 2500L));
      session.persist(standard);
      session.persist(express);
      session.getTransaction().commit();
      standardId = standard.id;
      expressId = express.id;
    }
  }

  @AfterAll
  static void stop() {
    sessions.close();
  }

  @Test
  void behaviorsWorkOnLoadedEntities() {
    try (Session session = sessions.openSession()) {
      assertThat(REGISTRY.get(session.find(Order.class, standardId), Pricing.class).totalCents())
          .isEqualTo(3500);
      assertThat(REGISTRY.get(session.find(Order.class, expressId), Pricing.class).totalCents())
          .isEqualTo(5000);
    }
  }

  @Test
  void aProxyOfTheExactClassResolvesThroughItsSuperclass() {
    try (Session session = sessions.openSession()) {
      Order proxy = session.getReference(Order.class, standardId);

      assertThat(proxy).isInstanceOf(HibernateProxy.class);
      assertThat(proxy.getClass()).isNotEqualTo(Order.class);
      assertThat(REGISTRY.get(proxy, Pricing.class).totalCents()).isEqualTo(3500);
    }
  }

  /**
   * A reference typed as the base class is a proxy of the base class even when the row is an
   * ExpressOrder, so the lookup cannot see the subclass until it is unproxied. This is a Hibernate
   * property, not something perilaku can detect.
   */
  @Test
  void aBaseTypedProxyOfASubclassRowNeedsUnproxying() {
    try (Session session = sessions.openSession()) {
      Order proxy = session.getReference(Order.class, expressId);

      assertThat(REGISTRY.get(proxy, Pricing.class).totalCents()).isEqualTo(3500); // StandardPricing
      assertThat(REGISTRY.get(Hibernate.unproxy(proxy), Pricing.class).totalCents())
          .isEqualTo(5000); // ExpressPricing
    }
  }
}

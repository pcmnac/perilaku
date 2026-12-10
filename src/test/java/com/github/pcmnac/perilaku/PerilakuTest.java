package com.github.pcmnac.perilaku;

import static com.github.pcmnac.perilaku.Perilaku.$;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.github.pcmnac.perilaku.Perilaku.Enhanced;
import com.github.pcmnac.perilaku.annotation.Behavior;
import com.github.pcmnac.perilaku.annotation.BehaviorOf;
import com.github.pcmnac.perilaku.annotation.Domain;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class PerilakuTest {

  // domain objects
  public static class Account {
    public String number;
    public double amount;
  }

  public static class PremiumAccount extends Account {}

  public static class Customer {
    public String name;
  }

  // serializer behavior
  @Behavior
  public interface Serializer {
    String serialize();
  }

  @BehaviorOf(Account.class)
  public static class JsonAccountSerializer implements Serializer {
    @Domain Account account;

    @Override
    public String serialize() {
      return "{ number: \"" + account.number + "\", amount: " + account.amount + " }";
    }
  }

  // printer behavior, with a more specific implementation for premium accounts
  @Behavior
  public interface Printer {
    String print();
  }

  @BehaviorOf(Account.class)
  public static class AccountPrinter implements Printer {
    @Domain private Account account;

    @Override
    public String print() {
      return "Account: " + account.number;
    }
  }

  @BehaviorOf(PremiumAccount.class)
  public static class PremiumAccountPrinter implements Printer {
    @Domain private Account account;

    @Override
    public String print() {
      return "Premium account: " + account.number;
    }
  }

  // a behavior nobody implements
  @Behavior
  public interface Unimplemented {
    void run();
  }

  // a behavior that is registered for Account only
  @Behavior
  public interface Reporter {
    String report();
  }

  public static class AccountReporter implements Reporter {
    @Domain Account account;

    @Override
    public String report() {
      return "report " + account.number;
    }
  }

  @BehaviorOf(Customer.class)
  public static class CustomerGreeter implements Greeter {
    @Domain Customer customer;

    @Override
    public String greet() {
      return "Hello, " + customer.name;
    }
  }

  @Behavior
  public interface Greeter {
    String greet();
  }

  @BeforeAll
  static void registerAnnotatedBehaviors() {
    Perilaku.registerAnnotated("com.github.pcmnac.perilaku");
  }

  private static Account account(Account account, String number, double amount) {
    account.number = number;
    account.amount = amount;
    return account;
  }

  @Test
  void injectsTheDomainObjectIntoTheBehavior() {
    Account account = account(new Account(), "123456", 1000.65);

    assertThat($(account).get(Serializer.class).serialize())
        .isEqualTo("{ number: \"123456\", amount: 1000.65 }");
  }

  @Test
  void resolvesTheBehaviorOfASuperclassForASubclassDomainObject() {
    Account account = account(new PremiumAccount(), "42", 1);

    // there is no Serializer for PremiumAccount, so the one of Account is used
    assertThat($(account).get(Serializer.class).serialize()).contains("number: \"42\"");
  }

  @Test
  void prefersTheMostSpecificImplementation() {
    assertThat($(account(new Account(), "1", 0)).get(Printer.class).print())
        .isEqualTo("Account: 1");
    assertThat($(account(new PremiumAccount(), "2", 0)).get(Printer.class).print())
        .isEqualTo("Premium account: 2");
  }

  @Test
  void aBehaviorIsBoundToTheDomainObjectItWasObtainedFor() {
    Account first = account(new Account(), "first", 0);
    Account second = account(new Account(), "second", 0);

    Serializer firstSerializer = $(first).get(Serializer.class);
    Serializer secondSerializer = $(second).get(Serializer.class);

    assertThat(firstSerializer.serialize()).contains("first");
    assertThat(secondSerializer.serialize()).contains("second");
  }

  @Test
  void enhancedWrapperCanBeReused() {
    Enhanced enhanced = $(account(new Account(), "7", 2));

    assertThat(enhanced.get(Printer.class).print()).isEqualTo("Account: 7");
    assertThat(enhanced.get(Serializer.class).serialize()).contains("number: \"7\"");
  }

  @Test
  void differentDomainTypesHaveTheirOwnImplementation() {
    Customer customer = new Customer();
    customer.name = "Ana";

    assertThat($(customer).get(Greeter.class).greet()).isEqualTo("Hello, Ana");
  }

  @Test
  void failsWhenTheBehaviorHasNoImplementation() {
    assertThatThrownBy(() -> $(new Account()).get(Unimplemented.class))
        .isInstanceOf(BehaviorException.class)
        .hasMessage("No implementations found for behavior: " + Unimplemented.class);
  }

  @Test
  void failsWhenTheBehaviorHasNoImplementationForTheDomainType() {
    assertThatThrownBy(() -> $(new Customer()).get(Printer.class))
        .isInstanceOf(BehaviorException.class)
        .hasMessage(
            "No implementation found for domain: "
                + Customer.class
                + " and behavior: "
                + Printer.class);
  }

  @Test
  void registersAnImplementationExplicitly() {
    Perilaku.register(Account.class, Reporter.class, AccountReporter.class);

    assertThat($(account(new PremiumAccount(), "9", 0)).get(Reporter.class).report())
        .isEqualTo("report 9");
  }
}

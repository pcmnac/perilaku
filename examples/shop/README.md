# Example: a small shop

The same shop twice. `shop.before` is the usual layered shape: an `Order` data holder and static services full of flags.
`shop.after` uses perilaku: a plain `Order`, subclasses for the kinds of order, and one small behavior class per kind and capability
(`Behaviors`). `ShopTest` checks that both give identical answers.

| | before | after |
|---|---|---|
| New kind of order | a new flag and a branch in every service method | a new subclass and one class per behavior it changes |
| Where a rule lives | `OrderServices.total(...)`, found by service name | `ExpressPricing`, found from the order |
| Testing one rule | build an `Order` with the right flags | `new ExpressPricing(order)` |

Run it. The example needs the library in your local Maven repository, so install that first from the repository root:

```sh
./mvnw -B -ntp install        # in the repository root
cd examples/shop
../../mvnw -B -ntp verify     # compile and run ShopTest
java -cp target/classes:$HOME/.m2/repository/io/github/pcmnac/perilaku/0.2.0/perilaku-0.2.0.jar shop.Main
```

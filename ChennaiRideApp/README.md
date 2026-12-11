# Chennai Ride App — Core Java OOP Assignment

A console-based ride-hailing simulation for Chennai, implemented using Core Java 17. The project is self-contained, uses in-memory data, and has no database, server, Maven dependency, or external library.

## Run

### Windows
```powershell
.uild.bat
```

### macOS / Linux
```bash
sh build.sh
```

Both scripts compile every Java source with `javac --release 17`, run `SelfCheck`, and start the simulated-day demonstration. A non-zero self-check result stops the build.

## Package layout

| Package | Responsibility |
|---|---|
| `model/common` | Immutable money and location values, Chennai places, service-area validation |
| `model/user` | Users, customers, captains, captain status and outstanding customer fees |
| `model/vehicle` | Vehicle hierarchy and vehicle-specific fare/capacity/speed rules |
| `model/ride` | Ride lifecycle, OTP, timestamps, destination changes and fare receipts |
| `model/payment` | Wallet, UPI and cash payment strategies |
| `service` | Fare calculation, matching, ride orchestration, payment, ratings and earnings ledger |
| `exception` | Checked ride-hailing business exceptions |
| `notification` | Push and SMS notification abstractions |
| `time` | Deterministic simulated clock |
| `check` | Automated self-checks |
| `app` | Twelve-part simulated-day demonstration |

## Implemented assignment coverage

The demo starts at 08:30 with four customers and eight captains (two per vehicle type). The roster includes a KYC-pending captain, a short-trip-only captain, and captains with cash dues.

1. Fare estimates for Bike, Auto, Cab Economy and Cab Premium, including surge and ETA.
2. Cab Economy happy path with wallet payment, fare receipt and ride timeline.
3. Preferred-trip matching, short-trip captain exclusion, captain cancellation and rematching.
4. Customer late cancellation after the two-minute grace period.
5. Customer no-show after the captain's five-minute wait.
6. Two incorrect OTP attempts followed by a correct OTP; a separate ride is auto-cancelled after three incorrect attempts.
7. Destination change during an active ride and completion at the revised destination.
8. UPI outage, `PAYMENT_PENDING`, blocking a new booking, and successful cash retry.
9. Cash-collected commission added to captain dues; captains over ₹500 dues are excluded from subsequent cash matching.
10. 23:30 night ride with the `FIRSTRIDE` coupon.
11. Ratings for completed rides, leaderboard and low-rating flagging.
12. Per-captain earnings/dues, platform commission, cancellation/no-show fee credits and ledger reconciliation.

## Business rules

- Customer cancellation is free before assignment and through the two-minute assignment grace period.
- After the grace period, or after captain arrival, the vehicle's late-cancellation fee is stored against the customer.
- No-show is permitted only after five minutes from captain arrival.
- Cancellation/no-show fees are not immediately charged. They are included in the customer's next successful payment and credited to the original captain.
- Three wrong OTP attempts cancel the ride without a cancellation fee.
- A customer with a pending payment cannot book another ride until payment succeeds.
- Cash payments accrue a 20% captain commission as dues. A captain with dues strictly greater than ₹500 is excluded from cash matching.
- Trip earnings are split 80% to the captain and 20% to the platform. GST is calculated in the fare receipt and kept separate from the ex-GST earnings ledger.

## OOP concepts

The code demonstrates encapsulation, abstraction, interfaces, hierarchical and multilevel inheritance, runtime polymorphism, composition, aggregation, immutable value objects, enums, static identifiers, checked custom exceptions, and overridden object methods.

## Verification

The current `SelfCheck` suite contains 46 assertions covering core values, vehicles, matching, wallets, ride lifecycle, outstanding fees, cancellation/no-show handling, captain release, ratings, earnings and pending-payment booking restrictions.

The simulated-day run also prints the final reconciliation status. The project should be treated as verified only when `SelfCheck` reports zero failures and the final line says `Books balanced: YES`.

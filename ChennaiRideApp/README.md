# Chennai Ride App — Core Java OOP Assignment

A console-based ride-hailing business-engine prototype for Chennai, implemented using **Core Java 17**. It uses in-memory data only: no database, web server, Spring Boot, Maven dependency, or external library.

## Requirements
- JDK 17 or newer
- Windows: run `build.bat`
- macOS/Linux: run `sh build.sh`

## Run
```bash
# Windows
build.bat

# macOS/Linux
sh build.sh
```
The scripts compile with `javac --release 17`, run `SelfCheck`, then run `ChennaiRideApp`.

## Packages
- `model/common`: immutable `Money`, `Location`, Chennai places, service-area validation
- `model/user`: abstract `User`, `Customer`, `Captain`, captain state
- `model/vehicle`: abstract `Vehicle`, `Cab`, and concrete Bike/Auto/Cab types
- `model/ride`: ride lifecycle, status and immutable fare receipt
- `model/payment`: `Payable` and cash/UPI/wallet implementations
- `service`: fare calculation, matching, ride orchestration and payment dispatch
- `notification`: notifier interface and push/SMS implementations
- `time`: deterministic simulated clock
- `check`: executable self-check suite

## OOP concept map
| Concept | Implementation |
|---|---|
| Encapsulation | Private fields in domain classes; Ride transitions through methods |
| Abstract classes | `User`, `Vehicle`, `Cab` |
| Interfaces | `Payable`, `Notifier` |
| Hierarchical inheritance | `User -> Customer/Captain`; `Vehicle -> Bike/Auto/Cab` |
| Multilevel inheritance | `Vehicle -> Cab -> CabEconomy/CabPremium` |
| Runtime polymorphism | `Vehicle.calculateBaseFare()` uses overridden rate methods |
| Dynamic dispatch | `PaymentService.collect(Payable, Money)` |
| Overloading | `Money.of(...)`; `Vehicle` constructors |
| Composition | `Captain` owns a final `Vehicle` |
| Aggregation | `Ride` references customer and captain |
| Immutability | `Money`, `Location`, `FareReceipt` |
| Enums | `VehicleType`, `RideStatus`, `CaptainStatus`, `PaymentMethod` |
| Static/final | ID counters, constants, immutable fields and final classes |
| equals/hashCode/toString | Money, Location, Vehicle, User, Ride |
| Custom business errors | Domain validation uses clear exceptions; malformed values use unchecked JDK exceptions |

## Money and exceptions
All rupee values are represented by `Money`, backed by `BigDecimal` and rounded to two decimals using `HALF_UP`. A negative amount is rejected. Invalid arguments and illegal state transitions use JDK unchecked exceptions; operational business failures should be modelled as checked domain exceptions when extending the prototype.

## Determinism
The demonstration uses a fixed simulated start time and seeded random generator for the UPI reference. No real payment is performed.

## Current implementation scope
This repository version provides the core domain model, fare calculation, matching, ride lifecycle, payment strategies, notification abstractions, a runnable day-demo and automated checks. The complete handout additionally specifies extended edge cases (all 12 day scenarios, cancellation/no-show fee carry-forward, full per-captain earnings ledger, rating leaderboard and a checked exception hierarchy); those are not claimed as completed by this starter implementation and should be added as subsequent milestones.

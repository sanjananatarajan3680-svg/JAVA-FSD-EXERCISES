# Chennai Ride App - Core Java OOP Assignment

A console-based ride-hailing application for Chennai, developed using Core Java 17 and Object-Oriented Programming concepts.

## 1. Requirements

- JDK 17 or newer
- No database, web server, Spring Boot, Maven dependencies or external libraries.
- All application data is maintained in memory.

## 2. How to Run

### Windows

```bash
build.bat
```

### macOS/Linux

```bash
sh build.sh
```

The scripts compile the source using `javac --release 17`, execute `SelfCheck`, and then run `ChennaiRideApp`.

## 3. Package Structure

| Package | Responsibility |
|---|---|
| `model/common` | Money, Location, ChennaiPlaces and ServiceArea |
| `model/user` | User, Customer, Captain and CaptainStatus |
| `model/vehicle` | Vehicle, Bike, Auto, Cab, CabEconomy and CabPremium |
| `model/ride` | Ride lifecycle, RideStatus and FareReceipt |
| `model/payment` | Payable and payment implementations |
| `service` | FareService, MatchingService, RideService and PaymentService |
| `notification` | Notifier, PushNotifier and SmsNotifier |
| `time` | SimulatedClock |
| `check` | SelfCheck |

## 4. Object-Oriented Programming Concepts

| OOP Concept | Implementation in the Project |
|---|---|
| Encapsulation | Private fields and controlled access through methods in domain classes |
| Abstraction | Abstract classes `User`, `Vehicle` and `Cab` |
| Interfaces | `Payable` and `Notifier` |
| Hierarchical Inheritance | `User` is extended by `Customer` and `Captain`; `Vehicle` is extended by `Bike`, `Auto` and `Cab` |
| Multilevel Inheritance | `Vehicle` → `Cab` → `CabEconomy` / `CabPremium` |
| Runtime Polymorphism | Overridden vehicle-specific fare calculation behaviour |
| Dynamic Method Dispatch | `PaymentService` works with the `Payable` interface |
| Method Overloading | Factory methods and overloaded constructors, where implemented |
| Composition | `Captain` contains a `Vehicle` reference |
| Aggregation | `Ride` maintains references to `Customer` and `Captain` |
| Immutability | Immutable value objects such as `Money`, `Location` and `FareReceipt` |
| Enums | `VehicleType`, `RideStatus`, `CaptainStatus` and `PaymentMethod` |
| Static Members | Static counters and constants, where implemented |
| Final Keyword | Final fields and classes, where implemented |
| Object Methods | `equals()`, `hashCode()` and `toString()` implementations in applicable classes |
| Custom Exceptions | Checked `RideHailingException` hierarchy - pending implementation |

*Note: Exact method-level references should be added after verifying the source code.*

## 5. Money Handling

All monetary values are represented using the `Money` class backed by `BigDecimal`.

- Monetary values are rounded to two decimal places.
- Rounding uses `RoundingMode.HALF_UP`.
- Negative monetary amounts are rejected.

## 6. Exception Handling

- `IllegalArgumentException` is used for invalid input arguments.
- `IllegalStateException` is used for invalid object states or operations.
- The assignment requires a checked `RideHailingException` hierarchy for business-related failures. This remains pending until implemented and tested.

## 7. Deterministic Execution

The demonstration uses a simulated clock and seeded random values to make the output repeatable.

No real payment transaction is performed.

## 8. Current Implementation Scope

The current implementation provides:

- Core domain model
- Vehicle types and inheritance
- Fare calculation
- Captain matching
- Ride lifecycle
- Payment strategy implementations
- Notification abstractions
- Self-check execution

## 9. Remaining Assignment Requirements

The complete assignment also specifies the following features, which must be verified against the source code and implemented if missing:

- All 12 simulated-day scenarios
- Cancellation and no-show fee handling
- Fee carry-forward and dues management
- Complete per-captain earnings ledger
- Rating system and leaderboard
- Flagged captain handling
- Checked business exception hierarchy
- Full assignment validation checks

The project should only be considered complete after all required scenarios and validation checks pass.
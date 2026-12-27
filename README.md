# FoodShare - Zero Hunger Donation System (Java Swing)

Students project: donors give food, recipients request it. Supports SDG 2 (Zero Hunger).

## OOP concepts used
| Concept | Where |
|---|---|
| Encapsulation | private fields + getters/validating setters in `User`, `FoodItem`, `Recipient` |
| Inheritance | `Donor`, `Recipient` extend `User`; `CannedFood`, `FreshFood`, `DryFood` extend `FoodItem` |
| Polymorphism | each food overrides `getUnit()`, `getMealsPerUnit()`, `getMaxShelfDays()`, `getStorageTip()`; each user overrides `getRole()`, `getDetails()` |
| Abstraction | abstract classes `User` and `FoodItem` |
| Interfaces (`implements`) | `Describable` (users and food describe themselves) and `Expirable` (food has expiry): `User implements Describable`, `FoodItem implements Describable, Expirable` |
| Comparable | `FoodItem implements Comparable<FoodItem>`: `compareTo` orders food by expiry date; `Collections.sort(list)` shows soonest-expiring first |
| Composition | `FoodBank` has lists of `User` and `FoodItem`; `Donor` has a list of its `FoodItem`s; `Recipient` has a list of received food |
| Exception handling | custom `InvalidInputException`, `OutOfStockException`; `try/catch` in the GUI shows an error dialog |
| File I/O | FoodBank serializes users, donations, stock, and request history to oodshare.ser; saves through a temporary file and preserves corrupt saves |

## Data persistence

The application loads `foodshare.ser` from its working directory when it starts. It saves after a successful registration, donation, or food request. Saves are written to `foodshare.ser.tmp` first, then moved over the previous file so a failed write does not replace the last good save. If the save is unreadable, FoodShare moves it to `foodshare.ser.corrupt` (or a numbered `.corrupt.N` name) and starts with an empty bank. If no save exists, it also starts empty.
## Run (any JDK 17 or newer, no libraries needed)
    cd src
    javac *.java
    java Main            (asks: 1 = GUI, 2 = Console menu)
    java Main gui        (GUI directly)
    java Main console    (console menu directly)
Or open the `FoodShare` folder in IntelliJ / Eclipse / VS Code and run `Main`.

## How to use
1. Register tab: add at least one Donor and one Recipient.
2. Donate Food tab: choose donor, food type, name, quantity, days until expiry.
3. Available Food tab: see the stock. 4. Request Food tab: a recipient takes food (limit = 2 x family size).
5. Report tab: totals and who received what.

# Refactoring Summary — Java Hotel Management System

## 1. Code Smell Table

| # | Code Smell | Category | Before Location | After Location | Technique Used |
|---|-----------|----------|----------------|----------------|----------------|
| 1 | Primitive Obsession | Bloater | `before/Main.java` — `int i` / `int rtype` in every method | `after/enums/RoomType.java` | Replace Type Code with Enum |
| 2 | Data Clumps | Bloater | `before/Main.java` — `String name, contact, gender` passed to 3+ methods | `after/model/Customer.java` | Extract Class |
| 3 | Long Parameter List | Bloater | `before/Main.java` — `Doubleroom(String x6)` constructor | `after/model/DoubleRoom.java` — `DoubleRoom(RoomType, Customer, Customer)` | Introduce Parameter Object |
| 4 | Long Method | Bloater | `before/Main.java` — `bookroom()` ~80 lines | `after/service/HotelService.java` — split into 4 focused methods | Extract Method |
| 5 | Large Class | Bloater | `before/Main.java` — `Hotel` class (booking, billing, food, availability, persistence) | `HotelService`, `CustomerInputService`, `HotelRepository`, `DataPersistenceService` | Extract Class |
| 6 | Switch Statements | OO Abuser | `before/Main.java` — `switch(i)` repeated in 6 methods | `after/enums/RoomType.java` — `type.getDescription()`, `type.getPricePerDay()`, etc. | Replace Conditional with Polymorphism / Enum |
| 7 | Duplicate Code | Dispensable | `before/Main.java` — `bill()` identical food-print block × 4 | `after/model/Room.java` — `printBill()` | Extract Method into Superclass |
| 8 | Data Class | Dispensable | `before/Main.java` — `Food` (3 fields, no behaviour) | `after/model/Food.java` + `after/model/Room.java` | Move Behaviour to Related Class |
| 9 | Feature Envy | Coupler | `before/Main.java` — `Hotel` directly accesses `hotel_ob.luxury_doublerrom[rn]` | `after/repository/HotelRepository.java` — `repository.getRoom(type, index)` | Move Method / Extract Class |
| 10 | Inappropriate Intimacy | Coupler | `before/Main.java` — all fields in `holder`, `Singleroom`, `Doubleroom` are package-private | `after/model/` + `after/repository/` — all fields `private`, exposed via getters | Encapsulate Field |

---

## 2. Before / After Snippets per Smell

---

### Smell 1 — Primitive Obsession

**BEFORE** (`before/Main.java`, `bookroom(int i)` / `features(int i)` / `availability(int i)`):
```java
static void features(int i) {
    switch (i) {
        case 1: System.out.println("Number of double beds : 1\nAC : Yes\nCharge per day:4000");
            break;
        case 2: System.out.println("Number of double beds : 1\nAC : No\nCharge per day:3000");
            break;
        // repeated for case 3, 4 ...
    }
}
```

**AFTER** (`after/enums/RoomType.java` + `after/service/HotelService.java`):
```java
// RoomType carries its own data — no switch required at call site
public void showFeatures(RoomType type) {
    System.out.println(type.getDescription());
}
```

---

### Smell 2 — Data Clumps

**BEFORE** (`before/Main.java`, `CustDetails` + `Singleroom` constructor):
```java
static void CustDetails(int i, int rn) {
    String name, contact, gender;
    String name2 = null, contact2 = null, gender2 = "";
    // 6 separate sc.next() calls, then manually combined in switch
}
Singleroom(String name, String contact, String gender) { ... }
```

**AFTER** (`after/model/Customer.java` + `after/service/CustomerInputService.java`):
```java
public Customer readCustomerDetails() {
    String name    = sc.next();
    String contact = sc.next();
    String gender  = sc.next();
    return new Customer(name, contact, gender);  // clump becomes one object
}
```

---

### Smell 3 — Long Parameter List

**BEFORE** (`before/Main.java`, `Doubleroom` constructor):
```java
Doubleroom(String name, String contact, String gender,
           String name2, String contact2, String gender2) {
    this.name = name; this.contact = contact; this.gender = gender;
    this.name2 = name2; this.contact2 = contact2; this.gender2 = gender2;
}
```

**AFTER** (`after/model/DoubleRoom.java`):
```java
public DoubleRoom(RoomType type, Customer primary, Customer secondary) {
    super(type, primary);
    this.secondaryGuest = secondary;
}
```

---

### Smell 4 — Long Method

**BEFORE** (`before/Main.java`, `bookroom()` — 80+ lines, 4 near-identical cases):
```java
static void bookroom(int i) {
    switch (i) {
        case 1:
            for (j = 0; j < hotel_ob.luxury_doublerrom.length; j++) {
                if (hotel_ob.luxury_doublerrom[j] == null) System.out.print(j+1+",");
            }
            rn = sc.nextInt(); rn--;
            if (hotel_ob.luxury_doublerrom[rn] != null) throw new NotAvailable();
            CustDetails(i, rn);
            break;
        // cases 2, 3, 4 repeat the same pattern ...
    }
}
```

**AFTER** (`after/service/HotelService.java` — 4 focused methods):
```java
public void bookRoom(RoomType type, CustomerInputService inputService) {
    printAvailableRoomNumbers(type);          // helper 1
    int index = validateRoomIndex(type, sc.nextInt()); // helper 2
    repository.setRoom(type, index, inputService.createRoomWithGuests(type));
    System.out.println("Room Booked");
}
```

---

### Smell 5 — Large Class

**BEFORE** (`before/Main.java`) — `Hotel` class responsibilities:
```
Hotel
 ├── bookroom()      booking logic
 ├── CustDetails()   I/O + object creation
 ├── bill()          billing
 ├── deallocate()    checkout
 ├── order()         food ordering
 ├── features()      room metadata
 └── availability()  room counts
```

**AFTER** — responsibilities split across four classes:
```
HotelService         → bookRoom, orderFood, checkout, showFeatures, showAvailability
CustomerInputService → readCustomerDetails, createRoomWithGuests
HotelRepository      → getRoom, setRoom, getRooms, countAvailable
DataPersistenceService → loadOrCreate (static), run (save)
```

---

### Smell 6 — Switch Statements

**BEFORE** (`before/Main.java` — same switch pattern in 6 methods):
```java
switch (rtype) {
    case 1: hotel_ob.luxury_doublerrom[rn].food.add(new Food(i, q)); break;
    case 2: hotel_ob.deluxe_doublerrom[rn].food.add(new Food(i, q)); break;
    case 3: hotel_ob.luxury_singleerrom[rn].food.add(new Food(i, q)); break;
    case 4: hotel_ob.deluxe_singleerrom[rn].food.add(new Food(i, q)); break;
}
```

**AFTER** (`after/service/HotelService.java` — type-driven dispatch):
```java
Room room = repository.getRoom(type, index); // type selected once at entry
room.addFoodOrder(new Food(MenuItem.fromNumber(itemNo), qty)); // no switch
```

---

### Smell 7 — Duplicate Code

**BEFORE** (`before/Main.java`, `bill()` — identical block copied for cases 1–4):
```java
case 1: amount += 4000; System.out.println("Room Charge - " + 4000);
        for (Food obb : hotel_ob.luxury_doublerrom[rn].food) {
            amount += obb.price;
            System.out.printf("%-10s%-10s%-10s%n", list[obb.itemno-1], obb.quantity, obb.price);
        }
// cases 2, 3, 4 are copy-paste of the above with different array + price
```

**AFTER** (`after/model/Room.java` — one method, works for all types):
```java
public void printBill() {
    System.out.println("\nRoom Charge - " + type.getPricePerDay());
    for (Food f : foodOrders) {
        System.out.printf("%-10s%-10d%-10.2f%n", f.getItemName(), f.getQuantity(), f.getPrice());
    }
    System.out.println("\nTotal Amount- " + calculateTotalBill());
}
```

---

### Smell 8 — Data Class

**BEFORE** (`before/Main.java`, `Food` — no behaviour):
```java
class Food implements Serializable {
    int itemno;
    int quantity;
    float price;
    Food(int itemno, int quantity) {
        switch (itemno) { case 1: price = quantity*50; break; /* ... */ }
    }
}
```

**AFTER** (`after/model/Food.java` — meaningful accessors + delegated price logic):
```java
public class Food implements Serializable {
    private final MenuItem menuItem;
    private final int quantity;
    private final float price;
    public Food(MenuItem menuItem, int quantity) {
        this.price = menuItem.getUnitPrice() * quantity; // no switch needed
    }
    public String getItemName() { return menuItem.getName(); }
    public float  getPrice()    { return price; }
}
```

---

### Smell 9 — Feature Envy

**BEFORE** (`before/Main.java` — `Hotel` directly reaches into `holder` fields):
```java
hotel_ob.luxury_doublerrom[rn].food.add(new Food(i, q));
hotel_ob.deluxe_doublerrom[rn] = null;
if (hotel_ob.luxury_singleerrom[rn] != null) ...
```

**AFTER** (`after/repository/HotelRepository.java` — all access goes through the owner):
```java
Room room = repository.getRoom(type, index);        // read
room.addFoodOrder(food);
repository.setRoom(type, index, null);              // write
```

---

### Smell 10 — Inappropriate Intimacy

**BEFORE** (`before/Main.java` — package-private fields accessible everywhere):
```java
class holder implements Serializable {
    Doubleroom luxury_doublerrom[] = new Doubleroom[10];  // no modifier
    Doubleroom deluxe_doublerrom[] = new Doubleroom[20];  // no modifier
}
class Singleroom implements Serializable {
    String name;    // no modifier — readable/writable by any class in package
    String contact;
    String gender;
}
```

**AFTER** (`after/repository/HotelRepository.java` + `after/model/Customer.java`):
```java
public class HotelRepository implements Serializable {
    private final Room[] luxuryDouble = new Room[10]; // private — encapsulated
}
public class Customer implements Serializable {
    private final String name;   // private — exposed only via getter
    public String getName() { return name; }
}
```

---

## 3. ASCII Class Diagram — After Structure

```
  after.enums
  ┌─────────────────────┐    ┌─────────────────────┐
  │ <<enum>>            │    │ <<enum>>            │
  │ RoomType            │    │ MenuItem            │
  ├─────────────────────┤    ├─────────────────────┤
  │ LUXURY_DOUBLE       │    │ SANDWICH            │
  │ DELUXE_DOUBLE       │    │ PASTA               │
  │ LUXURY_SINGLE       │    │ NOODLES             │
  │ DELUXE_SINGLE       │    │ COKE                │
  ├─────────────────────┤    ├─────────────────────┤
  │ displayName         │    │ number              │
  │ capacity            │    │ name                │
  │ startRoomNumber     │    │ unitPrice           │
  │ pricePerDay         │    ├─────────────────────┤
  │ description         │    │ +fromNumber(int)    │
  │ isDouble            │    └──────────┬──────────┘
  └──────────┬──────────┘               │ uses
             │ uses                     │
  after.model│               ┌──────────▼──────────┐
  ┌──────────▼──────────┐    │ Food                │
  │ <<abstract>>        │◄───┤─────────────────────┤
  │ Room                │1..n│ -menuItem: MenuItem  │
  ├─────────────────────┤    │ -quantity: int       │
  │ #type: RoomType     │    │ -price: float        │
  │ #primaryGuest       │    ├─────────────────────┤
  │ -foodOrders: List   │    │ +getItemName()      │
  ├─────────────────────┤    │ +getPrice()         │
  │ +addFoodOrder()     │    │ +getQuantity()      │
  │ +calculateTotal()   │    └─────────────────────┘
  │ +printBill()        │
  └────────┬────────────┘
           │ extends
     ┌─────┴──────┐
     │            │
  ┌──▼──────┐  ┌──▼──────────────┐
  │Single   │  │DoubleRoom       │
  │Room     │  ├─────────────────┤
  └─────────┘  │-secondaryGuest  │
               │ :Customer       │
               └─────────────────┘

  ┌──────────────────────┐
  │ Customer             │
  ├──────────────────────┤
  │ -name: String        │
  │ -contact: String     │
  │ -gender: String      │
  ├──────────────────────┤
  │ +getName()           │
  │ +getContact()        │
  │ +getGender()         │
  └──────────────────────┘

  after.exception
  ┌──────────────────────────┐
  │ RoomNotAvailableException│
  │ extends Exception        │
  └──────────────────────────┘

  after.repository
  ┌──────────────────────┐
  │ HotelRepository      │
  ├──────────────────────┤
  │ -luxuryDouble: Room[]│
  │ -deluxeDouble: Room[]│
  │ -luxurySingle: Room[]│
  │ -deluxeSingle: Room[]│
  ├──────────────────────┤
  │ +getRoom()           │
  │ +setRoom()           │
  │ +getRooms()          │
  │ +countAvailable()    │
  └──────────┬───────────┘
             │ injected into
     ┌───────┼─────────────────────┐
     │       │                     │
  ┌──▼───────┴────┐  ┌─────────────▼──────┐
  │ HotelService  │  │DataPersistenceSvc  │
  ├───────────────┤  ├────────────────────┤
  │ -repository   │  │ -repository        │
  │ -sc: Scanner  │  ├────────────────────┤
  ├───────────────┤  │ +loadOrCreate()    │
  │+showFeatures()│  │ +run()             │
  │+showAvail()   │  └────────────────────┘
  │+bookRoom()    │
  │+orderFood()   │  ┌────────────────────┐
  │+checkout()    │  │CustomerInputService│
  │+resolveType() │  ├────────────────────┤
  └───────────────┘  │ -sc: Scanner       │
                     ├────────────────────┤
                     │+readCustomer()     │
                     │+createRoom()       │
                     └────────────────────┘

  after.Main
  ┌──────────────────────────────────────┐
  │ Main                                 │
  │  loadOrCreate → HotelRepository      │
  │  new HotelService(repo, sc)          │
  │  new CustomerInputService(sc)        │
  │  menu loop → delegates to services   │
  │  on exit → DataPersistenceService    │
  └──────────────────────────────────────┘
```

---

## 4. File Index (after/)

```
hotel-refactor/
├── before/
│   └── Main.java                          ← original code (package before added)
├── after/
│   ├── enums/
│   │   ├── MenuItem.java                  ← replaces switch(itemno) in Food
│   │   └── RoomType.java                  ← replaces int rtype 1–4 everywhere
│   ├── model/
│   │   ├── Customer.java                  ← encapsulates name/contact/gender clump
│   │   ├── Food.java                      ← adds behaviour to anemic data class
│   │   ├── Room.java                      ← abstract base; owns bill printing
│   │   ├── SingleRoom.java                ← single-guest room
│   │   └── DoubleRoom.java                ← double-guest room (typed params)
│   ├── exception/
│   │   └── RoomNotAvailableException.java ← named exception
│   ├── repository/
│   │   └── HotelRepository.java           ← owns room arrays, enforces encapsulation
│   ├── service/
│   │   ├── HotelService.java              ← core business logic
│   │   ├── CustomerInputService.java      ← I/O & object creation
│   │   └── DataPersistenceService.java    ← file load/save
│   └── Main.java                          ← wires dependencies, menu loop
└── REFACTOR_SUMMARY.md                    ← this file
```

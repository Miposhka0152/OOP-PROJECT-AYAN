# Object-Oriented Programming Assignment 1
## Classes and Objects: Gym Locker Allocation

**Student barcode:** 261485

**GitHub repository:** https://github.com/Miposhka0152/OOP-PROJECT-AYAN.git

**Language:** Java

## 1. Aim

This console program assigns gym lockers to students. Each bag and locker has a size from 1 to 100 liters. The program chooses the smallest available locker that can hold a student's bag. If two suitable lockers have the same size, it uses the locker with the lower number. A student can hold only one locker at a time.

## 2. Design and class diagram

`Main` reads commands and prints results. The assignment rules and state are held by `Student`, `Locker`, and `LockerRoom`.

```mermaid
classDiagram
    class Student {
        -String name
        -int bagSize
        +Student(String name, int bagSize)
        +getName() String
        +getBagSize() int
        +setBagSize(int size) void
    }
    class Locker {
        -int number
        -int size
        -Student owner
        +Locker(int number, int size)
        +isFree() boolean
        +put(Student student) void
        +take() Student
        +getEmptySpace() int
        +getNumber() int
        +getSize() int
        +getOwner() Student
    }
    class LockerRoom {
        -Locker[] lockers
        -int count
        +LockerRoom(int capacity)
        +addLocker(int size) void
        +put(Student student) Locker
        +take(String name) int
        +findLocker(String name) Locker
        +getCount() int
        +getLockers() Locker[]
        +report() String
    }
    class Main {
        -int[] INITIAL_LOCKER_SIZES
        +main(String[] args) void
        -createStandardRoom() LockerRoom
        -putCommand(LockerRoom, String[]) void
        -takeCommand(LockerRoom, String[]) void
        -whereCommand(LockerRoom, String[]) void
        -requireWordCount(String[], int, String) void
        -parseInteger(String, String) int
        -printLockers(LockerRoom) void
        -runTask4(String) void
        -task4Take(LockerRoom, String) void
        -task4Put(LockerRoom, Student) void
    }
    LockerRoom "1" o-- "0..*" Locker : contains
    Locker "0..1" --> "1" Student : occupied by
    Main ..> LockerRoom : uses
    Main ..> Student : creates
```

The `-` symbol means private and `+` means public. The room stores lockers in a fixed-size array, as required; it does not use `ArrayList` or external libraries.

## 3. Implementation

### Student

`Student` stores a non-empty name and a bag size. The constructor checks both values by delegating size validation to `setBagSize`. The size must be between 1 and 100 liters. The name is final after construction; the bag size can be changed through its validated setter.

### Locker

`Locker` stores its number, capacity, and current owner. A null owner means the locker is free. `put` rejects a null student, an occupied locker, or an oversized bag. `take` returns the former owner and sets the owner to null. `getEmptySpace` subtracts the bag volume from the locker capacity when occupied.

### LockerRoom

`LockerRoom` creates a fixed locker array from a validated capacity. `addLocker` validates size, rejects adding beyond capacity, assigns the next locker number, then increments `count`. `put` first checks that the student name is not already assigned. It then scans all added lockers and remembers the free locker with the smallest adequate size, breaking ties by lower number. If no locker fits, it reports an error. `take` and `findLocker` search by name without regard to letter case. `report` lists each locker and totals free capacity, occupied capacity, bag volume, and unused space inside occupied lockers.

### Main and commands

At startup, `Main` creates six lockers with sizes 10, 20, 20, 30, 50, and 80 liters and prints them. It reads one command per line:

| Command | Purpose |
| --- | --- |
| `put <name> <liters>` | Create a student and assign a locker |
| `take <name>` | Release that student's locker |
| `where <name>` | Find the student's locker |
| `report` or `status` | Print the locker list and volume totals |
| `task4 <six digits>` | Run the assignment's barcode scenario in a fresh room |
| `exit` | End input processing |

Integer parsing and model validation errors are caught for each line and printed with the required `Error:` prefix. The loop then continues. Task 4 also continues after a student is refused, since later take and put steps must still run.

## 4. Task outputs

### Task 1: initial lockers

```text
Locker 1 (10 l): free
Locker 2 (20 l): free
Locker 3 (20 l): free
Locker 4 (30 l): free
Locker 5 (50 l): free
Locker 6 (80 l): free
```

### Tasks 2 and 3: put, take, lookup, and report

Input:

```text
put Aliya 15
put Dias 25
put Erlan 18
where Dias
where Bob
take Aliya
report
```

Program output:

```text
Aliya -> locker 2 (20 l)
Dias -> locker 4 (30 l)
Erlan -> locker 3 (20 l)
Dias: locker 4
Error: Bob has no locker
Aliya took the bag from locker 2
Locker 1 (10 l): free
Locker 2 (20 l): free
Locker 3 (20 l): Erlan, bag 18 l, empty 2 l
Locker 4 (30 l): Dias, bag 25 l, empty 5 l
Locker 5 (50 l): free
Locker 6 (80 l): free
Occupied lockers: 2 of 6
Free volume: 160 l
Occupied volume: 50 l (bags 43 l, empty 7 l)
```

Before taking Aliya's bag, the status output for Task 3 is:

```text
Locker 1 (10 l): free
Locker 2 (20 l): Aliya, bag 15 l, empty 5 l
Locker 3 (20 l): Erlan, bag 18 l, empty 2 l
Locker 4 (30 l): Dias, bag 25 l, empty 5 l
Locker 5 (50 l): free
Locker 6 (80 l): free
Occupied lockers: 3 of 6
Free volume: 140 l
Occupied volume: 70 l (bags 58 l, empty 12 l)
```

The empty-space values are computed per occupied locker. The aggregate occupied volume includes each occupied locker’s full capacity, so it equals bag volume plus the unused space inside those lockers.

### Task 4: barcode scenario

The source assignment's worked example for barcode `230789` produces the following final totals. The sixth bag (50 liters) cannot get a locker after the earlier greedy assignments, so it is refused. The program continues with S2 and S5 taking their bags, then attempts S7 and S8.

```text
Occupied lockers: 5 of 6
Free volume: 30 l
Occupied volume: 180 l (bags 115 l, empty 65 l)
```

For barcode `261485`, the program assigns the bags in order, refuses S6 because no free locker can hold 30 liters at that moment, then continues with the required take and put operations. The final Task 4 output is:

```text
Task 4 - barcode 261485
Locker 1 (10 l): S3, bag 10 l, empty 0 l
Locker 2 (20 l): S1, bag 15 l, empty 5 l
Locker 3 (20 l): S8, bag 15 l, empty 5 l
Locker 4 (30 l): S4, bag 25 l, empty 5 l
Locker 5 (50 l): S7, bag 40 l, empty 10 l
Locker 6 (80 l): free
Occupied lockers: 5 of 6
Free volume: 80 l
Occupied volume: 130 l (bags 105 l, empty 25 l)
```

## 5. Manual validation checks

The following checks were run from the console. They cover normal operations, capacity boundaries, duplicate use, missing students, non-numeric input, and locker exhaustion.

| # | Input or action | Expected result | Actual result | Result |
|---:|---|---|---|---|
| 1 | Start program | Six free lockers: 10, 20, 20, 30, 50, 80 l | All six displayed in that order | PASS |
| 2 | `put Aliya 15` | Smallest fit; locker 2 (20 l) | Aliya assigned locker 2 | PASS |
| 3 | `put Dias 25` | Locker 4 (30 l) | Dias assigned locker 4 | PASS |
| 4 | `put Erlan 18` after Aliya and Dias | Locker 3 (20 l), because locker 2 is occupied | Erlan assigned locker 3 | PASS |
| 5 | `where Dias` | Report locker 4 | `Dias: locker 4` | PASS |
| 6 | `where Bob` | Error and continue | `Error: Bob has no locker` | PASS |
| 7 | `take Aliya` | Release locker 2 | `Aliya took the bag from locker 2` | PASS |
| 8 | `put Zara 30` in a fresh room | Exact fit in locker 4 (30 l) | Zara assigned locker 4 | PASS |
| 9 | `put Aliya 5` while Aliya already has a locker | Reject the second locker | `Error: Aliya already has a locker` | PASS |
| 10 | `put tooSmall 0` and `put tooLarge 101` | Reject sizes outside 1-100 | Both produce `Error: a bag must have 1-100 l` | PASS |
| 11 | `put notNumber abc` | Reject non-integer input without crashing | `Error: bag size must be an integer` | PASS |
| 12 | `put noFit 90` | Refuse; no locker is large enough | `Error: no free locker for noFit` | PASS |
| 13 | `take Bob` | Error and continue | `Error: Bob has no locker` | PASS |
| 14 | `take Aliya`, then `put afterFree 15` | Release locker 2 and reuse it | Aliya released locker 2; afterFree received locker 2 | PASS |

## 6. Greedy allocation question

Under the stated rule, a student cannot be refused if a different assignment of the earlier students would allow every student to receive a locker. The rule takes the smallest free locker that fits each accepted bag. For an exchange argument, compare this choice with any complete assignment that could fit all students. If that assignment gives the current student a larger locker, swap the current student into the smaller locker chosen by the program. Any student who had the smaller locker can use the larger one instead. This swap preserves a valid fit and does not reduce the number of assigned students. Repeating this exchange for each arrival shows that choosing the smallest fitting locker does not block a complete assignment.

## 7. AI use

OpenAI Codex was used to implement the Java classes, check the program against the assignment examples, and draft the explanations in this report and defence notes. The student should read and understand each method and personalize the report before submission.

## 8. Run instructions

Open the project in IntelliJ IDEA and run `Main`. Type a command at the console prompt and press Enter. For the barcode scenario, enter `task4` followed by the six digits, for example `task4 230789`.

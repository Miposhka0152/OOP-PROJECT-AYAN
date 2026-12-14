# Defence Notes and Code Walkthrough

## Short presentation

My program models gym locker allocation with four classes. `Student` owns a name and bag size. `Locker` owns a number and capacity, and optionally stores one student. `LockerRoom` stores a fixed array of lockers and applies the smallest-fitting-locker rule. `Main` reads console commands and displays results. Every field is private, input sizes are checked, and errors are caught so a bad command does not stop the program.

## Walkthrough by file

### `Student.java`

- `private final String name` stores the student's name. `private` keeps callers from changing the field directly; `final` prevents changing the name after construction.
- `private int bagSize` stores bag capacity in liters. It is mutable only through the checked setter.
- `Student(String name, int bagSize)` rejects null or blank names, trims extra spaces, and passes the size to `setBagSize`. That prevents construction of an invalid student.
- `getName()` and `getBagSize()` are read-only accessors. Other classes need the values but cannot write the fields directly.
- `setBagSize(int size)` accepts only 1 through 100. It throws `IllegalArgumentException` for an invalid value; the console layer catches that exception and prints an error.

### `Locker.java`

- `private final int number` and `private final int size` identify the locker and its fixed capacity.
- `private Student owner` is either the occupying student or `null`. This makes `owner == null` the single test for whether the locker is free.
- `Locker(int number, int size)` rejects non-positive numbers and capacities outside 1 through 100.
- `isFree()` returns whether `owner` is null.
- `put(Student student)` validates the student reference, checks that the locker is free, and checks that the student's bag fits. Only after all checks pass does it store the owner.
- `take()` rejects an already-free locker. Otherwise it saves the current owner, sets `owner` to null, and returns the former owner. Returning the student lets callers retain the information if needed.
- `getEmptySpace()` returns the full capacity when free, or `size - owner.getBagSize()` when occupied.
- `getNumber()`, `getSize()`, and `getOwner()` provide read access needed by the room and console. There are no public setters for a locker number or capacity.

### `LockerRoom.java`

- `private final Locker[] lockers` is the fixed-size storage required by the assignment. Its length is set once in the constructor.
- `private int count` is the number of lockers added and therefore the next array index to fill.
- `LockerRoom(int capacity)` rejects zero or negative array capacity, allocates the array, and starts the count at zero.
- `addLocker(int size)` validates the size and checks that the array is not full. It creates a locker numbered `count + 1` at the next slot, then increments count.
- `put(Student student)` rejects null, then scans occupied lockers for a matching name, ignoring capitalization. A second scan examines free lockers large enough for the bag. `best` tracks the smallest capacity seen; equal capacities use the lower locker number. If `best` remains null, no locker fits and the student is refused. Otherwise `best.put(student)` updates the locker and the method returns it.
- `take(String name)` uses `findLocker` to find the student's locker. It reports an error when absent; otherwise it releases the locker and returns its number.
- `findLocker(String name)` returns the matching locker or null. It skips invalid blank names and compares names without case sensitivity.
- `getCount()` returns the number of lockers currently in the room.
- `getLockers()` returns a new array containing the lockers that have been added. The caller cannot change the room's array slots by modifying the returned array.
- `report()` builds the display line by line. For a free locker it adds its capacity to `freeVolume`. For an occupied locker it adds full capacity to `occupiedVolume`, bag size to `bagVolume`, and leftover space to `emptyOccupiedVolume`; then it prints the totals.

### `Main.java`

- `import java.util.Scanner` brings in Java's standard console input reader; no external library is used.
- `import java.util.Locale` makes command normalization consistent regardless of the computer's language settings.
- `INITIAL_LOCKER_SIZES` stores the six required sizes. `private static final` means one shared, constant configuration.
- `main(String[] args)` is Java's entry point. The project is run without command-line arguments, so `args` is unused. The method creates the standard room, prints Task 1, and displays valid commands. It then reads lines until end-of-input or `exit`.
- Blank lines are skipped. `split("\\s+")` splits a command on one or more spaces. The first token is converted to lowercase so command capitalization does not matter.
- The `try/catch` surrounds one command at a time. Invalid integer values, model rejections, and incorrect command syntax become `Error:` messages, and the loop continues.
- `createStandardRoom()` creates a room sized to hold the configuration array and calls `addLocker` for each size.
- `putCommand()` checks argument count, parses liters, constructs a validated `Student`, calls `LockerRoom.put`, and prints the chosen locker.
- `takeCommand()` checks the name argument, releases the locker through the room, and prints its number.
- `whereCommand()` searches the room and formats a clear error when the name is not found.
- `requireWordCount()` checks that commands contain exactly the needed tokens and prints the expected syntax on error.
- `parseInteger()` converts the bag size. It translates `NumberFormatException` into a readable `IllegalArgumentException` instead of allowing the program to crash.
- `printLockers()` iterates over the room's defensive array copy and prints every locker.
- `runTask4()` first validates exactly six numeric characters. Each digit `d` becomes `(d + 1) * 5` liters, and the six students are processed in order in a fresh room. An individual refusal is printed but does not abort later Task 4 steps. Then S2 and S5 take their bags, S7 attempts 40 liters, S8 attempts 15 liters, and the report is printed.
- `task4Take()` and `task4Put()` catch individual Task 4 operation failures so the scenario can continue.

## Key algorithm and complexity

For a `put`, the room scans at most `count` lockers to check duplicate ownership and at most `count` lockers to find the best available locker. The work is `O(n)` time and `O(1)` extra space, where `n` is the number of added lockers. No sorting is needed: a `best` reference remembers the current smallest fitting candidate. `take` and `findLocker` also scan once, so each is `O(n)`.

## Defence questions with answers

**Why are the fields private?**

Private fields protect each object's state. Callers must use constructors and methods, so validation cannot be bypassed by assigning an invalid bag size or overwriting a locker owner.

**How does the program break a tie between two 20-liter lockers?**

The candidate condition compares capacity first. When capacities are equal, it compares locker numbers and keeps the lower number. The loop scans in number order as well, but the explicit comparison makes the rule clear.

**How does it stop one student from getting two lockers?**

Before searching for a free locker, `LockerRoom.put` checks the owner name in every occupied locker. Names are compared without case sensitivity. If found, the method rejects the request.

**What happens when a bag is size 0, 101, or text?**

The `Student` setter rejects sizes outside 1-100. Text fails integer parsing first. Both failures become `Error:` output in `Main`, and the next command can still be read.

**Why use an array instead of `ArrayList`?**

The assignment forbids collections such as `ArrayList`. The room receives a capacity, allocates one `Locker[]`, and tracks occupied array slots with `count`.

**Can greedy allocation refuse a student even though rearranging earlier students would let everyone fit?**

No, under these rules. If a full assignment exists, an earlier student assigned a larger locker can be swapped into the smallest fitting locker selected by the algorithm; the student who had that smaller locker can use the larger one. The swap keeps both bags fitting. Applying the same exchange for each arrival shows that the greedy choice preserves any feasible complete assignment.

**Why does `getEmptySpace()` return the full size when a locker is free?**

An empty locker has all of its capacity unused. In the aggregate report, however, free locker capacity is counted under `Free volume`, while `emptyOccupiedVolume` counts only unused space in lockers that have an owner.

**Why does Task 4 continue after S6 is refused?**

The task explicitly requires later steps: S2 and S5 take their bags and S7 and S8 attempt to put theirs. Therefore, one failed assignment is reported without stopping the remaining scenario.

## Suggested live code change

To show the tie rule, temporarily change the initial size list so lockers 1 and 2 have the same capacity, then run a bag that fits both in an empty room. The printed assignment should use locker 1. Restore the required sizes afterward. Another small demonstration is to change `setBagSize` to reject values above 80, then compile and run a 90-liter bag to see validation happen at the model boundary.

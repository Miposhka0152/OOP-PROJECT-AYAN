/** Owns a fixed array of gym lockers and applies the assignment rules. */
public class LockerRoom {
    private final Locker[] lockers;
    private int count;

    public LockerRoom(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("locker room capacity must be positive");
        }
        lockers = new Locker[capacity];
        count = 0;
    }

    public void addLocker(int size) {
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("a locker size must be 1-100");
        }
        if (count == lockers.length) {
            throw new IllegalArgumentException("the locker room is full");
        }
        lockers[count] = new Locker(count + 1, size);
        count++;
    }

    /** Assigns the smallest fitting free locker; number breaks equal-size ties. */
    public Locker put(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("a student is required");
        }
        for (int i = 0; i < count; i++) {
            Student owner = lockers[i].getOwner();
            if (owner != null && owner.getName().equalsIgnoreCase(student.getName())) {
                throw new IllegalArgumentException(student.getName() + " already has a locker");
            }
        }

        Locker best = null;
        for (int i = 0; i < count; i++) {
            Locker candidate = lockers[i];
            if (candidate.isFree() && candidate.getSize() >= student.getBagSize()
                    && (best == null || candidate.getSize() < best.getSize()
                    || (candidate.getSize() == best.getSize()
                    && candidate.getNumber() < best.getNumber()))) {
                best = candidate;
            }
        }
        if (best == null) {
            throw new IllegalArgumentException("no free locker for " + student.getName());
        }
        best.put(student);
        return best;
    }

    /** Finds and releases a student's locker, returning its number. */
    public int take(String name) {
        Locker locker = findLocker(name);
        if (locker == null) {
            throw new IllegalArgumentException(name + " has no locker");
        }
        locker.take();
        return locker.getNumber();
    }

    public Locker findLocker(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        for (int i = 0; i < count; i++) {
            Student owner = lockers[i].getOwner();
            if (owner != null && owner.getName().equalsIgnoreCase(name.trim())) {
                return lockers[i];
            }
        }
        return null;
    }

    public int getCount() {
        return count;
    }

    public Locker[] getLockers() {
        Locker[] copy = new Locker[count];
        for (int i = 0; i < count; i++) {
            copy[i] = lockers[i];
        }
        return copy;
    }

    public String report() {
        StringBuilder result = new StringBuilder();
        int occupiedCount = 0;
        int freeVolume = 0;
        int occupiedVolume = 0;
        int bagVolume = 0;
        int emptyOccupiedVolume = 0;

        for (int i = 0; i < count; i++) {
            Locker locker = lockers[i];
            if (i > 0) result.append(System.lineSeparator());
            result.append("Locker ").append(locker.getNumber()).append(" (")
                    .append(locker.getSize()).append(" l): ");
            if (locker.isFree()) {
                result.append("free");
                freeVolume += locker.getSize();
            } else {
                Student owner = locker.getOwner();
                int empty = locker.getEmptySpace();
                result.append(owner.getName()).append(", bag ").append(owner.getBagSize())
                        .append(" l, empty ").append(empty).append(" l");
                occupiedCount++;
                occupiedVolume += locker.getSize();
                bagVolume += owner.getBagSize();
                emptyOccupiedVolume += empty;
            }
        }
        if (count > 0) result.append(System.lineSeparator());
        result.append("Occupied lockers: ").append(occupiedCount).append(" of ").append(count)
                .append(System.lineSeparator()).append("Free volume: ").append(freeVolume).append(" l")
                .append(System.lineSeparator()).append("Occupied volume: ").append(occupiedVolume)
                .append(" l (bags ").append(bagVolume).append(" l, empty ")
                .append(emptyOccupiedVolume).append(" l)");
        return result.toString();
    }
}

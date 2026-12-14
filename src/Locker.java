/** One numbered locker with a capacity between 1 and 100 liters. */
public class Locker {
    private final int number;
    private final int size;
    private Student owner;

    public Locker(int number, int size) {
        if (number < 1) {
            throw new IllegalArgumentException("a locker number must be positive");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("a locker size must be 1-100");
        }
        this.number = number;
        this.size = size;
    }

    public boolean isFree() {
        return owner == null;
    }

    public void put(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("a student is required");
        }
        if (!isFree()) {
            throw new IllegalArgumentException("the locker is occupied");
        }
        if (student.getBagSize() > size) {
            throw new IllegalArgumentException("the bag does not fit this locker");
        }
        owner = student;
    }

    /** Releases the locker and returns the student who occupied it. */
    public Student take() {
        if (isFree()) {
            throw new IllegalArgumentException("the locker is free");
        }
        Student formerOwner = owner;
        owner = null;
        return formerOwner;
    }

    public int getEmptySpace() {
        return isFree() ? size : size - owner.getBagSize();
    }

    public int getNumber() {
        return number;
    }

    public int getSize() {
        return size;
    }

    public Student getOwner() {
        return owner;
    }
}

import java.util.Scanner;
import java.util.Locale;

/** Console interface: reads commands and delegates locker rules to the model classes. */
public class Main {
    private static final int[] INITIAL_LOCKER_SIZES = {10, 20, 20, 30, 50, 80};

    public static void main(String[] args) {
        LockerRoom room = createStandardRoom();
        System.out.println("Task 1 - initial lockers");
        printLockers(room);
        System.out.println("Commands: put <name> <bagLiters>, take <name>, where <name>, report, task4 <sixDigitBarcode>, exit");

        Scanner scanner = new Scanner(System.in);
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) continue;
            String[] words = line.split("\\s+");
            String command = words[0].toLowerCase(Locale.ROOT);
            try {
                if (command.equals("exit")) {
                    break;
                } else if (command.equals("put")) {
                    putCommand(room, words);
                } else if (command.equals("take")) {
                    takeCommand(room, words);
                } else if (command.equals("where")) {
                    whereCommand(room, words);
                } else if (command.equals("report") || command.equals("status")) {
                    System.out.println(room.report());
                } else if (command.equals("task4")) {
                    requireWordCount(words, 2, "task4 <sixDigitBarcode>");
                    runTask4(words[1]);
                } else {
                    throw new IllegalArgumentException("unknown command: " + words[0]);
                }
            } catch (IllegalArgumentException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    private static LockerRoom createStandardRoom() {
        LockerRoom room = new LockerRoom(INITIAL_LOCKER_SIZES.length);
        for (int size : INITIAL_LOCKER_SIZES) {
            room.addLocker(size);
        }
        return room;
    }

    private static void putCommand(LockerRoom room, String[] words) {
        requireWordCount(words, 3, "put <name> <bagLiters>");
        int bagSize = parseInteger(words[2], "bag size");
        Student student = new Student(words[1], bagSize);
        Locker locker = room.put(student);
        System.out.println(student.getName() + " -> locker " + locker.getNumber()
                + " (" + locker.getSize() + " l)");
    }

    private static void takeCommand(LockerRoom room, String[] words) {
        requireWordCount(words, 2, "take <name>");
        int lockerNumber = room.take(words[1]);
        System.out.println(words[1] + " took the bag from locker " + lockerNumber);
    }

    private static void whereCommand(LockerRoom room, String[] words) {
        requireWordCount(words, 2, "where <name>");
        Locker locker = room.findLocker(words[1]);
        if (locker == null) {
            throw new IllegalArgumentException(words[1] + " has no locker");
        }
        System.out.println(words[1] + ": locker " + locker.getNumber());
    }

    private static void requireWordCount(String[] words, int expected, String usage) {
        if (words.length != expected) {
            throw new IllegalArgumentException("usage: " + usage);
        }
    }

    private static int parseInteger(String value, String label) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(label + " must be an integer");
        }
    }

    private static void printLockers(LockerRoom room) {
        for (Locker locker : room.getLockers()) {
            System.out.println("Locker " + locker.getNumber() + " (" + locker.getSize() + " l): free");
        }
    }

    /** Runs Task 4 in a separate fresh room so interactive commands cannot affect it. */
    private static void runTask4(String barcode) {
        if (barcode.length() != 6 || !barcode.matches("[0-9]{6}")) {
            throw new IllegalArgumentException("barcode must contain exactly six digits");
        }
        LockerRoom room = createStandardRoom();
        for (int i = 0; i < barcode.length(); i++) {
            int bagSize = (Character.digit(barcode.charAt(i), 10) + 1) * 5;
            Student student = new Student("S" + (i + 1), bagSize);
            try {
                Locker locker = room.put(student);
                System.out.println(student.getName() + " -> locker " + locker.getNumber()
                        + " (" + locker.getSize() + " l)");
            } catch (IllegalArgumentException exception) {
                // Task 4 deliberately continues after an unassigned student.
                System.out.println("Error: " + exception.getMessage());
            }
        }
        task4Take(room, "S2");
        task4Take(room, "S5");
        task4Put(room, new Student("S7", 40));
        task4Put(room, new Student("S8", 15));
        System.out.println("Task 4 - barcode " + barcode);
        System.out.println(room.report());
    }

    private static void task4Take(LockerRoom room, String name) {
        try {
            int number = room.take(name);
            System.out.println(name + " took the bag from locker " + number);
        } catch (IllegalArgumentException exception) {
            System.out.println("Error: " + exception.getMessage());
        }
    }

    private static void task4Put(LockerRoom room, Student student) {
        try {
            Locker locker = room.put(student);
            System.out.println(student.getName() + " -> locker " + locker.getNumber()
                    + " (" + locker.getSize() + " l)");
        } catch (IllegalArgumentException exception) {
            System.out.println("Error: " + exception.getMessage());
        }
    }
}

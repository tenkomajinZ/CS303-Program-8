import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Scanner;

public class Functions {

    //PRE: args is non-null; defaults are tv.csv and report.txt
    //POST: runs the menu; reports file errors and closes open resources
    public static void runProgram(String[] args) {
        String inputFile = args.length > 0 ? args[0] : "tv.csv";
        String reportFile = args.length > 1 ? args[1] : "report.txt";
        MyMap<Integer, MyLinkedList<String>> shows = new MyHashMap<>();

        try {
            // Read first so a missing input file does not erase an old report.
            loadData(shows, inputFile);
            if (new File(inputFile).getCanonicalFile().equals(
                    new File(reportFile).getCanonicalFile())) {
                throw new IOException("The input and report must be different files.");
            }

            try (Scanner keyboard = new Scanner(System.in);
                 PrintWriter report = new PrintWriter(reportFile, "UTF-8")) {
                report.println("CS303 - PROGRAM 8: TV SHOW REPORT");
                report.println("Durations are listed in years.");
                saveReport(report);
                System.out.println("Loaded " + shows.size() + " durations from " + inputFile + ".");

                boolean done = false;
                while (!done) {
                    printMenu();
                    if (!keyboard.hasNextLine()) break;
                    String choice = keyboard.nextLine().trim().toUpperCase(java.util.Locale.ROOT);
                    switch (choice) {
                        case "A":
                            addShow(shows, keyboard, report);
                            break;
                        case "D":
                            deleteShow(shows, keyboard, report);
                            break;
                        case "K":
                            printKeys(shows, report);
                            break;
                        case "P":
                            printMap(shows, report);
                            break;
                        case "S":
                            printDuration(shows, keyboard, report);
                            break;
                        case "Q":
                            done = true;
                            break;
                        default:
                            System.out.println("Invalid choice. Enter A, D, K, P, S or Q.");
                    }
                }
                saveReport(report);
                System.out.println("Q: Program ended. Report saved to " + reportFile + ".");
            }
        }
        catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }

    //PRE: shows is non-null and filename identifies a readable CSV file
    //POST: loads unique shows by nonnegative duration; reports invalid rows
    public static void loadData(MyMap<Integer, MyLinkedList<String>> shows,
                                String filename) throws IOException {
        try (Scanner input = new Scanner(new File(filename), "UTF-8")) {
            int lineNumber = 0;
            while (input.hasNextLine()) {
                String line = input.nextLine();
                lineNumber++;
                if (line.trim().isEmpty()) continue;
                try {
                    MyLinkedList<String> fields = splitCsvLine(line);
                    if (fields.size() != 4)
                        throw new IllegalArgumentException("Expected four CSV fields.");
                    int duration = Integer.parseInt(fields.get(0).trim());
                    String name = fields.get(1);
                    addToMap(shows, duration, name);
                }
                catch (IllegalArgumentException e) {
                    System.out.println("Skipped line " + lineNumber + ": " + e.getMessage());
                }
            }
            if (input.ioException() != null) throw input.ioException();
        }
    }

    //PRE: line contains one complete CSV record
    //POST: returns fields with CSV quotes decoded; rejects unfinished quotes
    public static MyLinkedList<String> splitCsvLine(String line) {
        MyLinkedList<String> fields = new MyLinkedList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        boolean closedQuote = false;

        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);
            if (inQuotes) {
                if (current == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    }
                    else {
                        inQuotes = false;
                        closedQuote = true;
                    }
                }
                else field.append(current);
            }
            else if (current == ',') {
                fields.add(field.toString());
                field.setLength(0);
                closedQuote = false;
            }
            else if (current == '"' && field.length() == 0 && !closedQuote) {
                inQuotes = true;
            }
            else if (closedQuote || current == '"') {
                throw new IllegalArgumentException("Invalid CSV quotes.");
            }
            else field.append(current);
        }
        if (inQuotes) throw new IllegalArgumentException("Unfinished CSV quotes.");
        fields.add(field.toString());
        return fields;
    }

    //PRE: shows is non-null; duration is nonnegative and name is not blank
    //POST: adds the exact name once per duration; returns false for a duplicate
    public static boolean addToMap(MyMap<Integer, MyLinkedList<String>> shows,
                                    int duration, String name) {
        if (duration < 0) throw new IllegalArgumentException("Duration cannot be negative.");
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Show name cannot be blank.");

        MyLinkedList<String> names = shows.get(duration);
        if (names == null) {
            names = new MyLinkedList<>();
            shows.put(duration, names);
        }
        if (names.contains(name)) return false;
        names.add(name);
        return true;
    }

    //PRE: none
    //POST: displays the available choices and prompts for one choice
    public static void printMenu() {
        System.out.println("\nA - Add a show      D - Delete a show");
        System.out.println("K - List keys       P - Print the map");
        System.out.println("S - Shows by duration   Q - Quit");
        System.out.print("Enter choice: ");
    }

    //PRE: keyboard is an open Scanner
    //POST: returns a nonnegative integer after retrying invalid input, or null at EOF
    public static Integer readDuration(Scanner keyboard) {
        while (true) {
            System.out.print("Enter the duration in years: ");
            if (!keyboard.hasNextLine()) return null;
            String entry = keyboard.nextLine().trim();
            try {
                int duration = Integer.parseInt(entry);
                if (duration >= 0) return duration;
                System.out.println("Invalid duration. Enter zero or a positive whole number.");
            }
            catch (NumberFormatException e) {
                System.out.println("Invalid duration. Enter a whole number from 0 to 2147483647.");
            }
        }
    }

    //PRE: map, keyboard and report are open/non-null
    //POST: adds one unique show and logs success; leaves duplicates unchanged
    public static void addShow(MyMap<Integer, MyLinkedList<String>> shows,
                               Scanner keyboard, PrintWriter report) throws IOException {
        Integer duration = readDuration(keyboard);
        if (duration == null) return;
        String name;
        do {
            System.out.print("Enter the name of the show: ");
            if (!keyboard.hasNextLine()) return;
            name = keyboard.nextLine(); // Keep the name exactly as entered.
            if (name.trim().isEmpty()) System.out.println("Show name cannot be blank.");
        } while (name.trim().isEmpty());

        if (addToMap(shows, duration, name)) {
            String message = "A: This new show was added to the map: " + name
                           + " with the duration of " + duration + " years.";
            report.println(message);
            saveReport(report);
            System.out.println(message);
        }
        else {
            System.out.println("The show " + name + " already exists for the duration: " + duration);
        }
    }

    //PRE: shows is non-null and name is the exact show name to remove
    //POST: removes all occurrences of this name and empty keys; returns if found
    public static boolean removeShow(MyMap<Integer, MyLinkedList<String>> shows, String name) {
        boolean removed = false;
        // keySet is a snapshot, so removing a key will not disturb this loop.
        for (Integer duration : shows.keySet()) {
            MyLinkedList<String> names = shows.get(duration);
            if (names.remove(name)) {
                removed = true;
                if (names.isEmpty()) shows.remove(duration);
            }
        }
        return removed;
    }

    //PRE: map, keyboard and report are open/non-null
    //POST: reports a missing show or deletes it and logs the successful action
    public static void deleteShow(MyMap<Integer, MyLinkedList<String>> shows,
                                  Scanner keyboard, PrintWriter report) throws IOException {
        System.out.print("Enter the show name to delete: ");
        if (!keyboard.hasNextLine()) return;
        String name = keyboard.nextLine();
        if (!removeShow(shows, name)) {
            System.out.println("D: Unable to delete " + name + ". Item is not in the map.");
            return;
        }
        String message = "D: Deleted item " + name + " from the map.";
        report.println(message);
        saveReport(report);
        System.out.println(message);
    }

    //PRE: shows is non-null
    //POST: returns the current duration keys in increasing order
    public static Integer[] sortedKeys(MyMap<Integer, MyLinkedList<String>> shows) {
        Integer[] keys = shows.keySet().toArray(new Integer[0]);
        Arrays.sort(keys);
        return keys;
    }

    //PRE: shows is non-null and report is open
    //POST: writes every current key to the report and confirms on the terminal
    public static void printKeys(MyMap<Integer, MyLinkedList<String>> shows,
                                 PrintWriter report) throws IOException {
        report.println("\nK: DURATION KEYS");
        for (Integer duration : sortedKeys(shows)) report.println(duration);
        if (shows.isEmpty()) report.println("The map is empty.");
        saveReport(report);
        System.out.println("K: Key listing was printed to the report file.");
    }

    //PRE: shows is non-null and report is open
    //POST: writes all durations and show names to the report and confirms success
    public static void printMap(MyMap<Integer, MyLinkedList<String>> shows,
                                PrintWriter report) throws IOException {
        report.println("\nP: COMPLETE TV SHOW MAP");
        for (Integer duration : sortedKeys(shows)) {
            report.println("Duration: " + duration + " years");
            for (String name : shows.get(duration)) report.println("    " + name);
        }
        if (shows.isEmpty()) report.println("The map is empty.");
        saveReport(report);
        System.out.println("P: Map listing was printed to the report file.");
    }

    //PRE: map, keyboard and report are open/non-null
    //POST: reports a missing duration or writes exactly its current shows to the report
    public static void printDuration(MyMap<Integer, MyLinkedList<String>> shows,
                                     Scanner keyboard, PrintWriter report) throws IOException {
        Integer duration = readDuration(keyboard);
        if (duration == null) return;
        if (!shows.containsKey(duration)) {
            System.out.println("S: This duration " + duration + " is not in the map.");
            return;
        }
        report.println("\nS: SHOWS WITH DURATION " + duration + " YEARS");
        for (String name : shows.get(duration)) report.println("    " + name);
        saveReport(report);
        System.out.println("S: Shows with the duration of " + duration
                           + " years were written to the report file.");
    }

    //PRE: report is an open PrintWriter
    //POST: flushes output; throws IOException if the report could not be written
    public static void saveReport(PrintWriter report) throws IOException {
        report.flush();
        if (report.checkError()) throw new IOException("Unable to write the report file.");
    }
}

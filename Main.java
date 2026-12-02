package app;

import exception.DuplicateRecordException;
import model.ItemRecord;
import repository.LoadResult;
import repository.TextFileRecordRepository;
import service.RecordManager;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    private static final Scanner input = new Scanner(System.in);
    private static final RecordManager manager = new RecordManager();
    private static TextFileRecordRepository repository;
    private static boolean unsavedChanges = false;

    public static void main(String[] args) {
        // Default location is data/records.txt. A different path can be given
        // as the first program argument (used for testing).
        Path file = (args.length > 0) ? Path.of(args[0]) : Path.of("data", "records.txt");
        repository = new TextFileRecordRepository(file);

        System.out.println("Data file: " + file.toAbsolutePath().normalize());
        loadAtStartup();

        boolean running = true;
        while (running) {
            System.out.println("\n=== Exception-Safe Record Entry ===");
            System.out.println("1. Add Record");
            System.out.println("2. View Records");
            System.out.println("3. Save Records");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");

            if (!input.hasNextLine()) {
                break;
            }
            String choice = input.nextLine().trim();

            switch (choice) {
                case "1":
                    addRecord();
                    break;
                case "2":
                    displayRecords();
                    break;
                case "3":
                    saveRecords();
                    break;
                case "4":
                    running = !confirmExit();
                    break;
                default:
                    System.out.println("Invalid choice. Enter 1, 2, 3, or 4.");
            }
        }
        input.close();
    }

    private static void loadAtStartup() {
        try {
            LoadResult result = repository.loadAll();
            if (!result.isFileFound()) {
                System.out.println("Data file not found. Starting with an empty collection.");
                return;
            }
            for (ItemRecord record : result.getRecords()) {
                try {
                    manager.addRecord(record);
                } catch (DuplicateRecordException e) {
                    result.getProblems().add("duplicate identifier " + record.getRecordId() + ".");
                }
            }
            System.out.println("Loaded " + manager.size() + " record(s) from the data file.");
            if (result.getBlankLines() > 0) {
                System.out.println("Blank lines ignored: " + result.getBlankLines());
            }
            if (!result.getProblems().isEmpty()) {
                System.out.println("WARNING: " + result.getProblems().size()
                        + " line(s) were skipped:");
                for (String problem : result.getProblems()) {
                    System.out.println("  " + problem);
                }
                System.out.println("Saving will rewrite the file with valid records only. "
                        + "The previous file is kept as a .bak backup.");
            }
        } catch (IOException e) {
            System.out.println("Unable to read the data file: " + e.getMessage());
            System.out.println("Starting with an empty collection.");
        }
    }

    private static boolean saveRecords() {
        try {
            repository.saveAll(manager.getAllRecords());
            System.out.println("Saved " + manager.size() + " record(s) to "
                    + repository.getFile().toAbsolutePath().normalize());
            unsavedChanges = false;
            return true;
        } catch (IOException e) {
            // Success is reported ONLY after the write completes.
            System.out.println("Unable to save records: " + e.getClass().getSimpleName()
                    + " - " + e.getMessage());
            System.out.println("Your records are still in memory and have NOT been saved.");
            return false;
        }
    }

    private static boolean confirmExit() {
        if (unsavedChanges) {
            System.out.print("You have unsaved changes. Save before exit? (Y/N): ");
            String answer = input.hasNextLine() ? input.nextLine().trim() : "N";
            if (answer.equalsIgnoreCase("Y") && !saveRecords()) {
                System.out.println("Exit cancelled so that your records are not lost.");
                return false;
            }
        }
        System.out.println("Program closed safely.");
        return true;
    }

    private static void addRecord() {
        boolean tryAgain = true;

        while (tryAgain) {
            System.out.print("Enter Record ID: ");
            String id = input.nextLine();
            System.out.print("Enter Name: ");
            String name = input.nextLine();
            System.out.print("Enter Quantity: ");
            String quantityText = input.nextLine();

            try {
                int quantity = Integer.parseInt(quantityText.trim());
                ItemRecord record = new ItemRecord(id, name, quantity);
                manager.addRecord(record);
                unsavedChanges = true;

                System.out.println("Record added successfully.");
                System.out.println("Added: " + record);
                tryAgain = false;

            } catch (NumberFormatException e) {
                System.out.println("Unable to add record: quantity must be a whole "
                        + "number such as 5. You entered " + quantityText.trim() + ".");
                tryAgain = askTryAgain();
            } catch (DuplicateRecordException e) {
                System.out.println("Unable to add record: " + e.getMessage());
                tryAgain = askTryAgain();
            } catch (IllegalArgumentException e) {
                System.out.println("Unable to add record: " + e.getMessage());
                tryAgain = askTryAgain();
            }
        }
    }

    private static boolean askTryAgain() {
        System.out.println("The application remains ready for the next operation.");
        System.out.print("Try again? (Y/N): ");
        String answer = input.hasNextLine() ? input.nextLine().trim() : "N";
        return answer.equalsIgnoreCase("Y");
    }

    private static void displayRecords() {
        ArrayList<ItemRecord> all = manager.getAllRecords();
        if (all.isEmpty()) {
            System.out.println("No records stored yet.");
            return;
        }
        System.out.println("--- Accepted Records ---");
        for (ItemRecord r : all) {
            System.out.println("ID: " + r.getRecordId() + " | Name: " + r.getName()
                    + " | Quantity: " + r.getQuantity());
        }
        System.out.println("Total records: " + all.size());
    }
}

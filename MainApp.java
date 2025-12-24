import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class MainApp {
    private static final ExpenseManager manager = new ExpenseManager("expenses.txt");
    private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE; // YYYY-MM-DD

    public static void main(String[] args) {
        while (true) {
            printMenu();
            int choice = -1;
            try {
                choice = scanner.nextInt();
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine(); // Consume invalid input
                continue;
            }
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    addExpense();
                    break;
                case 2:
                    viewExpenses();
                    break;
                case 3:
                    editExpense();
                    break;
                case 4:
                    deleteExpense();
                    break;
                case 5:
                    generateMonthlyReport();
                    break;
                case 6:
                    generateYearlyReport();
                    break;
                case 0:
                    System.out.println("Exiting application. Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n--- Personal Expense Manager ---");
        System.out.println("1. Add Expense");
        System.out.println("2. View All Expenses");
        System.out.println("3. Edit Expense");
        System.out.println("4. Delete Expense");
        System.out.println("5. Generate Monthly Report");
        System.out.println("6. Generate Yearly Report");
        System.out.println("0. Exit");
        System.out.print("Enter your choice: ");
    }

    private static void addExpense() {
        System.out.println("\n--- Add New Expense ---");
        LocalDate date = getDateInput("Enter date (YYYY-MM-DD): ");
        System.out.print("Enter description: ");
        String description = scanner.nextLine();
        double amount = getDoubleInput("Enter amount: ");
        String category = getCategoryInput();

        Expense expense = new Expense(date, description, amount, category);
        manager.addExpense(expense);
        System.out.println("Expense added successfully!");
    }

    private static void viewExpenses() {
        System.out.println("\n--- All Expenses ---");
        List<Expense> expenses = manager.getAllExpenses();
        if (expenses.isEmpty()) {
            System.out.println("No expenses recorded yet.");
            return;
        }
        for (int i = 0; i < expenses.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, expenses.get(i));
        }
    }

    private static void editExpense() {
        System.out.println("\n--- Edit Expense ---");
        viewExpenses();
        if (manager.getAllExpenses().isEmpty()) return;

        System.out.print("Enter the full ID of the expense to edit: ");
        String id = scanner.nextLine();

        Optional<Expense> expenseOpt = manager.findExpenseById(id);
        if (expenseOpt.isEmpty()) {
            System.out.println("Expense with ID " + id + " not found.");
            return;
        }

        Expense currentExpense = expenseOpt.get();
        System.out.println("Editing: " + currentExpense);

        LocalDate newDate = getDateInput("Enter new date (YYYY-MM-DD) (current: " + currentExpense.getDate().format(DATE_FORMATTER) + ", press Enter to keep): ", true, currentExpense.getDate());
        System.out.print("Enter new description (current: " + currentExpense.getDescription() + ", press Enter to keep): ");
        String newDescription = scanner.nextLine();
        if (newDescription.isEmpty()) newDescription = currentExpense.getDescription();

        double newAmount = getDoubleInput("Enter new amount (current: " + currentExpense.getAmount() + ", press Enter or non-number to keep): ", true, currentExpense.getAmount());
        String newCategory = getCategoryInput("Enter new category (current: " + currentExpense.getCategory() + ", press Enter to keep): ", true, currentExpense.getCategory());


        if (manager.editExpense(id, newDate, newDescription, newAmount, newCategory)) {
            System.out.println("Expense updated successfully!");
        } else {
            System.out.println("Failed to update expense."); // Should not happen if ID was found
        }
    }

    private static void deleteExpense() {
        System.out.println("\n--- Delete Expense ---");
        viewExpenses();
        if (manager.getAllExpenses().isEmpty()) return;

        System.out.print("Enter the full ID of the expense to delete: ");
        String id = scanner.nextLine();

        if (manager.deleteExpense(id)) {
            System.out.println("Expense deleted successfully!");
        } else {
            System.out.println("Expense with ID " + id + " not found or could not be deleted.");
        }
    }

    private static void generateMonthlyReport() {
        System.out.println("\n--- Generate Monthly Report ---");
        int year = getIntInput("Enter year (e.g., 2023): ");
        int month = getIntInput("Enter month (1-12): ", 1, 12);
        manager.generateMonthlyReport(year, month);
    }

    private static void generateYearlyReport() {
        System.out.println("\n--- Generate Yearly Report ---");
        int year = getIntInput("Enter year (e.g., 2023): ");
        manager.generateYearlyReport(year);
    }

    // --- Input Helper Methods ---
    private static LocalDate getDateInput(String prompt) {
        return getDateInput(prompt, false, null);
    }
    
    private static LocalDate getDateInput(String prompt, boolean allowEmpty, LocalDate defaultValue) {
        LocalDate date = null;
        while (date == null) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            if (allowEmpty && input.isEmpty()) return defaultValue;
            try {
                date = LocalDate.parse(input, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please use YYYY-MM-DD.");
            }
        }
        return date;
    }

    private static double getDoubleInput(String prompt) {
       return getDoubleInput(prompt, false, 0.0);
    }
    
    private static double getDoubleInput(String prompt, boolean allowEmpty, double defaultValue) {
        double amount = -1;
        while (amount < 0) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            if (allowEmpty && input.isEmpty()) return defaultValue;
            try {
                amount = Double.parseDouble(input);
                if (amount < 0) {
                    System.out.println("Amount cannot be negative.");
                }
            } catch (NumberFormatException e) {
                if (allowEmpty && defaultValue != 0.0) return defaultValue; // If allowing empty and a default is set, use it on format error too
                System.out.println("Invalid amount. Please enter a number.");
            }
        }
        return amount;
    }

    private static String getCategoryInput() {
        return getCategoryInput("Choose category (Food, Transport, Entertainment, Utilities, Other): ", false, null);
    }

    private static String getCategoryInput(String prompt, boolean allowEmpty, String defaultValue) {
        System.out.print(prompt);
        // You can extend this with a list of predefined categories
        // For now, free text input
        String category = scanner.nextLine();
        if (allowEmpty && category.isEmpty()) return defaultValue;
        if (category.trim().isEmpty()){
            System.out.println("Category cannot be empty. Defaulting to 'Other'.");
            return "Other";
        }
        return category;
    }

    private static int getIntInput(String prompt) {
        int value = -1;
        boolean validInput = false;
        while(!validInput) {
            System.out.print(prompt);
            try {
                value = scanner.nextInt();
                validInput = true;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            } finally {
                 scanner.nextLine(); // Consume newline
            }
        }
        return value;
    }
    
    private static int getIntInput(String prompt, int min, int max) {
        int value = -1;
        boolean validInput = false;
        while(!validInput) {
            System.out.print(prompt);
            try {
                value = scanner.nextInt();
                if (value >= min && value <= max) {
                    validInput = true;
                } else {
                    System.out.printf("Please enter a number between %d and %d.%n", min, max);
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            } finally {
                 scanner.nextLine(); // Consume newline
            }
        }
        return value;
    }
}
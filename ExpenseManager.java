import java.io.*;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter; // Import DateTimeFormatter
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class ExpenseManager {
    private List<Expense> expenses;
    private final String dataFileName;
    private static final DateTimeFormatter REPORT_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");


    public ExpenseManager(String dataFileName) {
        this.dataFileName = dataFileName;
        this.expenses = new ArrayList<>();
        loadExpenses();
    }

    public void addExpense(Expense expense) {
        expenses.add(expense);
        saveExpenses();
    }

    public List<Expense> getAllExpenses() {
        return new ArrayList<>(expenses);
    }

    public Optional<Expense> findExpenseById(String id) {
        return expenses.stream()
                .filter(e -> e.getId().equals(id))
                .findFirst();
    }

    public boolean editExpense(String id, LocalDate newDate, String newDescription, double newAmount, String newCategory) {
        Optional<Expense> expenseOpt = findExpenseById(id);
        if (expenseOpt.isPresent()) {
            Expense expense = expenseOpt.get();
            expense.setDate(newDate);
            expense.setDescription(newDescription);
            expense.setAmount(newAmount);
            expense.setCategory(newCategory);
            saveExpenses();
            return true;
        }
        return false;
    }

    public boolean deleteExpense(String id) {
        boolean removed = expenses.removeIf(e -> e.getId().equals(id));
        if (removed) {
            saveExpenses();
        }
        return removed;
    }

    private void loadExpenses() {
        File file = new File(dataFileName);
        if (!file.exists()) {
            System.out.println("Data file (" + dataFileName + ") not found. A new one will be created upon saving.");
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(dataFileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Expense expense = Expense.fromFileString(line);
                if (expense != null) {
                    expenses.add(expense);
                }
            }
            System.out.println("Expenses loaded successfully from " + dataFileName);
        } catch (IOException e) {
            System.err.println("Error loading expenses: " + e.getMessage());
        }
    }

    private void saveExpenses() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(dataFileName))) {
            for (Expense expense : expenses) {
                writer.println(expense.toFileString());
            }
       
        } catch (IOException e) {
            System.err.println("Error saving expenses: " + e.getMessage());
        }
    }

    public void generateMonthlyReport(int year, int month) {
        String reportFileName = String.format("report_%d_%02d.txt", year, month);
        List<Expense> monthlyExpenses = expenses.stream()
                .filter(e -> e.getDate().getYear() == year && e.getDate().getMonthValue() == month)
                .sorted((e1, e2) -> e1.getDate().compareTo(e2.getDate())) 
                .collect(Collectors.toList());

        if (monthlyExpenses.isEmpty()) {
            System.out.println("No expenses found for " + Month.of(month) + " " + year + ". Report not generated.");
           try (PrintWriter writer = new PrintWriter(new FileWriter(reportFileName))) {
                writer.println("Monthly Expense Report for " + Month.of(month) + " " + year);
                writer.println("--------------------------------------------------");
                writer.println("No expenses recorded for this period.");
            } catch (IOException e) {
                 System.err.println("Error writing empty monthly report: " + e.getMessage());
            }
            return;
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(reportFileName))) {
            writer.println("Monthly Expense Report for " + Month.of(month) + " " + year);
            writer.println("--------------------------------------------------");

           writer.println("\nDetailed Expenses:");
            writer.println(String.format("%-12s | %-30s | %-15s | %s", "Date", "Description", "Category", "Amount"));
            writer.println("-----------------------------------------------------------------------------");
            for (Expense expense : monthlyExpenses) {
                writer.printf("%-12s | %-30.30s | %-15.15s | $%.2f%n",
                        expense.getDate().format(REPORT_DATE_FORMATTER),
                        expense.getDescription(),
                        expense.getCategory(),
                        expense.getAmount());
            }
            writer.println("-----------------------------------------------------------------------------");


           writer.println("\nSummary by Category:");
            Map<String, Double> expensesByCategory = monthlyExpenses.stream()
                    .collect(Collectors.groupingBy(Expense::getCategory,
                            Collectors.summingDouble(Expense::getAmount)));

            double totalExpenses = 0;
            for (Map.Entry<String, Double> entry : expensesByCategory.entrySet()) {
                writer.printf("%-20s: $%.2f%n", entry.getKey(), entry.getValue());
                totalExpenses += entry.getValue();  }

            writer.println("--------------------------------------------------");
            writer.printf("Total Expenses for %s %d: $%.2f%n", Month.of(month), year, totalExpenses);
            System.out.println("Monthly report generated: " + reportFileName);

        } catch (IOException e) {
            System.err.println("Error generating monthly report: " + e.getMessage());
        }
    }

    public void generateYearlyReport(int year) {
        String reportFileName = String.format("report_%d.txt", year);
        List<Expense> yearlyExpenses = expenses.stream()
                .filter(e -> e.getDate().getYear() == year)
                .sorted((e1, e2) -> e1.getDate().compareTo(e2.getDate())) // Sort by date
                .collect(Collectors.toList());

        if (yearlyExpenses.isEmpty()) {
            System.out.println("No expenses found for year " + year + ". Report not generated.");
            try (PrintWriter writer = new PrintWriter(new FileWriter(reportFileName))) {
                writer.println("Yearly Expense Report for " + year);
                writer.println("--------------------------------------------------");
                writer.println("No expenses recorded for this period.");
            } catch (IOException e) {
                 System.err.println("Error writing empty yearly report: " + e.getMessage());
            }
            return;
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(reportFileName))) {
            writer.println("Yearly Expense Report for " + year);
            writer.println("--------------------------------------------------");

            writer.println("\nDetailed Expenses for the Year:");
            writer.println(String.format("%-12s | %-30s | %-15s | %s", "Date", "Description", "Category", "Amount"));
            writer.println("-----------------------------------------------------------------------------");
            for (Expense expense : yearlyExpenses) {
                writer.printf("%-12s | %-30.30s | %-15.15s | $%.2f%n",
                        expense.getDate().format(REPORT_DATE_FORMATTER),
                        expense.getDescription(),
                        expense.getCategory(),
                        expense.getAmount());
            }
            writer.println("-----------------------------------------------------------------------------");

            writer.println("\nSummary by Category for the Year:");
            Map<String, Double> expensesByCategory = yearlyExpenses.stream()
                    .collect(Collectors.groupingBy(Expense::getCategory,
                            Collectors.summingDouble(Expense::getAmount)));

            double totalYearlyExpenses = 0; 
              for (Map.Entry<String, Double> entry : expensesByCategory.entrySet()) {
                writer.printf("%-20s: $%.2f%n", entry.getKey(), entry.getValue());
                totalYearlyExpenses += entry.getValue();
            }
            
            writer.println("--------------------------------------------------");
            
            writer.println("\nMonthly Breakdown for " + year + ":");
             Map<Month, Double> expensesByMonth = yearlyExpenses.stream()
                .collect(Collectors.groupingBy(e -> e.getDate().getMonth(),
                         Collectors.summingDouble(Expense::getAmount)));
            
            expensesByMonth.entrySet().stream()
                .sorted(Map.Entry.comparingByKey()) // Sort months
                .forEach(entry -> writer.printf("%-15s: $%.2f%n", entry.getKey().toString(), entry.getValue()));


            writer.println("--------------------------------------------------");
            writer.printf("Total Expenses for %d: $%.2f%n", year, totalYearlyExpenses);
            System.out.println("Yearly report generated: " + reportFileName);

        } catch (IOException e) {
            System.err.println("Error generating yearly report: " + e.getMessage());
        }
    }
}
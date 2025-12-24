import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.UUID;

public class Expense {
    private String id;
    private LocalDate date;
    private String description;
    private double amount;
    private String category;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE; // YYYY-MM-DD

    public Expense(LocalDate date, String description, double amount, String category) {
        this.id = UUID.randomUUID().toString(); 
        this.date = date;
        this.description = description;
        this.amount = amount;
        this.category = category;
    }

    public Expense(String id, LocalDate date, String description, double amount, String category) {
        this.id = id;
        this.date = date;
        this.description = description;
        this.amount = amount;
        this.category = category;
    }

    public String getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    public double getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String toFileString() {
        return String.join(",",
                id,
                date.format(DATE_FORMATTER),
                description.replace(",", ";"),
                String.valueOf(amount),
                category.replace(",", ";")
        );
    }

    public static Expense fromFileString(String fileString) {
        String[] parts = fileString.split(",");
        if (parts.length == 5) {
            try {
                String id = parts[0];
                LocalDate date = LocalDate.parse(parts[1], DATE_FORMATTER);
                String description = parts[2].replace(";", ",");
                double amount = Double.parseDouble(parts[3]);
                String category = parts[4].replace(";", ",");
                return new Expense(id, date, description, amount, category);
            } catch (Exception e) {
                System.err.println("Error parsing expense from string: " + fileString + " - " + e.getMessage());
                return null;
            }
        }
        System.err.println("Invalid expense string format: " + fileString);
        return null;
    }

    @Override
    public String toString() {
        return String.format("ID: %s, Date: %s, Desc: %s, Amount: %.2f, Category: %s",
                id.substring(0, 8) + "...", 
                date.format(DATE_FORMATTER),
                description,
                amount,
                category);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Expense expense = (Expense) o;
        return Objects.equals(id, expense.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
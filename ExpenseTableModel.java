import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ExpenseTableModel extends AbstractTableModel {
    private final List<Expense> expenses;
    private final String[] columnNames = {"ID (Short)", "Date", "Description", "Amount", "Category"};
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    public ExpenseTableModel() {
        this.expenses = new ArrayList<>();
    }

    public void setExpenses(List<Expense> expenses) {
        this.expenses.clear();
        this.expenses.addAll(expenses);
        fireTableDataChanged(); 
    }

    public void addExpense(Expense expense) {
        this.expenses.add(expense);
        fireTableRowsInserted(this.expenses.size() - 1, this.expenses.size() - 1);
    }

    public void updateExpense(Expense updatedExpense, int rowIndex) {
        if (rowIndex >= 0 && rowIndex < expenses.size()) {
           
            fireTableRowsUpdated(rowIndex, rowIndex);
        }
    }

    public void removeExpense(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < expenses.size()) {
            expenses.remove(rowIndex);
            fireTableRowsDeleted(rowIndex, rowIndex);
        }
    }
    
    public Expense getExpenseAt(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < expenses.size()) {
            return expenses.get(rowIndex);
        }
        return null;
    }

    @Override
    public int getRowCount() {
        return expenses.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Expense expense = expenses.get(rowIndex);
        switch (columnIndex) {
            case 0: return expense.getId().substring(0, Math.min(expense.getId().length(), 8)); // Short ID
            case 1: return expense.getDate().format(DATE_FORMATTER);
            case 2: return expense.getDescription();
            case 3: return expense.getAmount();
            case 4: return expense.getCategory();
            default: return null;
        }
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (columnIndex == 3) { 
            return Double.class;
        }
        return String.class;
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }
}
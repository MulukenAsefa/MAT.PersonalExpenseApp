import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.DateFormatter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class ExpenseAppGUI extends JFrame {

    private final ExpenseManager manager;
    private final ExpenseTableModel tableModel;
    private JTable expenseTable;

    private JTextField dateField;
    private JTextField descriptionField;
    private JTextField amountField;
    private JComboBox<String> categoryComboBox;

    private final String[] CATEGORIES = {"Food", "Transport", "Entertainment", "Utilities", "Shopping", "Health", "Other"};
    private static final DateTimeFormatter APP_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");


    public ExpenseAppGUI() {
        manager = new ExpenseManager("expenses.txt");
        tableModel = new ExpenseTableModel();

        setTitle("Personal Expense Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null); 
        initComponents();
        loadExpensesToTable();
    }

    private void initComponents() {
       
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add/Edit Expense"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(new JLabel("Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        dateField = new JTextField(10);
        dateField.setText(LocalDate.now().format(APP_DATE_FORMATTER));
        inputPanel.add(dateField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        descriptionField = new JTextField(20);
        inputPanel.add(descriptionField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        inputPanel.add(new JLabel("Amount:"), gbc);
        gbc.gridx = 1;
        amountField = new JTextField(10);
        inputPanel.add(amountField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        inputPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1;
        categoryComboBox = new JComboBox<>(CATEGORIES);
        inputPanel.add(categoryComboBox, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        JButton addButton = new JButton("Add Expense");
        addButton.addActionListener(e -> addExpenseAction());
        inputPanel.add(addButton, gbc);
        
        gbc.gridy = 5;
        JButton clearButton = new JButton("Clear Fields");
        clearButton.addActionListener(e -> clearInputFields());
        inputPanel.add(clearButton, gbc);


      
        expenseTable = new JTable(tableModel);
        expenseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        expenseTable.setAutoCreateRowSorter(true);
        JScrollPane scrollPane = new JScrollPane(expenseTable);

       
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton editButton = new JButton("Edit Selected");
        editButton.addActionListener(e -> editExpenseAction());
        buttonPanel.add(editButton);

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> deleteExpenseAction());
        buttonPanel.add(deleteButton);

        JButton monthlyReportButton = new JButton("Monthly Report");
        monthlyReportButton.addActionListener(e -> generateMonthlyReportAction());
        buttonPanel.add(monthlyReportButton);

        JButton yearlyReportButton = new JButton("Yearly Report");
        yearlyReportButton.addActionListener(e -> generateYearlyReportAction());
        buttonPanel.add(yearlyReportButton);

      
        mainPanel.add(inputPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadExpensesToTable() {
        tableModel.setExpenses(manager.getAllExpenses());
    }
    
    private void clearInputFields() {
        dateField.setText(LocalDate.now().format(APP_DATE_FORMATTER));
        descriptionField.setText("");
        amountField.setText("");
        categoryComboBox.setSelectedIndex(0);
        expenseTable.clearSelection();
       }

    private void addExpenseAction() {
        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim(), APP_DATE_FORMATTER);
            String description = descriptionField.getText().trim();
            double amount = Double.parseDouble(amountField.getText().trim());
            String category = (String) categoryComboBox.getSelectedItem();

            if (description.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Description cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Amount must be positive.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Expense newExpense = new Expense(date, description, amount, category);
            manager.addExpense(newExpense);
            loadExpensesToTable();
            clearInputFields();
            JOptionPane.showMessageDialog(this, "Expense added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Please use YYYY-MM-DD.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid amount. Please enter a numeric value.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding expense: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editExpenseAction() {
                            int selectedRow = expenseTable.getSelectedRow();
                            if (selectedRow == -1) {
                                JOptionPane.showMessageDialog(this, "Please select an expense to edit.", "Selection Error", JOptionPane.WARNING_MESSAGE);
                                return;
                            }

         int modelRow = expenseTable.convertRowIndexToModel(selectedRow);
        Expense expenseToEdit = tableModel.getExpenseAt(modelRow);

        if (expenseToEdit == null) { 
            JOptionPane.showMessageDialog(this, "Could not retrieve expense data.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        dateField.setText(expenseToEdit.getDate().format(APP_DATE_FORMATTER));
        descriptionField.setText(expenseToEdit.getDescription());
        amountField.setText(String.valueOf(expenseToEdit.getAmount()));
        categoryComboBox.setSelectedItem(expenseToEdit.getCategory());

       
        JDialog editDialog = new JDialog(this, "Edit Expense", true); 
        editDialog.setLayout(new BorderLayout(10,10));
        editDialog.setSize(400,250);
        editDialog.setLocationRelativeTo(this);

        JPanel editPanel = new JPanel(new GridBagLayout());
        editPanel.setBorder(new EmptyBorder(10,10,10,10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField editDateField = new JTextField(expenseToEdit.getDate().format(APP_DATE_FORMATTER), 10);
        JTextField editDescField = new JTextField(expenseToEdit.getDescription(), 20);
        JTextField editAmountField = new JTextField(String.valueOf(expenseToEdit.getAmount()), 10);
        JComboBox<String> editCategoryComboBox = new JComboBox<>(CATEGORIES);
        editCategoryComboBox.setSelectedItem(expenseToEdit.getCategory());

        gbc.gridx = 0; gbc.gridy = 0; editPanel.add(new JLabel("Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; editPanel.add(editDateField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; editPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; editPanel.add(editDescField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; editPanel.add(new JLabel("Amount:"), gbc);
        gbc.gridx = 1; editPanel.add(editAmountField, gbc);
        gbc.gridx = 0; gbc.gridy = 3; editPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1; editPanel.add(editCategoryComboBox, gbc);
        
        JPanel dialogButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Save Changes");
        JButton cancelButton = new JButton("Cancel");
        dialogButtonPanel.add(saveButton);
        dialogButtonPanel.add(cancelButton);

        saveButton.addActionListener(ev -> {
            try {
                LocalDate newDate = LocalDate.parse(editDateField.getText().trim(), APP_DATE_FORMATTER);
                String newDescription = editDescField.getText().trim();
                double newAmount = Double.parseDouble(editAmountField.getText().trim());
                String newCategory = (String) editCategoryComboBox.getSelectedItem();

                if (newDescription.isEmpty()) {
                    JOptionPane.showMessageDialog(editDialog, "Description cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                 if (newAmount <= 0) {
                    JOptionPane.showMessageDialog(editDialog, "Amount must be positive.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                boolean success = manager.editExpense(expenseToEdit.getId(), newDate, newDescription, newAmount, newCategory);
                if (success) {
                    loadExpensesToTable(); 
                      JOptionPane.showMessageDialog(this, "Expense updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    editDialog.dispose();
                    clearInputFields(); 
                } else {
                    JOptionPane.showMessageDialog(editDialog, "Failed to update expense.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(editDialog, "Invalid date format. Please use YYYY-MM-DD.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(editDialog, "Invalid amount. Please enter a numeric value.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(ev -> editDialog.dispose());

        editDialog.add(editPanel, BorderLayout.CENTER);
        editDialog.add(dialogButtonPanel, BorderLayout.SOUTH);
        editDialog.setVisible(true);
    }

    private void deleteExpenseAction() {
        int selectedRow = expenseTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an expense to delete.", "Selection Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int modelRow = expenseTable.convertRowIndexToModel(selectedRow);
        Expense expenseToDelete = tableModel.getExpenseAt(modelRow);

        if (expenseToDelete == null) return;

        int confirmation = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this expense?\n" + expenseToDelete.getDescription(),
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirmation == JOptionPane.YES_OPTION) {
            boolean success = manager.deleteExpense(expenseToDelete.getId());
            if (success) {
                loadExpensesToTable();
                JOptionPane.showMessageDialog(this, "Expense deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearInputFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete expense.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void generateMonthlyReportAction() {
        String yearStr = JOptionPane.showInputDialog(this, "Enter year for monthly report (e.g., 2023):");
        if (yearStr == null || yearStr.trim().isEmpty()) return;
        String monthStr = JOptionPane.showInputDialog(this, "Enter month for report (1-12):");
        if (monthStr == null || monthStr.trim().isEmpty()) return;

        try {
            int year = Integer.parseInt(yearStr.trim());
            int month = Integer.parseInt(monthStr.trim());
            if (month < 1 || month > 12) {
                 JOptionPane.showMessageDialog(this, "Invalid month. Must be between 1 and 12.", "Input Error", JOptionPane.ERROR_MESSAGE);
                 return;
            }
            manager.generateMonthlyReport(year, month);
            JOptionPane.showMessageDialog(this, "Monthly report generated successfully!\nCheck report_" + year + "_" + String.format("%02d", month) + ".txt", "Report Generated", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid year or month format.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generateYearlyReportAction() {
        String yearStr = JOptionPane.showInputDialog(this, "Enter year for yearly report (e.g., 2023):");
        if (yearStr == null || yearStr.trim().isEmpty()) return;

        try {
            int year = Integer.parseInt(yearStr.trim());
            manager.generateYearlyReport(year);
            JOptionPane.showMessageDialog(this, "Yearly report generated successfully!\nCheck report_" + year + ".txt", "Report Generated", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid year format.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
         
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            ExpenseAppGUI app = new ExpenseAppGUI();
            app.setVisible(true);
        });
    }
}
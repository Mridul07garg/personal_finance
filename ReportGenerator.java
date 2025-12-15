import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Report generator implementation
 * REQUIRED: ITransactionManager (getTransactionsByDateRange)
 * REQUIRED: ICategoryManager (getCategoryById)
 */
public class ReportGenerator implements IReportGenerator {
    private ITransactionManager transactionManager; // REQUIRED INTERFACE
    private ICategoryManager categoryManager; // REQUIRED INTERFACE

    public ReportGenerator() {
        this.transactionManager = null;
        this.categoryManager = null;
    }

    /**
     * Method to connect to the TransactionManager component
     *
     * @param transactionManager transaction manager component
     */
    public void connectToTransactionManager(ITransactionManager transactionManager) {
        this.transactionManager = transactionManager;
    }

    /**
     * Method to connect to the CategoryManager component
     *
     * @param categoryManager category manager component
     */
    public void connectToCategoryManager(ICategoryManager categoryManager) {
        this.categoryManager = categoryManager;
    }

    @Override
    public String generateExpenseReportByCategory(String startDate, String endDate) {
        if (transactionManager == null || categoryManager == null ||
                startDate == null || endDate == null ||
                !isValidDate(startDate) || !isValidDate(endDate)) {
            return "Unable to generate report.";
        }

        Transaction[] transactions = transactionManager.getTransactionsByDateRange(startDate, endDate);

        // Map to store total expenses per category
        Map<Integer, Double> categoryExpenses = new HashMap<>();

        // Calculate total expenses per category
        for (Transaction t : transactions) {
            if (t.getAmount() < 0) { // Expense
                int categoryId = t.getCategoryId();
                double expense = Math.abs(t.getAmount());

                categoryExpenses.put(categoryId,
                        categoryExpenses.getOrDefault(categoryId, 0.0) + expense);
            }
        }

        // Build report
        StringBuilder report = new StringBuilder();
        report.append("EXPENSE REPORT BY CATEGORY\n");
        report.append("Period: ").append(startDate).append(" to ").append(endDate).append("\n\n");
        report.append("Category | Total Expense\n");
        report.append("------------------------------\n");

        double totalExpense = 0;

        for (Map.Entry<Integer, Double> entry : categoryExpenses.entrySet()) {
            int categoryId = entry.getKey();
            double expense = entry.getValue();
            Category category = categoryManager.getCategoryById(categoryId);

            if (category != null) {
                report.append(category.getName())
                        .append(" | Rp.")
                        .append(String.format("%.0f", expense))
                        .append("\n");

                totalExpense += expense;
            }
        }

        report.append("------------------------------\n");
        report.append("TOTAL | Rp.").append(String.format("%.0f", totalExpense)).append("\n");

        return report.toString();
    }

    @Override
    public String generateIncomeVsExpenseReport(String startDate, String endDate) {
        if (transactionManager == null || categoryManager == null ||
                startDate == null || endDate == null ||
                !isValidDate(startDate) || !isValidDate(endDate)) {
            return "Unable to generate report.";
        }

        Transaction[] transactions = transactionManager.getTransactionsByDateRange(startDate, endDate);

        double totalIncome = 0;
        double totalExpense = 0;

        // Calculate total income and expenses
        for (Transaction t : transactions) {
            if (t.getAmount() > 0) { // Income
                totalIncome += t.getAmount();
            } else { // Expense
                totalExpense += Math.abs(t.getAmount());
            }
        }

        // Build report
        StringBuilder report = new StringBuilder();
        report.append("INCOME VS EXPENSE REPORT\n");
        report.append("Period: ").append(startDate).append(" to ").append(endDate).append("\n\n");

        report.append("Total Income: Rp.").append(String.format("%.0f", totalIncome)).append("\n");
        report.append("Total Expense: Rp.").append(String.format("%.0f", totalExpense)).append("\n");

        double balance = totalIncome - totalExpense;
        report.append("Balance: Rp.").append(String.format("%.0f", balance)).append("\n");

        report.append("\nStatus: ");
        if (balance > 0) {
            report.append("SURPLUS");
        } else if (balance < 0) {
            report.append("DEFICIT");
        } else {
            report.append("BALANCED");
        }

        return report.toString();
    }

    /**
     * Helper method to validate date format
     */
    private boolean isValidDate(String dateStr) {
        try {
            LocalDate.parse(dateStr);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

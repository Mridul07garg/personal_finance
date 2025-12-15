
import java.time.LocalDate;
import java.util.Arrays;

/**
 * Scenario-based test harness for Personal Finance Tracker components.
 * Uses plain Java assertions (run with: java -ea FinanceTrackerScenarioTest)
 *
 * IMPORTANT: Place this file in the same source directory as your project
 * and ensure the following classes are available in the default package:
 * CategoryManager, TransactionManager, BudgetManager, ReportGenerator,
 * ICategoryManager, ITransactionManager, IBudgetManager, IReportGenerator,
 * Category, Transaction, Budget.
 */
public class FinanceTrackerScenarioTest {

    private static int findCategoryIdByName(ICategoryManager cm, String name) {
        for (Category c : cm.getAllCategories()) {
            if (c.getName().equalsIgnoreCase(name)) return c.getId();
        }
        throw new IllegalStateException("Category not found: " + name);
    }

    public static void main(String[] args) {
        System.out.println("==== Running Finance Tracker Scenario Tests ====\n");

        // Setup managers & wiring (manual dependency injection)
        CategoryManager categoryManager = new CategoryManager();
        TransactionManager transactionManager = new TransactionManager();
        BudgetManager budgetManager = new BudgetManager();
        ReportGenerator reportGenerator = new ReportGenerator();

        transactionManager.connectTo(categoryManager);
        budgetManager.connectToCategoryManager(categoryManager);
        budgetManager.connectToTransactionManager(transactionManager);
        reportGenerator.connectToCategoryManager(categoryManager);
        reportGenerator.connectToTransactionManager(transactionManager);

        // Resolve some category IDs
        int salaryId = findCategoryIdByName(categoryManager, "Salary");
        int transportId = findCategoryIdByName(categoryManager, "Transportation");
        int foodId = findCategoryIdByName(categoryManager, "Food");

        // Fixed dates for deterministic tests
        String d1 = "2025-12-01"; // start of month
        String d2 = "2025-12-05";
        String d3 = "2025-12-15";

        // Scenario 1: Add valid income transaction
        int id1 = transactionManager.addTransaction("Monthly salary", 50000, salaryId, d1);
        assert id1 > 0 : "Expected valid transaction ID for income";
        System.out.println("S1 OK: Added income transaction ID=" + id1);

        // Scenario 2: Add valid expense transaction (transport)
        int id2 = transactionManager.addTransaction("Uber ride", -250, transportId, d2);
        assert id2 > 0 : "Expected valid transaction ID for expense";
        System.out.println("S2 OK: Added expense transaction ID=" + id2);

        // Scenario 3: Add invalid transaction (non-existent category)
        int invalidId = transactionManager.addTransaction("Ghost expense", -100, 9999, d2);
        assert invalidId == -1 : "Expected failure for invalid category";
        System.out.println("S3 OK: Invalid category rejected");

        // Scenario 4: Set budget for transportation and check usage
        boolean budgetSet = budgetManager.setBudget(transportId, 5000, "MONTHLY");
        assert budgetSet : "Budget should be set for transportation";
        double usagePct = budgetManager.getBudgetUsagePercentage(transportId);
        // Only one expense of 250 so far => 250 / 5000 = 5%
        assert Math.abs(usagePct - 5.0) < 1e-6 : "Expected 5% usage, got " + usagePct;
        System.out.println("S4 OK: Budget usage computed as " + String.format("%.1f", usagePct) + "%");

        // Scenario 5: More expenses to test aggregation
        transactionManager.addTransaction("Lunch", -300, foodId, d2);
        transactionManager.addTransaction("Bus pass", -1200, transportId, d3);
        double totalIncome = transactionManager.getTotalIncome();
        double totalExpense = transactionManager.getTotalExpense();
        assert totalIncome == 50000 : "Total income mismatch";
        assert totalExpense == (250 + 300 + 1200) : "Total expense mismatch";
        System.out.println("S5 OK: Totals => Income=" + totalIncome + ", Expense=" + totalExpense);

        // Scenario 6: Generate Expense Report by Category for whole month
        String report1 = reportGenerator.generateExpenseReportByCategory("2025-12-01", "2025-12-31");
        assert report1.contains("EXPENSE REPORT BY CATEGORY") : "Report header missing";
        assert report1.contains("Transportation") : "Transportation not listed";
        assert report1.contains("Food") : "Food not listed";
        System.out.println("S6 OK: Expense report generated\n\n" + report1 + "\n");

        // Scenario 7: Generate Income vs Expense report
        String report2 = reportGenerator.generateIncomeVsExpenseReport("2025-12-01", "2025-12-31");
        assert report2.contains("INCOME VS EXPENSE REPORT") : "Income vs Expense header missing";
        assert report2.contains("Total Income") && report2.contains("Total Expense") : "Totals missing";
        System.out.println("S7 OK: Income vs Expense report generated\n\n" + report2 + "\n");

        // Scenario 8: Invalid date range handling
        Transaction[] badRange = transactionManager.getTransactionsByDateRange("2025-12-31", "2025-12-01");
        assert badRange.length == 0 : "Expected empty array for start > end";
        System.out.println("S8 OK: Invalid date range returns empty array");

        // Scenario 9: Invalid date format in report generator
        String badReport = reportGenerator.generateIncomeVsExpenseReport("2025-13-01", "2025-12-31");
        assert badReport.equals("Unable to generate report.") : "Expected failure message for invalid dates";
        System.out.println("S9 OK: Invalid date rejected by report generator");

        // Scenario 10: Budget usage after additional expense
        double usagePct2 = budgetManager.getBudgetUsagePercentage(transportId); // 250 + 1200 = 1450
        double expectedPct = (1450.0 / 5000.0) * 100.0; // 29%
        assert Math.abs(usagePct2 - expectedPct) < 1e-6 : "Expected " + expectedPct + "% got " + usagePct2;
        System.out.println("S10 OK: Updated usage percentage = " + String.format("%.1f", usagePct2) + "%\n");

        // Final: Verify getAllTransactions returns everything
        Transaction[] all = transactionManager.getAllTransactions();
        assert all.length >= 4 : "Expected at least 4 transactions, got " + all.length;
        System.out.println("Final OK: getAllTransactions returned " + all.length + " transactions");

        System.out.println("\n==== All scenarios passed ====\n");
    }
}

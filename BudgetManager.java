import java.util.HashMap;

/**
 * Budget management implementation
 * REQUIRED: ICategoryManager (categoryExists, getCategoryById)
 * REQUIRED: ITransactionManager (getAllTransactions)
 */
public class BudgetManager implements IBudgetManager {
    private HashMap<Integer, Budget> budgets;
    private ICategoryManager categoryManager; // REQUIRED INTERFACE
    private ITransactionManager transactionManager; // REQUIRED INTERFACE

    public BudgetManager() {
        this.budgets = new HashMap<>();
        this.categoryManager = null;
        this.transactionManager = null;
    }

    /**
     * Method to connect to the CategoryManager component
     *
     * @param categoryManager category manager component
     */
    public void connectToCategoryManager(ICategoryManager categoryManager) {
        this.categoryManager = categoryManager;
    }

    /**
     * Method to connect to the TransactionManager component
     *
     * @param transactionManager transaction manager component
     */
    public void connectToTransactionManager(ITransactionManager transactionManager) {
        this.transactionManager = transactionManager;
    }

    @Override
    public boolean setBudget(int categoryId, double amount, String period) {
        if (amount <= 0 || period == null || categoryManager == null || !categoryManager.categoryExists(categoryId)) {
            return false;
        }

        Budget budget = new Budget(categoryId, amount, period);
        budgets.put(categoryId, budget);
        return true;
    }

    @Override
    public double getBudgetForCategory(int categoryId) {
        if (categoryManager == null || !categoryManager.categoryExists(categoryId)) {
            return 0;
        }

        Budget budget = budgets.get(categoryId);
        return (budget != null) ? budget.getAmount() : 0;
    }

    @Override
    public double getBudgetUsagePercentage(int categoryId) {
        if (categoryManager == null || !categoryManager.categoryExists(categoryId) ||
                transactionManager == null) {
            return 0;
        }

        double budget = getBudgetForCategory(categoryId);
        if (budget <= 0) {
            return 0;
        }

        Category category = categoryManager.getCategoryById(categoryId);
        if (category == null || !category.getType().equals("EXPENSE")) {
            return 0;
        }

        // Calculate total expenses for this category
        double categoryExpense = 0;
        for (Transaction t : transactionManager.getAllTransactions()) {
            if (t.getCategoryId() == categoryId && t.getAmount() < 0) {
                categoryExpense += Math.abs(t.getAmount());
            }
        }

        return (categoryExpense / budget) * 100;
    }
}
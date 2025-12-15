/**
 * INTERFACE PROVIDED
 * Interface provided for budget management
 */
public interface IBudgetManager {
    /**
     * Set a budget for a specific category
     *
     * @param categoryId ID of the category
     * @param amount     budget amount
     * @param period     budget period ("MONTHLY", "WEEKLY", etc.)
     * @return true if successful, false if failed
     *
     *         pre: amount > 0
     *         pre: period != null
     *         pre: categoryExists(categoryId) // REQUIRED from ICategoryManager
     *
     *         post: result => getBudgetForCategory(categoryId) == amount
     */
    public boolean setBudget(int categoryId, double amount, String period);

    /**
     * Get the budget for a specific category
     *
     * @param categoryId ID of the category
     * @return budget amount, 0 if no budget exists
     *
     *         pre: categoryExists(categoryId) // REQUIRED from ICategoryManager
     *
     *         post: result >= 0
     */
    public double getBudgetForCategory(int categoryId);

    /**
     * Check the percentage of budget usage
     *
     * @param categoryId ID of the category
     * @return usage percentage (0-100+)
     *
     *         pre: categoryExists(categoryId) // REQUIRED from ICategoryManager
     *         pre: getBudgetForCategory(categoryId) > 0
     *
     *         post: result >= 0
     */
    public double getBudgetUsagePercentage(int categoryId);
}

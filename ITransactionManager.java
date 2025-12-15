/**
 * INTERFACE PROVIDED
 * Interface provided for financial transaction management
 */
public interface ITransactionManager {
    /**
     * Add a new transaction to the system
     * @param description transaction description
     * @param amount amount of money (positive for income, negative for expense)
     * @param categoryId transaction category ID
     * @param date transaction date in format "yyyy-MM-dd"
     * @return transaction ID if successful, -1 if failed
     *
     * pre: description != null
     * pre: date != null && isValidDate(date)
     * pre: categoryExists(categoryId) // REQUIRED from ICategoryManager
     *
     * post: result > 0 => transactionExists(result)
     */
    public int addTransaction(String description, double amount, int categoryId, String date);

    /**
     * Get all transactions in the system
     * @return array of all transactions
     *
     * post: result != null
     */
    public Transaction[] getAllTransactions();

    /**
     * Get transactions within a date range
     * @param startDate start date in format "yyyy-MM-dd"
     * @param endDate end date in format "yyyy-MM-dd"
     * @return array of transactions within the date range
     *
     * pre: startDate != null && endDate != null
     * pre: isValidDate(startDate) && isValidDate(endDate)
     * pre: startDate <= endDate (chronologically)
     *
     * post: result != null
     */
    public Transaction[] getTransactionsByDateRange(String startDate, String endDate);

    /**
     * Get total income (transactions with positive amount)
     * @return total income
     *
     * post: result >= 0
     */
    public double getTotalIncome();

    /**
     * Get total expense (transactions with negative amount)
     * @return total expense (positive value)
     *
     * post: result >= 0
     */
    public double getTotalExpense();
}
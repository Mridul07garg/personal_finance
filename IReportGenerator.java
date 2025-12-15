/**
 * INTERFACE PROVIDED
 * Interface provided for report generation
 */
public interface IReportGenerator {
    /**
     * Generate an expense report by category
     *
     * @param startDate start date in format "yyyy-MM-dd"
     * @param endDate   end date in format "yyyy-MM-dd"
     * @return report as a string
     *
     *         pre: startDate != null && endDate != null
     *         pre: isValidDate(startDate) && isValidDate(endDate)
     *         pre: startDate <= endDate (chronologically)
     *
     *         post: result != null
     */
    public String generateExpenseReportByCategory(String startDate, String endDate);

    /**
     * Generate an income vs expense report
     *
     * @param startDate start date in format "yyyy-MM-dd"
     * @param endDate   end date in format "yyyy-MM-dd"
     * @return report as a string
     *
     *         pre: startDate != null && endDate != null
     *         pre: isValidDate(startDate) && isValidDate(endDate)
     *         pre: startDate <= endDate (chronologically)
     *
     *         post: result != null
     */
    public String generateIncomeVsExpenseReport(String startDate, String endDate);
}
/**
 * INTERFACE PROVIDED
 * Interface provided for category management
 */
public interface ICategoryManager {
    /**
     * Add a new category
     *
     * @param name category name
     * @param type category type ("INCOME" or "EXPENSE")
     * @return category ID if successful, -1 if failed
     *
     *         pre: name != null && name.length() > 0
     *         pre: type != null && (type.equals("INCOME") ||
     *         type.equals("EXPENSE"))
     *         pre: !categoryNameExists(name)
     *
     *         post: result > 0 => categoryExists(result)
     */
    public int addCategory(String name, String type);

    /**
     * Get all categories in the system
     *
     * @return array of all categories
     *
     *         post: result != null
     */
    public Category[] getAllCategories();

    /**
     * Check if a category with a specific ID exists
     *
     * @param categoryId category ID
     * @return true if the category exists, false otherwise
     */
    public boolean categoryExists(int categoryId);

    /**
     * Get category information by ID
     *
     * @param categoryId category ID
     * @return Category object if found, null if not
     *
     *         pre: categoryExists(categoryId)
     *
     *         post: result != null
     */
    public Category getCategoryById(int categoryId);
}
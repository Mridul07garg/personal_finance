
import java.util.ArrayList;

/**
 * Implementation of category management
 * REQUIRED: None
 */
public class CategoryManager implements ICategoryManager {
    private ArrayList<Category> categories;
    private int nextId;

    public CategoryManager() {
        this.categories = new ArrayList<>();
        this.nextId = 1;

        // Initialize with some default categories
        addCategory("Salary", "INCOME");
        addCategory("Bonus", "INCOME");
        addCategory("Food", "EXPENSE");
        addCategory("Transportation", "EXPENSE");
        addCategory("Entertainment", "EXPENSE");
        addCategory("Shopping", "EXPENSE");
        addCategory("Education", "EXPENSE");
        addCategory("Health", "EXPENSE");
    }

    @Override
    public int addCategory(String name, String type) {
        if (name == null || name.isEmpty() || type == null ||
                (!type.equals("INCOME") && !type.equals("EXPENSE"))) {
            return -1;
        }

        if (categoryNameExists(name)) {
            return -1;
        }

        Category category = new Category(nextId, name, type);
        categories.add(category);
        return nextId++;
    }

    @Override
    public Category[] getAllCategories() {
        return categories.toArray(new Category[0]);
    }

    @Override
    public boolean categoryExists(int categoryId) {
        for (Category c : categories) {
            if (c.getId() == categoryId) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Category getCategoryById(int categoryId) {
        for (Category c : categories) {
            if (c.getId() == categoryId) {
                return c;
            }
        }
        return null;
    }

    /**
     * Check if a category with the given name already exists
     */
    private boolean categoryNameExists(String name) {
        for (Category c : categories) {
            if (c.getName().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }
}

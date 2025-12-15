
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

/**
 * Main Application: Personal Finance Tracker
 */
public class PersonalFinanceTracker {
    private ICategoryManager categoryManager;
    private ITransactionManager transactionManager;
    private IBudgetManager budgetManager;
    private IReportGenerator reportGenerator;
    private Scanner scanner;

    public PersonalFinanceTracker() {
        // Initialize components
        this.categoryManager = new CategoryManager();
        this.transactionManager = new TransactionManager();
        this.budgetManager = new BudgetManager();
        this.reportGenerator = new ReportGenerator();
        this.scanner = new Scanner(System.in);

        // Connect components
        ((TransactionManager) transactionManager).connectTo(categoryManager);
        ((BudgetManager) budgetManager).connectToCategoryManager(categoryManager);
        ((BudgetManager) budgetManager).connectToTransactionManager(transactionManager);
        ((ReportGenerator) reportGenerator).connectToCategoryManager(categoryManager);
        ((ReportGenerator) reportGenerator).connectToTransactionManager(transactionManager);
    }

    /**
     * Display main menu
     */
    public void showMainMenu() {
        boolean exit = false;

        while (!exit) {
            System.out.println("\n==== PERSONAL FINANCE TRACKER ====");
            System.out.println("1. Add Transaction");
            System.out.println("2. View All Transactions");
            System.out.println("3. Add Category");
            System.out.println("4. View All Categories");
            System.out.println("5. Set Budget");
            System.out.println("6. View Budget Usage");
            System.out.println("7. View Expense Report by Category");
            System.out.println("8. View Income vs Expense Report");
            System.out.println("0. Exit");
            System.out.print("Your Choice: ");

            int choice = -1;
            try {
                choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline
            } catch (Exception e) {
                scanner.nextLine(); // Consume invalid input
            }

            switch (choice) {
                case 1:
                    addTransaction();
                    break;
                case 2:
                    viewAllTransactions();
                    break;
                case 3:
                    addCategory();
                    break;
                case 4:
                    viewAllCategories();
                    break;
                case 5:
                    setBudget();
                    break;
                case 6:
                    viewBudgetUsage();
                    break;
                case 7:
                    generateExpenseReport();
                    break;
                case 8:
                    generateIncomeVsExpenseReport();
                    break;
                case 0:
                    exit = true;
                    System.out.println("Thank you! Goodbye.");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    /**
     * Add a new transaction
     */
    private void addTransaction() {
        System.out.println("\n==== ADD TRANSACTION ====");

        // Show available categories
        viewAllCategories();

        System.out.print("Transaction description: ");
        String description = scanner.nextLine();

        System.out.print("Amount (positive for income, negative for expense): ");
        double amount = 0;
        try {
            amount = scanner.nextDouble();
            scanner.nextLine(); // Consume newline
        } catch (Exception e) {
            System.out.println("Invalid input. Transaction canceled.");
            scanner.nextLine(); // Consume invalid input
            return;
        }

        System.out.print("Category ID: ");
        int categoryId = 0;
        try {
            categoryId = scanner.nextInt();
            scanner.nextLine(); // Consume newline
        } catch (Exception e) {
            System.out.println("Invalid input. Transaction canceled.");
            scanner.nextLine(); // Consume invalid input
            return;
        }

        // Use today's date as default
        String date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);

        int result = transactionManager.addTransaction(description, amount, categoryId, date);

        if (result > 0) {
            System.out.println("Transaction successfully added with ID: " + result);
        } else {
            System.out.println("Failed to add transaction. Make sure the category ID is valid.");
        }
    }


	/**
	 * Display all transactions
	 */
	private void viewAllTransactions() {
	    System.out.println("\n==== ALL TRANSACTIONS ====");

	    Transaction[] transactions = transactionManager.getAllTransactions();

	    if (transactions.length == 0) {
		System.out.println("No transactions yet.");
		return;
	    }

	    for (Transaction t : transactions) {
		Category category = categoryManager.getCategoryById(t.getCategoryId());
		String categoryName = (category != null) ? category.getName() : "Unknown category";

		String amountStr = (t.getAmount() >= 0) ? "+Rp." + String.format("%.0f", t.getAmount())
		        : "-Rp." + String.format("%.0f", Math.abs(t.getAmount()));

		System.out.println(t.getId() + ". " + t.getDescription() + " (" + categoryName + ") " +
		        amountStr + " on " + t.getDate());
	    }

	    System.out.println("\nTotal Income: Rp." + String.format("%.0f", transactionManager.getTotalIncome()));
	    System.out.println("Total Expense: Rp." + String.format("%.0f", transactionManager.getTotalExpense()));
	}

	/**
	 * Add a new category
	 */
	private void addCategory() {
	    System.out.println("\n==== ADD CATEGORY ====");

	    System.out.print("Category name: ");
	    String name = scanner.nextLine();

	    System.out.println("Category type:");
	    System.out.println("1. INCOME");
	    System.out.println("2. EXPENSE");
	    System.out.print("Your choice (1/2): ");

	    int typeChoice = 0;
	    try {
		typeChoice = scanner.nextInt();
		scanner.nextLine(); // Consume newline
	    } catch (Exception e) {
		System.out.println("Invalid input. Category creation canceled.");
		scanner.nextLine(); // Consume invalid input
		return;
	    }

	    String type = (typeChoice == 1) ? "INCOME" : "EXPENSE";

	    int result = categoryManager.addCategory(name, type);

	    if (result > 0) {
		System.out.println("Category successfully added with ID: " + result);
	    } else {
		System.out.println("Failed to add category. The name might already be used.");
	    }
	}

	/**
	 * Display all categories
	 */
	private void viewAllCategories() {
	    System.out.println("\n==== ALL CATEGORIES ====");

	    Category[] categories = categoryManager.getAllCategories();

	    if (categories.length == 0) {
		System.out.println("No categories yet.");
		return;
	    }

	    System.out.println("ID | Category Name | Type");
	    System.out.println("-------------------------");
	    for (Category c : categories) {
		System.out.println(c.getId() + " | " + c.getName() + " | " + c.getType());
	    }
	}

	/**
	 * Set budget for a category
	 */
	private void setBudget() {
	    System.out.println("\n==== SET BUDGET ====");

	    // Show expense categories
	    System.out.println("Expense Categories:");
	    Category[] categories = categoryManager.getAllCategories();
	    boolean hasExpenseCategory = false;

	    for (Category c : categories) {
		if (c.getType().equals("EXPENSE")) {
		    System.out.println(c.getId() + ". " + c.getName());
		    hasExpenseCategory = true;
		}
	    }

	    if (!hasExpenseCategory) {
		System.out.println("No expense categories available.");
		return;
	    }

	    System.out.print("Category ID: ");
	    int categoryId = 0;
	    try {
		categoryId = scanner.nextInt();
		scanner.nextLine(); // Consume newline
	    } catch (Exception e) {
		System.out.println("Invalid input.");
		scanner.nextLine(); // Consume invalid input
		return;
	    }

	    // Verify category
	    Category category = categoryManager.getCategoryById(categoryId);
	    if (category == null || !category.getType().equals("EXPENSE")) {
		System.out.println("Invalid category or not an expense category.");
		return;
	    }

	    System.out.print("Budget amount: Rp.");
	    double amount = 0;
	    try {
		amount = scanner.nextDouble();
		scanner.nextLine(); // Consume newline
	    } catch (Exception e) {
		System.out.println("Invalid input.");
		scanner.nextLine(); // Consume invalid input
		return;
	    }

	    // Budget period is always monthly for simplicity
	    String period = "MONTHLY";

	    boolean result = budgetManager.setBudget(categoryId, amount, period);

	    if (result) {
		System.out.println("Budget successfully set for " + category.getName() + ": Rp." +
		        String.format("%.0f", amount) + " per month.");
	    } else {
		System.out.println("Failed to set budget.");
	    }
	}

	
	/**
	 * View budget usage
	 */
	private void viewBudgetUsage() {
	    System.out.println("\n==== BUDGET USAGE ====");

	    // Display expense categories that have a budget
	    Category[] categories = categoryManager.getAllCategories();
	    boolean hasBudget = false;

	    System.out.println("Category | Budget | Usage | Percentage");
	    System.out.println("-------------------------------------------");

	    for (Category c : categories) {
		if (c.getType().equals("EXPENSE")) {
		    double budget = budgetManager.getBudgetForCategory(c.getId());
		    if (budget > 0) {
		        double usagePercentage = budgetManager.getBudgetUsagePercentage(c.getId());
		        double usage = (usagePercentage / 100) * budget;

		        System.out.println(c.getName() + " | Rp." + String.format("%.0f", budget) +
		                " | Rp." + String.format("%.0f", usage) +
		                " | " + String.format("%.1f", usagePercentage) + "%");
		        hasBudget = true;
		    }
		}
	    }

	    if (!hasBudget) {
		System.out.println("No budgets have been set yet.");
	    }
	}

	/**
	 * Generate expense report by category
	 */
	private void generateExpenseReport() {
	    System.out.println("\n==== EXPENSE REPORT BY CATEGORY ====");

	    String startDate = promptForDate("Start date (yyyy-MM-dd) or press enter for this month: ");
	    String endDate = promptForDate("End date (yyyy-MM-dd) or press enter for today: ");

	    String report = reportGenerator.generateExpenseReportByCategory(startDate, endDate);
	    System.out.println("\n" + report);
	}

	/**
	 * Generate income vs expense report
	 */
	private void generateIncomeVsExpenseReport() {
	    System.out.println("\n==== INCOME VS EXPENSE REPORT ====");

	    String startDate = promptForDate("Start date (yyyy-MM-dd) or press enter for this month: ");
	    String endDate = promptForDate("End date (yyyy-MM-dd) or press enter for today: ");

	    String report = reportGenerator.generateIncomeVsExpenseReport(startDate, endDate);
	    System.out.println("\n" + report);
	}

	/**
	 * Prompt for a date with default values
	 */
	private String promptForDate(String message) {
	    System.out.print(message);
	    String input = scanner.nextLine().trim();

	    if (input.isEmpty()) {
		if (message.contains("Start")) {
		    // Default for start date: the start of this month
		    return LocalDate.now().withDayOfMonth(1).format(DateTimeFormatter.ISO_LOCAL_DATE);
		} else {
		    // Default for end date: today
		    return LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
		}
	    }

	    // Validate date format
	    try {
		LocalDate.parse(input);
		return input;
	    } catch (Exception e) {
		System.out.println("Invalid date format. Using default date.");
		if (message.contains("Start")) {
		    return LocalDate.now().withDayOfMonth(1).format(DateTimeFormatter.ISO_LOCAL_DATE);
		} else {
		    return LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
		}
	    }
	}

	/**
	 * Application entry point
	 */
	public static void main(String[] args) {
	    PersonalFinanceTracker app = new PersonalFinanceTracker();
	    app.showMainMenu();
	}
}

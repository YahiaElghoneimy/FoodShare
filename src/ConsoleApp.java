import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Console version of FoodShare. It uses the same classes as the GUI. */
public class ConsoleApp {

    private final FoodBank bank = FoodBank.load();
    private final Scanner in = new Scanner(System.in);

    public void run() {
        System.out.println("=== FoodShare - Food shared, hope delivered ===");
        try {
            boolean running = true;
            while (running) {
                System.out.println("\n1. Register donor (restaurant / supermarket / household)\n2. Register recipient (school / shelter / family)\n3. Donate food"
                        + "\n4. View available food\n5. Request food\n6. Report\n0. Exit");
                int choice = readInt("Choose: ");
                try {
                    if (choice == 1) {
                        registerDonor();
                    } else if (choice == 2) {
                        registerRecipient();
                    } else if (choice == 3) {
                        donate();
                    } else if (choice == 4) {
                        showStock();
                    } else if (choice == 5) {
                        request();
                    } else if (choice == 6) {
                        System.out.println(bank.buildReport());
                    } else if (choice == 0) {
                        running = false;
                    } else {
                        System.out.println("Please choose a number from the menu.");
                    }
                } catch (InvalidInputException | OutOfStockException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {   // input ended (Ctrl+D)
            System.out.println();
        }
        System.out.println("Thank you for fighting hunger. Goodbye!");
    }

    private void registerDonor() throws InvalidInputException {
        int type = readInt("Donor type (1 Restaurant, 2 Supermarket, 3 Household): ");
        String name = readLine("Name: ");
        String email = readLine("Email: ");
        Donor d;
        if (type == 1) {
            d = new Restaurant(name, email, readLine("Cuisine type: "));
        } else if (type == 2) {
            d = new Supermarket(name, email, readLine("Branch name: "));
        } else if (type == 3) {
            d = new Household(name, email, readInt("Family size: "));
        } else {
            throw new InvalidInputException("Donor type must be 1, 2 or 3.");
        }
        bank.register(d);
        System.out.println("Registered " + d);
    }

    private void registerRecipient() throws InvalidInputException {
        int type = readInt("Recipient type (1 School, 2 Shelter, 3 Family): ");
        String name = readLine("Name: ");
        String email = readLine("Email: ");
        Recipient r;
        if (type == 1) {
            r = new School(name, email, readInt("Number of students: "));
        } else if (type == 2) {
            r = new Shelter(name, email, readInt("Number of residents: "));
        } else if (type == 3) {
            r = new Family(name, email, readInt("Family size: "));
        } else {
            throw new InvalidInputException("Recipient type must be 1, 2 or 3.");
        }
        bank.register(r);
        System.out.println("Registered " + r);
    }
    private void donate() throws InvalidInputException {
        ArrayList<Donor> donors = bank.getDonors();
        if (donors.isEmpty()) throw new InvalidInputException("Please register a donor first.");
        Donor donor = pick("Select donor:", donors);
        int type = readInt("Food type (1 Canned, 2 Fresh, 3 Dry): ");
        String name = readLine("Food name: ");
        double qty = readDouble("Quantity (cans / kg): ");
        int days = readInt("Days until expiry: ");
        FoodItem item;
        if (type == 1) {
            item = new CannedFood(name, qty, days);
        } else if (type == 2) {
            item = new FreshFood(name, qty, days);
        } else if (type == 3) {
            item = new DryFood(name, qty, days);
        } else {
            throw new InvalidInputException("Food type must be 1, 2 or 3.");
        }
        bank.donate(donor, item);
        System.out.println("Donated " + item + ". Tip: " + item.getStorageTip());
    }

    private void showStock() {
        ArrayList<FoodItem> list = bank.getAvailableFood();
        if (list.isEmpty()) System.out.println("No food available right now.");
        for (FoodItem f : list) {
            System.out.println(f + " | " + f.getCategory() + " | expires " + f.getExpiryDate() + " (" + f.getDaysLeft() + " days left)"
                    + " | " + Math.round(f.getTotalMeals()) + " meals");
        }
    }

    private void request() throws InvalidInputException, OutOfStockException {
        ArrayList<Recipient> recipients = bank.getRecipients();
        ArrayList<FoodItem> food = bank.getAvailableFood();
        if (recipients.isEmpty()) throw new InvalidInputException("Please register a recipient first.");
        if (food.isEmpty()) throw new InvalidInputException("No food available right now.");
        Recipient r = pick("Select recipient:", recipients);
        FoodItem item = pick("Select food:", food);
        double amount = readDouble("Amount: ");
        bank.request(r, item, amount);
        System.out.println("Request approved.");
    }

    // ----- input helpers: keep asking until the input is valid -----
    private <T> T pick(String title, ArrayList<T> list) throws InvalidInputException {
        System.out.println(title);
        int number = 1;
        for (T element : list) {
            System.out.println(number + ". " + element);
            number++;
        }
        int n = readInt("Number: ");
        if (n < 1 || n > list.size()) throw new InvalidInputException("Invalid selection.");
        return list.get(n - 1);
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return in.nextLine();
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt).trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            try {
                return Double.parseDouble(readLine(prompt).trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
}

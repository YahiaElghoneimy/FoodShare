import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** The graphical interface (Java Swing). All the rules live in FoodBank and the model classes. */
public class MainFrame extends JFrame {

    private static final Color GREEN = new Color(22, 131, 94);

    private final FoodBank bank = FoodBank.load();

    // shared widgets that need refreshing
    private final DefaultTableModel usersModel = new DefaultTableModel(new String[]{"Name", "Email", "Role", "Details"}, 0);
    private final DefaultTableModel stockModel = new DefaultTableModel(
            new String[]{"ID", "Food", "Category", "Quantity", "Expiry", "Days left", "Meals", "Storage tip"}, 0);
    private final JComboBox<Donor> donorBox = new JComboBox<>();
    private final JComboBox<Recipient> recipientBox = new JComboBox<>();
    private final JComboBox<FoodItem> foodBox = new JComboBox<>();
    private final JTextArea reportArea = new JTextArea();

    public MainFrame() {
        super("FoodShare - Zero Hunger Donation System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);

        JLabel title = new JLabel("  FoodShare  |  Food shared, hope delivered");
        title.setOpaque(true);
        title.setBackground(GREEN);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(12, 8, 12, 8));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Register", registerPanel());
        tabs.addTab("Donate Food", donatePanel());
        tabs.addTab("Available Food", stockPanel());
        tabs.addTab("Request Food", requestPanel());
        tabs.addTab("Report", reportPanel());
        tabs.addChangeListener(e -> refreshAll());

        add(title, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        refreshAll();
    }

    // ---------- Register ----------
    private JPanel registerPanel() {
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Restaurant", "Supermarket", "Household", "School", "Shelter", "Family"});
        JTextField nameField = new JTextField(18);
        JTextField emailField = new JTextField(18);
        JTextField extraField = new JTextField(18);          // cuisine type or branch name
        JSpinner familySpinner = new JSpinner(new SpinnerNumberModel(4, 1, 5000, 1));
        Runnable updateFields = () -> {
            String type = (String) typeBox.getSelectedItem();
            extraField.setEnabled("Restaurant".equals(type) || "Supermarket".equals(type));
            familySpinner.setEnabled(!"Restaurant".equals(type) && !"Supermarket".equals(type));
        };
        typeBox.addActionListener(e -> updateFields.run());
        updateFields.run();

        JButton registerBtn = new JButton("Register");
        registerBtn.addActionListener(e -> {
            try {
                String type = (String) typeBox.getSelectedItem();
                String name = nameField.getText();
                String email = emailField.getText();
                int family = (int) familySpinner.getValue();
                User user;
                if (type.equals("Restaurant")) {
                    user = new Restaurant(name, email, extraField.getText());
                } else if (type.equals("Supermarket")) {
                    user = new Supermarket(name, email, extraField.getText());
                } else if (type.equals("Household")) {
                    user = new Household(name, email, family);
                } else if (type.equals("School")) {
                    user = new School(name, email, family);
                } else if (type.equals("Shelter")) {
                    user = new Shelter(name, email, family);
                } else {
                    user = new Family(name, email, family);
                }
                bank.register(user);
                nameField.setText("");
                emailField.setText("");
                extraField.setText("");
                refreshAll();
                info("Registered " + user + " successfully.");
            } catch (InvalidInputException ex) {
                error(ex.getMessage());
            }
        });

        JPanel form = form(new String[]{"I am a:", "Name:", "Email:", "Cuisine type / Branch name:", "Family size / Student or resident count:"},
                new JComponent[]{typeBox, nameField, emailField, extraField, familySpinner}, registerBtn);

        JTable table = new JTable(usersModel);
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        p.add(form, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }
    // ---------- Donate ----------
    private JPanel donatePanel() {
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Canned", "Fresh", "Dry"});
        JTextField nameField = new JTextField(18);
        JTextField qtyField = new JTextField(18);
        JTextField daysField = new JTextField(18);

        JButton donateBtn = new JButton("Donate");
        donateBtn.addActionListener(e -> {
            try {
                Donor donor = (Donor) donorBox.getSelectedItem();
                if (donor == null) throw new InvalidInputException("Please register a donor first.");
                double qty = parseNumber(qtyField.getText(), "Quantity");
                int days = (int) parseNumber(daysField.getText(), "Days until expiry");
                String name = nameField.getText();

                FoodItem item;                       // the variable type is the parent class
                String type = (String) typeBox.getSelectedItem();
                if (type.equals("Fresh")) {
                    item = new FreshFood(name, qty, days);
                } else if (type.equals("Dry")) {
                    item = new DryFood(name, qty, days);
                } else {
                    item = new CannedFood(name, qty, days);
                }
                bank.donate(donor, item);
                nameField.setText("");
                qtyField.setText("");
                daysField.setText("");
                refreshAll();
                info("Thank you! Donated " + item + "\nTip: " + item.getStorageTip());
            } catch (InvalidInputException ex) {
                error(ex.getMessage());
            }
        });

        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        p.add(form(new String[]{"Donor:", "Food type:", "Food name:", "Quantity (cans / kg):", "Days until expiry:"},
                new JComponent[]{donorBox, typeBox, nameField, qtyField, daysField}, donateBtn), BorderLayout.NORTH);
        return p;
    }

    // ---------- Available food ----------
    private JPanel stockPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        p.add(new JLabel("Food available now, sorted by expiry date (sooner first):"), BorderLayout.NORTH);
        p.add(new JScrollPane(new JTable(stockModel)), BorderLayout.CENTER);
        return p;
    }

    // ---------- Request ----------
    private JPanel requestPanel() {
        JTextField amountField = new JTextField(18);
        JButton requestBtn = new JButton("Request");
        requestBtn.addActionListener(e -> {
            try {
                double amount = parseNumber(amountField.getText(), "Amount");
                Recipient r = (Recipient) recipientBox.getSelectedItem();
                FoodItem item = (FoodItem) foodBox.getSelectedItem();
                bank.request(r, item, amount);
                amountField.setText("");
                refreshAll();
                info("Request approved: " + amount + " " + item.getUnit() + " of " + item.getName() + ".");
            } catch (InvalidInputException | OutOfStockException ex) {
                error(ex.getMessage());
            }
        });

        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        p.add(form(new String[]{"Recipient:", "Food item:", "Amount:"},
                new JComponent[]{recipientBox, foodBox, amountField}, requestBtn), BorderLayout.NORTH);
        return p;
    }

    // ---------- Report ----------
    private JPanel reportPanel() {
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        p.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        return p;
    }

    // ---------- helpers ----------
    private void refreshAll() {
        usersModel.setRowCount(0);
        for (User u : bank.getUsers())
            usersModel.addRow(new Object[]{u.getName(), u.getEmail(), u.getRole(), u.getDetails()});

        stockModel.setRowCount(0);
        foodBox.removeAllItems();
        for (FoodItem f : bank.getAvailableFood()) {
            stockModel.addRow(new Object[]{f.getId(), f.getName(), f.getCategory(),
                    f.getQuantity() + " " + f.getUnit(), f.getExpiryDate(), f.getDaysLeft(),
                    Math.round(f.getTotalMeals()), f.getStorageTip()});
            foodBox.addItem(f);
        }

        donorBox.removeAllItems();
        for (Donor d : bank.getDonors()) donorBox.addItem(d);
        recipientBox.removeAllItems();
        for (Recipient r : bank.getRecipients()) recipientBox.addItem(r);

        reportArea.setText(bank.buildReport());
    }

    /** Converts text to a number; throws our own exception if the text is not a number. */
    private double parseNumber(String text, String field) throws InvalidInputException {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException(field + " must be a number.");
        }
    }

    private JPanel form(String[] labels, JComponent[] fields, JButton button) {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < labels.length; i++) {
            c.gridx = 0; c.gridy = i; c.weightx = 0;
            p.add(new JLabel(labels[i]), c);
            c.gridx = 1; c.weightx = 1;
            p.add(fields[i], c);
        }
        c.gridx = 1; c.gridy = labels.length; c.fill = GridBagConstraints.NONE;
        button.setBackground(GREEN);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        p.add(button, c);
        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setPreferredSize(new Dimension(520, 40 * (labels.length + 1)));
        wrap.add(p);
        return wrap;
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "FoodShare", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}

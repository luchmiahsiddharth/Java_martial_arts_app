package Code;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public class AdministratorManagement extends JFrame {

    private final Color BACKGROUND = new Color(15, 23, 42);
    private final Color PANEL = new Color(30, 41, 59);
    private final Color BLUE = new Color(37, 99, 235);
    private final Color CYAN = new Color(34, 211, 238);
    private final Color WHITE = new Color(241, 245, 249);
    private final Color MUTED = new Color(148, 163, 184);
    private final Color RED = new Color(220, 65, 65);

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Path usersFile = Path.of("Users.txt");

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField usernameField;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField dateJoinedField;
    private JTextField emailField;
    private JTextField birthDateField;
    private JPasswordField passwordField;
    private JTextField searchField;

    private String selectedUsername = null;

    public AdministratorManagement() {
        setTitle("SDAMS | Administrator Management");
        setSize(1200, 750);
        setMinimumSize(new Dimension(1050, 650));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        buildUI();
        loadAdministrators();
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout(20, 20));
        main.setBackground(BACKGROUND);
        main.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        setContentPane(main);

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Administrator Management");
        title.setForeground(WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 27));

        JLabel subtitle = new JLabel("Manage administrator accounts and access details");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));

        heading.add(title);
        heading.add(Box.createVerticalStrut(7));
        heading.add(subtitle);

        JButton backButton = createButton("← Back to Dashboard", PANEL, WHITE);
        backButton.addActionListener(e -> dispose());

        header.add(heading, BorderLayout.WEST);
        header.add(backButton, BorderLayout.EAST);

        main.add(header, BorderLayout.NORTH);

        // CONTENT
        JPanel content = new JPanel(new BorderLayout(20, 0));
        content.setOpaque(false);

        JPanel leftPanel = createPanel();
        leftPanel.setPreferredSize(new Dimension(370, 0));
        leftPanel.setLayout(new BorderLayout(0, 15));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);

        JLabel formTitle = new JLabel("Administrator Details");
        formTitle.setForeground(WHITE);
        formTitle.setFont(new Font("SansSerif", Font.BOLD, 18));

        form.add(formTitle, gbc);

        gbc.gridy++;
        usernameField = addField(form, gbc, "Username");

        gbc.gridy++;
        firstNameField = addField(form, gbc, "First Name");

        gbc.gridy++;
        lastNameField = addField(form, gbc, "Last Name");

        gbc.gridy++;
        dateJoinedField = addField(form, gbc, "Date Joined (YYYY-MM-DD)");

        gbc.gridy++;
        emailField = addField(form, gbc, "Email");

        gbc.gridy++;
        birthDateField = addField(form, gbc, "Birth Date (YYYY-MM-DD)");

        gbc.gridy++;
        passwordField = new JPasswordField();
        addFieldComponent(form, gbc, "Password", passwordField);

        leftPanel.add(form, BorderLayout.CENTER);

        // FORM BUTTONS
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        buttonPanel.setOpaque(false);

        JButton addButton = createButton("Add Administrator", BLUE, WHITE);
        JButton updateButton = createButton("Update", new Color(8, 145, 178), WHITE);
        JButton deleteButton = createButton("Delete", RED, WHITE);
        JButton clearButton = createButton("Clear", PANEL, WHITE);

        addButton.addActionListener(e -> addAdministrator());
        updateButton.addActionListener(e -> updateAdministrator());
        deleteButton.addActionListener(e -> deleteAdministrator());
        clearButton.addActionListener(e -> clearFields());

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        leftPanel.add(buttonPanel, BorderLayout.SOUTH);

        // RIGHT PANEL
        JPanel rightPanel = createPanel();
        rightPanel.setLayout(new BorderLayout(0, 15));

        JPanel tableHeader = new JPanel(new BorderLayout(10, 0));
        tableHeader.setOpaque(false);

        JLabel tableTitle = new JLabel("Administrator Accounts");
        tableTitle.setForeground(WHITE);
        tableTitle.setFont(new Font("SansSerif", Font.BOLD, 18));

        searchField = new JTextField();
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        searchField.setForeground(WHITE);
        searchField.setBackground(BACKGROUND);
        searchField.setCaretColor(WHITE);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(71, 85, 105)),
                BorderFactory.createEmptyBorder(9, 10, 9, 10)
        ));
        searchField.setPreferredSize(new Dimension(230, 38));

        searchField.putClientProperty("JTextField.placeholderText", "Search administrators...");
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filterTable();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filterTable();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filterTable();
            }
        });

        tableHeader.add(tableTitle, BorderLayout.WEST);
        tableHeader.add(searchField, BorderLayout.EAST);

        rightPanel.add(tableHeader, BorderLayout.NORTH);

        // TABLE
        String[] columns = {
            "Username", "First Name", "Last Name", "Date Joined", "Email", "Birth Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setBackground(PANEL);
        table.setForeground(WHITE);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setRowHeight(35);
        table.setSelectionBackground(new Color(30, 64, 100));
        table.setSelectionForeground(WHITE);
        table.setGridColor(new Color(51, 65, 85));
        table.setShowVerticalLines(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getTableHeader().setBackground(BACKGROUND);
        table.getTableHeader().setForeground(CYAN);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();

                if (row >= 0) {
                    int modelRow = table.convertRowIndexToModel(row);
                    populateFields(modelRow);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
        scrollPane.getViewport().setBackground(PANEL);

        rightPanel.add(scrollPane, BorderLayout.CENTER);

        // REFRESH BUTTON
        JButton refreshButton = createButton("↻ Refresh Data", BLUE, WHITE);
        refreshButton.addActionListener(e -> {
            loadAdministrators();
            clearFields();
        });

        rightPanel.add(refreshButton, BorderLayout.SOUTH);

        content.add(leftPanel, BorderLayout.WEST);
        content.add(rightPanel, BorderLayout.CENTER);

        main.add(content, BorderLayout.CENTER);
    }

    // FIELD CREATION
    private JTextField addField(JPanel panel, GridBagConstraints gbc, String label) {
        JTextField field = new JTextField();
        addFieldComponent(panel, gbc, label, field);
        return field;
    }

    private void addFieldComponent(
            JPanel panel, GridBagConstraints gbc, String label, JComponent field) {

        JPanel wrapper = new JPanel(new BorderLayout(0, 5));
        wrapper.setOpaque(false);

        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setForeground(MUTED);
        fieldLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        field.setPreferredSize(new Dimension(100, 34));
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBackground(BACKGROUND);
        field.setForeground(WHITE);

        if (field instanceof JTextField) {
            ((JTextField) field).setCaretColor(WHITE);
        }

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(71, 85, 105)),
                BorderFactory.createEmptyBorder(5, 9, 5, 9)
        ));

        wrapper.add(fieldLabel, BorderLayout.NORTH);
        wrapper.add(field, BorderLayout.CENTER);

        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(wrapper, gbc);
    }

    private JPanel createPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(51, 65, 85)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        return panel;
    }

    private JButton createButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(foreground);
        button.setBackground(background);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(11, 12, 11, 12));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    // LOAD ADMINISTRATORS
    private JsonArray readUsers() throws IOException {
        if (!Files.exists(usersFile)) {
            throw new IOException("Users.txt was not found. Make sure it is in the project root folder.");
        }

        String content = Files.readString(usersFile, StandardCharsets.UTF_8);

        if (content.isBlank()) {
            return new JsonArray();
        }

        JsonElement element = JsonParser.parseString(content);

        if (!element.isJsonArray()) {
            throw new IOException("Users.txt does not contain a valid JSON array.");
        }

        return element.getAsJsonArray();
    }

    private void saveUsers(JsonArray users) throws IOException {
        Files.writeString(
                usersFile,
                gson.toJson(users),
                StandardCharsets.UTF_8
        );
    }

    private void loadAdministrators() {
        tableModel.setRowCount(0);

        try {
            JsonArray users = readUsers();

            for (JsonElement element : users) {
                if (!element.isJsonObject()) {
                    continue;
                }

                JsonObject user = element.getAsJsonObject();

                if ("Administrator".equalsIgnoreCase(getValue(user, "role"))) {
                    tableModel.addRow(new Object[]{
                        getValue(user, "username"),
                        getValue(user, "firstName"),
                        getValue(user, "lastName"),
                        getValue(user, "dateJoined"),
                        getValue(user, "email"),
                        getValue(user, "birthDate")
                    });
                }
            }

        } catch (Exception e) {
            showError("Could not load administrators:\n" + e.getMessage());
        }
    }

    private String getValue(JsonObject object, String key) {
        if (object.has(key) && !object.get(key).isJsonNull()) {
            return object.get(key).getAsString();
        }
        return "";
    }

    // SEARCH
    private void filterTable() {
        String search = searchField.getText().trim().toLowerCase();

        table.setRowSorter(new javax.swing.table.TableRowSorter<>(tableModel));

        javax.swing.table.TableRowSorter<DefaultTableModel> sorter =
                (javax.swing.table.TableRowSorter<DefaultTableModel>) table.getRowSorter();

        if (search.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(
                    RowFilter.regexFilter("(?i)" + Pattern.quote(search))
            );
        }
    }

    // SELECT ROW
    private void populateFields(int row) {
        selectedUsername = tableModel.getValueAt(row, 0).toString();

        usernameField.setText(selectedUsername);
        firstNameField.setText(tableModel.getValueAt(row, 1).toString());
        lastNameField.setText(tableModel.getValueAt(row, 2).toString());
        dateJoinedField.setText(tableModel.getValueAt(row, 3).toString());
        emailField.setText(tableModel.getValueAt(row, 4).toString());
        birthDateField.setText(tableModel.getValueAt(row, 5).toString());

        passwordField.setText("");
    }

    // VALIDATION
    private boolean validateFields(boolean requirePassword) {
        String username = usernameField.getText().trim();
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String dateJoined = dateJoinedField.getText().trim();
        String email = emailField.getText().trim();
        String birthDate = birthDateField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || firstName.isEmpty() || lastName.isEmpty()
                || dateJoined.isEmpty() || email.isEmpty() || birthDate.isEmpty()) {
            showError("Please complete all administrator details.");
            return false;
        }

        if (requirePassword && password.isEmpty()) {
            showError("Please enter a password.");
            return false;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            showError("Please enter a valid email address.");
            return false;
        }

        try {
            LocalDate.parse(dateJoined);
            LocalDate.parse(birthDate);
        } catch (DateTimeParseException e) {
            showError("Please enter dates in YYYY-MM-DD format.");
            return false;
        }

        return true;
    }

    private boolean usernameExists(JsonArray users, String username, String ignoredUsername) {
        for (JsonElement element : users) {
            if (!element.isJsonObject()) {
                continue;
            }

            JsonObject user = element.getAsJsonObject();
            String existingUsername = getValue(user, "username");

            if (existingUsername.equalsIgnoreCase(username)
                    && (ignoredUsername == null
                    || !existingUsername.equalsIgnoreCase(ignoredUsername))) {
                return true;
            }
        }

        return false;
    }

    // ADD
    private void addAdministrator() {
        if (!validateFields(true)) {
            return;
        }

        try {
            JsonArray users = readUsers();

            String username = usernameField.getText().trim();

            if (usernameExists(users, username, null)) {
                showError("This username already exists.");
                return;
            }

            JsonObject newUser = new JsonObject();
            newUser.addProperty("username", username);
            newUser.addProperty("firstName", firstNameField.getText().trim());
            newUser.addProperty("lastName", lastNameField.getText().trim());
            newUser.addProperty("dateJoined", dateJoinedField.getText().trim());
            newUser.addProperty("email", emailField.getText().trim());
            newUser.addProperty("birthDate", birthDateField.getText().trim());
            newUser.addProperty("loginPassword",
                    new String(passwordField.getPassword()).trim());
            newUser.addProperty("role", "Administrator");

            users.add(newUser);
            saveUsers(users);

            JOptionPane.showMessageDialog(this,
                    "Administrator added successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            loadAdministrators();
            clearFields();

        } catch (Exception e) {
            showError("Could not add administrator:\n" + e.getMessage());
        }
    }

    // UPDATE
    private void updateAdministrator() {
        if (selectedUsername == null) {
            showError("Please select an administrator from the table first.");
            return;
        }

        if (!validateFields(false)) {
            return;
        }

        try {
            JsonArray users = readUsers();

            String newUsername = usernameField.getText().trim();

            if (usernameExists(users, newUsername, selectedUsername)) {
                showError("This username is already used by another account.");
                return;
            }

            boolean updated = false;

            for (JsonElement element : users) {
                if (!element.isJsonObject()) {
                    continue;
                }

                JsonObject user = element.getAsJsonObject();

                if (getValue(user, "username").equals(selectedUsername)
                        && "Administrator".equalsIgnoreCase(getValue(user, "role"))) {

                    user.addProperty("username", newUsername);
                    user.addProperty("firstName", firstNameField.getText().trim());
                    user.addProperty("lastName", lastNameField.getText().trim());
                    user.addProperty("dateJoined", dateJoinedField.getText().trim());
                    user.addProperty("email", emailField.getText().trim());
                    user.addProperty("birthDate", birthDateField.getText().trim());

                    String password = new String(passwordField.getPassword()).trim();

                    if (!password.isEmpty()) {
                        user.addProperty("loginPassword", password);
                    }

                    updated = true;
                    break;
                }
            }

            if (!updated) {
                showError("Administrator record could not be found.");
                return;
            }

            saveUsers(users);

            JOptionPane.showMessageDialog(this,
                    "Administrator updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            loadAdministrators();
            clearFields();

        } catch (Exception e) {
            showError("Could not update administrator:\n" + e.getMessage());
        }
    }

    // DELETE
    private void deleteAdministrator() {
        if (selectedUsername == null) {
            showError("Please select an administrator from the table first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete administrator "
                        + selectedUsername + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            JsonArray users = readUsers();
            JsonArray updatedUsers = new JsonArray();

            boolean deleted = false;

            for (JsonElement element : users) {
                if (!element.isJsonObject()) {
                    updatedUsers.add(element);
                    continue;
                }

                JsonObject user = element.getAsJsonObject();

                boolean isSelectedAdministrator =
                        getValue(user, "username").equals(selectedUsername)
                        && "Administrator".equalsIgnoreCase(getValue(user, "role"));

                if (isSelectedAdministrator && !deleted) {
                    deleted = true;
                } else {
                    updatedUsers.add(element);
                }
            }

            if (!deleted) {
                showError("Administrator record could not be found.");
                return;
            }

            saveUsers(updatedUsers);

            JOptionPane.showMessageDialog(this,
                    "Administrator deleted successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            loadAdministrators();
            clearFields();

        } catch (Exception e) {
            showError("Could not delete administrator:\n" + e.getMessage());
        }
    }

    // CLEAR
    private void clearFields() {
        usernameField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        dateJoinedField.setText("");
        emailField.setText("");
        birthDateField.setText("");
        passwordField.setText("");

        selectedUsername = null;
        table.clearSelection();
    }
        // SHOW ERROR MESSAGE
    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Administrator Management",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // MAIN METHOD - ALLOWS INDEPENDENT TESTING
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new AdministratorManagement().setVisible(true);
        });
    }

}

    


/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Code;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.*;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author shahuruahmed
 */
public class ManageStaff extends javax.swing.JFrame {

    private static final String USERS_FILE = "Users.txt";

    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting().create();

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ManageStaff.class.getName());

    /**
     * Creates new form ManageStaff
     */
    public ManageStaff() {
        initComponents();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        tblStaff.setModel(new DefaultTableModel(
                new String[]{
                    "Username", "First Name", "Last Name",
                    "Date Joined", "Email", "Birth Date", "Role"
                }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        loadStaff();
        designStaffPage();
        
    }
    private void designStaffPage() {

    setTitle("Manage Staff");
    setExtendedState(MAXIMIZED_BOTH);

    getContentPane().setBackground(
        new java.awt.Color(8, 24, 46)
    );

    applyStaffTheme(getContentPane());

    tblStaff.setBackground(new java.awt.Color(18, 40, 65));
    tblStaff.setForeground(java.awt.Color.WHITE);
    tblStaff.setRowHeight(35);
    tblStaff.setFont(new java.awt.Font("Arial", 0, 14));

    tblStaff.setGridColor(new java.awt.Color(40, 75, 110));

    tblStaff.setSelectionBackground(
        new java.awt.Color(0, 110, 180)
    );

    tblStaff.setSelectionForeground(java.awt.Color.WHITE);

    tblStaff.getTableHeader().setBackground(
        new java.awt.Color(5, 45, 120)
    );

    tblStaff.getTableHeader().setForeground(
        java.awt.Color.WHITE
    );

    tblStaff.getTableHeader().setFont(
        new java.awt.Font("Arial", 1, 14)
    );

    tblStaff.setFillsViewportHeight(true);
    improveStaffLayout();
}
private void improveStaffLayout() {

    javax.swing.JPanel main = new javax.swing.JPanel(
        new java.awt.BorderLayout(25, 30)
    );

    main.setBackground(new java.awt.Color(8, 24, 46));

    main.setBorder(
        javax.swing.BorderFactory.createEmptyBorder(35, 40, 35, 40)
    );

    javax.swing.JLabel heading = new javax.swing.JLabel(
        "MANAGE STAFF",
        javax.swing.SwingConstants.CENTER
    );

    heading.setFont(new java.awt.Font("Arial", 1, 32));
    heading.setForeground(java.awt.Color.WHITE);

    main.add(heading, java.awt.BorderLayout.NORTH);

    javax.swing.JPanel form = new javax.swing.JPanel(
        new java.awt.GridLayout(8, 2, 15, 18)
    );

    form.setOpaque(false);

    String[] labels = {
        "Username", "First Name", "Last Name",
        "Date Joined", "Email", "Birth Date",
        "Password", "Role"
    };

    java.awt.Component[] fields = {
        txtUsername, txtFirstName, txtLastName,
        txtDateJoined, txtEmail, txtBirthDate,
        txtPassword, cmbRole
    };

    for (int i = 0; i < labels.length; i++) {

        javax.swing.JLabel label =
            new javax.swing.JLabel(labels[i]);

        label.setForeground(java.awt.Color.WHITE);
        label.setFont(new java.awt.Font("Arial", 1, 15));

        form.add(label);
        form.add(fields[i]);
    }

    form.setPreferredSize(new java.awt.Dimension(360, 420));

    javax.swing.JPanel left = new javax.swing.JPanel(
        new java.awt.BorderLayout()
    );

    left.setOpaque(false);
    left.add(form, java.awt.BorderLayout.NORTH);

    javax.swing.JPanel content = new javax.swing.JPanel(
        new java.awt.BorderLayout(30, 0)
    );

    content.setOpaque(false);

    content.add(left, java.awt.BorderLayout.WEST);
    content.add(jScrollPane1, java.awt.BorderLayout.CENTER);

    jScrollPane1.setBorder(
        javax.swing.BorderFactory.createLineBorder(
            new java.awt.Color(0, 170, 220), 2
        )
    );

    tblStaff.setAutoResizeMode(
        javax.swing.JTable.AUTO_RESIZE_OFF
    );

    int[] widths = {110, 120, 120, 120, 220, 120, 150};

    for (int i = 0; i < widths.length; i++) {
        tblStaff.getColumnModel().getColumn(i)
            .setPreferredWidth(widths[i]);
    }

    tblStaff.getTableHeader().setDefaultRenderer(
        new javax.swing.table.DefaultTableCellRenderer() {

            @Override
            public java.awt.Component getTableCellRendererComponent(
                javax.swing.JTable table, Object value,
                boolean selected, boolean focus,
                int row, int column) {

                super.getTableCellRendererComponent(
                    table, value, selected, focus, row, column
                );

                setBackground(new java.awt.Color(5, 45, 120));
                setForeground(java.awt.Color.WHITE);
                setFont(new java.awt.Font("Arial", 1, 14));
                setHorizontalAlignment(CENTER);
                setOpaque(true);

                return this;
            }
        }
    );

    tblStaff.getTableHeader().setPreferredSize(
        new java.awt.Dimension(0, 40)
    );

    main.add(content, java.awt.BorderLayout.CENTER);

    javax.swing.JPanel buttons = new javax.swing.JPanel(
        new java.awt.GridLayout(1, 6, 20, 0)
    );

    buttons.setOpaque(false);

    javax.swing.JButton[] actions = {
        btnAdd, btnView, btnSearch,
        btnUpdate, btnDelete, btnBack
    };

    for (javax.swing.JButton button : actions) {
        button.setPreferredSize(new java.awt.Dimension(120, 50));
        buttons.add(button);
    }

    main.add(buttons, java.awt.BorderLayout.SOUTH);

    setContentPane(main);
    revalidate();
    repaint();
}
private void applyStaffTheme(java.awt.Container container) {

    for (java.awt.Component component : container.getComponents()) {

        if (component instanceof javax.swing.JLabel) {

            javax.swing.JLabel label =
                (javax.swing.JLabel) component;

            label.setForeground(java.awt.Color.WHITE);
            label.setFont(new java.awt.Font("Arial", 1, 15));

            if ("Manage Staff".equalsIgnoreCase(label.getText())) {
                label.setFont(new java.awt.Font("Arial", 1, 30));
            }

        } else if (component instanceof javax.swing.JButton) {

            javax.swing.JButton button =
                (javax.swing.JButton) component;

            button.setBackground(new java.awt.Color(5, 45, 120));
            button.setForeground(java.awt.Color.WHITE);
            button.setFont(new java.awt.Font("Arial", 1, 15));
            button.setFocusPainted(false);
            button.setOpaque(true);
            button.setContentAreaFilled(true);

            button.setBorder(
                javax.swing.BorderFactory.createLineBorder(
                    new java.awt.Color(0, 170, 220), 2
                )
            );

            button.setCursor(new java.awt.Cursor(
                java.awt.Cursor.HAND_CURSOR
            ));

        } else if (component instanceof javax.swing.JTextField) {

            javax.swing.JTextField field =
                (javax.swing.JTextField) component;

            field.setBackground(new java.awt.Color(22, 45, 70));
            field.setForeground(java.awt.Color.WHITE);
            field.setCaretColor(java.awt.Color.WHITE);
            field.setFont(new java.awt.Font("Arial", 0, 15));

            field.setBorder(
                javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(
                        new java.awt.Color(0, 150, 200)
                    ),
                    javax.swing.BorderFactory.createEmptyBorder(
                        4, 8, 4, 8
                    )
                )
            );

        } else if (component instanceof javax.swing.JComboBox) {

            component.setBackground(new java.awt.Color(22, 45, 70));
            component.setForeground(java.awt.Color.WHITE);

        } else if (component instanceof javax.swing.JPanel
                || component instanceof javax.swing.JViewport) {

            component.setBackground(new java.awt.Color(8, 24, 46));
        }

        if (component instanceof java.awt.Container
                && !(component instanceof javax.swing.JComponent
                && !(component instanceof javax.swing.JPanel)
                && !(component instanceof javax.swing.JScrollPane)
                && !(component instanceof javax.swing.JViewport))) {

            applyStaffTheme((java.awt.Container) component);
        }
    }
}

    private JsonArray readUsers() throws IOException {
        try (Reader reader = new FileReader(USERS_FILE)) {
            return JsonParser.parseReader(reader).getAsJsonArray();
        }
    }

    private void saveUsers(JsonArray users) throws IOException {
        java.nio.file.Path target
                = java.nio.file.Paths.get(USERS_FILE).toAbsolutePath();

        java.nio.file.Path temp
                = java.nio.file.Files.createTempFile(
                        target.getParent(), "users-", ".tmp");

        try {
            try (Writer writer = new FileWriter(temp.toFile())) {
                gson.toJson(users, writer);
            }

            java.nio.file.Files.move(temp, target,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } finally {
            java.nio.file.Files.deleteIfExists(temp);
        }
    }

    private boolean isStaff(JsonObject user) {
        String role = user.get("role").getAsString();

        return role.equals("Instructor")
                || role.equals("Manager")
                || role.equals("Facilities_officer")
                || role.equals("Attendance_officer");
    }

    private void loadStaff() {
        displayStaff("");
    }

    private void displayStaff(String keyword) {
        DefaultTableModel model
                = (DefaultTableModel) tblStaff.getModel();

        model.setRowCount(0);

        try {
            JsonArray users = readUsers();

            for (JsonElement element : users) {
                JsonObject user = element.getAsJsonObject();

                if (!isStaff(user)) {
                    continue;
                }

                String username
                        = user.get("username").getAsString();

                String firstName
                        = user.get("firstName").getAsString();

                String lastName
                        = user.get("lastName").getAsString();

                String searchText
                        = username + " " + firstName + " " + lastName;

                if (!searchText.toLowerCase().contains(
                        keyword.toLowerCase())) {
                    continue;
                }

                model.addRow(new Object[]{
                    username,
                    firstName,
                    lastName,
                    user.get("dateJoined").getAsString(),
                    user.get("email").getAsString(),
                    user.get("birthDate").getAsString(),
                    user.get("role").getAsString()
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading staff: " + e.getMessage());
        }
    }

    private void clearFields() {
        txtUsername.setText("");
        txtFirstName.setText("");
        txtLastName.setText("");
        txtDateJoined.setText("");
        txtEmail.setText("");
        txtBirthDate.setText("");
        txtPassword.setText("");
        cmbRole.setSelectedIndex(0);
    }

    private String selectedRole() {
        String role = cmbRole.getSelectedItem().toString();

        if (role.equals("Facilities Officer")) {
            return "Facilities_officer";
        }

        if (role.equals("Attendance Officer")) {
            return "Attendance_officer";
        }

        return role;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        txtFirstName = new javax.swing.JTextField();
        txtLastName = new javax.swing.JTextField();
        txtDateJoined = new javax.swing.JTextField();
        txtEmail = new javax.swing.JTextField();
        txtBirthDate = new javax.swing.JTextField();
        txtPassword = new javax.swing.JPasswordField();
        cmbRole = new javax.swing.JComboBox<>();
        btnAdd = new javax.swing.JButton();
        btnView = new javax.swing.JButton();
        btnSearch = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblStaff = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("                Manage Staff");

        jLabel2.setText("Username");

        jLabel3.setText("First Name");

        jLabel4.setText("Last Name");

        jLabel5.setText("Date Joined");

        jLabel6.setText("Email");

        jLabel7.setText("Birth Date");

        jLabel8.setText("Password");

        jLabel9.setText("Role");

        txtUsername.addActionListener(this::txtUsernameActionPerformed);

        cmbRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Instructor", "Manager", "Facilities Officer", "Attendance Officer" }));

        btnAdd.setText("Add");
        btnAdd.addActionListener(this::btnAddActionPerformed);

        btnView.setText("View");
        btnView.addActionListener(this::btnViewActionPerformed);

        btnSearch.setText("Search");
        btnSearch.addActionListener(this::btnSearchActionPerformed);

        btnUpdate.setText("Update");
        btnUpdate.addActionListener(this::btnUpdateActionPerformed);

        btnDelete.setText("Delete");
        btnDelete.addActionListener(this::btnDeleteActionPerformed);

        btnBack.setText("Back");
        btnBack.addActionListener(this::btnBackActionPerformed);

        tblStaff.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Username", "First Name", "Last Name", "Date Joined", "Email", "Birth Date", "Role"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblStaff);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(394, 394, 394)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 223, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, 118, Short.MAX_VALUE)
                                .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(54, 54, 54)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtLastName, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(txtUsername)
                                    .addComponent(txtFirstName)
                                    .addComponent(txtDateJoined)
                                    .addComponent(txtEmail)
                                    .addComponent(txtBirthDate)
                                    .addComponent(txtPassword)
                                    .addComponent(cmbRole, 0, 190, Short.MAX_VALUE))
                                .addGap(43, 43, 43)
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(37, 37, 37)
                                .addComponent(btnView, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(41, 41, 41)
                                .addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(46, 46, 46)
                                .addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(41, 41, 41)
                                .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 24, Short.MAX_VALUE)
                                .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(600, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(34, 34, 34)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(12, 12, 12)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(txtFirstName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel4)
                            .addComponent(txtLastName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5)
                            .addComponent(txtDateJoined, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel7)
                            .addComponent(txtBirthDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel8)
                            .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel9)
                            .addComponent(cmbRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 312, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 67, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnView, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(25, 25, 25))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtUsernameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtUsernameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtUsernameActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        String username = txtUsername.getText().trim();

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Enter the username to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this staff?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            JsonArray users = readUsers();
            boolean found = false;

            for (int i = 0; i < users.size(); i++) {
                JsonObject user = users.get(i).getAsJsonObject();

                if (isStaff(user)
                        && user.get("username").getAsString()
                                .equalsIgnoreCase(username)) {

                    users.remove(i);
                    found = true;
                    break;
                }
            }

            if (found) {
                saveUsers(users);
                loadStaff();
                clearFields();

                JOptionPane.showMessageDialog(this,
                        "Staff deleted successfully.");
            } else {
                JOptionPane.showMessageDialog(this,
                        "Staff not found.");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error deleting staff: " + e.getMessage());
        }
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        String username = txtUsername.getText().trim();
        String firstName = txtFirstName.getText().trim();
        String lastName = txtLastName.getText().trim();
        String dateJoined = txtDateJoined.getText().trim();
        String email = txtEmail.getText().trim();
        String birthDate = txtBirthDate.getText().trim();
        String password = new String(txtPassword.getPassword());
        String role = selectedRole();

        if (username.isEmpty() || firstName.isEmpty()
                || lastName.isEmpty() || dateJoined.isEmpty()
                || email.isEmpty() || birthDate.isEmpty()
                || password.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please fill in all fields.");
            return;
        }
// Validate first name and last name
if (!firstName.matches("[\\p{L} .'-]+")
        || !lastName.matches("[\\p{L} .'-]+")) {
    JOptionPane.showMessageDialog(this,
            "Please enter valid first and last names.");
    return;
}

// Validate email
if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
    JOptionPane.showMessageDialog(this,
            "Please enter a valid email address.");
    return;
}

// Validate dates
try {
    java.time.LocalDate joined =
            java.time.LocalDate.parse(dateJoined);

    java.time.LocalDate birth =
            java.time.LocalDate.parse(birthDate);

    java.time.LocalDate today =
            java.time.LocalDate.now();

    if (birth.isAfter(today)
            || joined.isAfter(today)
            || !birth.isBefore(joined)) {
        JOptionPane.showMessageDialog(this,
                "Please enter valid birth and joining dates.");
        return;
    }

} catch (java.time.format.DateTimeParseException e) {
    JOptionPane.showMessageDialog(this,
            "Invalid date. Use YYYY-MM-DD format.");
    return;
}
        try {
            JsonArray users = readUsers();

            for (JsonElement element : users) {
                JsonObject user = element.getAsJsonObject();

                if (user.get("username").getAsString()
                        .equalsIgnoreCase(username)) {

                    JOptionPane.showMessageDialog(this,
                            "Username already exists.");
                    return;
                }
            }

            JsonObject newUser = new JsonObject();

            newUser.addProperty("username", username);
            newUser.addProperty("firstName", firstName);
            newUser.addProperty("lastName", lastName);
            newUser.addProperty("dateJoined", dateJoined);
            newUser.addProperty("email", email);
            newUser.addProperty("birthDate", birthDate);
            newUser.addProperty("loginPassword", password);
            newUser.addProperty("role", role);

            if (!isStaff(newUser)) {
                JOptionPane.showMessageDialog(this,
                        "Please select a valid staff role.");
                return;
            }

            users.add(newUser);
            saveUsers(users);

            JOptionPane.showMessageDialog(this,
                    "Staff added successfully.");

            loadStaff();
            clearFields();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error adding staff: " + e.getMessage());
        }
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        this.dispose();
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnViewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewActionPerformed
        loadStaff();
    }//GEN-LAST:event_btnViewActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        String keyword = JOptionPane.showInputDialog(
                this, "Enter username or staff name:");

        if (keyword != null) {
            displayStaff(keyword.trim());
        }
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        String username = txtUsername.getText().trim();

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Enter the username of the staff to update.");
            return;
        }

        try {
            JsonArray users = readUsers();
            boolean found = false;

            for (JsonElement element : users) {
                JsonObject user = element.getAsJsonObject();

                if (isStaff(user)
                        && user.get("username").getAsString()
                                .equalsIgnoreCase(username)) {
String firstName = txtFirstName.getText().trim();
String lastName = txtLastName.getText().trim();
String email = txtEmail.getText().trim();
String dateJoined = txtDateJoined.getText().trim();
String birthDate = txtBirthDate.getText().trim();

// Validate names
if ((!firstName.isEmpty() && !firstName.matches("[\\p{L} .'-]+"))
        || (!lastName.isEmpty() && !lastName.matches("[\\p{L} .'-]+"))) {
    JOptionPane.showMessageDialog(this,
            "Please enter valid first and last names.");
    return;
}

// Validate email
if (!email.isEmpty() && !email.matches(
        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
    JOptionPane.showMessageDialog(this,
            "Please enter a valid email address.");
    return;
}

// Validate dates
try {
    java.time.LocalDate joined = java.time.LocalDate.parse(
            dateJoined.isEmpty()
            ? user.get("dateJoined").getAsString()
            : dateJoined);

    java.time.LocalDate birth = java.time.LocalDate.parse(
            birthDate.isEmpty()
            ? user.get("birthDate").getAsString()
            : birthDate);

    java.time.LocalDate today = java.time.LocalDate.now();

    if (joined.isAfter(today)
            || birth.isAfter(today)
            || !birth.isBefore(joined)) {
        JOptionPane.showMessageDialog(this,
                "Please enter valid birth and joining dates.");
        return;
    }

} catch (java.time.format.DateTimeParseException e) {
    JOptionPane.showMessageDialog(this,
            "Invalid date. Use YYYY-MM-DD format.");
    return;
}
                    if (!txtFirstName.getText().trim().isEmpty()) {
                        user.addProperty("firstName",
                                txtFirstName.getText().trim());
                    }

                    if (!txtLastName.getText().trim().isEmpty()) {
                        user.addProperty("lastName",
                                txtLastName.getText().trim());
                    }

                    if (!txtDateJoined.getText().trim().isEmpty()) {
                        user.addProperty("dateJoined",
                                txtDateJoined.getText().trim());
                    }

                    if (!txtEmail.getText().trim().isEmpty()) {
                        user.addProperty("email",
                                txtEmail.getText().trim());
                    }

                    if (!txtBirthDate.getText().trim().isEmpty()) {
                        user.addProperty("birthDate",
                                txtBirthDate.getText().trim());
                    }

                    String password
                            = new String(txtPassword.getPassword());

                    if (!password.isEmpty()) {
                        user.addProperty("loginPassword", password);
                    }

                    found = true;
                    break;
                }
            }

            if (found) {
                saveUsers(users);
                loadStaff();
                clearFields();

                JOptionPane.showMessageDialog(this,
                        "Staff updated successfully.");
            } else {
                JOptionPane.showMessageDialog(this,
                        "Staff not found.");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error updating staff: " + e.getMessage());
        }
    }//GEN-LAST:event_btnUpdateActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new ManageStaff().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JButton btnView;
    private javax.swing.JComboBox<String> cmbRole;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblStaff;
    private javax.swing.JTextField txtBirthDate;
    private javax.swing.JTextField txtDateJoined;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtFirstName;
    private javax.swing.JTextField txtLastName;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}

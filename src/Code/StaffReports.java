package Code;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import com.google.gson.*;

public class StaffReports extends JFrame {

    private JTable staffTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField searchField;
    private JComboBox<String> roleFilter;

    private int instructorCount = 0;
    private int facilitiesCount = 0;
    private int attendanceCount = 0;

    private JLabel instructorValueLabel;
    private JLabel facilitiesValueLabel;
    private JLabel attendanceValueLabel;

    private PieChartPanel pieChart;

    private final Color background = new Color(12, 27, 45);
    private final Color panelColor = new Color(21, 45, 70);
    private final Color blue = new Color(25, 65, 145);
    private final Color cyan = new Color(0, 190, 230);

    public StaffReports() {

        setTitle("SDAMS | Staff Reports");
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        buildUI();
        loadStaffData();
    }

    private void buildUI() {

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(background);
        main.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel heading = new JLabel("STAFF REPORTS");
        heading.setFont(new Font("Arial", Font.BOLD, 30));
        heading.setForeground(Color.WHITE);
        heading.setHorizontalAlignment(SwingConstants.CENTER);

        main.add(heading, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(12, 12));
        center.setBackground(background);

        // STATISTICS

        JPanel stats = new JPanel(new GridLayout(1, 3, 15, 0));
        stats.setBackground(background);

        stats.add(createStatCard("Instructors", 1));
        stats.add(createStatCard("Facilities Officers", 2));
        stats.add(createStatCard("Attendance Officers", 3));

        center.add(stats, BorderLayout.NORTH);

        // SEARCH AND FILTER

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        filterPanel.setBackground(background);

        JLabel searchLabel = new JLabel("Search Staff:");
        searchLabel.setForeground(Color.WHITE);

        searchField = new JTextField(22);

        JLabel roleLabel = new JLabel("Filter by Role:");
        roleLabel.setForeground(Color.WHITE);

        roleFilter = new JComboBox<>(new String[]{
            "All Staff",
            "Instructor",
            "Facilities_officer",
            "Attendance_officer"
        });

        filterPanel.add(searchLabel);
        filterPanel.add(searchField);
        filterPanel.add(roleLabel);
        filterPanel.add(roleFilter);

        // TABLE

        String[] columns = {
            "Username", "First Name", "Last Name",
            "Date Joined", "Email", "Role"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        staffTable = new JTable(tableModel);
        staffTable.setRowHeight(30);
        staffTable.setFont(new Font("Arial", Font.PLAIN, 13));

        staffTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        staffTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        sorter = new TableRowSorter<>(tableModel);
        staffTable.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(staffTable);

        JPanel tableSection = new JPanel(new BorderLayout());
        tableSection.setBackground(background);
        tableSection.add(filterPanel, BorderLayout.NORTH);
        tableSection.add(scrollPane, BorderLayout.CENTER);

        // PIE CHART

        pieChart = new PieChartPanel();

        JPanel chartContainer = new JPanel(new BorderLayout());
        chartContainer.setBackground(panelColor);
        chartContainer.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(cyan),
                "Staff Distribution"
            )
        );

        chartContainer.add(pieChart, BorderLayout.CENTER);
        chartContainer.setPreferredSize(new Dimension(1000, 170));

        JPanel lowerSection = new JPanel(new BorderLayout(10, 10));
        lowerSection.setBackground(background);
        lowerSection.add(tableSection, BorderLayout.CENTER);
        lowerSection.add(chartContainer, BorderLayout.SOUTH);

        center.add(lowerSection, BorderLayout.CENTER);

        // BUTTONS

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 20, 10)
        );

        buttons.setBackground(background);

        JButton refreshButton = createButton("Refresh");
        JButton exportButton = createButton("Export CSV");
        JButton backButton = createButton("Back");

        refreshButton.addActionListener(e -> loadStaffData());

        exportButton.addActionListener(e -> exportCSV());

        backButton.addActionListener(e -> dispose());

        buttons.add(refreshButton);
        buttons.add(exportButton);
        buttons.add(backButton);

        main.add(center, BorderLayout.CENTER);
        main.add(buttons, BorderLayout.SOUTH);

        add(main);

        // SEARCH LISTENER

        searchField.getDocument().addDocumentListener(
            new DocumentListener() {

                public void insertUpdate(DocumentEvent e) {
                    applyFilters();
                }

                public void removeUpdate(DocumentEvent e) {
                    applyFilters();
                }

                public void changedUpdate(DocumentEvent e) {
                    applyFilters();
                }
            }
        );

        roleFilter.addActionListener(e -> applyFilters());
    }

    private JPanel createStatCard(String title, int number) {

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(blue);
        card.setBorder(BorderFactory.createLineBorder(cyan, 2));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel valueLabel = new JLabel("0");
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 32));
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        if (number == 1) {
            instructorValueLabel = valueLabel;
        } else if (number == 2) {
            facilitiesValueLabel = valueLabel;
        } else {
            attendanceValueLabel = valueLabel;
        }

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(blue);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(cyan, 2));
        button.setPreferredSize(new Dimension(145, 42));

        return button;
    }

    // LOAD STAFF DATA

    private void loadStaffData() {

        tableModel.setRowCount(0);

        instructorCount = 0;
        facilitiesCount = 0;
        attendanceCount = 0;

        try (Reader reader = Files.newBufferedReader(
                Path.of("Users.txt"))) {

            JsonArray users =
                JsonParser.parseReader(reader).getAsJsonArray();

            for (JsonElement element : users) {

                JsonObject user = element.getAsJsonObject();

                String role = user.get("role").getAsString();

                if (role.equals("Instructor")
                        || role.equals("Facilities_officer")
                        || role.equals("Attendance_officer")) {

                    tableModel.addRow(new Object[]{
                        user.get("username").getAsString(),
                        user.get("firstName").getAsString(),
                        user.get("lastName").getAsString(),
                        user.get("dateJoined").getAsString(),
                        user.get("email").getAsString(),
                        role
                    });

                    switch (role) {

                        case "Instructor":
                            instructorCount++;
                            break;

                        case "Facilities_officer":
                            facilitiesCount++;
                            break;

                        case "Attendance_officer":
                            attendanceCount++;
                            break;
                    }
                }
            }

            instructorValueLabel.setText(
                String.valueOf(instructorCount)
            );

            facilitiesValueLabel.setText(
                String.valueOf(facilitiesCount)
            );

            attendanceValueLabel.setText(
                String.valueOf(attendanceCount)
            );

            pieChart.repaint();
            applyFilters();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Error loading staff data: " + e.getMessage()
            );
        }
    }

    // SEARCH AND ROLE FILTER

    private void applyFilters() {

        if (sorter == null) {
            return;
        }

        ArrayList<RowFilter<Object, Object>> filters =
            new ArrayList<>();

        String search = searchField.getText().trim();

        if (!search.isEmpty()) {
            filters.add(
                RowFilter.regexFilter(
                    "(?i)" + java.util.regex.Pattern.quote(search)
                )
            );
        }

        String selectedRole =
            (String) roleFilter.getSelectedItem();

        if (!"All Staff".equals(selectedRole)) {

            filters.add(
                RowFilter.regexFilter(
                    "^" + java.util.regex.Pattern.quote(selectedRole) + "$",
                    5
                )
            );
        }

        if (filters.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.andFilter(filters));
        }
    }

    // EXPORT TO CSV

    private void exportCSV() {

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(
            new File("Staff_Report.csv")
        );

        int result = chooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        try (PrintWriter writer = new PrintWriter(
                new FileWriter(file))) {

            for (int column = 0;
                    column < tableModel.getColumnCount();
                    column++) {

                writer.print(csvEscape(
                    tableModel.getColumnName(column)
                ));

                if (column < tableModel.getColumnCount() - 1) {
                    writer.print(",");
                }
            }

            writer.println();

            for (int row = 0;
                    row < tableModel.getRowCount();
                    row++) {

                for (int column = 0;
                        column < tableModel.getColumnCount();
                        column++) {

                    writer.print(csvEscape(
                        String.valueOf(
                            tableModel.getValueAt(row, column)
                        )
                    ));

                    if (column < tableModel.getColumnCount() - 1) {
                        writer.print(",");
                    }
                }

                writer.println();
            }

            JOptionPane.showMessageDialog(
                this,
                "Staff report exported successfully!"
            );

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                this,
                "Export failed: " + e.getMessage()
            );
        }
    }

    private String csvEscape(String value) {

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // CUSTOM PIE CHART

    private class PieChartPanel extends JPanel {

        public PieChartPanel() {
            setBackground(panelColor);
            setPreferredSize(new Dimension(900, 150));
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            int total = instructorCount
                    + facilitiesCount
                    + attendanceCount;

            if (total == 0) {
                g2.setColor(Color.WHITE);
                g2.drawString("No staff data available", 30, 40);
                g2.dispose();
                return;
            }

            int x = 35;
            int y = 15;
            int size = 115;

            int instructorAngle =
                instructorCount * 360 / total;

            int facilitiesAngle =
                facilitiesCount * 360 / total;

            int attendanceAngle =
                360 - instructorAngle - facilitiesAngle;

            Color instructorColor = new Color(40, 120, 230);
            Color facilitiesColor = new Color(0, 190, 180);
            Color attendanceColor = new Color(240, 160, 45);

            g2.setColor(instructorColor);
            g2.fillArc(x, y, size, size, 0, instructorAngle);

            g2.setColor(facilitiesColor);
            g2.fillArc(
                x, y, size, size,
                instructorAngle, facilitiesAngle
            );

            g2.setColor(attendanceColor);
            g2.fillArc(
                x, y, size, size,
                instructorAngle + facilitiesAngle,
                attendanceAngle
            );

            int legendX = 190;
            int legendY = 35;

            drawLegend(
                g2, instructorColor,
                "Instructors: " + instructorCount,
                legendX, legendY
            );

            drawLegend(
                g2, facilitiesColor,
                "Facilities Officers: " + facilitiesCount,
                legendX, legendY + 35
            );

            drawLegend(
                g2, attendanceColor,
                "Attendance Officers: " + attendanceCount,
                legendX, legendY + 70
            );

            g2.dispose();
        }

        private void drawLegend(
                Graphics2D g2,
                Color color,
                String text,
                int x,
                int y) {

            g2.setColor(color);
            g2.fillRect(x, y - 12, 16, 16);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 13));
            g2.drawString(text, x + 25, y);
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
            new StaffReports().setVisible(true)
        );
    }
}
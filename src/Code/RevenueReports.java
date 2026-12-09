package Code;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import com.google.gson.*;

public class RevenueReports extends JFrame {

    private DefaultTableModel tableModel;
    private JTable paymentTable;
    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField searchField;
    private JComboBox<String> statusFilter;

    private JLabel revenueLabel;
    private JLabel outstandingLabel;
    private JLabel paidLabel;
    private JLabel pendingLabel;

    private double totalRevenue = 0;
    private double outstandingRevenue = 0;

    private int paidCount = 0;
    private int pendingCount = 0;

    private RevenueChart chart;

    private final Color background = new Color(12, 27, 45);
    private final Color blue = new Color(25, 65, 145);
    private final Color cyan = new Color(0, 190, 230);

    public RevenueReports() {

        setTitle("SDAMS | Revenue Reports");
        setSize(1250, 850);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        buildUI();
        loadPayments();
    }

    private void buildUI() {

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(background);
        main.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel heading = new JLabel("REVENUE REPORTS");
        heading.setFont(new Font("Arial", Font.BOLD, 30));
        heading.setForeground(Color.WHITE);
        heading.setHorizontalAlignment(SwingConstants.CENTER);

        main.add(heading, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.setBackground(background);

        // STATISTICS

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setBackground(background);

        stats.add(createCard("Revenue Collected", 1));
        stats.add(createCard("Outstanding Revenue", 2));
        stats.add(createCard("Paid Payments", 3));
        stats.add(createCard("Pending Payments", 4));

        center.add(stats, BorderLayout.NORTH);

        // SEARCH AND FILTER

        JPanel filters = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 12, 10)
        );

        filters.setBackground(background);

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setForeground(Color.WHITE);

        searchField = new JTextField(22);

        JLabel statusLabel = new JLabel("Payment Status:");
        statusLabel.setForeground(Color.WHITE);

        statusFilter = new JComboBox<>(new String[]{
            "All Payments", "Paid", "Pending"
        });

        filters.add(searchLabel);
        filters.add(searchField);
        filters.add(statusLabel);
        filters.add(statusFilter);

        // TABLE

        String[] columns = {
            "Payment ID", "Class ID", "Username",
            "Fee", "Payment Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        paymentTable = new JTable(tableModel);
        paymentTable.setRowHeight(30);

        paymentTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        paymentTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        sorter = new TableRowSorter<>(tableModel);
        paymentTable.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(paymentTable);

        JPanel tableSection = new JPanel(new BorderLayout());
        tableSection.setBackground(background);
        tableSection.add(filters, BorderLayout.NORTH);
        tableSection.add(scrollPane, BorderLayout.CENTER);

        // REVENUE CHART

        chart = new RevenueChart();

        JPanel chartPanel = new JPanel(new BorderLayout());
        chartPanel.setBackground(background);
        chartPanel.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(cyan),
                "Payment Overview"
            )
        );

        chartPanel.add(chart, BorderLayout.CENTER);
        chartPanel.setPreferredSize(new Dimension(1000, 180));

        JPanel lower = new JPanel(new BorderLayout(10, 10));
        lower.setBackground(background);
        lower.add(tableSection, BorderLayout.CENTER);
        lower.add(chartPanel, BorderLayout.SOUTH);

        center.add(lower, BorderLayout.CENTER);

        // BUTTONS

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 20, 10)
        );

        buttons.setBackground(background);

        JButton refreshButton = createButton("Refresh");
        JButton exportButton = createButton("Export CSV");
        JButton backButton = createButton("Back");

        refreshButton.addActionListener(e -> loadPayments());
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

        statusFilter.addActionListener(e -> applyFilters());
    }

    // STATISTIC CARDS

    private JPanel createCard(String title, int number) {

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(blue);
        card.setBorder(BorderFactory.createLineBorder(cyan, 2));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel valueLabel = new JLabel("0");
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 27));
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        switch (number) {
            case 1:
                revenueLabel = valueLabel;
                break;
            case 2:
                outstandingLabel = valueLabel;
                break;
            case 3:
                paidLabel = valueLabel;
                break;
            case 4:
                pendingLabel = valueLabel;
                break;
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
        button.setPreferredSize(new Dimension(150, 42));

        return button;
    }

    // LOAD PAYMENT DATA

    private void loadPayments() {

        tableModel.setRowCount(0);

        totalRevenue = 0;
        outstandingRevenue = 0;
        paidCount = 0;
        pendingCount = 0;

        try (Reader reader = Files.newBufferedReader(
                Path.of("Payments.txt"))) {

            JsonArray payments =
                JsonParser.parseReader(reader).getAsJsonArray();

            for (JsonElement element : payments) {

                JsonObject payment = element.getAsJsonObject();

                String paymentId =
                    payment.get("paymentId").getAsString();

                String classId =
                    payment.get("classId").getAsString();

                String username =
                    payment.get("username").getAsString();

                double fee =
                    payment.get("fee").getAsDouble();

                boolean paid =
                    payment.get("paymentEffected").getAsBoolean();

                String status = paid ? "Paid" : "Pending";

                tableModel.addRow(new Object[]{
                    paymentId,
                    classId,
                    username,
                    String.format(Locale.US, "%.2f", fee),
                    status
                });

                if (paid) {
                    totalRevenue += fee;
                    paidCount++;
                } else {
                    outstandingRevenue += fee;
                    pendingCount++;
                }
            }

            revenueLabel.setText(
                String.format(Locale.US, "%.2f", totalRevenue)
            );

            outstandingLabel.setText(
                String.format(Locale.US, "%.2f", outstandingRevenue)
            );

            paidLabel.setText(String.valueOf(paidCount));
            pendingLabel.setText(String.valueOf(pendingCount));

            chart.repaint();
            applyFilters();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Error loading payment data: " + e.getMessage()
            );
        }
    }

    // SEARCH AND FILTER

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

        String selected =
            (String) statusFilter.getSelectedItem();

        if ("Paid".equals(selected) || "Pending".equals(selected)) {

            filters.add(
                RowFilter.regexFilter(
                    "^" + selected + "$",
                    4
                )
            );
        }

        if (filters.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.andFilter(filters));
        }
    }

    // EXPORT CSV

    private void exportCSV() {

        JFileChooser chooser = new JFileChooser();

        chooser.setSelectedFile(
            new File("Revenue_Report.csv")
        );

        if (chooser.showSaveDialog(this)
                != JFileChooser.APPROVE_OPTION) {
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
                "Revenue report exported successfully!"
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

    // CUSTOM REVENUE CHART

    private class RevenueChart extends JPanel {

        public RevenueChart() {
            setBackground(new Color(21, 45, 70));
            setPreferredSize(new Dimension(1000, 150));
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            int total = paidCount + pendingCount;

            if (total == 0) {
                g2.setColor(Color.WHITE);
                g2.drawString("No payment data available", 30, 40);
                g2.dispose();
                return;
            }

            int x = 35;
            int y = 30;
            int width = Math.max(300, getWidth() - 90);
            int height = 35;

            int paidWidth = (int) (
                width * (paidCount / (double) total)
            );

            g2.setColor(new Color(35, 170, 120));
            g2.fillRect(x, y, paidWidth, height);

            g2.setColor(new Color(220, 80, 75));
            g2.fillRect(
                x + paidWidth,
                y,
                width - paidWidth,
                height
            );

            g2.setFont(new Font("Arial", Font.BOLD, 13));

            g2.setColor(Color.WHITE);

            g2.drawString(
                "Paid: " + paidCount + " payments ("
                    + String.format("%.1f", paidCount * 100.0 / total)
                    + "%)",
                x,
                y + 70
            );

            g2.drawString(
                "Pending: " + pendingCount + " payments ("
                    + String.format("%.1f", pendingCount * 100.0 / total)
                    + "%)",
                x,
                y + 100
            );

            g2.dispose();
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
            new RevenueReports().setVisible(true)
        );
    }
}
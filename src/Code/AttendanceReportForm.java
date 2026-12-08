package Code;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.ButtonGroup;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
public class AttendanceReportForm extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AttendanceReportForm.class.getName());

    private final DefaultTableModel reportModel = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private Map<String, ScheduledClass> classesById = new HashMap<>();   // classId -> class

    public AttendanceReportForm() {
        initComponents();
        setExtendedState(MAXIMIZED_BOTH);
        getContentPane().setBackground(new java.awt.Color(9, 21, 62));   // window background
        setLocationRelativeTo(null);

        reportTable.setModel(reportModel);
        reportTable.setRowHeight(28);

        // only one of the two radio buttons can be selected at a time
        ButtonGroup group = new ButtonGroup();
        group.add(byStudentRadio);
        group.add(byClassRadio);
        byStudentRadio.setSelected(true);
        byStudentRadio.addActionListener(e -> generate());   // switching = rebuild the report
        byClassRadio.addActionListener(e -> generate());

        try {
            for (ScheduledClass c : AttendanceData.loadClasses()) {
                classesById.put(c.getClassId(), c);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not load classes:\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        generate();
    }

     /** Reads a date from a text field. Empty = no limit (null). Wrong format = error. */
    private LocalDate readDate(javax.swing.JTextField field, String name) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(name + " \"" + text + "\" is not a valid date.\nUse yyyy-MM-dd, e.g. 2026-10-19");
        }
    }

    /** Builds the report: one row per student (or per class) with totals and attendance rate. */
    private void generate() {
        // VALIDATION: dates
        LocalDate from;
        LocalDate to;
        try {
            from = readDate(fromField, "From date");
            to = readDate(toField, "To date");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid date", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (from != null && to != null && from.isAfter(to)) {
            JOptionPane.showMessageDialog(this, "From date must be before To date.", "Invalid date", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean byStudent = byStudentRadio.isSelected();

        // one summary per student (key = username) or per class (key = classId)
        // LinkedHashMap keeps the order in which keys were first added
        Map<String, AttendanceSummary> summaries = new LinkedHashMap<>();
        try {
            for (AttendanceRecord r : AttendanceFile.loadAll()) {
                ScheduledClass c = classesById.get(r.getClassId());
                LocalDate classDate = (c == null) ? null : LocalDate.parse(c.getDate());
                if (from != null && (classDate == null || classDate.isBefore(from))) continue;
                if (to != null && (classDate == null || classDate.isAfter(to))) continue;

                String key = byStudent ? r.getUsername() : r.getClassId();
                AttendanceSummary summary = summaries.get(key);
                if (summary == null) {                    // first record for this student/class
                    if (byStudent) {
                        summary = new StudentSummary(r.getUsername(), AttendanceData.fullName(r.getUsername()));
                    } else {
                        summary = new ClassSummary(r.getClassId(),
                                c == null ? "(cancelled)" : c.getClassName(),
                                c == null ? "" : AttendanceData.fullName(c.getInstructor()),
                                c == null ? "" : c.getDate());
                    }
                    summaries.put(key, summary);
                }
                summary.add(r.getStatus());
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not load records:\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // fill the table - the code does not care if a row is a StudentSummary or a ClassSummary
        Reportable example = byStudent ? new StudentSummary("", "") : new ClassSummary("", "", "", "");
        reportModel.setColumnIdentifiers(example.columns());
        reportModel.setRowCount(0);
        int present = 0, late = 0, absent = 0;
        for (AttendanceSummary s : summaries.values()) {
            reportModel.addRow(s.toRow());               // each object builds its own row
            present += s.getPresent();
            late += s.getLate();
            absent += s.getAbsent();
        }

        // overall totals line
        int total = present + late + absent;
        String rate = total == 0 ? "-" : String.format("%.1f%%", (present + late) * 100.0 / total);
        totalsLbl.setText("Records: " + total + "     Present: " + present + "     Late: " + late
                + "     Absent: " + absent + "     Attendance rate: " + rate);
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        reportLbl = new javax.swing.JLabel();
        backBtn = new javax.swing.JButton();
        groupbyLbl = new javax.swing.JLabel();
        byStudentRadio = new javax.swing.JRadioButton();
        fromLbl = new javax.swing.JLabel();
        fromField = new javax.swing.JTextField();
        byClassRadio = new javax.swing.JRadioButton();
        toLbl = new javax.swing.JLabel();
        toField = new javax.swing.JTextField();
        generateBtn = new javax.swing.JButton();
        resetBtn = new javax.swing.JButton();
        totalsLbl = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        reportTable = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setBackground(new java.awt.Color(0, 0, 153));
        setMinimumSize(new java.awt.Dimension(1500, 860));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        reportLbl.setFont(new java.awt.Font("Times New Roman", 0, 48)); // NOI18N
        reportLbl.setForeground(new java.awt.Color(255, 204, 0));
        reportLbl.setText("Attendance Report");
        getContentPane().add(reportLbl, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, -1, -1));

        backBtn.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        backBtn.setText("back");
        backBtn.addActionListener(this::backBtnActionPerformed);
        getContentPane().add(backBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(1350, 20, 130, -1));

        groupbyLbl.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        groupbyLbl.setForeground(new java.awt.Color(255, 255, 255));
        groupbyLbl.setText("Group by");
        getContentPane().add(groupbyLbl, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 90, -1, -1));

        byStudentRadio.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        byStudentRadio.setForeground(new java.awt.Color(255, 255, 255));
        byStudentRadio.setText("By student");
        byStudentRadio.addActionListener(this::byStudentRadioActionPerformed);
        getContentPane().add(byStudentRadio, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 140, -1, -1));

        fromLbl.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        fromLbl.setForeground(new java.awt.Color(255, 255, 255));
        fromLbl.setText("From (yyyy-MM-dd)");
        getContentPane().add(fromLbl, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 110, -1, -1));

        fromField.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        getContentPane().add(fromField, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 140, 270, -1));

        byClassRadio.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        byClassRadio.setForeground(new java.awt.Color(255, 255, 255));
        byClassRadio.setText("By class");
        byClassRadio.addActionListener(this::byClassRadioActionPerformed);
        getContentPane().add(byClassRadio, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 140, -1, -1));

        toLbl.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        toLbl.setForeground(new java.awt.Color(255, 255, 255));
        toLbl.setText("To (yyyy-MM-dd)");
        getContentPane().add(toLbl, new org.netbeans.lib.awtextra.AbsoluteConstraints(840, 110, -1, -1));

        toField.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        getContentPane().add(toField, new org.netbeans.lib.awtextra.AbsoluteConstraints(840, 140, 270, -1));

        generateBtn.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        generateBtn.setText("Generate");
        generateBtn.addActionListener(this::generateBtnActionPerformed);
        getContentPane().add(generateBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(1160, 140, 140, -1));

        resetBtn.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        resetBtn.setText("Reset");
        resetBtn.addActionListener(this::resetBtnActionPerformed);
        getContentPane().add(resetBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(1320, 140, 140, -1));

        totalsLbl.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        totalsLbl.setForeground(new java.awt.Color(255, 204, 0));
        getContentPane().add(totalsLbl, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 220, 1420, 50));

        reportTable.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        reportTable.setForeground(new java.awt.Color(0, 0, 102));
        reportTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(reportTable);

        getContentPane().add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 300, 1360, 560));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void byClassRadioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_byClassRadioActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_byClassRadioActionPerformed

    private void resetBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_resetBtnActionPerformed
        fromField.setText("");
        toField.setText("");
        byStudentRadio.setSelected(true);
        generate();
    }//GEN-LAST:event_resetBtnActionPerformed

    private void byStudentRadioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_byStudentRadioActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_byStudentRadioActionPerformed

    private void generateBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_generateBtnActionPerformed
        generate();
    }//GEN-LAST:event_generateBtnActionPerformed

    private void backBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backBtnActionPerformed
        dispose();
    }//GEN-LAST:event_backBtnActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new AttendanceReportForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton backBtn;
    private javax.swing.JRadioButton byClassRadio;
    private javax.swing.JRadioButton byStudentRadio;
    private javax.swing.JTextField fromField;
    private javax.swing.JLabel fromLbl;
    private javax.swing.JButton generateBtn;
    private javax.swing.JLabel groupbyLbl;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel reportLbl;
    private javax.swing.JTable reportTable;
    private javax.swing.JButton resetBtn;
    private javax.swing.JTextField toField;
    private javax.swing.JLabel toLbl;
    private javax.swing.JLabel totalsLbl;
    // End of variables declaration//GEN-END:variables
}

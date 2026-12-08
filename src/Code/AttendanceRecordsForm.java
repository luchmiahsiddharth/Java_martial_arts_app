package Code;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
public class AttendanceRecordsForm extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AttendanceRecordsForm.class.getName());
    
    private static final String ALL = "All";   // first item of every drop-down = no filter

    // table of records (read only)
    private final DefaultTableModel recordsModel = new DefaultTableModel(
            new String[]{"ID", "Date", "Class", "Discipline", "Instructor", "Student", "Status", "Remarks", "Recorded by", "Recorded at"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private Map<String, ScheduledClass> classesById = new HashMap<>();   // classId -> class, for quick lookup

    public AttendanceRecordsForm() {
        initComponents();
        setExtendedState(MAXIMIZED_BOTH);
        getContentPane().setBackground(new java.awt.Color(9, 21, 62));   // window background - change numbers here
        setLocationRelativeTo(null);
        recordsTable.setModel(recordsModel);
        recordsTable.setRowHeight(28);
        fillDropDowns();
        search();                 // show all records when the window opens
    }

       /** Puts "All" + the real values into the Class, Instructor, Discipline and Status drop-downs. */
    private void fillDropDowns() {
        TreeSet<String> classIds = new TreeSet<>();      // TreeSet = no duplicates + sorted A-Z
        TreeSet<String> instructors = new TreeSet<>();
        TreeSet<String> disciplines = new TreeSet<>();
        try {
            for (ScheduledClass c : AttendanceData.loadClasses()) {
                classesById.put(c.getClassId(), c);
                classIds.add(c.getClassId());
                instructors.add(AttendanceData.fullName(c.getInstructor()));
                disciplines.add(c.getDiscipline());
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not load classes:\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        classBox.setModel(new DefaultComboBoxModel<>(withAll(classIds)));
        instructorBox.setModel(new DefaultComboBoxModel<>(withAll(instructors)));
        disciplineBox.setModel(new DefaultComboBoxModel<>(withAll(disciplines)));
        statusBox.setModel(new DefaultComboBoxModel<>(new String[]{ALL, AttendanceRecord.PRESENT,
            AttendanceRecord.LATE, AttendanceRecord.ABSENT}));
    }

    /** {"C001", "C002"} -> {"All", "C001", "C002"} */
    private String[] withAll(TreeSet<String> values) {
        String[] items = new String[values.size() + 1];
        items[0] = ALL;
        int i = 1;
        for (String v : values) {
            items[i++] = v;
        }
        return items;
    }

    /** Reads a date from a text field. Empty = no limit (null). Wrong format = error. */
    private LocalDate readDate(javax.swing.JTextField field, String name) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(text);                 // expects yyyy-MM-dd
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(name + " \"" + text + "\" is not a valid date.\nUse yyyy-MM-dd, e.g. 2026-10-19");
        }
    }

    /** Shows only the records that match ALL the filters. */
    private void search() {
        // VALIDATION: dates must be real dates, and From must not be after To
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

        String studentText = studentField.getText().trim().toLowerCase();
        String classId = classBox.getSelectedItem().toString();
        String instructor = instructorBox.getSelectedItem().toString();
        String discipline = disciplineBox.getSelectedItem().toString();
        String status = statusBox.getSelectedItem().toString();

        recordsModel.setRowCount(0);
        int total = 0;
        try {
            List<AttendanceRecord> all = AttendanceFile.loadAll();
            total = all.size();
            for (AttendanceRecord r : all) {
                ScheduledClass c = classesById.get(r.getClassId());       // null if the class was cancelled
                String studentName = AttendanceData.fullName(r.getUsername());
                String instructorName = (c == null) ? "" : AttendanceData.fullName(c.getInstructor());
                String classDiscipline = (c == null) ? "" : c.getDiscipline();
                LocalDate classDate = (c == null) ? null : LocalDate.parse(c.getDate());

                // each filter: skip the record if it does not match
                if (!studentText.isEmpty()
                        && !studentName.toLowerCase().contains(studentText)
                        && !r.getUsername().toLowerCase().contains(studentText)) continue;
                if (!classId.equals(ALL) && !classId.equals(r.getClassId())) continue;
                if (!instructor.equals(ALL) && !instructor.equals(instructorName)) continue;
                if (!discipline.equals(ALL) && !discipline.equals(classDiscipline)) continue;
                if (!status.equals(ALL) && !status.equals(r.getStatus())) continue;
                if (from != null && (classDate == null || classDate.isBefore(from))) continue;
                if (to != null && (classDate == null || classDate.isAfter(to))) continue;

                recordsModel.addRow(new Object[]{
                    r.getAttendanceId(),
                    c == null ? "" : c.getDate(),
                    r.getClassId() + " " + (c == null ? "(cancelled)" : c.getClassName()),
                    classDiscipline,
                    instructorName,
                    studentName + " (" + r.getUsername() + ")",
                    r.getStatus(),
                    r.getRemarks(),
                    AttendanceData.fullName(r.getRecordedBy()),
                    r.getRecordedAt()
                });
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not load records:\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        countLbl.setText("Showing " + recordsModel.getRowCount() + " of " + total + " records");
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        AttendanceLbl = new javax.swing.JLabel();
        backBtn = new javax.swing.JButton();
        studentField = new javax.swing.JTextField();
        classBox = new javax.swing.JComboBox<>();
        instructorBox = new javax.swing.JComboBox<>();
        disciplineBox = new javax.swing.JComboBox<>();
        statusBox = new javax.swing.JComboBox<>();
        fromField = new javax.swing.JTextField();
        toField = new javax.swing.JTextField();
        searchBtn = new javax.swing.JButton();
        resetBtn = new javax.swing.JButton();
        countLbl = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        recordsTable = new javax.swing.JTable();
        stLbl = new javax.swing.JLabel();
        clLbl = new javax.swing.JLabel();
        InsLbl = new javax.swing.JLabel();
        disLbl = new javax.swing.JLabel();
        StLbl = new javax.swing.JLabel();
        fromLbl = new javax.swing.JLabel();
        toLbl = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setBackground(new java.awt.Color(0, 0, 102));
        setMinimumSize(new java.awt.Dimension(1500, 840));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        AttendanceLbl.setFont(new java.awt.Font("Times New Roman", 0, 48)); // NOI18N
        AttendanceLbl.setForeground(new java.awt.Color(255, 204, 0));
        AttendanceLbl.setText("Attendance Records");
        getContentPane().add(AttendanceLbl, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 20, -1, -1));

        backBtn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        backBtn.setText("Back");
        backBtn.addActionListener(this::backBtnActionPerformed);
        getContentPane().add(backBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(1430, 20, 90, 40));

        studentField.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        studentField.setOpaque(true);
        getContentPane().add(studentField, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, 250, -1));

        classBox.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        classBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        getContentPane().add(classBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 110, 90, -1));

        instructorBox.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        instructorBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        instructorBox.addActionListener(this::instructorBoxActionPerformed);
        getContentPane().add(instructorBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 110, 140, -1));

        disciplineBox.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        disciplineBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        getContentPane().add(disciplineBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 110, 140, -1));

        statusBox.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        statusBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        getContentPane().add(statusBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 110, 130, -1));

        fromField.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        fromField.addActionListener(this::fromFieldActionPerformed);
        getContentPane().add(fromField, new org.netbeans.lib.awtextra.AbsoluteConstraints(880, 110, 180, -1));

        toField.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        toField.addActionListener(this::toFieldActionPerformed);
        getContentPane().add(toField, new org.netbeans.lib.awtextra.AbsoluteConstraints(1070, 110, 180, -1));

        searchBtn.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        searchBtn.setText("Search");
        searchBtn.addActionListener(this::searchBtnActionPerformed);
        getContentPane().add(searchBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(1270, 110, 110, -1));

        resetBtn.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        resetBtn.setText("Reset");
        resetBtn.addActionListener(this::resetBtnActionPerformed);
        getContentPane().add(resetBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(1390, 110, 100, -1));

        countLbl.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        countLbl.setForeground(new java.awt.Color(255, 255, 255));
        getContentPane().add(countLbl, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 160, 400, 30));

        recordsTable.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        recordsTable.setForeground(new java.awt.Color(0, 0, 0));
        recordsTable.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(recordsTable);

        getContentPane().add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 200, 1380, 640));

        stLbl.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        stLbl.setForeground(new java.awt.Color(255, 204, 0));
        stLbl.setText("Student");
        getContentPane().add(stLbl, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 80, -1, -1));

        clLbl.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        clLbl.setForeground(new java.awt.Color(255, 204, 0));
        clLbl.setText("Class");
        getContentPane().add(clLbl, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 80, 50, -1));

        InsLbl.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        InsLbl.setForeground(new java.awt.Color(255, 204, 0));
        InsLbl.setText("Instructor");
        getContentPane().add(InsLbl, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 80, -1, -1));

        disLbl.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        disLbl.setForeground(new java.awt.Color(255, 204, 0));
        disLbl.setText("Discipline");
        getContentPane().add(disLbl, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 80, -1, -1));

        StLbl.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        StLbl.setForeground(new java.awt.Color(255, 204, 0));
        StLbl.setText("Status");
        getContentPane().add(StLbl, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 80, -1, -1));

        fromLbl.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        fromLbl.setForeground(new java.awt.Color(255, 204, 0));
        fromLbl.setText("From (yyyy-MM-dd)");
        getContentPane().add(fromLbl, new org.netbeans.lib.awtextra.AbsoluteConstraints(880, 80, -1, -1));

        toLbl.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        toLbl.setForeground(new java.awt.Color(255, 204, 0));
        toLbl.setText("To (yyyy-MM-dd)");
        getContentPane().add(toLbl, new org.netbeans.lib.awtextra.AbsoluteConstraints(1070, 80, -1, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void fromFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_fromFieldActionPerformed
        search();
    }//GEN-LAST:event_fromFieldActionPerformed

    private void searchBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBtnActionPerformed
        search();
    }//GEN-LAST:event_searchBtnActionPerformed

    private void instructorBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_instructorBoxActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_instructorBoxActionPerformed

    private void resetBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_resetBtnActionPerformed
        studentField.setText("");
        fromField.setText("");
        toField.setText("");
        classBox.setSelectedIndex(0);       // index 0 = "All"
        instructorBox.setSelectedIndex(0);
        disciplineBox.setSelectedIndex(0);
        statusBox.setSelectedIndex(0);
        search();
    }//GEN-LAST:event_resetBtnActionPerformed

    private void backBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backBtnActionPerformed
        dispose();
    }//GEN-LAST:event_backBtnActionPerformed

    private void toFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_toFieldActionPerformed
        search();
    }//GEN-LAST:event_toFieldActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new AttendanceRecordsForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel AttendanceLbl;
    private javax.swing.JLabel InsLbl;
    private javax.swing.JLabel StLbl;
    private javax.swing.JButton backBtn;
    private javax.swing.JLabel clLbl;
    private javax.swing.JComboBox<String> classBox;
    private javax.swing.JLabel countLbl;
    private javax.swing.JLabel disLbl;
    private javax.swing.JComboBox<String> disciplineBox;
    private javax.swing.JTextField fromField;
    private javax.swing.JLabel fromLbl;
    private javax.swing.JComboBox<String> instructorBox;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable recordsTable;
    private javax.swing.JButton resetBtn;
    private javax.swing.JButton searchBtn;
    private javax.swing.JLabel stLbl;
    private javax.swing.JComboBox<String> statusBox;
    private javax.swing.JTextField studentField;
    private javax.swing.JTextField toField;
    private javax.swing.JLabel toLbl;
    // End of variables declaration//GEN-END:variables
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Code;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;




public class RateInstructor extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(RateInstructor.class.getName());

    // files (all JSON arrays)
    private static final String CLASSES_FILE    = "Martial_Classes.txt";
    private static final String BOOKINGS_FILE   = "Bookings.txt";
    private static final String ATTENDANCE_FILE = "Attendance.txt";
    private static final String RATINGS_FILE    = "Ratings.txt";
    private static final String USERS_FILE      = "Users.txt";   // ASSUMPTION: username, firstName, lastName

    Student currentStudent = (Student) LoginPage.getCurrentUser();

    private final Map<String, String> classInstructor = new HashMap<>();  // classId -> instructor username
    private javax.swing.ButtonGroup scoreGroup;

    
    public RateInstructor() {
        initComponents();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE); 
        setExtendedState(MAXIMIZED_BOTH);
        getContentPane().setBackground(new java.awt.Color(20,20,25));
        setLocationRelativeTo(null);

        if (currentStudent == null) {
            JOptionPane.showMessageDialog(this, "Please log in as a student first.");
            dispose();
            return;
        }

        // only one score (1-5) can be chosen at a time
        scoreGroup = new javax.swing.ButtonGroup();
        scoreGroup.add(jRadioButton1);
        scoreGroup.add(jRadioButton2);
        scoreGroup.add(jRadioButton3);
        scoreGroup.add(jRadioButton4);
        scoreGroup.add(jRadioButton5);

        // wire the controls
        cmbclassid.addActionListener(e -> updateInstructorField());      // pick a class -> instructor fills in
        submitbtn.addActionListener(e -> submitRating());                // Submit button
        SearchRatingbtn.addActionListener(e -> searchRatings());         // Search button
        SearchRating.addActionListener(e -> searchRatings());            // Enter key in the search box

        txtInstructor.setEditable(false);
        SearchRating.setText("Search Ratings");                                        // remove the "Search" placeholder
        SearchRating.setForeground(java.awt.Color.GRAY);
        

        loadBookedClasses();
        loadRatings("");
    }

    
    //  File helpers
    private JsonArray readJsonArray(String file) {
        try (Reader r = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(r).getAsJsonArray();
        } catch (Exception e) {
            return new JsonArray();            // missing or empty file -> empty list
        }
    }

    private void writeJsonArray(String file, JsonArray array) throws IOException {
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            new GsonBuilder().setPrettyPrinting().create().toJson(array, w);
        }
    }

    // next ID = highest existing number + 1  (R005 -> R006)
    private String generateId(JsonArray records, String key, String prefix) {
        int max = 0;
        for (JsonElement el : records) {
            try {
                String id = el.getAsJsonObject().get(key).getAsString();
                max = Math.max(max, Integer.parseInt(id.substring(1)));
            } catch (Exception ignored) { }
        }
        return String.format(prefix + "%03d", max + 1);
    }

    // safe getter: "" if the key is missing or null
    private String getString(JsonObject o, String key) {
        return (o.has(key) && !o.get(key).isJsonNull()) ? o.get(key).getAsString() : "";
    }

    
    //  who can rate which class

    // true if the student has a non-cancelled booking for the class AND was marked present
      private boolean hasAttended(String classId) {
        String username = currentStudent.getUsername();
 
        // 1. the student has a booking for the class that is not cancelled
        boolean booked = false;
        for (JsonElement el : readJsonArray(BOOKINGS_FILE)) {
            JsonObject b = el.getAsJsonObject();
            if (getString(b, "username").equals(username)
                    && getString(b, "classId").equals(classId)
                    && !getString(b, "status").equalsIgnoreCase("Cancelled")) {
                booked = true;
                break;
            }
        }
        if (!booked) return false;
 
        // 2. the instructor marked the student PRESENT for that class
        for (JsonElement el : readJsonArray(ATTENDANCE_FILE)) {
            JsonObject a = el.getAsJsonObject();
            if (getString(a, "classId").equals(classId)
                    && getString(a, "username").equals(username)
                    && getString(a, "status").equalsIgnoreCase("PRESENT")) {
                return true;
            }
        }
        return false;
    }
 

    private boolean alreadyRated(String classId) {
        for (JsonElement el : readJsonArray(RATINGS_FILE)) {
            JsonObject r = el.getAsJsonObject();
            if (getString(r, "classId").equals(classId)
                    && getString(r, "studentUsername").equals(currentStudent.getUsername())) {
                return true;
            }
        }
        return false;
    }

    private String[] getInstructorName(String instructorUsername) {
        for (JsonElement el : readJsonArray(USERS_FILE)) {
            JsonObject u = el.getAsJsonObject();
            if (getString(u, "username").equals(instructorUsername)) {
                return new String[]{getString(u, "firstName"), getString(u, "lastName")};
            }
        }
        return new String[]{instructorUsername, ""};     // fallback: show the username
    }

    private int getSelectedScore() {
        if (jRadioButton1.isSelected()) return 1;
        if (jRadioButton2.isSelected()) return 2;
        if (jRadioButton3.isSelected()) return 3;
        if (jRadioButton4.isSelected()) return 4;
        if (jRadioButton5.isSelected()) return 5;
        return 0;                                        // nothing selected
    }

    
    //  Add a rating
   

    // fill the combo box with classes the student attended and has not rated yet
    private void loadBookedClasses() {
        cmbclassid.removeAllItems();
        classInstructor.clear();

        for (JsonElement el : readJsonArray(CLASSES_FILE)) {
            JsonObject c = el.getAsJsonObject();
            String classId = getString(c, "classId");
            if (hasAttended(classId) && !alreadyRated(classId)) {
                classInstructor.put(classId, getString(c, "instructor"));
                cmbclassid.addItem(classId);
            }
        }

        submitbtn.setEnabled(cmbclassid.getItemCount() > 0);
        updateInstructorField();
    }

    // show the instructor of the selected class
    private void updateInstructorField() {
        String classId = (String) cmbclassid.getSelectedItem();
        if (classId == null) {
            txtInstructor.setText("No attended classes to rate");
            return;
        }
        String[] name = getInstructorName(classInstructor.get(classId));
        txtInstructor.setText((name[0] + " " + name[1]).trim());
    }

    // Submit button
    private void submitRating() {
        String classId = (String) cmbclassid.getSelectedItem();
        if (classId == null) {
            JOptionPane.showMessageDialog(this, "Please select a class.");
            return;
        }
        int score = getSelectedScore();
        if (score == 0) {
            JOptionPane.showMessageDialog(this, "Please choose a rating from 1 to 5.");
            return;
        }

        // safety checks (the lists could be out of date)
        if (!hasAttended(classId)) {
            JOptionPane.showMessageDialog(this, "You can only rate a class you have booked and attended.");
            return;
        }
        if (alreadyRated(classId)) {
            JOptionPane.showMessageDialog(this, "You have already rated this class.");
            return;
        }

        // the instructor comes from the class, never typed by the student
        String[] name = getInstructorName(classInstructor.get(classId));

        JsonArray ratings = readJsonArray(RATINGS_FILE);

        JsonObject rating = new JsonObject();
        rating.addProperty("ratingId", generateId(ratings, "ratingId", "R"));
        rating.addProperty("classId", classId);
        rating.addProperty("instructorFirstName", name[0]);
        rating.addProperty("instructorLastName", name[1]);
        rating.addProperty("rating", score);
        rating.addProperty("studentUsername", currentStudent.getUsername());
       
        ratings.add(rating);

        try {
            writeJsonArray(RATINGS_FILE, ratings);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save rating: " + e.getMessage());
            return;
        }

        JOptionPane.showMessageDialog(this, "Rating submitted!");
        scoreGroup.clearSelection();
        loadBookedClasses();      // the rated class leaves the list
        loadRatings("");          // the new rating appears in the table
    }

    
    //  View / search past ratings
    
    private void searchRatings() {
        String keyword = SearchRating.getText().trim();
        loadRatings(keyword);
        if (jTable1.getRowCount() == 0 && !keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No ratings found for \"" + keyword + "\".");
        }
    }

    
    private void loadRatings(String keyword) {
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);
        String kw = keyword.toLowerCase();

        for (JsonElement el : readJsonArray(RATINGS_FILE)) {
            JsonObject r = el.getAsJsonObject();

            // only this student's own ratings
            if (!getString(r, "studentUsername").equals(currentStudent.getUsername())) continue;

            String id = getString(r, "ratingId");
            String classId = getString(r, "classId");
            String instructor = (getString(r, "instructorFirstName") + " "
                    + getString(r, "instructorLastName")).trim();
            

            if (!kw.isEmpty()
                    && !id.toLowerCase().contains(kw)
                    && !getString(r, "classId").toLowerCase().contains(kw)
                    && !instructor.toLowerCase().contains(kw))
                    continue;

            model.addRow(new Object[]{id, classId, instructor, r.get("rating").getAsInt()});
        }
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel3 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        SearchRating = new javax.swing.JTextField();
        SearchRatingbtn = new javax.swing.JButton();
        jRadioButton1 = new javax.swing.JRadioButton();
        jRadioButton2 = new javax.swing.JRadioButton();
        jRadioButton3 = new javax.swing.JRadioButton();
        jRadioButton4 = new javax.swing.JRadioButton();
        jRadioButton5 = new javax.swing.JRadioButton();
        submitbtn = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();
        cmbclassid = new javax.swing.JComboBox<>();
        jLabel11 = new javax.swing.JLabel();
        txtInstructor = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel3.setFont(new java.awt.Font("Segoe UI Semilight", 1, 36)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Manage Ratings");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 80, -1, -1));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Dynamic Martial Arts Abstract Banner.png"))); // NOI18N
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 2400, 200));

        jLabel2.setText("jLabel2");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 20, -1, -1));

        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Rating");
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 480, -1, -1));

        jLabel7.setFont(new java.awt.Font("Segoe UI Semilight", 1, 18)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Rate Instructor");
        getContentPane().add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 210, 270, 50));

        jLabel8.setFont(new java.awt.Font("Segoe UI Semilight", 1, 18)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("View past Ratings");
        getContentPane().add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 220, -1, -1));

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Rating ID", "ClassID", "Instructor Name", "Rating"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(jTable1);
        if (jTable1.getColumnModel().getColumnCount() > 0) {
            jTable1.getColumnModel().getColumn(0).setResizable(false);
            jTable1.getColumnModel().getColumn(2).setResizable(false);
            jTable1.getColumnModel().getColumn(3).setResizable(false);
        }

        getContentPane().add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 370, 620, 290));

        SearchRating.setText("Search Ratings");
        SearchRating.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                SearchRatingFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                SearchRatingFocusLost(evt);
            }
        });
        SearchRating.addActionListener(this::SearchRatingActionPerformed);
        getContentPane().add(SearchRating, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 300, 450, 30));

        SearchRatingbtn.setText("Search");
        getContentPane().add(SearchRatingbtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(1220, 300, -1, 30));

        jRadioButton1.setForeground(new java.awt.Color(255, 255, 255));
        jRadioButton1.setText(" 1 ");
        jRadioButton1.addActionListener(this::jRadioButton1ActionPerformed);
        getContentPane().add(jRadioButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 510, -1, -1));

        jRadioButton2.setForeground(new java.awt.Color(255, 255, 255));
        jRadioButton2.setText("2 ");
        jRadioButton2.addActionListener(this::jRadioButton2ActionPerformed);
        getContentPane().add(jRadioButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 510, -1, -1));

        jRadioButton3.setForeground(new java.awt.Color(255, 255, 255));
        jRadioButton3.setText("3 ");
        jRadioButton3.addActionListener(this::jRadioButton3ActionPerformed);
        getContentPane().add(jRadioButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 510, -1, -1));

        jRadioButton4.setForeground(new java.awt.Color(255, 255, 255));
        jRadioButton4.setText("4 ");
        jRadioButton4.addActionListener(this::jRadioButton4ActionPerformed);
        getContentPane().add(jRadioButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 510, -1, -1));

        jRadioButton5.setForeground(new java.awt.Color(255, 255, 255));
        jRadioButton5.setText("5 ");
        jRadioButton5.addActionListener(this::jRadioButton5ActionPerformed);
        getContentPane().add(jRadioButton5, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 510, -1, -1));

        submitbtn.setText("Submit");
        submitbtn.addActionListener(this::submitbtnActionPerformed);
        getContentPane().add(submitbtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(540, 590, -1, 30));

        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("ClassID");
        getContentPane().add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 280, -1, -1));

        cmbclassid.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbclassid.addActionListener(this::cmbclassidActionPerformed);
        getContentPane().add(cmbclassid, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 300, 500, 30));

        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setText("Instructor");
        getContentPane().add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 360, -1, -1));

        txtInstructor.setEditable(false);
        txtInstructor.setText("Instructor Name");
        txtInstructor.addActionListener(this::txtInstructorActionPerformed);
        getContentPane().add(txtInstructor, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 380, 500, 30));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void SearchRatingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SearchRatingActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_SearchRatingActionPerformed

    private void submitbtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_submitbtnActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_submitbtnActionPerformed

    private void jRadioButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRadioButton5ActionPerformed
        // TODO add your handling code here:private void cmbClassActionPerformed(java.awt.event.ActionEvent evt) {
    
    }//GEN-LAST:event_jRadioButton5ActionPerformed

    private void jRadioButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRadioButton4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jRadioButton4ActionPerformed

    private void jRadioButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRadioButton3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jRadioButton3ActionPerformed

    private void jRadioButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRadioButton2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jRadioButton2ActionPerformed

    private void jRadioButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRadioButton1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jRadioButton1ActionPerformed

    private void txtInstructorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtInstructorActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtInstructorActionPerformed

    private void cmbclassidActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbclassidActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbclassidActionPerformed

    private void SearchRatingFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_SearchRatingFocusGained
        // TODO add your handling code here:
        if (SearchRating.getText().equals("Search Ratings")) {
        SearchRating.setText("");
    }
    }//GEN-LAST:event_SearchRatingFocusGained

    private void SearchRatingFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_SearchRatingFocusLost
        // TODO add your handling code here:
        if (SearchRating.getText().isEmpty()) {
        SearchRating.setText("Search Ratings");
        SearchRating.setForeground(java.awt.Color.GRAY);
    }
    }//GEN-LAST:event_SearchRatingFocusLost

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
        java.awt.EventQueue.invokeLater(() -> new RateInstructor().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField SearchRating;
    private javax.swing.JButton SearchRatingbtn;
    private javax.swing.JComboBox<String> cmbclassid;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JRadioButton jRadioButton1;
    private javax.swing.JRadioButton jRadioButton2;
    private javax.swing.JRadioButton jRadioButton3;
    private javax.swing.JRadioButton jRadioButton4;
    private javax.swing.JRadioButton jRadioButton5;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JButton submitbtn;
    private javax.swing.JTextField txtInstructor;
    // End of variables declaration//GEN-END:variables
}



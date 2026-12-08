/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Code;

/**
 *
 * @author Kamya
 */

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
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class ManagePayment extends javax.swing.JFrame {
    private static final String CLASSES_FILE  = "Martial_Classes.txt";
    private static final String BOOKINGS_FILE = "Bookings.txt";
    private static final String PAYMENTS_FILE = "Payments.txt";
    
    
    Student currentStudent = (Student) LoginPage.getCurrentUser();
    
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ManagePayment.class.getName());

   //Creates new form ManagePayment
    public ManagePayment() {
        initComponents();
        setExtendedState(MAXIMIZED_BOTH);
        getContentPane().setBackground(new java.awt.Color(20,20,25)); 
        setLocationRelativeTo(null);
        
        if(currentStudent == null){
           JOptionPane.showMessageDialog(this, "Please log in as a student first.");
           dispose();
           return;
        
        }
        tblpending.setModel(new DefaultTableModel(
                new String[]{"Booking ID", "Class Name", "Fee", "Payment Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        tblpastpayments.setModel(new DefaultTableModel(
                new String[]{"Payment ID", "Booking ID", "Class Name", "Fee", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        tblpending.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        
        
        btnpay.addActionListener(e -> makePayment());
        btnsearchpayment.addActionListener(e -> searchPayments());
        txtsearchpayment.addActionListener(e -> searchPayments());      // Enter key
 
        txtsearchpayment.setText("");                                // remove "jTextField1"
 
        loadPendingPayments();
        loadPastPayments("");
    }
    
        private JsonArray readJsonArray(String file) {
        try (Reader r = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(r).getAsJsonArray();
        } catch (Exception e) {
            return new JsonArray();        // missing or empty file -> empty list
        }
    }
        private void writeJsonArray(String file, JsonArray array) throws IOException {
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            new GsonBuilder().setPrettyPrinting().create().toJson(array, w);
        }
    }    
        private String getString(JsonObject o, String key) {
        return (o.has(key) && !o.get(key).isJsonNull()) ? o.get(key).getAsString() : "";
    }
        
        private String getClassName(String classId) {
        for (JsonElement el : readJsonArray(CLASSES_FILE)) {
            JsonObject c = el.getAsJsonObject();
            if (getString(c, "classId").equals(classId)) return getString(c, "className");
        }
        return classId;                // fallback: show the ID
    }
        private boolean isBookingCancelled(String bookingId) {
        for (JsonElement el : readJsonArray(BOOKINGS_FILE)) {
            JsonObject b = el.getAsJsonObject();
            if (getString(b, "bookingId").equals(bookingId)) {
                return getString(b, "status").equalsIgnoreCase("Cancelled");
            }
        }
        return false;
    }

        private void loadPendingPayments() {
        DefaultTableModel model = (DefaultTableModel) tblpending.getModel();
        model.setRowCount(0);
 
        for (JsonElement el : readJsonArray(PAYMENTS_FILE)) {
            JsonObject p = el.getAsJsonObject();
 
            if (!getString(p, "username").equals(currentStudent.getUsername())) continue;
            if (p.get("paymentEffected").getAsBoolean()) continue;            // already paid
            if (isBookingCancelled(getString(p, "bookingId"))) continue;      // nothing to pay
 
            model.addRow(new Object[]{
                getString(p, "bookingId"),
                getClassName(getString(p, "classId")),
                String.format("%.2f", p.get("fee").getAsDouble()),
                "Pending"
            });
        }
        btnpay.setEnabled(model.getRowCount() > 0);
    }
        
     private void makePayment() {
        int row = tblpending.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking to pay.");
            return;
        }
        String bookingId = tblpending.getValueAt(row, 0).toString();
        String className = tblpending.getValueAt(row, 1).toString();
        String fee = tblpending.getValueAt(row, 2).toString();
 
        int choice = JOptionPane.showConfirmDialog(this,
                "Pay RM " + fee + " for " + className + " (booking " + bookingId + ")?",
                "Confirm Payment", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
 
        // re-read the file and find this student's UNPAID payment for the booking
        JsonArray payments = readJsonArray(PAYMENTS_FILE);
        boolean found = false;
        for (JsonElement el : payments) {
            JsonObject p = el.getAsJsonObject();
            if (getString(p, "bookingId").equals(bookingId)
                    && getString(p, "username").equals(currentStudent.getUsername())
                    && !p.get("paymentEffected").getAsBoolean()) {
                p.addProperty("paymentEffected", true);
                found = true;
                break;
            }
        }
        if (!found) {
            JOptionPane.showMessageDialog(this, "This payment has already been made.");
            loadPendingPayments();
            return;
        }
 
        try {
            writeJsonArray(PAYMENTS_FILE, payments);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save payment: " + e.getMessage());
            return;
        }
 
        JOptionPane.showMessageDialog(this, "Payment successful!");
        loadPendingPayments();
        loadPastPayments("");
    }   
     
     
     
    private void searchPayments() {
        String keyword = txtsearchpayment.getText().trim();
        loadPastPayments(keyword);
        if (tblpastpayments.getRowCount() == 0 && !keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No payments found for \"" + keyword + "\".");
        }
    }
 
    private void loadPastPayments(String keyword) {
        DefaultTableModel model = (DefaultTableModel) tblpastpayments.getModel();
        model.setRowCount(0);
        String kw = keyword.toLowerCase();
 
        for (JsonElement el : readJsonArray(PAYMENTS_FILE)) {
            JsonObject p = el.getAsJsonObject();
 
            if (!getString(p, "username").equals(currentStudent.getUsername())) continue;
            if (!p.get("paymentEffected").getAsBoolean()) continue;           // only paid ones
 
            String paymentId = getString(p, "paymentId");
            String bookingId = getString(p, "bookingId");
            String className = getClassName(getString(p, "classId"));
            String fee = String.format("%.2f", p.get("fee").getAsDouble());
 
            if (!kw.isEmpty()
                    && !paymentId.toLowerCase().contains(kw)
                    && !bookingId.toLowerCase().contains(kw)
                    && !className.toLowerCase().contains(kw)
                    && !fee.contains(kw)) continue;
 
            model.addRow(new Object[]{ paymentId, bookingId, className, fee, "Paid" });
        }
    }    
        
        
        
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jFrame1 = new javax.swing.JFrame();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblpending = new javax.swing.JTable();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        btnpay = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblpastpayments = new javax.swing.JTable();
        txtsearchpayment = new javax.swing.JTextField();
        btnsearchpayment = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();

        javax.swing.GroupLayout jFrame1Layout = new javax.swing.GroupLayout(jFrame1.getContentPane());
        jFrame1.getContentPane().setLayout(jFrame1Layout);
        jFrame1Layout.setHorizontalGroup(
            jFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        jFrame1Layout.setVerticalGroup(
            jFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                formFocusLost(evt);
            }
        });
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI Semilight", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Manage Payments");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 80, -1, -1));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Dynamic Martial Arts Abstract Banner.png"))); // NOI18N
        jLabel2.setText("jLabel2");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 200));

        tblpending.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Booking ID", "Class Name", "Fee", "Payment Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblpending);
        if (tblpending.getColumnModel().getColumnCount() > 0) {
            tblpending.getColumnModel().getColumn(0).setResizable(false);
            tblpending.getColumnModel().getColumn(1).setResizable(false);
            tblpending.getColumnModel().getColumn(2).setResizable(false);
            tblpending.getColumnModel().getColumn(3).setResizable(false);
        }

        getContentPane().add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 300, 630, 340));
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 290, -1, -1));
        getContentPane().add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 280, -1, -1));

        jLabel5.setFont(new java.awt.Font("Segoe UI Semilight", 1, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Pending payments");
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 230, -1, -1));

        btnpay.setText("Pay Now");
        btnpay.addActionListener(this::btnpayActionPerformed);
        getContentPane().add(btnpay, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 660, 80, 30));

        tblpastpayments.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Payment ID", "Booking ID", "Class Name", "Fee", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblpastpayments);
        if (tblpastpayments.getColumnModel().getColumnCount() > 0) {
            tblpastpayments.getColumnModel().getColumn(0).setResizable(false);
            tblpastpayments.getColumnModel().getColumn(1).setResizable(false);
            tblpastpayments.getColumnModel().getColumn(2).setResizable(false);
            tblpastpayments.getColumnModel().getColumn(3).setResizable(false);
            tblpastpayments.getColumnModel().getColumn(4).setResizable(false);
        }

        getContentPane().add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 340, 610, 300));

        txtsearchpayment.setText("Search Payment");
        txtsearchpayment.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtsearchpaymentFocusGained(evt);
            }
        });
        txtsearchpayment.addActionListener(this::txtsearchpaymentActionPerformed);
        getContentPane().add(txtsearchpayment, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 300, 360, 30));

        btnsearchpayment.setText("Search");
        getContentPane().add(btnsearchpayment, new org.netbeans.lib.awtextra.AbsoluteConstraints(1170, 300, 70, 30));

        jLabel6.setFont(new java.awt.Font("Segoe UI Semilight", 1, 18)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Past Payments");
        getContentPane().add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 230, -1, -1));

        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Select a booking to pay");
        getContentPane().add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 280, -1, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtsearchpaymentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtsearchpaymentActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtsearchpaymentActionPerformed

    private void btnpayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnpayActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnpayActionPerformed

    private void txtsearchpaymentFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtsearchpaymentFocusGained
        // TODO add your handling code here:
        if (txtsearchpayment.getText().equals("Search Payments")) {
        txtsearchpayment.setText("");
    }//GEN-LAST:event_txtsearchpaymentFocusGained
    }
    private void formFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_formFocusLost
        // TODO add your handling code here:
        if (txtsearchpayment.getText().trim().isEmpty()) {
        txtsearchpayment.setText("Search Ratings");
    }
    }//GEN-LAST:event_formFocusLost
    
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
        java.awt.EventQueue.invokeLater(() -> new ManagePayment().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnpay;
    private javax.swing.JButton btnsearchpayment;
    private javax.swing.JFrame jFrame1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable tblpastpayments;
    private javax.swing.JTable tblpending;
    private javax.swing.JTextField txtsearchpayment;
    // End of variables declaration//GEN-END:variables
}

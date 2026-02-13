import java.sql.*;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/*  شاشة عرض سجل الفواتير
    بتعرض كل عمليات البيع اللي حصلت قبل كده
*/

public class ReceiptsHistory extends javax.swing.JFrame {

    DefaultTableModel dtmHistory;  // موديل الجدول اللي بنحط فيه بيانات الفواتير
    Connection con;

    // الكونستراكتور اللى بيتنفذ اول ما الشاشة تفتح
    public ReceiptsHistory() {
        
        this.setResizable(false); // نقفل التكبير

        initComponents();
        this.setLocationRelativeTo(null); // نخلي الشاشة في نص الشاشة
        this.setTitle("Supermarket System | Receipts History");  // عنوان الشاشة

        // تجهيز موديل جدول الفواتير
        dtmHistory = new DefaultTableModel();
        dtmHistory.addColumn("Receipt ID");
        dtmHistory.addColumn("Date & Time");
        dtmHistory.addColumn("Total Amount");
        dtmHistory.addColumn("Cashier ID");
        history_table.setModel(dtmHistory);  // ربط الموديل بالجدول

        // فتح الكونكشن بالداتابيز
        try {
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/supermarket_db", "root", "admin123");
            loadHistoryTable(""); // تحميل كل الفواتير أول ما الشاشة تفتح
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "DB Connection Failed: " + ex.getMessage());
        }
    }

    // ميثود مسئولة عن تحميل بيانات الفواتير سواء تحميل الكل او البحث الاسمارت على حسب الانبوت فى بوكس السبرش
    private void loadHistoryTable(String search) {

        dtmHistory.setRowCount(0);  // نفضي الجدول قبل أي تحميل جديد

        try {
            String sql;
            PreparedStatement stmt;

            // لو خانة البحث فاضية نعرض كل الفواتير
            if (search == null || search.isEmpty()) {

                sql = """
                    SELECT sale_id, sale_date, total_amount, cashier_id
                    FROM sales
                    ORDER BY sale_id DESC
                """;
                stmt = con.prepareStatement(sql);

            }
            // (رقم الفاتورة) لو الانبوت فى تيكست فيلد السيرش ارقام من واحد ل ستة
            else if (search.matches("\\d{1,6}")) {

                sql = """
                    SELECT sale_id, sale_date, total_amount, cashier_id
                    FROM sales
                    WHERE sale_id = ?
                """;
                stmt = con.prepareStatement(sql);
                stmt.setInt(1, Integer.parseInt(search));

            }
            // (الرقم القومى)لو الانبوت فى تيكست فيلد السيرش ستاشر رقم 
            else if (search.matches("\\d{16}")) {

                sql = """
                    SELECT sale_id, sale_date, total_amount, cashier_id
                    FROM sales
                    WHERE cashier_id = ?
                """;
                stmt = con.prepareStatement(sql);
                stmt.setString(1, search);

            }
            // لو الانبوت فى تيكست فيلد السيرش تاريخ
            else if (search.matches("\\d{4}-\\d{2}-\\d{2}")) {

                sql = """
                    SELECT sale_id, sale_date, total_amount, cashier_id
                    FROM sales
                    WHERE DATE(sale_date) = ?
                """;
                stmt = con.prepareStatement(sql);
                stmt.setString(1, search);

            }
            // أي انبوت مش مظبوط
            else {
                JOptionPane.showMessageDialog(
                    this,
                    """
                    Invalid search format!

                    Receipt ID (example: 12)
                    Cashier National ID (16 digits)
                    Date (yyyy-MM-dd)
                    """,
                    "Warning",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            ResultSet rs = stmt.executeQuery();  // تنفيذ القويرى

            boolean hasData = false;
            
            // تحميل الفواتير الموجودة فى الداتابيز في الجدول
            while (rs.next()) {
                hasData = true;
                dtmHistory.addRow(new Object[]{
                    rs.getInt("sale_id"),
                    rs.getString("sale_date"),
                    rs.getDouble("total_amount"),
                    rs.getString("cashier_id")
                });
            }

            rs.close();    // خلصنا قراءة البيانات من الداتا بيز فبنقفل الجدول المؤقت اللى فى الميمورى
            stmt.close();  // خلصنا استخدام القويرى فبنقفل الاداة اللى بتكلم الداتابيز

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Search Error: " + ex.getMessage());
        }
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        recipts_history_lbl = new javax.swing.JLabel();
        search_receipt_id_lbl = new javax.swing.JLabel();
        recipts_history_search_txtf = new javax.swing.JTextField();
        recipts_history_search_btn = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        history_table = new javax.swing.JTable();
        btnRefresh = new javax.swing.JButton();
        btnView = new javax.swing.JButton();
        bill_icon = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        recipts_history_lbl.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        recipts_history_lbl.setText("Receipts History");

        search_receipt_id_lbl.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        search_receipt_id_lbl.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/search.png"))); // NOI18N

        recipts_history_search_txtf.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                recipts_history_search_txtfKeyPressed(evt);
            }
        });

        recipts_history_search_btn.setText("Search");
        recipts_history_search_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                recipts_history_search_btnActionPerformed(evt);
            }
        });

        jScrollPane1.setBackground(new java.awt.Color(245, 247, 250));

        history_table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Receipt ID", "Date & Time", "Total Amount", "Cashier ID"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.Double.class, java.lang.Integer.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        history_table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                history_tableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(history_table);

        btnRefresh.setBackground(new java.awt.Color(102, 0, 102));
        btnRefresh.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnRefresh.setForeground(new java.awt.Color(255, 255, 255));
        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        btnView.setBackground(new java.awt.Color(0, 102, 153));
        btnView.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnView.setForeground(new java.awt.Color(255, 255, 255));
        btnView.setText("View Details");
        btnView.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnViewActionPerformed(evt);
            }
        });

        bill_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/bill.png"))); // NOI18N

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1))
            .addGroup(layout.createSequentialGroup()
                .addGap(141, 141, 141)
                .addComponent(btnRefresh)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 260, Short.MAX_VALUE)
                .addComponent(btnView)
                .addGap(116, 116, 116))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(search_receipt_id_lbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(recipts_history_search_txtf, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(recipts_history_search_btn)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(recipts_history_lbl)
                        .addGap(278, 278, 278))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(bill_icon, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(346, 346, 346))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(bill_icon)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(recipts_history_lbl)
                .addGap(18, 25, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(recipts_history_search_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                        .addComponent(recipts_history_search_txtf))
                    .addComponent(search_receipt_id_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 251, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRefresh)
                    .addComponent(btnView))
                .addGap(25, 25, 25))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
        recipts_history_search_txtf.setText("");
        loadHistoryTable("");
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void recipts_history_search_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_recipts_history_search_btnActionPerformed
        // TODO add your handling code here:
        String searchText = recipts_history_search_txtf.getText().trim();
        loadHistoryTable(searchText);
    }//GEN-LAST:event_recipts_history_search_btnActionPerformed

    private void btnViewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewActionPerformed
        // TODO add your handling code here:
        int row = history_table.getSelectedRow();
        
        // لو اليوزر مختارش فاتورة
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a receipt to view details.");
            return;
        }
        
        // بيانات الفاتورة
        String saleId    = dtmHistory.getValueAt(row, 0).toString();
        String saleDate  = dtmHistory.getValueAt(row, 1).toString();
        String saleTotal = dtmHistory.getValueAt(row, 2).toString();

        try {
            // بنجيب تفاصيل الفواتير من الداتابيز
            PreparedStatement stmt = con.prepareStatement(
                "SELECT item_name, item_quantity, item_price, subtotal_price " +
                "FROM sales_details WHERE sale_id = ?"
            );
            stmt.setInt(1, Integer.parseInt(saleId));
            ResultSet rs = stmt.executeQuery();

            //(Ai) Htmlبناء الفاتورة ب 
            StringBuilder html = new StringBuilder();
            html.append("<html>");
            html.append("<body dir='rtl' style='font-family: Arial; font-size: 12px;'>");

            // Header
            html.append("<div style='text-align: center;'>");
            html.append("<h3>الفاتورة رقم: ").append(saleId).append("</h3>");
            html.append("<p>التاريخ: ").append(saleDate).append("</p>");
            html.append("</div>");
            html.append("<hr>");

            // جدول الأصناف
            html.append("<table style='width: 100%; border-collapse: collapse; text-align: center;'>");
            html.append("<tr style='border-bottom: 1px dashed black;'>");
            html.append("<th style='text-align: right; padding-right: 15px;'>الصنف</th>");
            html.append("<th>الكمية</th>");
            html.append("<th>السعر</th>");
            html.append("<th>الإجمالي</th>");
            html.append("</tr>");

            // بيانات الأصناف
            while (rs.next()) {
                html.append("<tr>");
                html.append("<td style='text-align: right; padding: 4px;'>")
                    .append(rs.getString("item_name")).append("</td>");
                html.append("<td>").append(rs.getInt("item_quantity")).append("</td>");
                html.append("<td>").append(rs.getDouble("item_price")).append("</td>");
                html.append("<td>").append(rs.getDouble("subtotal_price")).append("</td>");
                html.append("</tr>");
            }

            html.append("</table>");
            html.append("<hr>");

            // الإجمالي
            html.append("<table style='width: 100%; font-weight: bold;'>");
            html.append("<tr style='font-size: 16px;'>");
            html.append("<td style='text-align: right;'>الإجمالي النهائي:</td>");
            html.append("<td style='text-align: left;'>")
                .append(saleTotal).append(" جنية</td>");
            html.append("</tr>");
            html.append("</table>");

            html.append("<br><p style='text-align: center;'>شكرا لتسوقكم<br>Thank you for shopping</p>");
            html.append("</body></html>");

            // عرض الفاتورة
            javax.swing.JTextPane receiptPane = new javax.swing.JTextPane();
            receiptPane.setContentType("text/html");
            receiptPane.setText(html.toString());
            receiptPane.setEditable(false);

            javax.swing.JScrollPane scrollPane = new javax.swing.JScrollPane(receiptPane);
            scrollPane.setPreferredSize(new java.awt.Dimension(300, 400));

            Object[] options = {"Print", "Close"};
            int result = JOptionPane.showOptionDialog(
                this,
                scrollPane,
                "Receipt Preview",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
            );

            // طباعة الفاتورة
            if (result == 0) {
                receiptPane.print();
            }

            rs.close();
            stmt.close();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }//GEN-LAST:event_btnViewActionPerformed

    private void history_tableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_history_tableMouseClicked
        // TODO add your handling code here:
        // دابل كليك على أي فاتورة عشان تفاصيلها
        if (evt.getClickCount() == 2) {
            btnViewActionPerformed(null);
        }
    }//GEN-LAST:event_history_tableMouseClicked

    private void recipts_history_search_txtfKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_recipts_history_search_txtfKeyPressed
        // TODO add your handling code here:
        //اليوزر يقدر يعمل سيرش بزار انتر من الكيبورد بدل ما يدوس على زرار السيرش 
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
            recipts_history_search_btnActionPerformed(null);
        }
    }//GEN-LAST:event_recipts_history_search_txtfKeyPressed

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
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(LoginPage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(LoginPage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(LoginPage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(LoginPage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ReceiptsHistory().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel bill_icon;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnView;
    private javax.swing.JTable history_table;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel recipts_history_lbl;
    private javax.swing.JButton recipts_history_search_btn;
    private javax.swing.JTextField recipts_history_search_txtf;
    private javax.swing.JLabel search_receipt_id_lbl;
    // End of variables declaration//GEN-END:variables
}
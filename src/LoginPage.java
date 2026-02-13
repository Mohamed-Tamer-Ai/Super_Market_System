import java.sql.*; // استيراد كل كلاسات SQL (Connection, PreparedStatement, ResultSet)
import javax.swing.JOptionPane;

public class LoginPage extends javax.swing.JFrame {

   // الكونستراكتور بتاع صفحة اللوجين
    public LoginPage() {
        this.setResizable(false);
        initComponents(); // تهيئة كل مكونات الواجهة
        
        // لما المستخدم يضغط على مساحة فاضية في بانيل اللوجين
        signIn_pnl.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent evt) {
                username_txtf.setText(""); // مسح اليوزر نيم
                pass_txtf.setText(""); // مسح الباسورد
                username_txtf.requestFocus(); // رجوع الكيرسور على اليوزرنيم
            }
        });
        
        this.setLocationRelativeTo(null); // يخلي الفورم يفتح في نص الشاشة
        this.setTitle("Supermarket System | Login Page"); // عنوان البرنامج
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        signIn_pnl = new javax.swing.JPanel();
        username_lbl = new javax.swing.JLabel();
        logo_supermarket = new javax.swing.JLabel();
        signin_lbl = new javax.swing.JLabel();
        username_lbl1 = new javax.swing.JLabel();
        username_txtf = new javax.swing.JTextField();
        login_btn = new javax.swing.JButton();
        supermarket_icon = new javax.swing.JLabel();
        pass_txtf = new javax.swing.JPasswordField();
        show_passowrd_chk_box = new javax.swing.JCheckBox();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        signIn_pnl.setBackground(new java.awt.Color(255, 255, 255));
        signIn_pnl.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        username_lbl.setBackground(new java.awt.Color(255, 255, 255));
        username_lbl.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        username_lbl.setText("  Password:");
        username_lbl.setOpaque(true);
        signIn_pnl.add(username_lbl, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 180, 90, -1));
        signIn_pnl.add(logo_supermarket, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 110, -1, -1));

        signin_lbl.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        signin_lbl.setText("Sign In");
        signIn_pnl.add(signin_lbl, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 20, 160, 70));

        username_lbl1.setBackground(new java.awt.Color(255, 255, 255));
        username_lbl1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        username_lbl1.setText("  Username:");
        username_lbl1.setOpaque(true);
        signIn_pnl.add(username_lbl1, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 140, 90, -1));

        username_txtf.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        signIn_pnl.add(username_txtf, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 140, 160, 20));

        login_btn.setBackground(new java.awt.Color(137, 171, 0));
        login_btn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        login_btn.setForeground(new java.awt.Color(255, 255, 255));
        login_btn.setText("Login");
        login_btn.setOpaque(true);
        login_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                login_btnActionPerformed(evt);
            }
        });
        signIn_pnl.add(login_btn, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 270, -1, -1));

        supermarket_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/supermarket.png"))); // NOI18N
        signIn_pnl.add(supermarket_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 110, -1, -1));

        pass_txtf.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        signIn_pnl.add(pass_txtf, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 180, 160, 20));

        show_passowrd_chk_box.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        show_passowrd_chk_box.setText("Show Password");
        show_passowrd_chk_box.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                show_passowrd_chk_boxActionPerformed(evt);
            }
        });
        signIn_pnl.add(show_passowrd_chk_box, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 210, -1, -1));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(signIn_pnl, javax.swing.GroupLayout.DEFAULT_SIZE, 501, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(signIn_pnl, javax.swing.GroupLayout.DEFAULT_SIZE, 331, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    @SuppressWarnings({"UseSpecificCatch", "CallToPrintStackTrace"})
    
    private void login_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_login_btnActionPerformed
        // اخذ اليوزر نيم والباسورد من الواجهة
        String username = username_txtf.getText().trim();
        String password = new String(pass_txtf.getPassword()).trim();

        // التأكد إن اليوزر دخل بيانات
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter username and password", 
                "Warning", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // تعريف فاريابلز كونكشن الداتابيز
        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // تحميل الدرايفر

            // فتح الكونكشن بالداتابيز
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/supermarket_db", 
                "root", 
                "admin123"); 

            // قويرى للتحقق من بيانات المستخدم
            String query = "SELECT user_id, username , user_role FROM users WHERE username = ? AND user_password = ?"; 
            pst = con.prepareStatement(query);
            pst.setString(1, username);
            pst.setString(2, password);

            rs = pst.executeQuery();
            
            if (rs.next()) {  // في حالة البيانات صحيحة
                
                String userId = rs.getString("user_id");
                String userName = rs.getString("username");
                String role = rs.getString("user_role");
                
                 // رسالة ترحيب لما اليوزر يعمل لوجين
                JOptionPane.showMessageDialog(this, 
                    "Login successful! Welcome, " + userName, 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);

                // فتح الداشبورد وقفل  صفحة اللوجين
                this.setVisible(false);
                Dashboard ds = new Dashboard(userId, role); // Pass userId to dashboard
                ds.setVisible(true);
                
            } else {  // في حالة البيانات غلط
            
                // رسالة تحذير ان اللوجين فشل
                JOptionPane.showMessageDialog(this, 
                    "Invalid username or password", 
                    "Warning", 
                    JOptionPane.WARNING_MESSAGE);

                // مسح التكست بوكسز لاعادة المحاولة
                username_txtf.setText("");
                pass_txtf.setText("");
                username_txtf.requestFocus();
            }            
        } catch (ClassNotFoundException e) {   // في حالة مشكلة في الدرايفر
            JOptionPane.showMessageDialog(this, 
                "MySQL Driver not found: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {   // في حالة مشكلة في الاتصال بالداتابيز
            JOptionPane.showMessageDialog(this, 
                "Database connection error: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        } finally {    // قفل الكونكشن بالداتابيز
            try {
                if (rs != null) rs.close();
                if (pst != null) pst.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }//GEN-LAST:event_login_btnActionPerformed

    //زرار اخفاء و اظهار الباسورد 
    private void show_passowrd_chk_boxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_show_passowrd_chk_boxActionPerformed
        // TODO add your handling code here:
        if(show_passowrd_chk_box.isSelected())
        {
            pass_txtf.setEchoChar((char)0); // (Char)0 معناها مفيش رمز إخفاء للباسورد
        }
        else{
            pass_txtf.setEchoChar('*'); // نخفي الباسورد ونخليه يظهر على شكل نجوم 
        }
    }//GEN-LAST:event_show_passowrd_chk_boxActionPerformed

    @SuppressWarnings("Convert2Lambda")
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

        // تشغيل صفحة اللوجين
        java.awt.EventQueue.invokeLater(new Runnable() {
            @SuppressWarnings("override")
            public void run() {
                new LoginPage().setVisible(true);
            }
        });
    }
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton login_btn;
    private javax.swing.JLabel logo_supermarket;
    private javax.swing.JPasswordField pass_txtf;
    private javax.swing.JCheckBox show_passowrd_chk_box;
    private javax.swing.JPanel signIn_pnl;
    private javax.swing.JLabel signin_lbl;
    private javax.swing.JLabel supermarket_icon;
    private javax.swing.JLabel username_lbl;
    private javax.swing.JLabel username_lbl1;
    private javax.swing.JTextField username_txtf;
    // End of variables declaration//GEN-END:variables
}
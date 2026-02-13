import java.awt.CardLayout;
import java.sql.DriverManager;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class Dashboard extends javax.swing.JFrame {
    
    DefaultTableModel dtmProducts;
    DefaultTableModel dtmUsers;
    DefaultTableModel dtmSales;
    Connection con; 
    
  
    private ReceiptsHistory receiptsHistoryFrame;

    // اى دى المنتجات
    ArrayList<Integer> productIds=new ArrayList<>();
    
    // اى دى المستخدمين
    ArrayList<Integer> usersIds=new ArrayList<>();
    @SuppressWarnings({"Convert2Lambda", "LeakingThisInConstructor", "CallToPrintStackTrace"})

    // الرقم القومى بتاع المستخدم اللى عامل لوجين
    private String userId;
    
    // نوع المستخدم
    private String role;
    
    // فلاج للتأكد إن عملية البيع تمت
    private boolean saleCompleted = false;

    public Dashboard(String userId, String role) {
    this.setResizable(false);
    // تخزين بيانات المستخدم الحالي
    this.userId = userId;
    this.role = role;
    
    initComponents(); //تجهيز مكونات الواجهة
    
    // موديل جدول البيع
    dtmSales = new DefaultTableModel();
    dtmSales.addColumn("Item Name");
    dtmSales.addColumn("Item Barcode");
    dtmSales.addColumn("Item Price");
    dtmSales.addColumn("Item Quantity");
    dtmSales.addColumn("Item Total");

    // ربط الجدول بالموديل
    sales_tbl.setModel(dtmSales);
    
     // إعداد Placeholder للبحث في المنتجات
    product_search.setText("Search");
    product_search.setForeground(Color.GRAY);

    product_search.addFocusListener(new FocusAdapter() {
        @Override
        public void focusGained(FocusEvent e) {
            // لما المستخدم يضغط على خانة البحث كلمة سيرش تختفى تلقائيا
            if (product_search.getText().equals("Search")) {
                product_search.setText("");
                product_search.setForeground(Color.BLACK);
            }
        }

        @Override
        public void focusLost(FocusEvent e) {
            // لما المستخدم يخرج من خانة البحث و تكون فاضية كلمة سيرش ترجع تانى تلقايا
            if (product_search.getText().isEmpty()) {
                product_search.setText("Search");
                product_search.setForeground(Color.GRAY);
            }
        }
    });
    
    // إعداد Placeholder للبحث في المستخدمين
    user_search.setText("Search");
    user_search.setForeground(Color.GRAY);

    user_search.addFocusListener(new FocusAdapter() {
        @Override
        public void focusGained(FocusEvent e) {
            // لما المستخدم يضغط على خانة البحث كلمة سيرش تختفى تلقائيا
            if (user_search.getText().equals("Search")) {
                user_search.setText("");
                user_search.setForeground(Color.BLACK);
            }
        }

        @Override
        public void focusLost(FocusEvent e) {
            // لما المستخدم يخرج من خانة البحث و تكون فاضية كلمة سيرش ترجع تانى تلقايا
            if (user_search.getText().isEmpty()) {
                user_search.setText("Search");
                user_search.setForeground(Color.GRAY);
            }
        }
    });
    
    // لما المستخدم يضغط على مساحة فاضية فى بانيل اليوزر
    panelUsers.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mousePressed(java.awt.event.MouseEvent evt) {
            users_tbl.clearSelection(); //يشيل أي صف متحدد في جدول اليوزر 
            user_id_txtf.setText(""); // يمسح الاى دى
            user_name_txtf.setText(""); // يمسح اليوزر نيم
        }
    });
    
    // لما المستخدم يضغط على مساحة فاضية فى بانيل المنتجات
    panelProducts.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mousePressed(java.awt.event.MouseEvent evt) {
            products_tbl.clearSelection();     // يشيل تحديد الصف
            product_barcode_txtf.setText("");  // يمسح الباركود
            product_name_txtf.setText("");     // يمسح الاسم
            product_price_txtf.setText("");    // يمسح السعر
            quantity_txtf.setText("");         // يمسح الكمية
        }
    });
    
    // لما المستخدم يضغط على مساحة فاضية فى بانيل البيع
    panelPOS.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mousePressed(java.awt.event.MouseEvent evt) {
            sales_tbl.clearSelection();       // يشيل تحديد الصنف
            item_barcode_txtf.setText("");    // يمسح الباركود
            item_name_txtf.setText("");       // يمسح الاسم
            item_quantity_txtf.setText("");   // يمسح الكمية
            item_barcode_txtf.requestFocus(); // يرجع الفوكس على الباركود
        }
    });
    
    // إعداد موديل جدول البرودكتس
    dtmProducts = new DefaultTableModel();
    dtmProducts.addColumn("Product Name");
    dtmProducts.addColumn("Product Barcode");
    dtmProducts.addColumn("Product Price");
    dtmProducts.addColumn("Product Quantity");
    
    // موديل جدول اليوزرز
    dtmUsers = new DefaultTableModel();
    dtmUsers.addColumn("User ID");
    dtmUsers.addColumn("User Name");
    dtmUsers.addColumn("User Role");
   
    this.setLocationRelativeTo(null); // فتح الشاشة في النص
    this.setTitle("Supermarket System | Dashboard");
    
    // كونكشن الداتا بيز
    try {
        con = (Connection) DriverManager.getConnection("jdbc:mysql://localhost:3306/supermarket_db", "root", "admin123");
        System.out.println("Connected to DB successfully");
    }
    catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Connection failed"+ ex.getMessage());
    }

    // إعداد CardLayout للتنقل بين الشاشات
    panelMain.add(panelProducts, "panelProducts");
    panelMain.add(panelPOS, "panelPOS");
    panelMain.add(panelUsers, "panelUsers");
    
    CardLayout card = (CardLayout) panelMain.getLayout();
    // بظهر البانيل المناسبة بنائا على اليوزر اللى عامل لوجين
    if ("Cashier".equalsIgnoreCase(role)) {
        card.show(panelMain, "panelPOS"); // اطهار بانيل البيع للكاشير اول ما يعمل لوجين
    } else {
        card.show(panelMain, "panelProducts"); // اظهار بانيل البرودكت و البيع و اليوزر اول ما حد غير الكاشير يعمل لوجين
    }
    
    products_btn.addActionListener(new java.awt.event.ActionListener() {
        @SuppressWarnings("override")
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            card.show(panelMain, "panelProducts");
        }
    });
    
    sales_btn.addActionListener(new java.awt.event.ActionListener() {
        @SuppressWarnings("override")
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            card.show(panelMain, "panelPOS");
        }
    });
    
    users_btn.addActionListener(new java.awt.event.ActionListener() {
    @SuppressWarnings("override")
    public void actionPerformed(java.awt.event.ActionEvent evt) {
        card.show(panelMain, "panelUsers");
        }
    });
    
    // تحميل البيانات أول ما البرنامج يفتح
    fillProductsTable();
    fillUsersTable();
    
    // ميثود الصلاحيات
    applyPermissions();
} 
    // تحميل كل المنتجات من الداتابيز في الجدول
    private void fillProductsTable(){
        
        productIds.clear(); // بيمسح الاى دى القديمة
        dtmProducts.setRowCount(0); // مسح كل الصفوف
        
        try {
            PreparedStatement stmt = con.prepareStatement("select * from products");
            ResultSet rs=stmt.executeQuery();
            while (rs.next()){
                productIds.add(rs.getInt(1));
                dtmProducts.addRow(new Object[]{
                    rs.getString("product_name"),    // العمود الأول
                    rs.getString("product_barcode"), // العمود التاني
                    rs.getDouble("product_price"),   // العمود التالت
                    rs.getInt("product_quantity")    // العمود الرابع
                });
            }
            products_tbl.setModel(dtmProducts);
        }
        
        catch (SQLException ex) {
            Logger.getLogger(Dashboard.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    // تحميل اليوزرز من الداتابيز
    private void fillUsersTable(){
        usersIds.clear();
        dtmUsers.setRowCount(0);
        try {
            PreparedStatement stmt = con.prepareStatement("select * from users");
            ResultSet rs = stmt.executeQuery();
            while(rs.next()){
                dtmUsers.addRow(new Object[] {
                    rs.getString("user_id"),
                    rs.getString("username"),
                    rs.getString("user_role") 
                });
            }
            users_tbl.setModel(dtmUsers);
        }
        catch (SQLException ex) {
            Logger.getLogger(Dashboard.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void searchProducts(String query) {

        productIds.clear(); // بيمسح الاى دى القديمة المتخزنة قبل عملية البحث الجديدة
        dtmProducts.setRowCount(0); // مسح كل الصفوف الللى فى جدول البرودكت علشان نعرض منتجات جديدة

        try {
            // (حتى لو جزء من الكلمة) بيدور على المنتج بالاسم أو بالباركود
            String sql = "SELECT * FROM products WHERE product_name LIKE ? OR product_barcode LIKE ?";
            PreparedStatement stmt = con.prepareStatement(sql);

            // معناها دور على الكلمة في أي حتة
            stmt.setString(1, "%" + query + "%");
            stmt.setString(2, "%" + query + "%");

            ResultSet rs = stmt.executeQuery();
            
            // نلف على كل النتائج اللي رجعت من الداتابيز
            while (rs.next()) {
                // نخزن اى دى المنتج فى الليست و دا مهم للحذف او التعديل بعد كدة 
                productIds.add(rs.getInt(1));

                // نضيف بيانات المنتج في الجدول
                dtmProducts.addRow(new Object[]{
                    rs.getInt(1), 
                    rs.getString(2), 
                    rs.getDouble(3), 
                    rs.getInt(4)
                });
            }
            
            products_tbl.setModel(dtmProducts);  // نربط الموديل بالجدول علشان التحديث يظهر


        } catch (SQLException ex) {
            // في حالة حصل خطأ أثناء البحث في الداتابيز
            Logger.getLogger(Dashboard.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this, "Search Error: " + ex.getMessage());
        }
    }

    private void searchUsers(String query) {
        
        usersIds.clear(); // مسح الاى دى القديمة
        dtmUsers.setRowCount(0); // مسح كل الصفوف

        try {
            String sql = "SELECT * FROM users WHERE username LIKE ? OR user_id LIKE ? OR user_role LIKE ?"; // ببحث فى اليوزرز بالاسم او بالاى دى او بالروول
            PreparedStatement stmt = con.prepareStatement(sql);

             // % تسمح بالبحث الجزئي
            stmt.setString(1, "%" + query + "%");
            stmt.setString(2, "%" + query + "%");
            stmt.setString(3, "%" + query + "%"); 

            ResultSet rs = stmt.executeQuery();
            
            // بلوب على كل المستخدمين اللى طلعو فى السيرش
            while(rs.next()){
                
                ArrayList<String> usersIds = new ArrayList<>(); // بخزن رقم قومى اليوزر عشان لما اعمل حذف او تعديل

                // إضافة اليوزر  للجدول
                dtmUsers.addRow(new Object[] {
                    rs.getString("user_id"), 
                    rs.getString("username"),
                    rs.getString("user_role")
                });
            }
            
            users_tbl.setModel(dtmUsers); // تحديث الجدول بالبيانات الجديدة
            
        } catch (SQLException ex) {
            // في حالة حصل أي خطأ أثناء البحث
            Logger.getLogger(Dashboard.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this, "Search Error: " + ex.getMessage());
        }   
    }
    
    private void applyPermissions() {

        // لو كاشير
        if (role.equalsIgnoreCase("Cashier")) {
            // نخفى عن الكاشير زرار البرودكت و اليوزر
            products_btn.setVisible(false);
            users_btn.setVisible(false);
        }
    }
    
    // مسح التيكست بوكسز فى البرودكت
    private void clearProductFields() {
        product_barcode_txtf.setText("");
        product_name_txtf.setText("");
        product_price_txtf.setText("");
        quantity_txtf.setText("");
    }
    
    // مسح التيكست بوكسز فى البيع
    private void clearPOSFields() {
    item_barcode_txtf.setText("");
    item_name_txtf.setText("");
    item_quantity_txtf.setText("");
    item_barcode_txtf.requestFocus();
}

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        RadioButtonsGroup = new javax.swing.ButtonGroup();
        dashboardPanel = new javax.swing.JPanel();
        sidebar_panel = new javax.swing.JPanel();
        log_out_btn = new javax.swing.JButton();
        products_btn = new javax.swing.JButton();
        sales_btn = new javax.swing.JButton();
        users_btn = new javax.swing.JButton();
        products_icon = new javax.swing.JLabel();
        billing_icon = new javax.swing.JLabel();
        users_icon = new javax.swing.JLabel();
        log_out_icon = new javax.swing.JLabel();
        panelMain = new javax.swing.JPanel();
        panelProducts = new javax.swing.JPanel();
        product_name_lbl = new javax.swing.JLabel();
        product_name_txtf = new javax.swing.JTextField();
        product_price_lbl = new javax.swing.JLabel();
        product_price_txtf = new javax.swing.JTextField();
        quantity_lbl = new javax.swing.JLabel();
        quantity_txtf = new javax.swing.JTextField();
        add_product_btn = new javax.swing.JButton();
        update_product_btn = new javax.swing.JButton();
        delete_product_btn = new javax.swing.JButton();
        product_id_lbl1 = new javax.swing.JLabel();
        product_barcode_txtf = new javax.swing.JTextField();
        jScrollPane4 = new javax.swing.JScrollPane();
        products_tbl = new javax.swing.JTable();
        search_icon2 = new javax.swing.JLabel();
        product_search = new javax.swing.JTextField();
        panelPOS = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        sales_tbl = new javax.swing.JTable();
        id_lbl = new javax.swing.JLabel();
        item_barcode_txtf = new javax.swing.JTextField();
        item_name_lbl = new javax.swing.JLabel();
        item_name_txtf = new javax.swing.JTextField();
        item_Quantity_lbl = new javax.swing.JLabel();
        item_quantity_txtf = new javax.swing.JTextField();
        add_item_btn = new javax.swing.JButton();
        delete_item_btn = new javax.swing.JButton();
        pay_btn = new javax.swing.JButton();
        receipt_btn = new javax.swing.JButton();
        reset_btn = new javax.swing.JButton();
        pay_icon = new javax.swing.JLabel();
        receipt_icon = new javax.swing.JLabel();
        reset_icon = new javax.swing.JLabel();
        recipts_history_btn = new javax.swing.JToggleButton();
        panelUsers = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        users_tbl = new javax.swing.JTable();
        user_name_lbl = new javax.swing.JLabel();
        user_id_lbl = new javax.swing.JLabel();
        user_id_txtf = new javax.swing.JTextField();
        user_name_txtf = new javax.swing.JTextField();
        add_user_btn = new javax.swing.JButton();
        update_user_btn = new javax.swing.JButton();
        delete_user_btn = new javax.swing.JButton();
        employee_icon = new javax.swing.JLabel();
        search_icon1 = new javax.swing.JLabel();
        user_search = new javax.swing.JTextField();
        user_role_lbl = new javax.swing.JLabel();
        admin_radio_btn = new javax.swing.JRadioButton();
        manager_radio_btn = new javax.swing.JRadioButton();
        cashier_radio_btn = new javax.swing.JRadioButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        dashboardPanel.setBackground(new java.awt.Color(255, 255, 255));

        sidebar_panel.setBackground(new java.awt.Color(162, 194, 4));
        sidebar_panel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        log_out_btn.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        log_out_btn.setText("Log Out");
        log_out_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                log_out_btnActionPerformed(evt);
            }
        });
        sidebar_panel.add(log_out_btn, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 390, 90, 30));

        products_btn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        products_btn.setText("Products");
        sidebar_panel.add(products_btn, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 70, -1, -1));

        sales_btn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        sales_btn.setText("Sales/Biling");
        sidebar_panel.add(sales_btn, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 170, -1, -1));

        users_btn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        users_btn.setText("Usesrs");
        sidebar_panel.add(users_btn, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 270, -1, -1));

        products_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/dairy-products.png"))); // NOI18N
        sidebar_panel.add(products_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 60, -1, -1));

        billing_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/bill.png"))); // NOI18N
        sidebar_panel.add(billing_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 160, -1, -1));

        users_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/group.png"))); // NOI18N
        sidebar_panel.add(users_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 260, -1, -1));

        log_out_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/logout.png"))); // NOI18N
        log_out_icon.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                log_out_iconMouseClicked(evt);
            }
        });
        sidebar_panel.add(log_out_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 380, -1, 50));

        panelMain.setBackground(new java.awt.Color(255, 255, 255));
        panelMain.setLayout(new java.awt.CardLayout());

        panelProducts.setBackground(new java.awt.Color(255, 255, 255));
        panelProducts.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 2));

        product_name_lbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        product_name_lbl.setText("Product Name:");

        product_name_txtf.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        product_price_lbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        product_price_lbl.setText("Product Price:");

        product_price_txtf.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        quantity_lbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        quantity_lbl.setText("Product Quantity:");

        quantity_txtf.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        add_product_btn.setBackground(new java.awt.Color(0, 153, 102));
        add_product_btn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        add_product_btn.setForeground(new java.awt.Color(255, 255, 255));
        add_product_btn.setText("Add Product");
        add_product_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                add_product_btnActionPerformed(evt);
            }
        });

        update_product_btn.setBackground(new java.awt.Color(0, 51, 153));
        update_product_btn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        update_product_btn.setForeground(new java.awt.Color(255, 255, 255));
        update_product_btn.setText("Update Product");
        update_product_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                update_product_btnActionPerformed(evt);
            }
        });

        delete_product_btn.setBackground(new java.awt.Color(153, 0, 0));
        delete_product_btn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        delete_product_btn.setForeground(new java.awt.Color(255, 255, 255));
        delete_product_btn.setText("Delete Product");
        delete_product_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                delete_product_btnActionPerformed(evt);
            }
        });

        product_id_lbl1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        product_id_lbl1.setText("Product Barcode:");

        product_barcode_txtf.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        products_tbl.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Product Name", "Product Barcode", "Product Price", "Product Quantity"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.Double.class, java.lang.Long.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        products_tbl.setShowGrid(true);
        products_tbl.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                products_tblMouseClicked(evt);
            }
        });
        jScrollPane4.setViewportView(products_tbl);

        search_icon2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/search.png"))); // NOI18N

        product_search.setForeground(new java.awt.Color(153, 153, 153));
        product_search.setText("Search");
        product_search.setCursor(new java.awt.Cursor(java.awt.Cursor.TEXT_CURSOR));
        product_search.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                product_searchActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelProductsLayout = new javax.swing.GroupLayout(panelProducts);
        panelProducts.setLayout(panelProductsLayout);
        panelProductsLayout.setHorizontalGroup(
            panelProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelProductsLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelProductsLayout.createSequentialGroup()
                        .addGroup(panelProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panelProductsLayout.createSequentialGroup()
                                .addComponent(product_name_lbl)
                                .addGap(37, 37, 37)
                                .addComponent(product_name_txtf))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panelProductsLayout.createSequentialGroup()
                                .addComponent(product_id_lbl1)
                                .addGap(18, 18, 18)
                                .addComponent(product_barcode_txtf)))
                        .addGap(8, 8, 8))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelProductsLayout.createSequentialGroup()
                        .addGroup(panelProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panelProductsLayout.createSequentialGroup()
                                .addComponent(update_product_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 173, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(add_product_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(delete_product_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panelProductsLayout.createSequentialGroup()
                                .addComponent(quantity_lbl)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(quantity_txtf))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panelProductsLayout.createSequentialGroup()
                                .addComponent(product_price_lbl)
                                .addGap(45, 45, 45)
                                .addComponent(product_price_txtf)))
                        .addGap(7, 7, 7)))
                .addGroup(panelProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelProductsLayout.createSequentialGroup()
                        .addComponent(search_icon2, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(product_search))
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 477, Short.MAX_VALUE))
                .addContainerGap())
        );
        panelProductsLayout.setVerticalGroup(
            panelProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelProductsLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(panelProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(search_icon2, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                    .addComponent(product_search))
                .addGroup(panelProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelProductsLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 416, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(34, Short.MAX_VALUE))
                    .addGroup(panelProductsLayout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addGroup(panelProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(product_name_lbl)
                            .addComponent(product_name_txtf, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(panelProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(product_id_lbl1)
                            .addComponent(product_barcode_txtf, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(40, 40, 40)
                        .addGroup(panelProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(product_price_lbl)
                            .addComponent(product_price_txtf, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(43, 43, 43)
                        .addGroup(panelProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(quantity_lbl)
                            .addComponent(quantity_txtf, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(90, 90, 90)
                        .addGroup(panelProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(delete_product_btn)
                            .addComponent(add_product_btn)
                            .addComponent(update_product_btn))
                        .addGap(89, 89, 89))))
        );

        panelMain.add(panelProducts, "card2");

        panelPOS.setBackground(new java.awt.Color(255, 255, 255));
        panelPOS.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jScrollPane3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        sales_tbl.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {},
                {},
                {},
                {}
            },
            new String [] {

            }
        ));
        sales_tbl.setShowGrid(true);
        jScrollPane3.setViewportView(sales_tbl);
        if (sales_tbl.getColumnModel().getColumnCount() > 0) {
            sales_tbl.getColumnModel().getColumn(0).setResizable(false);
            sales_tbl.getColumnModel().getColumn(1).setResizable(false);
            sales_tbl.getColumnModel().getColumn(2).setResizable(false);
            sales_tbl.getColumnModel().getColumn(3).setResizable(false);
            sales_tbl.getColumnModel().getColumn(4).setResizable(false);
        }

        id_lbl.setBackground(new java.awt.Color(255, 255, 255));
        id_lbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        id_lbl.setText("Item Barcode:");

        item_barcode_txtf.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 2));

        item_name_lbl.setBackground(new java.awt.Color(255, 255, 255));
        item_name_lbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        item_name_lbl.setText("Item Name:");

        item_name_txtf.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 2));

        item_Quantity_lbl.setBackground(new java.awt.Color(255, 255, 255));
        item_Quantity_lbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        item_Quantity_lbl.setText("Item Quantity:");

        item_quantity_txtf.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 2));

        add_item_btn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        add_item_btn.setForeground(new java.awt.Color(0, 153, 0));
        add_item_btn.setText("Add Item");
        add_item_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                add_item_btnActionPerformed(evt);
            }
        });

        delete_item_btn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        delete_item_btn.setForeground(new java.awt.Color(255, 0, 0));
        delete_item_btn.setText("Delete Item");
        delete_item_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                delete_item_btnActionPerformed(evt);
            }
        });

        pay_btn.setBackground(new java.awt.Color(0, 102, 153));
        pay_btn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        pay_btn.setForeground(new java.awt.Color(255, 255, 255));
        pay_btn.setText("Pay");
        pay_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pay_btnActionPerformed(evt);
            }
        });

        receipt_btn.setBackground(new java.awt.Color(102, 153, 0));
        receipt_btn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        receipt_btn.setForeground(new java.awt.Color(255, 255, 255));
        receipt_btn.setText("Receipt");
        receipt_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                receipt_btnActionPerformed(evt);
            }
        });

        reset_btn.setBackground(new java.awt.Color(102, 0, 102));
        reset_btn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        reset_btn.setForeground(new java.awt.Color(255, 255, 255));
        reset_btn.setText("Reset");
        reset_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                reset_btnActionPerformed(evt);
            }
        });

        pay_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/money.png"))); // NOI18N

        receipt_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/bill (1).png"))); // NOI18N

        reset_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/refresh.png"))); // NOI18N

        recipts_history_btn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        recipts_history_btn.setForeground(new java.awt.Color(153, 153, 153));
        recipts_history_btn.setText("Recipts History");
        recipts_history_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                recipts_history_btnActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelPOSLayout = new javax.swing.GroupLayout(panelPOS);
        panelPOS.setLayout(panelPOSLayout);
        panelPOSLayout.setHorizontalGroup(
            panelPOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPOSLayout.createSequentialGroup()
                .addGroup(panelPOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelPOSLayout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addGroup(panelPOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(recipts_history_btn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelPOSLayout.createSequentialGroup()
                                .addComponent(receipt_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(receipt_icon)
                                .addGap(30, 30, 30)
                                .addComponent(pay_btn, javax.swing.GroupLayout.DEFAULT_SIZE, 111, Short.MAX_VALUE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(pay_icon)
                                .addGap(18, 18, 18)
                                .addComponent(reset_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(reset_icon, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(12, 12, 12))
                    .addGroup(panelPOSLayout.createSequentialGroup()
                        .addGroup(panelPOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(panelPOSLayout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(panelPOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(item_Quantity_lbl)
                                    .addComponent(item_name_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(id_lbl))
                                .addGap(18, 18, 18)
                                .addGroup(panelPOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(item_barcode_txtf)
                                    .addComponent(item_name_txtf, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(item_quantity_txtf, javax.swing.GroupLayout.Alignment.LEADING)))
                            .addGroup(panelPOSLayout.createSequentialGroup()
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(add_item_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(58, 58, 58)
                                .addComponent(delete_item_btn)
                                .addGap(88, 88, 88)))
                        .addGap(17, 17, 17)))
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 503, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );
        panelPOSLayout.setVerticalGroup(
            panelPOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPOSLayout.createSequentialGroup()
                .addGap(56, 56, 56)
                .addGroup(panelPOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(item_barcode_txtf, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(id_lbl))
                .addGap(36, 36, 36)
                .addGroup(panelPOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(item_name_lbl)
                    .addComponent(item_name_txtf, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(38, 38, 38)
                .addGroup(panelPOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(item_Quantity_lbl)
                    .addComponent(item_quantity_txtf, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(panelPOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(add_item_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(delete_item_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(42, 42, 42)
                .addGroup(panelPOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelPOSLayout.createSequentialGroup()
                        .addGroup(panelPOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(receipt_btn, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(receipt_icon, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(pay_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(reset_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(reset_icon, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(40, 40, 40)
                        .addComponent(recipts_history_btn))
                    .addComponent(pay_icon, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(56, 56, 56))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelPOSLayout.createSequentialGroup()
                .addContainerGap(35, Short.MAX_VALUE)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 454, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25))
        );

        panelMain.add(panelPOS, "card4");

        panelUsers.setBackground(new java.awt.Color(255, 255, 255));
        panelUsers.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jScrollPane1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        users_tbl.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "User ID", "User Name", "User Role"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        users_tbl.setShowGrid(true);
        users_tbl.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                users_tblMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(users_tbl);
        if (users_tbl.getColumnModel().getColumnCount() > 0) {
            users_tbl.getColumnModel().getColumn(0).setResizable(false);
            users_tbl.getColumnModel().getColumn(1).setResizable(false);
            users_tbl.getColumnModel().getColumn(2).setResizable(false);
        }

        user_name_lbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        user_name_lbl.setText("Username:");

        user_id_lbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        user_id_lbl.setText("User ID:");

        user_id_txtf.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        user_name_txtf.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        add_user_btn.setBackground(new java.awt.Color(51, 0, 153));
        add_user_btn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        add_user_btn.setForeground(new java.awt.Color(255, 255, 255));
        add_user_btn.setText("Add User");
        add_user_btn.setBorder(null);
        add_user_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                add_user_btnActionPerformed(evt);
            }
        });

        update_user_btn.setBackground(new java.awt.Color(0, 153, 51));
        update_user_btn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        update_user_btn.setForeground(new java.awt.Color(255, 255, 255));
        update_user_btn.setText("Update User");
        update_user_btn.setBorder(null);
        update_user_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                update_user_btnActionPerformed(evt);
            }
        });

        delete_user_btn.setBackground(new java.awt.Color(204, 0, 0));
        delete_user_btn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        delete_user_btn.setForeground(new java.awt.Color(255, 255, 255));
        delete_user_btn.setText("Delete User");
        delete_user_btn.setBorder(null);
        delete_user_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                delete_user_btnActionPerformed(evt);
            }
        });

        employee_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/employee (2).png"))); // NOI18N

        search_icon1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/search.png"))); // NOI18N

        user_search.setForeground(new java.awt.Color(153, 153, 153));
        user_search.setText("Search\n");
        user_search.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                user_searchActionPerformed(evt);
            }
        });

        user_role_lbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        user_role_lbl.setText("User Role:");

        RadioButtonsGroup.add(admin_radio_btn);
        admin_radio_btn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        admin_radio_btn.setText("Admin");

        RadioButtonsGroup.add(manager_radio_btn);
        manager_radio_btn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        manager_radio_btn.setText("Manager");

        RadioButtonsGroup.add(cashier_radio_btn);
        cashier_radio_btn.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        cashier_radio_btn.setText("Cashier");

        javax.swing.GroupLayout panelUsersLayout = new javax.swing.GroupLayout(panelUsers);
        panelUsers.setLayout(panelUsersLayout);
        panelUsersLayout.setHorizontalGroup(
            panelUsersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelUsersLayout.createSequentialGroup()
                .addGroup(panelUsersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelUsersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(panelUsersLayout.createSequentialGroup()
                            .addGap(35, 35, 35)
                            .addComponent(update_user_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(60, 60, 60)
                            .addComponent(add_user_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 65, Short.MAX_VALUE)
                            .addComponent(delete_user_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(panelUsersLayout.createSequentialGroup()
                            .addGap(17, 17, 17)
                            .addGroup(panelUsersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(user_name_lbl, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(user_id_lbl)
                                .addComponent(user_role_lbl, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGap(18, 18, 18)
                            .addGroup(panelUsersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(user_name_txtf, javax.swing.GroupLayout.DEFAULT_SIZE, 386, Short.MAX_VALUE)
                                .addComponent(user_id_txtf)
                                .addGroup(panelUsersLayout.createSequentialGroup()
                                    .addComponent(admin_radio_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(41, 41, 41)
                                    .addComponent(manager_radio_btn)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(cashier_radio_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                    .addGroup(panelUsersLayout.createSequentialGroup()
                        .addGap(247, 247, 247)
                        .addComponent(employee_icon, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(37, 37, 37)
                .addGroup(panelUsersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelUsersLayout.createSequentialGroup()
                        .addComponent(search_icon1, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(user_search))
                    .addGroup(panelUsersLayout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 2, Short.MAX_VALUE)))
                .addContainerGap())
        );
        panelUsersLayout.setVerticalGroup(
            panelUsersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelUsersLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(panelUsersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelUsersLayout.createSequentialGroup()
                        .addComponent(employee_icon)
                        .addGap(35, 35, 35)
                        .addGroup(panelUsersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(user_name_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(user_name_txtf, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(41, 41, 41)
                        .addGroup(panelUsersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(user_id_lbl, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(user_id_txtf, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(42, 42, 42)
                        .addGroup(panelUsersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(user_role_lbl)
                            .addComponent(admin_radio_btn)
                            .addComponent(manager_radio_btn)
                            .addComponent(cashier_radio_btn))
                        .addGap(66, 66, 66)
                        .addGroup(panelUsersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(update_user_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(add_user_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(delete_user_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(panelUsersLayout.createSequentialGroup()
                        .addGap(9, 9, 9)
                        .addGroup(panelUsersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(search_icon1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(user_search, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(49, Short.MAX_VALUE))
        );

        panelMain.add(panelUsers, "card3");

        javax.swing.GroupLayout dashboardPanelLayout = new javax.swing.GroupLayout(dashboardPanel);
        dashboardPanel.setLayout(dashboardPanelLayout);
        dashboardPanelLayout.setHorizontalGroup(
            dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboardPanelLayout.createSequentialGroup()
                .addComponent(sidebar_panel, javax.swing.GroupLayout.PREFERRED_SIZE, 224, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(panelMain, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        dashboardPanelLayout.setVerticalGroup(
            dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboardPanelLayout.createSequentialGroup()
                .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(panelMain, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sidebar_panel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        getContentPane().add(dashboardPanel, java.awt.BorderLayout.PAGE_START);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void log_out_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_log_out_btnActionPerformed
        // TODO add your handling code here:
        LoginPage temp=new LoginPage();  //  اوبجكت  جديد من صفحة اللوجين
        temp.setVisible(true); // اظهار صفحة اللوجين
        this.setVisible(false); // اخفاء صفحة الداشبورد و الرجوع لصفحة اللوجين
    }//GEN-LAST:event_log_out_btnActionPerformed

    private void log_out_iconMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_log_out_iconMouseClicked
        // TODO add your handling code here:
        LoginPage temp=new LoginPage();  //  اوبجكت  جديد من صفحة اللوجين
        temp.setVisible(true); // اظهار صفحة اللوجين
        this.setVisible(false); // اخفاء صفحة الداشبورد و الرجوع لصفحة اللوجين
    }//GEN-LAST:event_log_out_iconMouseClicked

    private void add_user_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_add_user_btnActionPerformed
        // TODO add your handling code here:
        // فاليداشن لان الاسم و الرقم القومى مش فاضيين
        if (user_id_txtf.getText().trim().isEmpty() || user_name_txtf.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter both User ID and User Name.",
                "Warning",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            String userID = user_id_txtf.getText();  // قراءة الرقم القومى من التيكست فيلد
            String userName = user_name_txtf.getText();  // قراءة اليوزر نيم من التيكست فيلد
            String role = "Cashier"; // الديفولت روول
            
            // تحديد الروول  حسب الراديو بتن اللى معموله سيليكت
            if (admin_radio_btn.isSelected()) role = "Admin";
            else if (manager_radio_btn.isSelected()) role = "Manager";
            else if (cashier_radio_btn.isSelected()) role = "Cashier";

            // التاكد ان الرقم القومى اللى اليوزر كاتبه مش مستخدم قبل كدة
            PreparedStatement checkStmt = con.prepareStatement("SELECT * FROM users WHERE user_id = ?");
            checkStmt.setString(1, userID);
            ResultSet rsCheck = checkStmt.executeQuery();
            
            // لو الرقم القومى دا موجود بالفعل
            if (rsCheck.next()) {
                JOptionPane.showMessageDialog(this, "User ID already exists!");
                return;
            }

            // اضافة اليوزر الجديد للداتابيز
            PreparedStatement stmt = con.prepareStatement(
                "INSERT INTO users (user_id, username, user_role, user_password) VALUES (?, ?, ?, '123')"
            );
            stmt.setString(1, userID);
            stmt.setString(2, userName);
            stmt.setString(3, role);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "User Added Successfully");
            fillUsersTable(); // تحديث الجدول
            
            // تفريغ التيكست فيلدس  بعد الإضافة
            user_id_txtf.setText("");
            user_name_txtf.setText("");
            RadioButtonsGroup.clearSelection();

        } catch (SQLException ex) { // في حالة أي خطأ في الداتابيز
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }//GEN-LAST:event_add_user_btnActionPerformed

    private void delete_user_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_delete_user_btnActionPerformed
        // TODO add your handling code here:
        int selectedRow = users_tbl.getSelectedRow();  // التأكد إن في صف متلعم عليه في الجدول
        
        if (selectedRow == -1) {
        JOptionPane.showMessageDialog(
            this,
            "Please select a user from the table first!",
            "Warning",
            JOptionPane.WARNING_MESSAGE
        );
        return;
    }
        
        // رسالة كونفيرميشن  قبل الحذف
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this user?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String userID = dtmUsers.getValueAt(selectedRow, 0).toString();  // بنجيب الرقم القومى من الصف اللى متحدد
                PreparedStatement stmt = con.prepareStatement("DELETE FROM users WHERE user_id = ?");  // تنفيذ أمر الحذف من الداتابيز
                stmt.setString(1, userID);
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(this, "User Deleted Successfully");
                fillUsersTable(); // تحديث الجدول
                
                // مسح التيكست فيلدز
                user_id_txtf.setText("");
                user_name_txtf.setText("");
                RadioButtonsGroup.clearSelection();

            } catch (SQLException ex) { // في حالة خطأ في الداتابيز
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        } else {  // لو اليوزر  لغى عملية الحذف
            JOptionPane.showMessageDialog(this, "Deletion cancelled");
        }
    }//GEN-LAST:event_delete_user_btnActionPerformed

    private void users_tblMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_users_tblMouseClicked
        // TODO add your handling code here:
        int row = users_tbl.getSelectedRow(); // لما اليوزر يضغط على صف في جدول المستخدمين
        if (row == -1) return;

        // بنجيب بيانات اليوزر من الجدول
        String id = dtmUsers.getValueAt(row, 0).toString();
        String name = dtmUsers.getValueAt(row, 1).toString();
        String role = dtmUsers.getValueAt(row, 2).toString();

        // عرض البيانات فى التيكست فيلدز
        user_id_txtf.setText(id);
        user_name_txtf.setText(name);

        // تفعيل الراديو بوتن المناسب حسب الروول
        admin_radio_btn.setSelected(role.equalsIgnoreCase("Admin"));
        manager_radio_btn.setSelected(role.equalsIgnoreCase("Manager"));
        cashier_radio_btn.setSelected(role.equalsIgnoreCase("Cashier"));
    }//GEN-LAST:event_users_tblMouseClicked

    private void update_user_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_update_user_btnActionPerformed
        // TODO add your handling code here:
        int selectedRow = users_tbl.getSelectedRow();  // لما اليوزر يضغط على صف في جدول المستخدمين
        
        // التأكد إن اليوزر مختار صف من الجدول
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user from the table to update!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // التأكد إن اليوزر نيم مش فاضي
        if (user_name_txtf.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill the user name field before updating!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // تخزين الرقم القومى الاصلى من الجدول
            String originalUserID = users_tbl.getValueAt(selectedRow, 0).toString(); // assuming column 0 is user_id

            // منع التعديل على الرقم القومى
            if (!user_id_txtf.getText().equals(originalUserID)) {
                JOptionPane.showMessageDialog(this, "You cannot change the User ID!", "Warning", JOptionPane.WARNING_MESSAGE);
                user_id_txtf.setText(originalUserID); // إعادة الـ ID الأصلي في الـ text field
                return;
            }
            
            // نجيب اليوزر نيم الجديد
            String userName = user_name_txtf.getText();
            String role = "Cashier"; // الديفولت روول

            // تحديد االروول حسب الاختيار
            if (admin_radio_btn.isSelected()) role = "Admin";
            else if (manager_radio_btn.isSelected()) role = "Manager";
            else if (cashier_radio_btn.isSelected()) role = "Cashier";
            
            // تنفيذ التحديث في الداتابيز
            PreparedStatement stmt = con.prepareStatement(
                "UPDATE users SET username = ?, user_role = ? WHERE user_id = ?"
            );
            stmt.setString(1, userName);
            stmt.setString(2, role);
            stmt.setString(3, originalUserID);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "User Updated Successfully");
            
            fillUsersTable();  // // تحديث الجدول

        } catch (SQLException ex) {  // في حالة أي خطأ في الداتابيز
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }//GEN-LAST:event_update_user_btnActionPerformed

    private void product_searchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_product_searchActionPerformed
        // TODO add your handling code here:
        String searchText = product_search.getText(); // بنجيب التيكست  اللي اليوزر كتبه في خانة السيرش

        // بنشوف لو خانة السبرش فاضية
        if(searchText.trim().isEmpty()){ 
            fillProductsTable();   // لو خانة اليرش فاضية بنعرض كل المنتجات
        } else {
            searchProducts(searchText); // لو خانة السيرش فيها نص بنعمل سيرش بالاسم او بالباركود
        }
    }//GEN-LAST:event_product_searchActionPerformed

    private void products_tblMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_products_tblMouseClicked
        // TODO add your handling code here:
        // بنحط بيانات البرودكت المتحدد من الجدول فى التيسكت فيلدز
        product_name_txtf.setText(( dtmProducts.getValueAt(products_tbl.getSelectedRow(), 0)).toString());
        product_barcode_txtf.setText(( dtmProducts.getValueAt(products_tbl.getSelectedRow(), 1)).toString());
        product_price_txtf.setText(( dtmProducts.getValueAt(products_tbl.getSelectedRow(), 2)).toString());
        quantity_txtf.setText(( dtmProducts.getValueAt(products_tbl.getSelectedRow(), 3)).toString());
    }//GEN-LAST:event_products_tblMouseClicked

    private void delete_product_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_delete_product_btnActionPerformed
        // TODO add your handling code here:
        String productBarcode = product_barcode_txtf.getText().trim(); // بنجيب الباركود من التيكست فيلد

        // لو مفيش باركود مكتوب
        if (productBarcode.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a product first!");
            return;
        }

        // رسالة كونفيرميشن قبل الحذف
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this product?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // تجهيز أمر الحذف من الداتابيز
                PreparedStatement stmt = con.prepareStatement("DELETE FROM products WHERE product_barcode=?");
                stmt.setString(1, productBarcode);

                int result = stmt.executeUpdate();  // تنفيذ أمر الحذف
                
                // لو الحذف تم بنجاح
                if (result > 0) {
                    JOptionPane.showMessageDialog(this, "Product Deleted Successfully");
                    fillProductsTable();
                    clearProductFields();
                } else { // لو مفيش منتج بالباركود ده
                    JOptionPane.showMessageDialog(this, "No product found with this barcode!");
                }

                stmt.close();
            } catch (SQLException ex) { // في حالة أي مشكلة في الداتابيز
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
            }
        }
    }//GEN-LAST:event_delete_product_btnActionPerformed

    private void update_product_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_update_product_btnActionPerformed
        // TODO add your handling code here:
        
        // بنجيب بيانات المنتج من التيكست فيلدز
        String productBarcode = product_barcode_txtf.getText().trim();
        String productName = product_name_txtf.getText().trim();
        String productPriceStr = product_price_txtf.getText().trim();
        String quantityStr = quantity_txtf.getText().trim();

        // بنعمل فاليداشن ان التيكست فيلدز كلها فاضية ولا لا
        if (productBarcode.isEmpty() || productName.isEmpty() || productPriceStr.isEmpty() || quantityStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a product and fill all fields!");
            return;
        }

        try {
            double productPrice = Double.parseDouble(productPriceStr);  // تحويل السعر لقيمة دابل
            int quantity = Integer.parseInt(quantityStr);  // تحويل الكمية لقيمة انتجر

            // أمر التحديث في الداتابيز
            PreparedStatement stmt = con.prepareStatement(
                "UPDATE products SET product_name=?, product_price=?, product_quantity=? WHERE product_barcode=?"
            );
            stmt.setString(1, productName);
            stmt.setDouble(2, productPrice);
            stmt.setInt(3, quantity);
            stmt.setString(4, productBarcode);
            
            int result = stmt.executeUpdate(); // تنفيذ امر الداتا بيز
           
            if (result > 0) {  // لو التعديل تم
                JOptionPane.showMessageDialog(this, "Product Updated Successfully");
                fillProductsTable();
                clearProductFields();
            } else {  // لو المنتج مش موجود
                JOptionPane.showMessageDialog(this, "No product found with this barcode!");
            }

            stmt.close();
        } catch (SQLException ex) { // لو حصل خطأ في الداتابيز
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        } catch (NumberFormatException ex) {  // لو السعر أو الكمية مش أرقام
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for Price and Quantity.");
        }
    }//GEN-LAST:event_update_product_btnActionPerformed

    private void add_product_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_add_product_btnActionPerformed
        // TODO add your handling code here:
        
        // قراءة بيانات البرودكت
        String productBarcode = product_barcode_txtf.getText().trim();
        String productName = product_name_txtf.getText().trim();
        String productPriceStr = product_price_txtf.getText().trim();
        String quantityStr = quantity_txtf.getText().trim();

        // التأكد إن كل التيكست فيلدز  مكتوبة
        if (productBarcode.isEmpty() || productName.isEmpty() || productPriceStr.isEmpty() || quantityStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all product fields!");
            return;
        }

        try {
            double productPrice = Double.parseDouble(productPriceStr);  // تحويل السعر لقيمة دابل
            int quantity = Integer.parseInt(quantityStr);  // تتحويل الكمية لقيمة انتيجر

            // أمر الإضافة في الداتابيز
            PreparedStatement stmt = con.prepareStatement(
                "INSERT INTO products (product_barcode, product_name, product_price, product_quantity) VALUES (?, ?, ?, ?)"
            );
            stmt.setString(1, productBarcode);
            stmt.setString(2, productName);
            stmt.setDouble(3, productPrice);
            stmt.setInt(4, quantity);

            int result = stmt.executeUpdate(); // تنفيذ امر الاضافة فى الداتا بيز
            
            if (result > 0) {  // لو الإضافة تمت بنجاح
                JOptionPane.showMessageDialog(this, "Product Added Successfully");
                fillProductsTable();
                clearProductFields();
            }

            stmt.close();
        } catch (SQLException ex) { // لو فية مشكلة فى الداتا بيز
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        } catch (NumberFormatException ex) {  // لو السعر أو الكمية مش أرقام
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for Price and Quantity.");
        }
    }//GEN-LAST:event_add_product_btnActionPerformed

    private void user_searchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_user_searchActionPerformed
        // TODO add your handling code here:                                           
        // بنجيب التيكست من خانة السيرش 
        String searchText = user_search.getText();

        // لو خانة السيرش فاضية
        if(searchText.trim().isEmpty()){
            fillUsersTable();  // عرض كل اليوزرز
        } else { // بنعمل سيرش بالاسم او بالرقم القومى
            searchUsers(searchText);
        }
    }//GEN-LAST:event_user_searchActionPerformed

    private void add_item_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_add_item_btnActionPerformed
        // TODO add your handling code here:
        
        // بنجيب البيانات من التيسكت فيلدز
        String barcode = item_barcode_txtf.getText().trim();
        String nameInput = item_name_txtf.getText().trim();
        String quantityStr = item_quantity_txtf.getText().trim();
        
        // فاليداشن لان لازم يكون الاسم و الكمية او الباركود و الكمية مكتبوين
        if ((barcode.isEmpty() && nameInput.isEmpty()) || quantityStr.isEmpty()) {
            JOptionPane.showMessageDialog(
            this,
            "Please enter either the product barcode or product name, and make sure the quantity is entered!",
            "Warning",
            JOptionPane.WARNING_MESSAGE
            );
        }
        
        // لو الكمية قيمة اققل من الواحد
        int quantityNeeded = Integer.parseInt(quantityStr);

        if (quantityNeeded <= 0) {
            JOptionPane.showMessageDialog(
                this,
                "Invalid quantity\nQuantity must be greater than zero!",
                "Warning",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            // تحديد هنستخدم انهى القويرى على حسب اللى اليوزر عمله
            String query;
            PreparedStatement stmt;
            
            if (!barcode.isEmpty() && !nameInput.isEmpty()) {  // لو اليوزر دخل الباركود والاسم مع بعض
                query = "SELECT product_barcode, product_name, product_price, product_quantity FROM products WHERE product_barcode=? AND product_name=?";
                stmt = con.prepareStatement(query);
                stmt.setString(1, barcode);
                stmt.setString(2, nameInput);
            } else if (!barcode.isEmpty()) {  // لو دخل الباركود بس
                query = "SELECT product_barcode, product_name, product_price, product_quantity FROM products WHERE product_barcode=?";
                stmt = con.prepareStatement(query);
                stmt.setString(1, barcode);
            } else {  // لو دخل اسم المنتج بس
                query = "SELECT product_barcode, product_name, product_price, product_quantity FROM products WHERE product_name=?";
                stmt = con.prepareStatement(query);
                stmt.setString(1, nameInput);
            }

            ResultSet rs = stmt.executeQuery();  // تنفيذ القويرى

            if (rs.next()) {  // لو المنتج موجود في الداتابيز
                
                // بنسحب بيانات المنتج من الداتابيز
                String productBarcode = rs.getString("product_barcode");
                String productName = rs.getString("product_name");
                double price = rs.getDouble("product_price");
                int stock = rs.getInt("product_quantity");

                // نتأكد إن الكمية المطلوبة مش أكبر من الكمية اللي في المخزن
                if (quantityNeeded > stock) {
                    JOptionPane.showMessageDialog(
                    this,
                    "Not enough quantity in the inventory!\nThe available quantity is: " + stock,
                    "Warning",
                    JOptionPane.WARNING_MESSAGE
                    );               
                }

                boolean itemExists = false;  // نشوف هل المنتج ده مضاف قبل كده في جدول البيع ولا لأ
                for (int i = 0; i < dtmSales.getRowCount(); i++) {
                    String existingBarcode = dtmSales.getValueAt(i, 1).toString(); // الباركود الموجود في جدول البيع
                    if (existingBarcode.equals(productBarcode)) {  // لو نفس المنتج موجود
                        int existingQty = (int) dtmSales.getValueAt(i, 3);  // الكمية القديمة
                        int newQty = existingQty + quantityNeeded;  // الكمية الجديدة
                        
                        // نتأكد إن الكمية الجديدة مش اكتر من اللى فى المخزن
                        if (newQty > stock) {
                            JOptionPane.showMessageDialog(this, "Cannot add. Total exceeds stock!");
                            return;
                        }
                        
                        // تحديث الكمية والإجمالي في جدول البيع
                        dtmSales.setValueAt(newQty, i, 3);
                        dtmSales.setValueAt(newQty * price, i, 4);
                        itemExists = true;
                        break;
                    }
                }

                // لو المنتج مش موجود قبل كده في جدول المبيعات
                if (!itemExists) {
                    // نضيف صف جديد في جدول المبيعات
                    dtmSales.addRow(new Object[]{
                        productName,
                        productBarcode,
                        price,
                        quantityNeeded,
                        price * quantityNeeded
                    });
                }

                // لبرنامج هو اللي يحط الخانات تلقائي من غير ما اليوزر يكتب حاجة
                item_barcode_txtf.setText(productBarcode);  // يحط الباركود تلقائي
                item_name_txtf.setText(productName);  // يحط الاسم تلقائي
                
                item_barcode_txtf.setText("");  // نفضى خانة الباركود استعدادا للمنتج اللى هيتعمله اضافة بعد كدة
                item_name_txtf.setText("");  // نفضى خانة اسم المنتج استعدادا للمنتج اللى هيتعمله اضافة بعد كدة
                item_quantity_txtf.setText("");  // نفضى خانة الكمية استعدادا للمنتج اللى هيتعمله اضافة بعد كدة
                item_barcode_txtf.requestFocus();  // نرجع الكيرسور بتاع الماوس على خانة الباركود و دة مفيد لجهاز الاسكانر بتاع الباركود

            } else {  // لو المنتج مش موجود في المخزن
                JOptionPane.showMessageDialog(
                   this,
                   "Product not found in inventory!",
                   "Product Not Found",
                   JOptionPane.WARNING_MESSAGE
               );
            }

            rs.close();    // خلصنا قراءة البيانات من الداتا بيز فبنقفل الجدول المؤقت اللى فى الميمورى
            stmt.close();  // خلصنا استخدام القويرى فبنقفل الاداة اللى بتكلم الداتابيز

        } catch (NumberFormatException e) {  // لو المستخدم دخل قيمة مش رقم في الكمية
            JOptionPane.showMessageDialog(this, "Quantity must be a number!");
        } catch (SQLException ex) {  // أي خطأ جاى من الداتابيز
            Logger.getLogger(Dashboard.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }//GEN-LAST:event_add_item_btnActionPerformed

    private void delete_item_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_delete_item_btnActionPerformed
        // TODO add your handling code here:
        int selectedRow = sales_tbl.getSelectedRow();  // بنجيب رقم الصف اللى اليوزر واقف عليه فى جدول البيع
        
        // لو جدول البيع فاضى اليوزر بيحاول يدوس على الزرار
        if (dtmSales.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                this,
                "There are no items to delete.",
                "Warning",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // لو القيمة سالب واحد يبقى اليوزر محددش اى صف فى جدول البيع
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select an item from the table to delete!",
                "Warning",
                JOptionPane.WARNING_MESSAGE
            );
        } else {  // لو المستخدم محددش صف من الجدول
            dtmSales.removeRow(selectedRow);  // مسح الصف المتحدد من  جدول البيع

            // تفريغ التيكست فيلدز بعد مسح المنتج من الجدول
            item_barcode_txtf.setText("");
            item_name_txtf.setText("");
            item_quantity_txtf.setText("");
        }
    }//GEN-LAST:event_delete_item_btnActionPerformed

    private void receipt_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_receipt_btnActionPerformed
        // TODO add your handling code here:
        
        // لو العميل لسا محاسبش بس الكاشير عايز يطبع فاتورة ساعتها مش هنطبع غير لما العميل يدفع
        if (!saleCompleted) {
            JOptionPane.showMessageDialog(
                this,
                "Cannot generate receipt!\nCustomer has not paid yet.",
                "Warning",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        
        if (dtmSales.getRowCount() == 0) { //  نتأكد إن جدول المبيعات مش فاضي
            JOptionPane.showMessageDialog(this, "No items to generate receipt!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // تجهيز رقم الفاتورة الجديد من الداتابيز
        int detail_id = 1; // قيمة افتراضية لو دي أول عملية بيع
        try {
            // نتأكد إن الاتصال بالداتابيز شغال
            if (con == null || con.isClosed()) {
                con = DriverManager.getConnection("jdbc:mysql://localhost:3306/supermarket_db", "root", "admin123");
            }
            
            // تنفيذ قويرى  بيجيب آخر رقم فاتورة
            Statement s = con.createStatement(); 
            ResultSet rs = s.executeQuery("SELECT MAX(sale_id) FROM sales");
            if (rs.next()) {
                // لو فية عمليات بيع بفواتير حصلت قببل كدة نزود واحد على رقم اخر عملية بيع
                detail_id = rs.getInt("detail_id") + 1;
            }
        } catch (SQLException ex) {
            Logger.getLogger(Dashboard.class.getName()).log(Level.SEVERE, null, ex);
        }

        // تجهيز التاريخ والوقت الحالي
        java.text.SimpleDateFormat dateF = new java.text.SimpleDateFormat("yyyy-MM-dd");
        java.text.SimpleDateFormat timeF = new java.text.SimpleDateFormat("HH:mm");
        java.util.Date now = new java.util.Date();
        
        double grandTotal = 0.0;  // متغير لحساب الإجمالي الكلى

        // HTML بناء شكل الفاتورة باستخدام اكواد
        StringBuilder html = new StringBuilder();
        html.append("<html>");
        html.append("<body dir='rtl' style='font-family: Arial; font-size: 12px;'>"); // اتجاه من اليمين للشمال عشان العربي
        
        // Header
        html.append("<div style='text-align: center;'>");
        
        // رقم الفاتورة
        html.append("<h3>الفاتورة رقم: " + detail_id + "</h3>"); 
        // --------------------------------------------------------
        
        // التاريخ و الوقت
        html.append("<table style='width: 100%; border: 0px;'>");
        html.append("<tr><td>التاريخ: " + dateF.format(now) + "</td><td style='text-align: right;'>الوقت: " + timeF.format(now) + "</td></tr>");
        html.append("</table>");
        html.append("</div>");
        
        html.append("<hr>");

        // عناوين الجدول
        html.append("<table style='width: 100%; border-collapse: collapse; text-align: center;'>");
        html.append("<tr style='border-bottom: 1px dashed black;'>");
        html.append("<th style='text-align: right; padding-right: 15px;'>الصنف </th>"); 
        html.append("<th>الكمية</th>"); 
        html.append("<th>السعر</th>"); 
        html.append("<th>الاجمالي</th>"); 
        html.append("</tr>");

        // بيانات الاصناف
        for (int i = 0; i < dtmSales.getRowCount(); i++) {
            // الأعمدة: الاسم - الباركود - السعر - الكمية - الإجمالي
            String name = dtmSales.getValueAt(i, 0).toString();
            String price = dtmSales.getValueAt(i, 2).toString();
            String qty = dtmSales.getValueAt(i, 3).toString();
            String total = dtmSales.getValueAt(i, 4).toString();

            grandTotal += Double.parseDouble(total); // جمع الإجمالي الكلي

            html.append("<tr>");
            html.append("<td style='text-align: right; padding: 4px;'>" + name + "</td>");
            html.append("<td>" + qty + "</td>");
            html.append("<td>" + price + "</td>");
            html.append("<td>" + total + "</td>");
            html.append("</tr>");
        }
        html.append("</table>");
        
        html.append("<hr>");

        // خاتمة الفاتورة
        html.append("<table style='width: 100%; font-weight: bold;'>");
        html.append("<tr style='font-size: 16px;'><td style='text-align: right;'>الإجمالي النهائي:</td><td style='text-align: left;'>" + String.format("%.2f", grandTotal) + " جنية</td></tr>");
        html.append("</table>");
        
        html.append("<br><p style='text-align: center;'>شكرا لتسوقكم<br>Thank you for shopping</p>");
        
        html.append("</body></html>");

        // عرض الفاتورة
        javax.swing.JTextPane receiptPane = new javax.swing.JTextPane();
        receiptPane.setContentType("text/html");
        receiptPane.setText(html.toString());
        receiptPane.setEditable(false);
        
        // أزرار الطباعة أو الإغلاق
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
        
        // Print لو المستخدم اختار
        if (result == 0) {
            try {
                receiptPane.print(); 
            } catch (java.awt.print.PrinterException ex) {
                Logger.getLogger(Dashboard.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        
        // تصفير جدول المبيعات وتجهيز النظام لعملية بيع جديدة
        dtmSales.setRowCount(0);
        clearPOSFields();
        fillProductsTable();
        saleCompleted = false;
    }//GEN-LAST:event_receipt_btnActionPerformed

    private void pay_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pay_btnActionPerformed
        // TODO add your handling code here:
        
        // لو عملية البيع دي اتدفعت قبل كده نمنع الدفع تاني
        if (saleCompleted) {
            JOptionPane.showMessageDialog(
                this,
                "This sale is already paid!",
                "Warning",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        
        DefaultTableModel model = (DefaultTableModel) sales_tbl.getModel();  // بنجيب التيبول موديل بتاع جدول المبيعات

        // نتاكد ان جدول البيع مش فاضي
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "The POS table is empty.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // حساب الحساب الكلى لكل الاصناف
        double totalAmount = 0.0;
        for (int i = 0; i < model.getRowCount(); i++) {
            totalAmount += Double.parseDouble(model.getValueAt(i, 4).toString());
        }

        // لو اليوزر لغى العملية
        String cashInput = JOptionPane.showInputDialog(this, "Total is: " + totalAmount + " Pound " + "\nEnter Cash Amount:");
        if (cashInput == null) return; // cancelled

        double cashAmount;
        try {  
            cashAmount = Double.parseDouble(cashInput.trim());  // نحول المبلغ اللى اليوزر هيدفعه لقيمة دابل
        } catch (NumberFormatException ex) {  // لواليوزر  دخل قيمة مش رقم
            JOptionPane.showMessageDialog(this, "Invalid cash amount.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // نتأكد إن الفلوس المدفوعة هتقضى
        if (cashAmount < totalAmount) {
            JOptionPane.showMessageDialog(this, "Insufficient Cash.", "Warninig", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double change = cashAmount - totalAmount;  // حساب الباقي

        Connection con = null;
        try {  // كونكشن بالداتا بيز
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/supermarket_db", "root", "admin123");
            con.setAutoCommit(false);  // هنا بنقله استنا متحفظ اى تغيير فى الداتا بيز دلوقتى و استنى لحد ما اققلك احفظ كله مرة واحدة

            // إدخال عملية البيع الرئيسية فى الداتابيز فى جدول السيلز
            String insertSaleSql = "INSERT INTO sales (sale_date, total_amount, cashier_id) VALUES (NOW(), ?, ?)";
            try (PreparedStatement pstSale = con.prepareStatement(insertSaleSql, Statement.RETURN_GENERATED_KEYS)) {
                pstSale.setDouble(1, totalAmount);
                pstSale.setString(2, this.userId); // الموظف اللي عامل عملية البيع
                pstSale.executeUpdate();

                // نجيب رقم عملية البيع اللي اتعمل تلقائي
                ResultSet rsKeys = pstSale.getGeneratedKeys();
                int saleId = 0;
                if (rsKeys.next()) {
                    saleId = rsKeys.getInt(1);
                } else {
                    throw new SQLException("Creating sale failed, no ID obtained.");
                }

                // إدخال تفاصيل البيع
                String insertDetailSql = "INSERT INTO sales_details (sale_id, item_barcode, item_name, item_quantity, item_price, subtotal_price) VALUES (?, ?, ?, ?, ?, ?)";
                
                // تحديث الكمية في المخزن
                String updateStockSql  = "UPDATE products SET product_quantity = product_quantity - ? WHERE product_barcode = ?";

                try (PreparedStatement pstDetail = con.prepareStatement(insertDetailSql);
                     PreparedStatement pstUpdateProduct = con.prepareStatement(updateStockSql)) {
                    
                    // نلووب  على كل الأصناف اللي في جدول البيع
                    for (int i = 0; i < model.getRowCount(); i++) {
                        String name      = model.getValueAt(i, 0).toString(); 
                        String barcode   = model.getValueAt(i, 1).toString(); 
                        double price     = Double.parseDouble(model.getValueAt(i, 2).toString());
                        int quantity     = Integer.parseInt(model.getValueAt(i, 3).toString());
                        double lineTotal = Double.parseDouble(model.getValueAt(i, 4).toString());

                        // إضافة تفاصيل البيع فى الداتا بيز
                        pstDetail.setInt(1, saleId);
                        pstDetail.setString(2, barcode);
                        pstDetail.setString(3, name);
                        pstDetail.setInt(4, quantity);
                        pstDetail.setDouble(5, price);
                        pstDetail.setDouble(6, lineTotal);
                        pstDetail.addBatch();

                        // تحديث المخزن بعد عملية البيع
                        pstUpdateProduct.setInt(1, quantity);
                        pstUpdateProduct.setString(2, barcode);
                        pstUpdateProduct.addBatch();
                    }

                    // تنفيذ كل العمليات مرة واحدة بس
                    pstDetail.executeBatch();
                    pstUpdateProduct.executeBatch();
                }

                // هنا بقا قلناله يحفظ التغيير اللى فى الداتابيز كلها مرة واحدة
                con.commit();
                saleCompleted = true;

                // رسالة نجاح الدفع وإظهار الباقي
                JOptionPane.showMessageDialog(this, 
                    "Payment Successful!\nTotal: " + totalAmount + " Pound" +
                    "\nCash: " + cashAmount + " Pound" +
                    "\nChange: " + change + " Pound" , 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {  // لو حصل اى  خطأ نرجع كل حاجة زى ما كانت قبل عملية البيع و كأن البيع دا محصلش
            if (con != null) {
                try { con.rollback(); // Reset للداتابيز
                } catch (SQLException e1) {}  
            }
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        } finally {  // نتأكد إن اتصال الداتابيز لسه موجود
            if (con != null) {
                try { con.setAutoCommit(true); // بنرجع اعدادات الداتابيز لطبيعتها يعنى اى قويرى يتنفذ يتحفظ فى ساعتها ميستناش اما نقله احفظ كله مرة واحدة
                      con.close(); 
                    } catch (SQLException e) {}
            }
        }
    }//GEN-LAST:event_pay_btnActionPerformed

    private void reset_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_reset_btnActionPerformed
        // TODO add your handling code here:
        
        // بنشوف الجدول فاضي ولا اية
        if(dtmSales.getRowCount() == 0){
            JOptionPane.showMessageDialog(this, "The table is already empty!", "Warning", JOptionPane.WARNING_MESSAGE);
            return; 
        }

        dtmSales.setRowCount(0);  // مسح كل البيانات من جدول البيع

        // تفريف التيكست فيلدز
        item_barcode_txtf.setText("");  
        item_name_txtf.setText("");
        item_quantity_txtf.setText("");

        item_barcode_txtf.requestFocus();  // رجوع الكيرسور بتاع الماوس على خانة الباركود ودة زى ما قلنا انه مفيد لجهاز سكان الباركود
    }//GEN-LAST:event_reset_btnActionPerformed

    private void recipts_history_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_recipts_history_btnActionPerformed
        // TODO add your handling code here:
        // لو الفريم لسه متفتحش أو كان اتقفل
        if (receiptsHistoryFrame == null || !receiptsHistoryFrame.isDisplayable()) {

            receiptsHistoryFrame = new ReceiptsHistory();
            receiptsHistoryFrame.setVisible(true);

        } else {
            // لو الفريم مفتوح فعلا
            receiptsHistoryFrame.toFront();   // يجيب الفريم قدام
            receiptsHistoryFrame.requestFocus(); //يخلى الفريم شغال 
        }
    }//GEN-LAST:event_recipts_history_btnActionPerformed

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

        /* تشغيل الداشبورد */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup RadioButtonsGroup;
    private javax.swing.JButton add_item_btn;
    private javax.swing.JButton add_product_btn;
    private javax.swing.JButton add_user_btn;
    private javax.swing.JRadioButton admin_radio_btn;
    private javax.swing.JLabel billing_icon;
    private javax.swing.JRadioButton cashier_radio_btn;
    private javax.swing.JPanel dashboardPanel;
    private javax.swing.JButton delete_item_btn;
    private javax.swing.JButton delete_product_btn;
    private javax.swing.JButton delete_user_btn;
    private javax.swing.JLabel employee_icon;
    private javax.swing.JLabel id_lbl;
    private javax.swing.JLabel item_Quantity_lbl;
    private javax.swing.JTextField item_barcode_txtf;
    private javax.swing.JLabel item_name_lbl;
    private javax.swing.JTextField item_name_txtf;
    private javax.swing.JTextField item_quantity_txtf;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JButton log_out_btn;
    private javax.swing.JLabel log_out_icon;
    private javax.swing.JRadioButton manager_radio_btn;
    private javax.swing.JPanel panelMain;
    private javax.swing.JPanel panelPOS;
    private javax.swing.JPanel panelProducts;
    private javax.swing.JPanel panelUsers;
    private javax.swing.JButton pay_btn;
    private javax.swing.JLabel pay_icon;
    private javax.swing.JTextField product_barcode_txtf;
    private javax.swing.JLabel product_id_lbl1;
    private javax.swing.JLabel product_name_lbl;
    private javax.swing.JTextField product_name_txtf;
    private javax.swing.JLabel product_price_lbl;
    private javax.swing.JTextField product_price_txtf;
    private javax.swing.JTextField product_search;
    private javax.swing.JButton products_btn;
    private javax.swing.JLabel products_icon;
    private javax.swing.JTable products_tbl;
    private javax.swing.JLabel quantity_lbl;
    private javax.swing.JTextField quantity_txtf;
    private javax.swing.JButton receipt_btn;
    private javax.swing.JLabel receipt_icon;
    private javax.swing.JToggleButton recipts_history_btn;
    private javax.swing.JButton reset_btn;
    private javax.swing.JLabel reset_icon;
    private javax.swing.JButton sales_btn;
    private javax.swing.JTable sales_tbl;
    private javax.swing.JLabel search_icon1;
    private javax.swing.JLabel search_icon2;
    private javax.swing.JPanel sidebar_panel;
    private javax.swing.JButton update_product_btn;
    private javax.swing.JButton update_user_btn;
    private javax.swing.JLabel user_id_lbl;
    private javax.swing.JTextField user_id_txtf;
    private javax.swing.JLabel user_name_lbl;
    private javax.swing.JTextField user_name_txtf;
    private javax.swing.JLabel user_role_lbl;
    private javax.swing.JTextField user_search;
    private javax.swing.JButton users_btn;
    private javax.swing.JLabel users_icon;
    private javax.swing.JTable users_tbl;
    // End of variables declaration//GEN-END:variables
}
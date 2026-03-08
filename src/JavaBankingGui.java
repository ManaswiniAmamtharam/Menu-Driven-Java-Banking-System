import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class JavaBankingGui {

    static Connection con;

    public static void main(String[] args) {

        try {

            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/banking_lumo",
                    "root",
                    "manager"
            );

            showMainMenu();

        } catch(Exception e){
            e.printStackTrace();
        }
    }

    // MAIN MENU
    static void showMainMenu(){

        JFrame frame = new JFrame("LUMO Banking System");

        frame.setLayout(new GridLayout(9,1,10,10));

        JButton reg = new JButton("Customer Registration");
        JButton transfer = new JButton("Fund Transfer");
        JButton loan = new JButton("Insert Loan");
        JButton partPay = new JButton("Loan Part Payment");
        JButton mobile = new JButton("Update Mobile");
        JButton dob = new JButton("Update DOB");
        JButton address = new JButton("Update Address");
        JButton display = new JButton("Display Tables");
        JButton exit = new JButton("Exit");

        frame.add(reg);
        frame.add(transfer);
        frame.add(loan);
        frame.add(partPay);
        frame.add(mobile);
        frame.add(dob);
        frame.add(address);
        frame.add(display);
        frame.add(exit);

        frame.setSize(300,400);
        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        reg.addActionListener(e->{frame.dispose(); registerCustomer();});
        transfer.addActionListener(e->{frame.dispose(); fundTransfer();});
        loan.addActionListener(e->{frame.dispose(); insertLoan();});
        partPay.addActionListener(e->{frame.dispose(); loanPartPayment();});
        mobile.addActionListener(e->{frame.dispose(); updateMobile();});
        dob.addActionListener(e->{frame.dispose(); updateDOB();});
        address.addActionListener(e->{frame.dispose(); updateAddress();});
        display.addActionListener(e->{frame.dispose(); displayTables();});
        exit.addActionListener(e->System.exit(0));
    }

    // CUSTOMER REGISTRATION
    static void registerCustomer(){

        JFrame f = new JFrame("Customer Registration");

        JPanel panel = new JPanel(new GridLayout(9,2,10,10));

        JTextField cid = new JTextField();
        JTextField name = new JTextField();
        JTextField mobile = new JTextField();
        JTextField dob = new JTextField();
        JTextField address = new JTextField();
        JTextField accId = new JTextField();
        JTextField type = new JTextField();
        JTextField balance = new JTextField();

        JButton submit = new JButton("Register");
        JButton back = new JButton("Back");

        panel.add(new JLabel("Customer ID"));
        panel.add(cid);

        panel.add(new JLabel("Name"));
        panel.add(name);

        panel.add(new JLabel("Mobile"));
        panel.add(mobile);

        panel.add(new JLabel("DOB"));
        panel.add(dob);

        panel.add(new JLabel("Address"));
        panel.add(address);

        panel.add(new JLabel("Account ID"));
        panel.add(accId);

        panel.add(new JLabel("Type"));
        panel.add(type);

        panel.add(new JLabel("Balance"));
        panel.add(balance);

        panel.add(back);
        panel.add(submit);

        f.add(panel);

        f.setSize(350,400);
        f.setVisible(true);

        submit.addActionListener(e->{

            try{

                PreparedStatement ps1 = con.prepareStatement(
                        "INSERT INTO customer VALUES(?,?,?,?,?)");

                ps1.setInt(1,Integer.parseInt(cid.getText()));
                ps1.setString(2,name.getText());
                ps1.setString(3,mobile.getText());
                ps1.setString(4,dob.getText());
                ps1.setString(5,address.getText());
                ps1.executeUpdate();

                PreparedStatement ps2 = con.prepareStatement(
                        "INSERT INTO accounts VALUES(?,?,?,?)");

                ps2.setInt(1,Integer.parseInt(accId.getText()));
                ps2.setInt(2,Integer.parseInt(cid.getText()));
                ps2.setDouble(3,Double.parseDouble(balance.getText()));
                ps2.setString(4,type.getText());

                ps2.executeUpdate();

                JOptionPane.showMessageDialog(f,"Customer Registered");

            }catch(Exception ex){
                ex.printStackTrace();
            }
        });

        back.addActionListener(e->{f.dispose(); showMainMenu();});
    }

    // FUND TRANSFER
    static void fundTransfer(){

        JFrame f = new JFrame("Fund Transfer");

        JPanel panel = new JPanel(new GridLayout(4,2,10,10));

        JTextField from = new JTextField();
        JTextField to = new JTextField();
        JTextField amount = new JTextField();

        JButton transfer = new JButton("Transfer");
        JButton back = new JButton("Back");

        panel.add(new JLabel("From Account"));
        panel.add(from);

        panel.add(new JLabel("To Account"));
        panel.add(to);

        panel.add(new JLabel("Amount"));
        panel.add(amount);

        panel.add(back);
        panel.add(transfer);

        f.add(panel);

        f.setSize(300,200);
        f.setVisible(true);

        transfer.addActionListener(e->{

            try{

                double amt = Double.parseDouble(amount.getText());

                PreparedStatement ps1 = con.prepareStatement(
                        "UPDATE accounts SET balance=balance-? WHERE account_id=?");

                ps1.setDouble(1,amt);
                ps1.setInt(2,Integer.parseInt(from.getText()));
                ps1.executeUpdate();

                PreparedStatement ps2 = con.prepareStatement(
                        "UPDATE accounts SET balance=balance+? WHERE account_id=?");

                ps2.setDouble(1,amt);
                ps2.setInt(2,Integer.parseInt(to.getText()));
                ps2.executeUpdate();

                PreparedStatement ps3 = con.prepareStatement(
                        "INSERT INTO transactions(from_account,to_account,amount) VALUES(?,?,?)");

                ps3.setInt(1,Integer.parseInt(from.getText()));
                ps3.setInt(2,Integer.parseInt(to.getText()));
                ps3.setDouble(3,amt);
                ps3.executeUpdate();

                JOptionPane.showMessageDialog(f,"Transfer Successful");

            }catch(Exception ex){
                ex.printStackTrace();
            }
        });

        back.addActionListener(e->{f.dispose(); showMainMenu();});
    }

    // INSERT LOAN
    static void insertLoan(){

        JFrame f = new JFrame("Insert Loan");

        JPanel panel = new JPanel(new GridLayout(6,2,10,10));

        JTextField loanId = new JTextField();
        JTextField custId = new JTextField();
        JTextField principal = new JTextField();
        JTextField rate = new JTextField();
        JTextField tenure = new JTextField();

        JButton submit = new JButton("Insert");
        JButton back = new JButton("Back");

        panel.add(new JLabel("Loan ID"));
        panel.add(loanId);

        panel.add(new JLabel("Customer ID"));
        panel.add(custId);

        panel.add(new JLabel("Principal"));
        panel.add(principal);

        panel.add(new JLabel("Rate"));
        panel.add(rate);

        panel.add(new JLabel("Tenure"));
        panel.add(tenure);

        panel.add(back);
        panel.add(submit);

        f.add(panel);

        f.setSize(300,250);
        f.setVisible(true);

        submit.addActionListener(e->{

            try{

                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO loans VALUES(?,?,?,?,?)");

                ps.setInt(1,Integer.parseInt(loanId.getText()));
                ps.setInt(2,Integer.parseInt(custId.getText()));
                ps.setDouble(3,Double.parseDouble(principal.getText()));
                ps.setDouble(4,Double.parseDouble(rate.getText()));
                ps.setInt(5,Integer.parseInt(tenure.getText()));

                ps.executeUpdate();

                JOptionPane.showMessageDialog(f,"Loan Inserted");

            }catch(Exception ex){
                ex.printStackTrace();
            }
        });

        back.addActionListener(e->{f.dispose(); showMainMenu();});
    }

    // DISPLAY TABLES USING JTable
    static void displayTables(){

    JFrame frame = new JFrame("Display Database Tables");
    frame.setLayout(new BorderLayout());

    String[] tables = {"customer","accounts","loans","transactions"};

    JComboBox<String> tableSelect = new JComboBox<>(tables);

    JButton load = new JButton("Load Table");
    JButton back = new JButton("Back");

    JPanel topPanel = new JPanel();

    topPanel.add(new JLabel("Select Table:"));
    topPanel.add(tableSelect);
    topPanel.add(load);

    DefaultTableModel model = new DefaultTableModel();
    JTable table = new JTable(model);

    JScrollPane scroll = new JScrollPane(table);

    JPanel bottomPanel = new JPanel();
    bottomPanel.add(back);

    frame.add(topPanel,BorderLayout.NORTH);
    frame.add(scroll,BorderLayout.CENTER);
    frame.add(bottomPanel,BorderLayout.SOUTH);

    frame.setSize(600,400);
    frame.setVisible(true);

    // LOAD TABLE DATA
    load.addActionListener(e->{

        try{

            model.setRowCount(0);
            model.setColumnCount(0);

            String tableName = tableSelect.getSelectedItem().toString();

            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery("SELECT * FROM " + tableName);

            ResultSetMetaData meta = rs.getMetaData();

            int columns = meta.getColumnCount();

            // Column names
            for(int i=1;i<=columns;i++){
                model.addColumn(meta.getColumnName(i));
            }

            // Rows
            while(rs.next()){

                Object[] row = new Object[columns];

                for(int i=1;i<=columns;i++){
                    row[i-1] = rs.getObject(i);
                }

                model.addRow(row);
            }

        }catch(Exception ex){
            ex.printStackTrace();
        }

    });

    back.addActionListener(e->{
        frame.dispose();
        showMainMenu();
    });
}

    // SIMPLE UPDATE METHODS
    static void updateMobile(){

        String id = JOptionPane.showInputDialog("Customer ID");
        String mobile = JOptionPane.showInputDialog("New Mobile");

        try{

            PreparedStatement ps = con.prepareStatement(
                    "UPDATE customer SET mobile=? WHERE customer_id=?");

            ps.setString(1,mobile);
            ps.setInt(2,Integer.parseInt(id));

            ps.executeUpdate();

        }catch(Exception e){
            e.printStackTrace();
        }

        showMainMenu();
    }

    static void updateDOB(){

        String id = JOptionPane.showInputDialog("Customer ID");
        String dob = JOptionPane.showInputDialog("New DOB");

        try{

            PreparedStatement ps = con.prepareStatement(
                    "UPDATE customer SET dob=? WHERE customer_id=?");

            ps.setString(1,dob);
            ps.setInt(2,Integer.parseInt(id));

            ps.executeUpdate();

        }catch(Exception e){
            e.printStackTrace();
        }

        showMainMenu();
    }

    static void updateAddress(){

        String id = JOptionPane.showInputDialog("Customer ID");
        String address = JOptionPane.showInputDialog("New Address");

        try{

            PreparedStatement ps = con.prepareStatement(
                    "UPDATE customer SET address=? WHERE customer_id=?");

            ps.setString(1,address);
            ps.setInt(2,Integer.parseInt(id));

            ps.executeUpdate();

        }catch(Exception e){
            e.printStackTrace();
        }

        showMainMenu();
    }

    static void loanPartPayment(){
        JOptionPane.showMessageDialog(null,"Loan Part Payment Logic Same As Console Version");
        showMainMenu();
    }
}

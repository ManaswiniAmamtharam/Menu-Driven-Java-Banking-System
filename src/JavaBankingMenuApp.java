import java.sql.*;
import java.util.Scanner;

public class JavaBankingMenuApp {

    static Connection con;

    public static void main(String[] args) {

        try {
            // 🔹 Connect to MySQL
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/banking_lumo",
                    "root",
                    "manager"   // change password if needed
            );

            Scanner sc = new Scanner(System.in);
            int choice;

            do {
                System.out.println("\n===== LUMO BANKING SYSTEM =====");
                System.out.println("1. Customer Registration");
                System.out.println("2. Fund Transfer");
                System.out.println("3. Insert Loan");
                System.out.println("4. Loan Part Payment");
                System.out.println("5. Update Mobile Number");
                System.out.println("6. Update DOB");
                System.out.println("7. Update Address");
                System.out.println("8. Display Tables");
                System.out.println("9. Exit");
                System.out.print("Enter choice: ");

                choice = sc.nextInt();

                switch (choice) {

                    case 1:
                        registerCustomer(sc);
                        break;

                    case 2:
                        fundTransfer(sc);
                        break;

                    case 3:
                        insertLoan(sc);
                        break;
                    case 4:
                        loanPotPayment(sc);
                        break;

                    case 5:
                        updateMobile(sc);
                        break;

                    case 6:
                        updateDOB(sc);
                        break;

                    case 7:
                        updateAddress(sc);
                        break;

                    case 8:
                        displayTables();
                        break;

                    case 9:
                        System.out.println("Thank you!");
                        break;

                    default:
                        System.out.println("Invalid choice");
                }

            } while (choice != 9);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==============================
    // 1. CUSTOMER REGISTRATION
    // ==============================
    static void registerCustomer(Scanner sc) throws SQLException {

    System.out.print("Customer ID: ");
    int custId = sc.nextInt();
    sc.nextLine();

    System.out.print("Name: ");
    String name = sc.nextLine();

    System.out.print("Mobile: ");
    String mobile = sc.nextLine();

    System.out.print("DOB (YYYY-MM-DD): ");
    String dob = sc.nextLine();

    System.out.print("Address: ");
    String address = sc.nextLine();

    System.out.print("Account ID: ");
    int accId = sc.nextInt();

    System.out.print("Account Type (Savings/Current): ");
    sc.nextLine();
    String accType = sc.nextLine();

    System.out.print("Initial Deposit Amount: ");
    double balance = sc.nextDouble();

    // Insert into customer table
    PreparedStatement ps1 = con.prepareStatement(
        "INSERT INTO customer VALUES (?, ?, ?, ?, ?)"
    );

    ps1.setInt(1, custId);
    ps1.setString(2, name);
    ps1.setString(3, mobile);
    ps1.setString(4, dob);
    ps1.setString(5, address);
    ps1.executeUpdate();

    // Insert into accounts table
    PreparedStatement ps2 = con.prepareStatement(
        "INSERT INTO accounts VALUES (?, ?, ?, ?)"
    );

    ps2.setInt(1, accId);
    ps2.setInt(2, custId);
    ps2.setDouble(3, balance);
    ps2.setString(4, accType);
    ps2.executeUpdate();

    System.out.println("Customer and Account Created Successfully!");
    }

    // ==============================
    // 2. FUND TRANSFER
    // ==============================
    static void fundTransfer(Scanner sc) throws SQLException {

        System.out.print("From Account ID: ");
        int fromAcc = sc.nextInt();

        System.out.print("To Account ID: ");
        int toAcc = sc.nextInt();

        System.out.print("Amount: ");
        double amt = sc.nextDouble();

        // Deduct
        PreparedStatement ps1 = con.prepareStatement(
                "UPDATE accounts SET balance = balance - ? WHERE account_id = ?"
        );
        ps1.setDouble(1, amt);
        ps1.setInt(2, fromAcc);
        ps1.executeUpdate();

        // Add
        PreparedStatement ps2 = con.prepareStatement(
                "UPDATE accounts SET balance = balance + ? WHERE account_id = ?"
        );
        ps2.setDouble(1, amt);
        ps2.setInt(2, toAcc);
        ps2.executeUpdate();

        // Transaction entry
        PreparedStatement ps3 = con.prepareStatement(
                "INSERT INTO transactions (from_account, to_account, amount) VALUES (?, ?, ?)"
        );
        ps3.setInt(1, fromAcc);
        ps3.setInt(2, toAcc);
        ps3.setDouble(3, amt);
        ps3.executeUpdate();

        System.out.println("Fund Transfer Successful!");
    }
    // ==============================
// INSERT LOAN
// ==============================
    static void insertLoan(Scanner sc) throws SQLException {
    System.out.print("Loan ID: ");
    int loanId = sc.nextInt();

    System.out.print("Customer ID: ");
    int custId = sc.nextInt();

    System.out.print("Principal Amount: ");
    double principal = sc.nextDouble();

    System.out.print("Interest Rate (Annual %): ");
    double rate = sc.nextDouble();

    System.out.print("Tenure (in months): ");
    int tenure = sc.nextInt();

    // 🔹 STANDARD EMI CALCULATION (Reducing Balance)
    double monthlyRate = rate / 12 / 100;
    double emi = (principal * monthlyRate * Math.pow(1 + monthlyRate, tenure)) /
                 (Math.pow(1 + monthlyRate, tenure) - 1);
    double totalAmount = emi * tenure;
    double totalInterest = totalAmount - principal;

    // Insert into loans table (unchanged)
    PreparedStatement ps = con.prepareStatement(
            "INSERT INTO loans VALUES (?, ?, ?, ?, ?)"
    );

    ps.setInt(1, loanId);
    ps.setInt(2, custId);
    ps.setDouble(3, principal);
    ps.setDouble(4, rate);
    ps.setInt(5, tenure);

    ps.executeUpdate();

    System.out.println("\nLoan Inserted Successfully!");
    System.out.printf("Monthly EMI: %.2f%n", emi);
    System.out.printf("Total Interest: %.2f%n", totalInterest);
    System.out.printf("Total Amount to be Paid: %.2f%n", totalAmount);
    }


    // ==============================
    // 3. LOAN POT PAYMENT
    // ==============================
    static void loanPotPayment(Scanner sc) throws SQLException {
    System.out.print("Loan ID: ");
    int loanId = sc.nextInt();

    System.out.print("Part Payment Amount: ");
    double payment = sc.nextDouble();

    // Fetch loan details
    PreparedStatement ps = con.prepareStatement(
            "SELECT principal, interest_rate, tenure_months FROM loans WHERE loan_id = ?"
    );
    ps.setInt(1, loanId);

    ResultSet rs = ps.executeQuery();

    if (!rs.next()) {
        System.out.println("Loan not found!");
        return;
    }

    double principal = rs.getDouble("principal");
    double rate = rs.getDouble("interest_rate");
    int tenure = rs.getInt("tenure_months");

    // Calculate current EMI (standard formula)
    double monthlyRate = rate / 12 / 100;
    double currentEMI = (principal * monthlyRate * Math.pow(1 + monthlyRate, tenure)) /
                        (Math.pow(1 + monthlyRate, tenure) - 1);
    
    System.out.printf("\nCurrent EMI: %.2f%n", currentEMI);

    System.out.println("1. EMI Reduction");
    System.out.println("2. Tenure Reduction");
    int option = sc.nextInt();

    if (option == 1) {
        // EMI Reduction: Reduce principal, keep tenure same
        principal -= payment;

        double newEMI = (principal * monthlyRate * Math.pow(1 + monthlyRate, tenure)) /
                        (Math.pow(1 + monthlyRate, tenure) - 1);

        PreparedStatement update = con.prepareStatement(
                "UPDATE loans SET principal = ? WHERE loan_id = ?"
        );
        update.setDouble(1, principal);
        update.setInt(2, loanId);
        update.executeUpdate();

        System.out.printf("New EMI after reduction: %.2f%n", newEMI);

    } else if (option == 2) {
        // Tenure Reduction: Reduce principal, reduce tenure by calculated months
        principal -= payment;
        
        // Recalculate tenure needed for same EMI
        double targetEMI = currentEMI;
        int newTenure = calculateTenure(principal, monthlyRate, targetEMI);
        
        PreparedStatement update = con.prepareStatement(
                "UPDATE loans SET principal = ?, tenure_months = ? WHERE loan_id = ?"
        );
        update.setDouble(1, principal);
        update.setInt(2, newTenure);
        update.setInt(3, loanId);
        update.executeUpdate();

        System.out.println("Tenure Reduced!");
        System.out.printf("New EMI: %.2f (same), New Tenure: %d months%n", targetEMI, newTenure);

    } else {
        System.out.println("Invalid option");
    }
}

// Helper method to calculate tenure for given EMI
static int calculateTenure(double principal, double monthlyRate, double targetEMI) {
    // Approximation: solve n from EMI formula iteratively
    int tenure = 1;
    while (true) {
        double calculatedEMI = (principal * monthlyRate * Math.pow(1 + monthlyRate, tenure)) /
                              (Math.pow(1 + monthlyRate, tenure) - 1);
        if (calculatedEMI <= targetEMI + 0.01) { // Small tolerance
            return tenure;
        }
        tenure++;
        if (tenure > 360) break; // Safety limit
    }
    return tenure;
    }


    // ==============================
    // 4. UPDATE MOBILE
    // ==============================
    static void updateMobile(Scanner sc) throws SQLException {

        System.out.print("Customer ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("New Mobile: ");
        String mobile = sc.nextLine();

        PreparedStatement ps = con.prepareStatement(
                "UPDATE customer SET mobile = ? WHERE customer_id = ?"
        );
        ps.setString(1, mobile);
        ps.setInt(2, id);
        ps.executeUpdate();

        System.out.println("Mobile Updated!");
    }

    // ==============================
    // 5. UPDATE DOB
    // ==============================
    static void updateDOB(Scanner sc) throws SQLException {

        System.out.print("Customer ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("New DOB (YYYY-MM-DD): ");
        String dob = sc.nextLine();

        PreparedStatement ps = con.prepareStatement(
                "UPDATE customer SET dob = ? WHERE customer_id = ?"
        );
        ps.setString(1, dob);
        ps.setInt(2, id);
        ps.executeUpdate();

        System.out.println("DOB Updated!");
    }

    // ==============================
    // 6. UPDATE ADDRESS
    // ==============================
    static void updateAddress(Scanner sc) throws SQLException {

        System.out.print("Customer ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("New Address: ");
        String address = sc.nextLine();

        PreparedStatement ps = con.prepareStatement(
                "UPDATE customer SET address = ? WHERE customer_id = ?"
        );
        ps.setString(1, address);
        ps.setInt(2, id);
        ps.executeUpdate();

        System.out.println("Address Updated!");
    }

    // ==============================
    // 7. DISPLAY TABLES
    // ==============================
    static void displayTables() throws SQLException {

    Statement st = con.createStatement();

    // ================= CUSTOMER =================
    System.out.println("\n===== CUSTOMER TABLE =====");
    ResultSet rs1 = st.executeQuery("SELECT * FROM customer");

    while (rs1.next()) {
        System.out.println(
                "ID: " + rs1.getInt("customer_id") +
                " | Name: " + rs1.getString("name") +
                " | Mobile: " + rs1.getString("mobile") +
                " | DOB: " + rs1.getDate("dob") +
                " | Address: " + rs1.getString("address")
        );
    }

    // ================= ACCOUNTS =================
    System.out.println("\n===== ACCOUNTS TABLE =====");
    ResultSet rs2 = st.executeQuery("SELECT * FROM accounts");

    while (rs2.next()) {
        System.out.println(
                "Account ID: " + rs2.getInt("account_id") +
                " | Customer ID: " + rs2.getInt("customer_id") +
                " | Balance: " + rs2.getDouble("balance") +
                " | Type: " + rs2.getString("account_type")
        );
    }

    // ================= LOANS =================
    System.out.println("\n===== LOANS TABLE =====");
    ResultSet rs3 = st.executeQuery("SELECT * FROM loans");

    while (rs3.next()) {
        System.out.println(
                "Loan ID: " + rs3.getInt("loan_id") +
                " | Customer ID: " + rs3.getInt("customer_id") +
                " | Principal: " + rs3.getDouble("principal") +
                " | Interest Rate: " + rs3.getDouble("interest_rate") +
                " | Tenure: " + rs3.getInt("tenure_months")
        );
    }

    // ================= TRANSACTIONS =================
    System.out.println("\n===== TRANSACTIONS TABLE =====");
    ResultSet rs4 = st.executeQuery("SELECT * FROM transactions");

    while (rs4.next()) {
        System.out.println(
                "Transaction ID: " + rs4.getInt("transaction_id") +
                " | From: " + rs4.getInt("from_account") +
                " | To: " + rs4.getInt("to_account") +
                " | Amount: " + rs4.getDouble("amount") +
                " | Date: " + rs4.getTimestamp("transaction_date")
        );
    }
    }

}



package in.Bank;

import java.sql.*;
import java.util.Random;
import java.util.Scanner;

public class Bank {
    static Scanner sc = new Scanner(System.in);

    // Create account
    public void createAccount(Account acc) {
        try {
            Connection con = ConnectionClass.getConnection();
            String qry = "INSERT INTO ACCOUNT (name, account_no, email, phone, bal, pass) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(qry);
            ps.setString(1, acc.getName());
            ps.setInt(2, acc.getAccount_no());
            ps.setString(3, acc.getEmail());
            ps.setLong(4, acc.getPhno());
            ps.setDouble(5, acc.getBal());
            ps.setString(6, acc.getPass());

            int res = ps.executeUpdate();
            if (res > 0) {
                System.out.println("Account created successfully.");
            } else {
                System.err.println("Failed to create account.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Login
    public Account login(int accno, String email, String pass) {
        try {
            Connection con = ConnectionClass.getConnection();
            String qry = "SELECT * FROM ACCOUNT WHERE account_no = ? AND email = ? AND pass = ?";
            PreparedStatement ps = con.prepareStatement(qry);
            ps.setInt(1, accno);
            ps.setString(2, email);
            ps.setString(3, pass);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Account acc = new Account();
                acc.setAccount_no(rs.getInt("account_no"));
                acc.setName(rs.getString("name"));
                acc.setEmail(rs.getString("email"));
                acc.setPhno(rs.getLong("phone"));
                acc.setBal(rs.getDouble("bal"));
                acc.setPass(rs.getString("pass"));
                System.out.println("Logged In Successfully: ");
                return acc;
            } else {
                System.err.println("Invalid credentials.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Get account details from DB
    public Account getAccountDetails(int account_id) {
        try {
            Connection con = ConnectionClass.getConnection();
            String qry = "SELECT * FROM ACCOUNT WHERE account_no = ?";
            PreparedStatement ps = con.prepareStatement(qry);
            ps.setInt(1, account_id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Account a = new Account();
                a.setName(rs.getString("name"));
                a.setAccount_no(rs.getInt("account_no"));
                a.setEmail(rs.getString("email"));
                a.setPhno(rs.getLong("phone"));
                a.setBal(rs.getDouble("bal"));
                a.setPass(rs.getString("pass"));
                return a;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // View Account
    public void displayAccountDetails(Account acc) {
        System.out.println("************************************************************************");
        System.out.println("Account Number: " + acc.getAccount_no());
        System.out.println("Name: " + acc.getName());
        System.out.println("Email: " + acc.getEmail());
        System.out.println("Phone Number: " + acc.getPhno());
        System.out.println("Balance: " + acc.getBal());
        System.out.println("************************************************************************");
    }

    // Deposit
    public void Deposit(int account_no) {
        try {
            Connection con = ConnectionClass.getConnection();
            String qry = "SELECT * FROM ACCOUNT WHERE account_no = ?";
            PreparedStatement ps = con.prepareStatement(qry);
            ps.setInt(1, account_no);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                double currentBal = rs.getDouble("bal");
                System.out.print("Enter the amount to Deposit: ");
                double amount = sc.nextDouble();
                double newBal = currentBal + amount;

                String update = "UPDATE ACCOUNT SET bal = ? WHERE account_no = ?";
                PreparedStatement ps2 = con.prepareStatement(update);
                ps2.setDouble(1, newBal);
                ps2.setInt(2, account_no);
                ps2.executeUpdate();

                System.out.println("Amount " + amount + " deposited successfully.");
            } else {
                System.err.println("Account not found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Withdraw
    public void Withdraw() {
        try {
            Connection con = ConnectionClass.getConnection();
            System.out.print("Enter Your Account Number: ");
            int accno = sc.nextInt();
            System.out.print("Enter Your Password: ");
            String password = sc.next();

            String qry = "SELECT * FROM ACCOUNT WHERE account_no = ? AND pass = ?";
            PreparedStatement ps = con.prepareStatement(qry);
            ps.setInt(1, accno);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                double currentBal = rs.getDouble("bal");
                System.out.print("Enter amount to withdraw: ");
                double amount = sc.nextDouble();

                if (amount > currentBal) {
                    System.err.println("Insufficient Balance.");
                    return;
                }

                double newBal = currentBal - amount;
                String update = "UPDATE ACCOUNT SET bal = ? WHERE account_no = ?";
                PreparedStatement ps2 = con.prepareStatement(update);
                ps2.setDouble(1, newBal);
                ps2.setInt(2, accno);
                ps2.executeUpdate();

                System.out.println("Amount " + amount + " withdrawn successfully.");
            } else {
                System.err.println("Invalid account number or password.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Transfer Money
    public void TransferMoney() {
        try {
            Connection con = ConnectionClass.getConnection();
            System.out.print("Enter Sender's Account Number: ");
            int senderAcc = sc.nextInt();
            System.out.print("Enter Receiver's Account Number: ");
            int receiverAcc = sc.nextInt();
            System.out.print("Enter Amount to Transfer: ");
            double amount = sc.nextDouble();

            // Check sender
            String qrySender = "SELECT * FROM ACCOUNT WHERE account_no = ?";
            PreparedStatement psSender = con.prepareStatement(qrySender);
            psSender.setInt(1, senderAcc);
            ResultSet rsSender = psSender.executeQuery();

            if (!rsSender.next()) {
                System.err.println("Sender account not found.");
                return;
            }

            double senderBal = rsSender.getDouble("bal");
            if (senderBal < amount) {
                System.err.println("Insufficient Balance.");
                return;
            }

            // Check receiver
            String qryReceiver = "SELECT * FROM ACCOUNT WHERE account_no = ?";
            PreparedStatement psReceiver = con.prepareStatement(qryReceiver);
            psReceiver.setInt(1, receiverAcc);
            ResultSet rsReceiver = psReceiver.executeQuery();

            if (!rsReceiver.next()) {
                System.err.println("Receiver account not found.");
                return;
            }

            // Deduct from sender
            String deductQry = "UPDATE ACCOUNT SET bal = bal - ? WHERE account_no = ?";
            PreparedStatement psDeduct = con.prepareStatement(deductQry);
            psDeduct.setDouble(1, amount);
            psDeduct.setInt(2, senderAcc);
            psDeduct.executeUpdate();

            // Add to receiver
            String addQry = "UPDATE ACCOUNT SET bal = bal + ? WHERE account_no = ?";
            PreparedStatement psAdd = con.prepareStatement(addQry);
            psAdd.setDouble(1, amount);
            psAdd.setInt(2, receiverAcc);
            psAdd.executeUpdate();

            System.out.println("Transferred " + amount + " from A/C " + senderAcc + " to A/C " + receiverAcc);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Update name/email/phone/pass
    public void updateDetails(Account loggedIn) {
        try {
            Connection con = ConnectionClass.getConnection();
            System.out.println("What do you want to Change: ");
            System.out.println("************************************************************************");
            System.out.println("1. Name: ");
            System.out.println("2. Email: ");
            System.out.println("3. Phone Number: ");
            System.out.println("4: Password: ");
            System.out.println("5: Exit: ");
            System.out.println("************************************************************************");

            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();
            if (choice == 5) {
                System.out.println("Returning Back to Main Menu: ");
                return;
            }

            System.out.println("Are you Sure: ");
            System.out.println("1: Confirm: ");
            System.out.println("2: Back to main menu: ");
            int confirm = sc.nextInt();
            if (confirm != 1) {
                System.out.println("Returning Back to Main Menu: ");
                return;
            }

            System.out.print("Enter Your Account Number: ");
            int acc = sc.nextInt();
            if (acc != loggedIn.getAccount_no()) {
                System.err.println("Unauthorized Action.");
                return;
            }

            System.out.print("Enter Your Password: ");
            String pass = sc.next();
            String validate = "SELECT * FROM ACCOUNT WHERE account_no = ? AND pass = ?";
            PreparedStatement ps = con.prepareStatement(validate);
            ps.setInt(1, acc);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                System.err.println("Invalid Account Number or Password");
                return;
            }

            int otp = 1000 + new Random().nextInt(9000);
            System.out.println("Your Otp is: " + otp);
            System.out.print("Enter the OTP : ");
            int enteredOtp = sc.nextInt();

            if (enteredOtp != otp) {
                System.err.println("Incorrect OTP. Update Cancelled.");
                return;
            }

            switch (choice) {
                case 1:
                    sc.nextLine();
                    System.out.print("Enter your New Name: ");
                    String newName = sc.nextLine();
                    PreparedStatement psName = con.prepareStatement("UPDATE ACCOUNT SET name = ? WHERE account_no = ?");
                    psName.setString(1, newName);
                    psName.setInt(2, acc);
                    psName.executeUpdate();
                    System.out.println("Name updated successfully to " + newName);
                    break;

                case 2:
                    System.out.print("Enter your New Email: ");
                    String newEmail = sc.next();
                    PreparedStatement psEmail = con.prepareStatement("UPDATE ACCOUNT SET email = ? WHERE account_no = ?");
                    psEmail.setString(1, newEmail);
                    psEmail.setInt(2, acc);
                    psEmail.executeUpdate();
                    System.out.println("Email updated successfully to " + newEmail);
                    break;

                case 3:
                    System.out.print("Enter your New Phone Number: ");
                    long newPhone = sc.nextLong();
                    PreparedStatement psPhone = con.prepareStatement("UPDATE ACCOUNT SET phone = ? WHERE account_no = ?");
                    psPhone.setLong(1, newPhone);
                    psPhone.setInt(2, acc);
                    psPhone.executeUpdate();
                    System.out.println("Phone updated successfully to " + newPhone);
                    break;

                case 4:
                    System.out.print("Enter your New Password: ");
                    String newPass = sc.next();
                    PreparedStatement psPass = con.prepareStatement("UPDATE ACCOUNT SET pass = ? WHERE account_no = ?");
                    psPass.setString(1, newPass);
                    psPass.setInt(2, acc);
                    psPass.executeUpdate();
                    System.out.println("Password updated successfully.");
                    break;

                default:
                    System.err.println("Invalid choice.");
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

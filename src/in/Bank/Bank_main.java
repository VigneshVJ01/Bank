package in.Bank;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Random;
import java.util.Scanner;

public class Bank_main {
    private static final String Id = null;

    public static void main(String[] args) throws InterruptedException, SQLException {
        Scanner sc = new Scanner(System.in);
        Account acc = new Account();
        Bank b = new Bank();

        Connection con = ConnectionClass.getConnection();

		while (true) {
		    System.out.println("Wellome to SBI: ");
		    System.out.println("************************************************************************");
		    System.out.println("Enter the operation you want to perform: ");
		    System.out.println("1: Create Account: ");
		    System.out.println("2: Login: ");
		    System.out.println("3: Exit: ");
		    System.out.println("************************************************************************");

		    int choice = sc.nextInt();

		    switch (choice) {
		        case 1:
		            System.out.println("Enter the following details to create account: ");
		            System.out.println("************************************************************************");
		            System.out.println("1. Enter your Name: ");
		            sc.nextLine();
		            acc.setName(sc.next());

		            Random rand = new Random();
		            int id = 1000000 + rand.nextInt(9000000);
		            System.out.println("Your Account Number is: " + id);
		            acc.setAccount_no(id);
		            // sc.nextLine();

		            System.out.println("2. Enter your Email: ");
		            sc.nextLine();
		            acc.setEmail(sc.next());

		            System.out.println("3. Enter your Phone Number");
		            sc.nextLine();
		            acc.setPhno(sc.nextLong());

		            System.out.println("4. Enter your Initial Input(Amount in $): ");
		            sc.nextLine();
		            acc.setBal(sc.nextDouble());

		            System.out.println("5. Enter the Password: ");
		            sc.nextLine();
		            acc.setPass(sc.next());
		            System.out.println("************************************************************************");

		            b.createAccount(acc);
		            break;

		        case 2:
		            System.out.println("Enter the following Credentials to Login: ");
		            System.out.println("************************************************************************");
		            System.out.println("************************************************************************");
		            System.out.println("1. Enter your Account Number: ");
		            int accno = sc.nextInt();
		            System.out.println("2: Enter your Email: ");
		            String email = sc.next();

		            System.out.println("3: Enter your Password: ");
		            String pass = sc.next();
		            System.out.println("************************************************************************");
		            System.out.println("Validating your Details . . . ");
		            Thread.sleep(1000);

		            Account loggedIn = b.login(accno, email, pass);

		            while (loggedIn != null) {
		                System.out.println("Enter the operation you want to perform: ");
		                System.out.println("************************************************************************");
		                System.out.println("1. View Account: ");
		                System.out.println("2. Deposit: ");
		                System.out.println("3. Withdraw: ");
		                System.out.println("4: Change Password: ");
		                System.out.println("5: logout: ");
		                System.out.println("************************************************************************");

		                int choice1 = sc.nextInt();
		                switch (choice1) {
		                    case 1:
		                        loggedIn = b.getAccountDetails(loggedIn.getAccount_no());
		                        b.displayAccountDetails(loggedIn);
		                        break;

		                    case 2:
		                        b.Deposit(loggedIn.getAccount_no());
		                        break;

		                    case 3:
		                        b.Withdraw();
		                        break;

		                    case 4:
		                        b.updateDetails(loggedIn);
		                        break;

		                    case 5:
		                        System.out.println("Logging out... Returning to main menu: ");
		                        loggedIn = null;
		                        break;

		                    default:
		                        System.out.println("Invalid Chaoice Please try again! ");
		                }
		            }
		            break;

		        case 3:
		            System.out.println("Visit Again || Thank you: ");
		            System.exit(0);
		            break;

		        default:
		            System.out.println("Invalid Choice. Please try again! ");
		    }
		}
    }
}

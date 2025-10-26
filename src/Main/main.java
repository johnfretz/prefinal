package Main;

import config.dbConnect;
import java.util.*;

public class main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        dbConnect conf = new dbConnect();
        dbConnect.connectDB();

        int choice;
        char cont;

        do {
            System.out.println("\n===== CAR RENTAL MANAGEMENT SYSTEM =====");
            System.out.println("[1] Login");
            System.out.println("[2] Register");
            System.out.println("[0] Exit");
            System.out.print("Choose an option: ");
            choice = sc.nextInt();
            sc.nextLine(); // consume newline

            boolean loggedIn = false;
            String loggedUser = "";
            String userType = "";

            switch (choice) {
                case 1:
                    System.out.println("\n--- LOGIN ---");
                    System.out.print("Enter Username: ");
                    String uname = sc.nextLine();
                    System.out.print("Enter Password: ");
                    String upass = sc.nextLine();

                    List<Map<String, Object>> user = conf.fetchRecords(
                        "SELECT * FROM users WHERE username = ? AND password = ?", uname, upass
                    );

                    if (!user.isEmpty()) {
                        loggedIn = true;
                        loggedUser = user.get(0).get("fullname").toString();
                        userType = user.get(0).get("user_type").toString();
                        System.out.println("Login successful! Welcome, " + loggedUser + " (" + userType + ")");
                    } else {
                        System.out.println("Invalid username or password!");
                    }

                    // User is logged in
                    while (loggedIn) {
                        int action;
                        System.out.println("\n===== MAIN MENU =====");
                        System.out.println("[1] Add New Car");
                        System.out.println("[2] View All Cars");
                        System.out.println("[3] Update Car Details");
                        System.out.println("[4] Delete Car");
                        System.out.println("[0] Logout");
                        System.out.print("Enter Action: ");

                        while (!sc.hasNextInt()) {
                            System.out.print("Please enter a valid number: ");
                            sc.next();
                        }
                        action = sc.nextInt();
                        sc.nextLine();

                        switch (action) {
                            case 1:
                                if (!userType.equalsIgnoreCase("Admin")) {
                                    System.out.println("Access denied! Only Admins can add cars.");
                                    break;
                                }
                                System.out.println("\n--- ADD NEW CAR ---");
                                System.out.print("Enter Car Model: ");
                                String model = sc.nextLine();
                                System.out.print("Enter Brand: ");
                                String brand = sc.nextLine();
                                System.out.print("Enter Year: ");
                                int year = sc.nextInt();
                                sc.nextLine();
                                System.out.print("Enter Daily Rate: ");
                                double rate = sc.nextDouble();
                                sc.nextLine();

                                // Status choice
                                System.out.println("Select Car Status:");
                                System.out.println("[1] Available");
                                System.out.println("[2] Rented");
                                System.out.print("Enter choice: ");
                                int statusChoice = sc.nextInt();
                                sc.nextLine();
                                String status = (statusChoice == 1) ? "Available" : "Rented";

                                List<Map<String, Object>> existing = conf.fetchRecords(
                                    "SELECT * FROM cars WHERE model = ? AND year = ?", model, year
                                );
                                if (!existing.isEmpty()) {
                                    System.out.println("Car already exists in the system!");
                                } else {
                                    String sql2 = "INSERT INTO cars (model, brand, year, daily_rate, status) VALUES (?, ?, ?, ?, ?)";
                                    conf.addRecord(sql2, model, brand, year, rate, status);
                                    System.out.println("Car added successfully!");
                                }
                                break;

                            case 2:
                                System.out.println("\n--- VIEW ALL CARS ---");
                                String viewSql = "SELECT * FROM cars ORDER BY car_id";
                                String[] headers = {"Car ID", "Model", "Brand", "Year", "Daily Rate", "Status"};
                                String[] columns = {"car_id", "model", "brand", "year", "daily_rate", "status"};
                                conf.viewRecords(viewSql, headers, columns);
                                break;

                            case 3:
                                if (!userType.equalsIgnoreCase("Admin")) {
                                    System.out.println("Access denied! Only Admins can update cars.");
                                    break;
                                }
                                System.out.println("\n--- UPDATE CAR DETAILS ---");
                                System.out.print("Enter Car ID to Update: ");
                                int cid = sc.nextInt();
                                sc.nextLine();

                                System.out.print("Enter New Model: ");
                                String newModel = sc.nextLine();
                                System.out.print("Enter New Brand: ");
                                String newBrand = sc.nextLine();
                                System.out.print("Enter New Year: ");
                                int newYear = sc.nextInt();
                                sc.nextLine();
                                System.out.print("Enter New Daily Rate: ");
                                double newRate = sc.nextDouble();
                                sc.nextLine();

                                System.out.println("Select New Car Status:");
                                System.out.println("[1] Available");
                                System.out.println("[2] Rented");
                                System.out.print("Enter choice: ");
                                int newStatusChoice = sc.nextInt();
                                sc.nextLine();
                                String newStatus = (newStatusChoice == 1) ? "Available" : "Rented";

                                String updateSQL = "UPDATE cars SET model=?, brand=?, year=?, daily_rate=?, status=? WHERE car_id=?";
                                conf.updateRecord(updateSQL, newModel, newBrand, newYear, newRate, newStatus, cid);
                                System.out.println("Car details updated successfully!");
                                break;

                            case 4:
                                if (!userType.equalsIgnoreCase("Admin")) {
                                    System.out.println("Access denied! Only Admins can delete cars.");
                                    break;
                                }
                                System.out.println("\n--- DELETE CAR ---");
                                System.out.print("Enter Car ID to Delete: ");
                                int delId = sc.nextInt();
                                sc.nextLine();

                                System.out.print("Are you sure you want to delete car with ID " + delId + "? (y/n): ");
                                String confirm = sc.nextLine();
                                if (confirm.equalsIgnoreCase("y")) {
                                    String delSQL = "DELETE FROM cars WHERE car_id=?";
                                    conf.deleteRecord(delSQL, delId);
                                    System.out.println("Car deleted successfully!");
                                } else {
                                    System.out.println("Deletion cancelled.");
                                }
                                break;

                            case 0:
                                System.out.println("Logging out... Goodbye, " + loggedUser + "!");
                                loggedIn = false;
                                break;

                            default:
                                System.out.println("Invalid Action! Try again.");
                        }
                    }
                    break;

                case 2:
                    System.out.println("\n--- REGISTER ---");
                    System.out.print("Enter Full Name: ");
                    String fullname = sc.nextLine();
                    System.out.print("Enter Username: ");
                    String newUsername = sc.nextLine();
                    System.out.print("Enter Password: ");
                    String newPassword = sc.nextLine();

                    System.out.println("Select User Type:");
                    System.out.println("[1] Admin");
                    System.out.println("[2] Customer");
                    System.out.print("Enter choice: ");
                    int typeChoice = sc.nextInt();
                    sc.nextLine();
                    String userTypeReg = (typeChoice == 1) ? "Admin" : "Customer";

                    List<Map<String, Object>> existingUser = conf.fetchRecords(
                        "SELECT * FROM users WHERE username = ?", newUsername
                    );

                    if (!existingUser.isEmpty()) {
                        System.out.println("Username already taken. Please try again.");
                    } else {
                        String sql = "INSERT INTO users (fullname, username, password, user_type) VALUES (?, ?, ?, ?)";
                        conf.addRecord(sql, fullname, newUsername, newPassword, userTypeReg);
                        System.out.println("Registration successful! You can now log in.");
                    }
                    break;

                case 0:
                    System.out.println("Exiting system... Goodbye!");
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid choice! Try again.");
            }

            System.out.print("\nDo you want to continue to the main menu? (Y/N): ");
            cont = sc.next().charAt(0);
        } while (cont == 'Y' || cont == 'y');

        System.out.println("Thank you! Program ended.");
        sc.close();
    }
}

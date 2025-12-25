import java.sql.*;
import java.util.Scanner;

public class Main {
    private static final String url = "jdbc:mysql://localhost:3306/LENDEN";
    private static final String username = "YOUR_USERNAME";
    private static final String password = "YOUR_PASSWORD";

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }
        try {
            Connection connection = DriverManager.getConnection(url, username, password);
            connection.setAutoCommit(false);
            String debit_query = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
            String credit_query = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
            PreparedStatement debitPreparedStatement = connection.prepareStatement(debit_query);
            PreparedStatement creditPreparedStatement = connection.prepareStatement(credit_query);
            Scanner scanner = new Scanner(System.in);
            System.out.print("ENTER ACCOUNT_NUMBER :");
            int account_number = scanner.nextInt();
            System.out.print("ENTER AMOUNT :");
            double amount = scanner.nextDouble();
            System.out.println("ENTER SECOND ACCOUNT_NUMBER :");
            int second_account = scanner.nextInt();
            debitPreparedStatement.setDouble(1, amount);
            debitPreparedStatement.setInt(2, account_number);
            creditPreparedStatement.setDouble(1, amount);
            creditPreparedStatement.setInt(2, second_account);
            int affectedRows1 = debitPreparedStatement.executeUpdate();
            int affectedRows2 = creditPreparedStatement.executeUpdate();
            if(isSufficient(connection,account_number,amount)) {
                connection.commit();
                System.out.println("Transaction Successfully !!");
            }else {
                System.out.println("Transaction Failed !!");
                connection.rollback();
            }
            creditPreparedStatement.close();
            debitPreparedStatement.close();
            connection.close();
            scanner.close();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    static boolean isSufficient(Connection connection, int account_number, double amount) {
        try {
            String query = "SELECT balance FROM accounts WHERE account_number = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, account_number);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                double current_balance = resultSet.getDouble("balance");
                if(amount > current_balance){
                    return false;
                }else{
                    return true;
                }
            }
            resultSet.close();
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }
        return false;
    }
}
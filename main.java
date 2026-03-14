package library;

import java.util.Scanner;

public class main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("===== LIBRARY MANAGEMENT SYSTEM =====");

        while (true) {

            System.out.println("\n1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");

            int ch = sc.nextInt();

            switch (ch) {

                case 1:
                    member m = new member();
                    m.register();
                    break;

                case 2:
                    member m2 = new member();
                    String role = m2.login();

                    if (role != null) {
                        Library lib = new Library();
                        lib.start(role);
                    }
                    break;

                case 3:
                    System.out.println("Thank You!");
                    System.exit(0);
            }
        }
    }
}
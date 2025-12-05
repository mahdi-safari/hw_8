package ui;

import entity.User;
import repository.CardRepository;
import repository.CardRepositoryImpl;
import repository.TransactionRepository;
import repository.TransactionRepositoryImpl;
import service.AuthService;
import service.CardService;
import service.TransactionService;
import service.dto.LoginRequest;
import service.dto.RegistrationRequest;

import java.util.Optional;
import java.util.Scanner;

public class AuthMenu {

    private final AuthService authService;
    private final Scanner scanner = new Scanner(System.in);

    public AuthMenu(AuthService authService) {
        this.authService = authService;
    }

    public void start() {
        boolean running = true;

        while (running) {
            System.out.println("=== Main Menu ===");
            System.out.println("1) Register");
            System.out.println("2) Login");
            System.out.println("3) Exit");
            System.out.print("Choose: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> showRegister();
                case "2" -> {
                    Optional<User> userOpt = showLogin();

                    if (userOpt.isPresent()) {
                        User currentUser = userOpt.get();
                        System.out.println("Welcome, " + currentUser.getUsername());

                        CardRepository cardRepository = new CardRepositoryImpl();
                        CardService cardService = new CardService(cardRepository);
                        CardMenu cardMenu = new CardMenu(cardService, currentUser);


                        TransactionRepository transactionRepository = new TransactionRepositoryImpl();
                        TransactionService transactionService = new TransactionService(transactionRepository, cardRepository);
                        TransactionMenu transactionMenu = new TransactionMenu(transactionService, currentUser);

                        boolean inDashboard = true;
                        while (inDashboard) {
                            System.out.println("=== User Dashboard ===");
                            System.out.println("1) Card operations");
                            System.out.println("2) Financial transactions");
                            System.out.println("3) Logout");
                            System.out.print("Choose: ");
                            String dashChoice = scanner.nextLine();

                            switch (dashChoice) {
                                case "1" -> cardMenu.start();
                                case "2" -> transactionMenu.start();
                                case "3" -> inDashboard = false;
                                default -> System.out.println("Invalid choice");
                            }

                        }

                    }
                }
                case "3" -> {
                    running = false;
                    System.out.println("Goodbye!");
                }
                default -> System.out.println("Invalid choice");
            }
        }
    }

    private void showRegister() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        RegistrationRequest request = new RegistrationRequest(username, password);

        boolean success = authService.register(request);
        if (!success) {
            if (username == null || username.isBlank()) {
                System.out.println("Username cannot be empty");
            } else if (password == null || password.isBlank()) {
                System.out.println("Password cannot be empty");
            } else {
                System.out.println("Username is already in use");
            }
            return;
        }

        System.out.println("Registration successful");

    }

    private Optional<User> showLogin() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        LoginRequest request = new LoginRequest(username, password);
        Optional<User> userOpt = authService.login(request);

        if (userOpt.isEmpty()) {
            if (username == null || username.isBlank()) {
                System.out.println("Username cannot be empty");
            } else if (password == null || password.isBlank()) {
                System.out.println("Password cannot be empty");
            } else {
                System.out.println("Username or password is incorrect");
            }
            return Optional.empty();
        }

        System.out.println("Logged in as " + username);
        return userOpt;
    }

}


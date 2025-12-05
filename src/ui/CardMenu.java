package ui;

import entity.Card;
import entity.User;
import service.CardService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class CardMenu {

    private final CardService cardService;
    private final User currentUser;
    private final Scanner scanner = new Scanner(System.in);

    public CardMenu(CardService cardService, User currentUser) {
        this.cardService = cardService;
        this.currentUser = currentUser;
    }

    public void start() {
        boolean running = true;

        while (running) {
            System.out.println("\n=== Card  ===");
            System.out.println("1) Add new card");
            System.out.println("2) Remove card by number");
            System.out.println("3) Show card by number");
            System.out.println("4) Show all my cards");
            System.out.println("5) Show card by bank name");
            System.out.println("6) Back");
            System.out.print("Choose: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> addCard();
                case "2" -> removeCard();
                case "3" -> showCardByNumber();
                case "4" -> showAllMyCards();
                case "5" -> showCardByBankName();
                case "6" -> running = false;
                default -> System.out.println("Invalid choice");
            }
        }
    }


    private void addCard() {
        System.out.print("Enter bank name: ");
        String bankName = scanner.nextLine();

        System.out.print("Enter card number (16 digits): ");
        String cardNumber = scanner.nextLine();

        System.out.print("Enter initial balance: ");
        String balanceInput = scanner.nextLine();
        long balance = 0;
        try {
            balance = Long.parseLong(balanceInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid balance");
            return;
        }

        boolean success = cardService.saveCard(currentUser.getId(), bankName, cardNumber, balance);

        if (!success) {
            System.out.println("Invalid data. Make sure user id is valid and card number is 16 digits.");
            return;
        }
        System.out.println("Card added successfully");
    }

    private void removeCard() {
        System.out.print("Enter card number to remove: ");
        String cardNumber = scanner.nextLine();

        if (cardNumber == null || cardNumber.isBlank()) {
            System.out.println("Invalid card number");
            return;
        }
        if (cardNumber.length() != 16) {
            System.out.println("Card number must be 16 digits");
            return;
        }

        boolean deleted = cardService.removeCard(cardNumber);

        if (deleted) {
            System.out.println("Card removed");
        } else {
            System.out.println("Card not found");
        }
    }

    private void showCardByNumber() {
        System.out.print("Enter card number: ");
        String cardNumber = scanner.nextLine();

        Optional<Card> cardOpt = cardService.getCardByCardNumber(cardNumber);
        if (cardOpt.isEmpty()) {
            System.out.println("Invalid card number or card not found");
        } else {
            Card card = cardOpt.get();

            if (!card.getUserId().equals(currentUser.getId())) {
                System.out.println("This card does not belong to current user");
                return;
            }
            System.out.println("Card ID: " + card.getId());
            System.out.println("Bank: " + card.getBankName());
            System.out.println("Number: " + card.getCardNumber());
            System.out.println("Balance: " + card.getBalance());
        }
    }

    private void showAllMyCards() {
        List<Card> cards = cardService.findAllCardsByUserId(currentUser.getId());
        if (cards.isEmpty()) {
            System.out.println("No cards found for this user");
            return;
        }

        System.out.println("Your cards:");
        for (Card card : cards) {
            System.out.println("-".repeat(20));
            System.out.println("Card ID: " + card.getId());
            System.out.println("Bank: " + card.getBankName());
            System.out.println("Number: " + card.getCardNumber());
            System.out.println("Balance: " + card.getBalance());
        }
    }


    private void showCardByBankName() {
        System.out.print("Enter bank name: ");
        String bankName = scanner.nextLine();
        List<Card> cards = cardService.findAllCardsByBankName(currentUser.getId(), bankName.toUpperCase());

        if (cards.isEmpty()) {
            System.out.println("No cards found for this bank");
            return;
        }
        System.out.println("Cards for bank: " + bankName);
        for (Card card : cards) {
            System.out.println("-".repeat(20));
            System.out.println("Card ID: " + card.getId());
            System.out.println("Number: " + card.getCardNumber());
            System.out.println("Balance: " + card.getBalance());
        }


    }


}



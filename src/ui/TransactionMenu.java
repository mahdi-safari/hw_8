package ui;

import entity.User;
import service.TransactionService;
import service.dto.PayaBatchItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class TransactionMenu {

    private final TransactionService transactionService;
    private final User currentUser;
    private final Scanner scanner = new Scanner(System.in);

    public TransactionMenu(TransactionService transactionService, User currentUser) {
        this.transactionService = transactionService;
        this.currentUser = currentUser;
    }

    public void start() {
        boolean running = true;

        while (running) {
            System.out.println("\n=== Financial Transactions ===");
            System.out.println("1) Normal card to card");
            System.out.println("2) PAYA single transfer");
            System.out.println("3) PAYA batch transfer");
            System.out.println("4) SATNA transfer request");
            System.out.println("5) Process pending SATNA transfers");
            System.out.println("6) Back");
            System.out.print("Choose: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> normalCardToCard();
                case "2" -> payaSingle();
                case "3" -> payaBatch();
                case "4" -> satnaRequest();
                case "5" -> processSatna();
                case "6" -> running = false;
                default -> System.out.println("Invalid choice");
            }
        }
    }

    private void normalCardToCard() {
        System.out.print("Enter sender card number: ");
        String sender = scanner.nextLine();

        System.out.print("Enter receiver card number: ");
        String receiver = scanner.nextLine();

        System.out.print("Enter amount: ");
        long amount = readLong();
        if (amount <= 0) {
            System.out.println("Invalid amount");
            return;
        }

        boolean ok = transactionService.normalCardToCard(sender, receiver, amount);
        if (ok) {
            System.out.println("Transfer completed successfully.");
        } else {
            System.out.println("Transfer failed.");
        }
    }

    private void payaSingle() {
        System.out.print("Enter sender card number: ");
        String sender = scanner.nextLine();

        System.out.print("Enter receiver card number: ");
        String receiver = scanner.nextLine();

        System.out.print("Enter amount: ");
        long amount = readLong();
        if (amount <= 0) {
            System.out.println("Invalid amount");
            return;
        }

        boolean ok = transactionService.payaSingleTransfer(sender, receiver, amount);
        if (ok) {
            System.out.println("PAYA single transfer completed.");
        } else {
            System.out.println("PAYA single transfer failed.");
        }
    }

    private void payaBatch() {
        System.out.print("Enter sender card number: ");
        String sender = scanner.nextLine();

        System.out.print("How many transfers in batch? ");
        int count = (int) readLong();
        if (count <= 0) {
            System.out.println("Invalid count");
            return;
        }

        List<PayaBatchItem> items = new ArrayList<>();

        for (int i = 1; i <= count; i++) {
            System.out.println("\nItem " + i + ":");
            System.out.print("  Receiver card number: ");
            String receiver = scanner.nextLine();

            System.out.print("  Amount: ");
            long amount = readLong();
            if (amount <= 0) {
                System.out.println("  Invalid amount, skipping this item.");
                continue;
            }

            items.add(new PayaBatchItem(receiver, amount));
        }

        if (items.isEmpty()) {
            System.out.println("No valid items to process.");
            return;
        }

        boolean ok = transactionService.payaBatchTransfer(sender, items);
        if (ok) {
            System.out.println("PAYA batch transfer completed.");
        } else {
            System.out.println("PAYA batch transfer failed.");
        }
    }

    private void satnaRequest() {
        System.out.print("Enter sender card number: ");
        String sender = scanner.nextLine();

        System.out.print("Enter receiver card number: ");
        String receiver = scanner.nextLine();

        System.out.print("Enter amount: ");
        long amount = readLong();
        if (amount <= 0) {
            System.out.println("Invalid amount");
            return;
        }

        boolean ok = transactionService.satnaTransferRequest(sender, receiver, amount);
        if (ok) {
            System.out.println("SATNA request registered (will be processed later).");
        } else {
            System.out.println("SATNA request failed.");
        }
    }

    private void processSatna() {
        transactionService.processPendingSatnaTransactions();
        System.out.println("Pending SATNA transfers processed.");
    }

    private long readLong() {
        String input = scanner.nextLine();
        try {
            return Long.parseLong(input.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}

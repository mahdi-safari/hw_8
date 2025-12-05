package service;

import entity.Card;
import entity.Transaction;
import entity.TransactionStatus;
import entity.TransferType;
import repository.CardRepository;
import repository.TransactionRepository;
import service.dto.PayaBatchItem;
import service.dto.ValidatedTransfer;

import java.util.List;
import java.util.Optional;

public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CardRepository cardRepository;


    private static final int CARD_NUMBER_LENGTH = 16;
    private static final long MAX_NORMAL_AMOUNT = 15_000_000L;
    private static final long NORMAL_TRANSFER_BASE_FEE = 720L;


    public TransactionService(TransactionRepository transactionRepository, CardRepository cardRepository) {
        this.transactionRepository = transactionRepository;
        this.cardRepository = cardRepository;
    }

    private Optional<ValidatedTransfer> validateTransfer(
            String senderCardNumber,
            String receiverCardNumber,
            long amount,
            long minAmount,
            long maxAmount) {

        if (senderCardNumber == null || senderCardNumber.isBlank()
                || receiverCardNumber == null || receiverCardNumber.isBlank()) {
            return Optional.empty();
        }
        if (senderCardNumber.length() != CARD_NUMBER_LENGTH || receiverCardNumber.length() != CARD_NUMBER_LENGTH) {
            return Optional.empty();
        }
        if (amount < minAmount || amount > maxAmount) {
            return Optional.empty();
        }

        Optional<Card> senderOpt = cardRepository.findByCardNumber(senderCardNumber);
        Optional<Card> receiverOpt = cardRepository.findByCardNumber(receiverCardNumber);

        if (senderOpt.isEmpty() || receiverOpt.isEmpty()) {
            return Optional.empty();
        }
        Card sender = senderOpt.get();
        Card receiver = receiverOpt.get();

        return Optional.of(new ValidatedTransfer(sender, receiver, amount));
    }


    public boolean normalCardToCard(String senderCardNumber, String receiverCardNumber, long amount) {

        Optional<ValidatedTransfer> validatedOpt = validateTransfer(
                senderCardNumber,
                receiverCardNumber,
                amount,
                1L,
                MAX_NORMAL_AMOUNT
        );

        if (validatedOpt.isEmpty()) {
            return false;
        }

        ValidatedTransfer validated = validatedOpt.get();
        Card sender = validated.sender();
        Card receiver = validated.receiver();

        boolean sameBank = sender.getBankName().equalsIgnoreCase(receiver.getBankName());

        long fee = calculateNormalTransferFee(amount, sameBank);

        long totalDebit = amount + fee;
        if (sender.getBalance() < totalDebit) {
            saveFailedTransaction(sender, receiver, amount, fee);
            return false;
        }

        sender.setBalance(sender.getBalance() - totalDebit);
        receiver.setBalance(receiver.getBalance() + amount);

        cardRepository.updateCard(sender);
        cardRepository.updateCard(receiver);

        Transaction tr = new Transaction(
                sender.getId(),
                receiver.getId(),
                amount,
                TransferType.NORMAL,
                fee,
                TransactionStatus.SUCCESS
        );
        transactionRepository.save(tr);

        return true;
    }


    private long calculateNormalTransferFee(long amount, boolean sameBank) {

        if (sameBank) {
            return 0;
        }
        if (amount <= 10_000_000L) {
            return NORMAL_TRANSFER_BASE_FEE;
        }

        long base = 1_000L;
        long extraAmount = amount - 10_000_000L;
        long extraMillions = extraAmount / 1_000_000L;
        return base + extraMillions * 100L;
    }

    private void saveFailedTransaction(Card sender,
                                       Card receiver,
                                       long amount,
                                       long fee) {
        Transaction tr = new Transaction(
                sender.getId(),
                receiver.getId(),
                amount,
                TransferType.NORMAL,
                fee,
                TransactionStatus.FAILED
        );
        transactionRepository.save(tr);
    }


    public boolean satnaTransferRequest(String senderCardNumber,
                                        String receiverCardNumber,
                                        long amount) {


        if (senderCardNumber == null || senderCardNumber.isBlank() || receiverCardNumber == null
                || receiverCardNumber.isBlank()) {
            return false;
        }
        if (senderCardNumber.length() != 16 || receiverCardNumber.length() != 16) {
            return false;
        }

        if (amount <= 50_000_000L || amount > 200_000_000L) {
            return false;
        }


        Optional<Card> senderOpt = cardRepository.findByCardNumber(senderCardNumber);
        Optional<Card> receiverOpt = cardRepository.findByCardNumber(receiverCardNumber);

        if (senderOpt.isEmpty() || receiverOpt.isEmpty()) {
            return false;
        }

        Card sender = senderOpt.get();
        Card receiver = receiverOpt.get();


        long fee = Math.round(amount * 0.002);


        if (sender.getBalance() < amount + fee) {
            Transaction txFailed = new Transaction(
                    sender.getId(),
                    receiver.getId(),
                    amount,
                    TransferType.SATNA,
                    fee,
                    TransactionStatus.FAILED
            );
            transactionRepository.save(txFailed);
            return false;
        }


        Transaction txPending = new Transaction(
                sender.getId(),
                receiver.getId(),
                amount,
                TransferType.SATNA,
                fee,
                TransactionStatus.PENDING
        );
        transactionRepository.save(txPending);


        return true;
    }


    public void processPendingSatnaTransactions() {

        var pendings = transactionRepository
                .findByStatusAndType(TransactionStatus.PENDING, TransferType.SATNA);

        for (Transaction tx : pendings) {

            Optional<Card> senderOpt = cardRepository.findById(tx.getSenderCardId());
            Optional<Card> receiverOpt = cardRepository.findById(tx.getReceiverCardId());

            if (senderOpt.isEmpty() || receiverOpt.isEmpty()) {

                tx.setStatus(TransactionStatus.FAILED);
                transactionRepository.updateStatus(tx);
                continue;
            }

            Card sender = senderOpt.get();
            Card receiver = receiverOpt.get();

            long totalDebit = tx.getAmount() + tx.getFee();

            if (sender.getBalance() < totalDebit) {
                tx.setStatus(TransactionStatus.FAILED);
                transactionRepository.updateStatus(tx);
                continue;
            }

            sender.setBalance(sender.getBalance() - totalDebit);
            receiver.setBalance(receiver.getBalance() + tx.getAmount());
            cardRepository.updateCard(sender);
            cardRepository.updateCard(receiver);


            tx.setStatus(TransactionStatus.SUCCESS);
            transactionRepository.updateStatus(tx);
        }
    }


    public boolean payaSingleTransfer(String senderCardNumber,
                                      String receiverCardNumber,
                                      long amount) {


        if (senderCardNumber == null || senderCardNumber.isBlank()
                || receiverCardNumber == null || receiverCardNumber.isBlank()) {
            return false;
        }
        if (senderCardNumber.length() != 16 || receiverCardNumber.length() != 16) {
            return false;
        }

        if (amount <= 0 || amount > 50_000_000L) {
            return false;
        }


        Optional<Card> senderOpt = cardRepository.findByCardNumber(senderCardNumber);
        Optional<Card> receiverOpt = cardRepository.findByCardNumber(receiverCardNumber);

        if (senderOpt.isEmpty() || receiverOpt.isEmpty()) {
            return false;
        }

        Card sender = senderOpt.get();
        Card receiver = receiverOpt.get();

        long fee = Math.round(amount * 0.001);

        long totalDebit = amount + fee;

        if (sender.getBalance() < totalDebit) {
            Transaction failed = new Transaction(
                    sender.getId(),
                    receiver.getId(),
                    amount,
                    TransferType.PAYA_SINGLE,
                    fee,
                    TransactionStatus.FAILED
            );
            transactionRepository.save(failed);
            return false;
        }


        sender.setBalance(sender.getBalance() - totalDebit);
        receiver.setBalance(receiver.getBalance() + amount);

        cardRepository.updateCard(sender);
        cardRepository.updateCard(receiver);


        Transaction success = new Transaction(
                sender.getId(),
                receiver.getId(),
                amount,
                TransferType.PAYA_SINGLE,
                fee,
                TransactionStatus.SUCCESS
        );
        transactionRepository.save(success);

        return true;
    }


    public boolean payaBatchTransfer(String senderCardNumber, List<PayaBatchItem> items) {

        if (senderCardNumber == null || senderCardNumber.isBlank()) {
            return false;
        }
        if (senderCardNumber.length() != 16) {
            return false;
        }
        if (items == null || items.isEmpty()) {
            return false;
        }


        int count = items.size();


        long fee;
        if (count <= 10) {
            fee = 12_000L;
        } else {
            int extra = count - 10;
            fee = 12_000L + extra * 1_200L;
        }


        Optional<Card> senderOpt = cardRepository.findByCardNumber(senderCardNumber);
        if (senderOpt.isEmpty()) {
            return false;
        }
        Card sender = senderOpt.get();


        long totalAmount = 0;
        for (PayaBatchItem item : items) {
            if (item.amount() <= 0) {
                return false;
            }
            totalAmount += item.amount();
        }


        if (totalAmount > 50_000_000L) {
            return false;
        }

        long totalDebit = totalAmount + fee;


        if (sender.getBalance() < totalDebit) {

            Transaction failed = new Transaction(
                    sender.getId(),
                    0L,
                    totalAmount,
                    TransferType.PAYA_BATCH,
                    fee,
                    TransactionStatus.FAILED
            );
            transactionRepository.save(failed);
            return false;
        }


        sender.setBalance(sender.getBalance() - totalDebit);
        cardRepository.updateCard(sender);

        for (PayaBatchItem item : items) {
            Optional<Card> receiverOpt = cardRepository.findByCardNumber(item.receiverCardNumber());
            if (receiverOpt.isEmpty()) {
                Transaction failedItem = new Transaction(
                        sender.getId(),
                        0L,
                        item.amount(),
                        TransferType.PAYA_BATCH,
                        0L,
                        TransactionStatus.FAILED
                );
                transactionRepository.save(failedItem);
                continue;
            }

            Card receiver = receiverOpt.get();
            receiver.setBalance(receiver.getBalance() + item.amount());
            cardRepository.updateCard(receiver);

            Transaction successItem = new Transaction(
                    sender.getId(),
                    receiver.getId(),
                    item.amount(),
                    TransferType.PAYA_BATCH,
                    0L,
                    TransactionStatus.SUCCESS
            );
            transactionRepository.save(successItem);
        }

        return true;
    }


}

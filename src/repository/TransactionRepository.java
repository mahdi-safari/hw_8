package repository;

import entity.Transaction;
import entity.TransactionStatus;
import entity.TransferType;

import java.util.List;

public interface TransactionRepository {

    void save(Transaction transaction);

    List<Transaction> findBySenderCardId(long senderCardId);

    List<Transaction> findByReceiverCardId(long receiverCardId);

    List<Transaction> findByStatusAndType(TransactionStatus status, TransferType type);

    void updateStatus(Transaction transaction);

}

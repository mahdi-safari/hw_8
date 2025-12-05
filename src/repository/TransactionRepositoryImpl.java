package repository;

import entity.Transaction;
import entity.TransactionStatus;
import entity.TransferType;
import util.ApplicationContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TransactionRepositoryImpl implements TransactionRepository {

    protected final Connection connection = ApplicationContext.getInstance().getConnection();


    @Override
    public void save(Transaction transaction) {
        String sql = "INSERT INTO transactions " +
                "(sender_card_id, receiver_card_id, amount, transfer_type, fee, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setLong(1, transaction.getSenderCardId());
            ps.setLong(2, transaction.getReceiverCardId());
            ps.setLong(3, transaction.getAmount());
            ps.setString(4, transaction.getTransferType().name());
            ps.setLong(5, transaction.getFee());
            ps.setString(6, transaction.getStatus().name());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error saving transaction", e);
        }
    }


    @Override
    public List<Transaction> findBySenderCardId(long senderCardId) {
        String query = "SELECT * FROM transactions WHERE sender_card_id = ?";
        List<Transaction> transactions = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setLong(1, senderCardId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaction transaction = new Transaction(
                            rs.getLong("transaction_id"),
                            rs.getLong("sender_card_id"),
                            rs.getLong("receiver_card_id"),
                            rs.getLong("amount"),
                            TransferType.valueOf(rs.getString("transfer_type")),
                            rs.getLong("fee"),
                            TransactionStatus.valueOf(rs.getString("status"))
                    );
                    transactions.add(transaction);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return transactions;
    }

    @Override
    public List<Transaction> findByReceiverCardId(long receiverCardId) {
        String query = "SELECT * FROM transactions WHERE receiver_card_id = ?";
        List<Transaction> transactions = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setLong(1, receiverCardId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaction transaction = new Transaction(
                            rs.getLong("transaction_id"),
                            rs.getLong("sender_card_id"),
                            rs.getLong("receiver_card_id"),
                            rs.getLong("amount"),
                            TransferType.valueOf(rs.getString("transfer_type")),
                            rs.getLong("fee"),
                            TransactionStatus.valueOf(rs.getString("status"))
                    );
                    transactions.add(transaction);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return transactions;
    }



    @Override
    public List<Transaction> findByStatusAndType(TransactionStatus status, TransferType type) {
        String sql = "SELECT * FROM transactions WHERE status = ? AND transfer_type = ?";
        List<Transaction> list = new ArrayList<>();

        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, status.name());
            ps.setString(2, type.name());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Transaction tx = new Transaction(
                        rs.getLong("transaction_id"),
                        rs.getLong("sender_card_id"),
                        rs.getLong("receiver_card_id"),
                        rs.getLong("amount"),
                        TransferType.valueOf(rs.getString("transfer_type")),
                        rs.getLong("fee"),
                        TransactionStatus.valueOf(rs.getString("status"))
                );
                list.add(tx);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    @Override
    public void updateStatus(Transaction transaction) {
        String sql = "UPDATE transactions SET status = ? WHERE transaction_id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, transaction.getStatus().name());
            ps.setLong(2, transaction.getTransactionId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


}

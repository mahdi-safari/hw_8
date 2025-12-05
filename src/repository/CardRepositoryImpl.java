package repository;


import entity.Card;
import util.ApplicationContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CardRepositoryImpl implements CardRepository {

    protected final Connection connection = ApplicationContext.getInstance().getConnection();


    @Override
    public void addCard(Card card) {
        String sql = "insert into cards(balance ,card_number ,user_id ,bank_name) values(?,?,?,?)";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setLong(1, card.getBalance());
            ps.setString(2, card.getCardNumber());
            ps.setLong(3, card.getUserId());
            ps.setString(4, card.getBankName());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean removeCard(String cardNumber) {
        String sql = "delete from cards where card_number = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, cardNumber);
            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Card> findByCardNumber(String cardNumber) {
        String sql = "select * from cards where card_number = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, cardNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Card card = new Card(
                        rs.getLong("card_id"),
                        rs.getLong("user_id"),
                        rs.getString("bank_name"),
                        rs.getString("card_number"),
                        rs.getLong("balance")
                );
                return Optional.of(card);
            } else return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public List<Card> findAllByUserId(Long userId) {
        String sql = "select c.* from cards c join users u on u.user_id = c.user_id where u.user_id = ?";
        List<Card> cards = new ArrayList<>();

        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setLong(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Card card = new Card(
                        rs.getLong("card_id"),
                        rs.getLong("user_id"),
                        rs.getString("bank_name"),
                        rs.getString("card_number"),
                        rs.getLong("balance")
                );
                cards.add(card);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return cards;
    }


    @Override
    public List<Card> findByBankName(Long userId, String bankName) {
        String sql = "select c.* from cards c where user_id = ? and bank_name = ?";
        List<Card> cards = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setLong(1, userId);
            ps.setString(2, bankName);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Card card = new Card(
                        rs.getLong("card_id"),
                        rs.getLong("user_id"),
                        rs.getString("bank_name"),
                        rs.getString("card_number"),
                        rs.getLong("balance")
                );
                cards.add(card);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return cards;
    }

    @Override
    public void updateCard(Card card) {
        String sql = "update cards set balance = ?  where card_id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setLong(1, card.getBalance());
            ps.setLong(2, card.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Card> findById(long id) {
        String sql = "select * from cards where card_id = ? ";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Card card = new Card(
                        rs.getLong("card_id"),
                        rs.getLong("user_id"),
                        rs.getString("bank_name"),
                        rs.getString("card_number"),
                        rs.getLong("balance")
                );
                return Optional.of(card);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return Optional.empty();
    }


}

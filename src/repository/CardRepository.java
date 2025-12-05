package repository;


import entity.Card;

import java.util.List;
import java.util.Optional;

public interface CardRepository {

    void addCard(Card card);

    boolean removeCard(String cardNumber);

    Optional<Card> findByCardNumber(String cardNumber);

    List<Card> findAllByUserId(Long userId);

    List<Card> findByBankName(Long userId, String BankName);

    void updateCard(Card card);

    Optional<Card> findById(long id);

}

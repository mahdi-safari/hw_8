package service;

import entity.Card;
import repository.CardRepository;

import java.util.List;
import java.util.Optional;

public class CardService {
    private final CardRepository cardRepository;

    public CardService(CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }


    public boolean saveCard(Long userId, String bankName, String cardNumber, long balance) {

        if (cardNumber == null || cardNumber.isBlank()) {
            return false;
        }
        if (cardNumber.length() != 16) {
            return false;
        }
        if (userId == null) {
            return false;
        }

        Card card = new Card(balance, cardNumber, userId, bankName);
        cardRepository.addCard(card);
        return true;
    }


    public boolean removeCard(String cardNumber) {
        if (cardNumber == null || cardNumber.isBlank()) {
            return false;
        }
        if (cardNumber.length() != 16) {
            return false;
        }
        return  cardRepository.removeCard(cardNumber);
    }


    public Optional<Card> getCardByCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.isBlank() || cardNumber.length() != 16) {
            return Optional.empty();
        }
        return cardRepository.findByCardNumber(cardNumber);
    }


    public List<Card> findAllCardsByUserId(Long userId) {
        if (userId == null) {
            return List.of();
        }
        return cardRepository.findAllByUserId(userId);
    }


    public List<Card> findAllCardsByBankName(Long userId, String bankName) {
        if (userId == null) {
            return List.of();
        }
        if (bankName == null || bankName.isBlank()) {
            return List.of();
        }
        return cardRepository.findByBankName(userId, bankName);
    }


}

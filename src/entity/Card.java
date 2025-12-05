package entity;

public class Card {
    private Long id;
    private Long userId;
    private String bankName;
    private String cardNumber;
    private long balance;

    public Card(Long id, Long userId, String bankName, String cardNumber, long balance) {
        this.id = id;
        this.userId = userId;
        this.bankName = bankName;
        this.cardNumber = cardNumber;
        this.balance = balance;
    }

    public Card(long balance, String cardNumber, Long userId, String bankName) {
        this.balance = balance;
        this.cardNumber = cardNumber;
        this.userId = userId;
        this.bankName = bankName;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getBankName() {
        return bankName;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public long getBalance() {
        return balance;
    }

    public void setBalance(long balance) {
        this.balance = balance;
    }
}

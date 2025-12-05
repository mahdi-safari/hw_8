package entity;

public class Transaction {

    private long transactionId;
    private long senderCardId;
    private long receiverCardId;
    private long amount;
    private TransferType transferType;
    private long fee;
    private TransactionStatus status;

    public Transaction(long transactionId, long senderCardId, long receiverCardId, long amount, TransferType transferType, long fee, TransactionStatus status) {
        this.transactionId = transactionId;
        this.senderCardId = senderCardId;
        this.receiverCardId = receiverCardId;
        this.amount = amount;
        this.transferType = transferType;
        this.fee = fee;
        this.status = status;
    }

    public Transaction(long senderCardId,
                       long receiverCardId,
                       long amount,
                       TransferType transferType,
                       long fee,
                       TransactionStatus status) {
        this.senderCardId = senderCardId;
        this.receiverCardId = receiverCardId;
        this.amount = amount;
        this.transferType = transferType;
        this.fee = fee;
        this.status = status;
    }

    public long getTransactionId() {
        return transactionId;
    }

    public long getSenderCardId() {
        return senderCardId;
    }

    public long getReceiverCardId() {
        return receiverCardId;
    }

    public long getAmount() {
        return amount;
    }

    public TransferType getTransferType() {
        return transferType;
    }

    public long getFee() {
        return fee;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setTransactionId(long transactionId) {
        this.transactionId = transactionId;
    }

    public void setFee(long fee) {
        this.fee = fee;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }
}

package com.yqn.pos;

import java.util.UUID;

public class Transaction {

    public enum Method { card, qr }
    public enum Status { success, failed }
    public enum FailureReason {
        insufficient_funds("Insufficient Funds",
                "The customer does not have enough balance. Ask them to try another card."),
        card_declined("Card Declined",
                "Declined by the issuing bank. Customer should try a different card."),
        expired_card("Expired Card",
                "This card has expired. Please ask for a valid card."),
        network_error("Network Error",
                "A network error occurred. Check your connection and try again."),
        timeout("Connection Timeout",
                "The request timed out. Please try again.");

        public final String label;
        public final String description;

        FailureReason(String label, String description) {
            this.label = label;
            this.description = description;
        }
    }

    public String id;
    public double amount;
    public Method method;
    public Status status;
    public long timestamp;
    public String reference;
    public String cardLast4;
    public FailureReason failureReason;

    public Transaction(double amount, Method method, Status status,
                       String cardLast4, FailureReason failureReason) {
        this.id           = UUID.randomUUID().toString();
        this.amount       = amount;
        this.method       = method;
        this.status       = status;
        this.timestamp    = System.currentTimeMillis();
        this.reference    = "TXN-" + Long.toHexString(this.timestamp).toUpperCase();
        this.cardLast4    = cardLast4;
        this.failureReason = failureReason;
    }
}
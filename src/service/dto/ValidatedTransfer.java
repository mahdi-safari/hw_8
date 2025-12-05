package service.dto;

import entity.Card;

public record ValidatedTransfer(Card sender, Card receiver, long amount) {}

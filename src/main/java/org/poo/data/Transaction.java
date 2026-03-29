package org.poo.data;

import lombok.Data;

import java.util.List;

/**
 * Clasa care reprezinta o tranzactie financiara.
 * Contine detalii despre tranzactie, inclusiv suma, parti implicate si alte metadate.
 */
@Data
public class Transaction {
    private int timestamp;
    private String description;
    private String error;
    private double amount;
    private String commerciant;
    private String senderIBAN;
    private String receiverIBAN;
    private String cardNumber;
    private String transferType;
    private String currency;
    private List<String> involvedAccounts;
}

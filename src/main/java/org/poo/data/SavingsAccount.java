package org.poo.data;

import lombok.Data;

/**
 * Clasa care reprezinta un cont de economii, extinzand clasa de baza Account.
 * Adauga functionalitati specifice, precum calculul dobanzilor.
 */
@Data
public class SavingsAccount extends Account {
    private double interestRate;

    /**
     * Constructor implicit care seteaza tipul contului ca "savings".
     */
    public SavingsAccount() {
        setType("savings");
    }

    /**
     * Metoda care adauga dobanda in cont pe baza soldului curent si a ratei dobanzii.
     * Creeaza o tranzactie specifica pentru aceasta operatiune.
     *
     * @param timestamp Timpul (in format int) la care se adauga dobanda.
     */
    @Override
    public void addInterest(final int timestamp) {
        // Calculeaza dobanda bazata pe soldul curent
        double interest = getBalance() * interestRate;
        addFunds(interest);

        // Creeaza o tranzactie pentru dobanda adaugata
        Transaction interestTransaction = new Transaction();
        interestTransaction.setTimestamp(timestamp);
        interestTransaction.setDescription("Interest added");
        interestTransaction.setAmount(interest);
        addTransaction(interestTransaction);
    }

    /**
     * Metoda care modifica rata dobanzii pentru cont.
     * Creeaza o tranzactie pentru a inregistra schimbarea ratei dobanzii.
     *
     * @param newRate   Noua rata a dobanzii.
     * @param timestamp Timpul (in format int) la care s-a efectuat schimbarea.
     */
    @Override
    public void changeInterestRate(final double newRate, final int timestamp) {
        // Actualizeaza rata dobanzii
        this.interestRate = newRate;

        // Creeaza o tranzactie pentru schimbarea ratei dobanzii
        Transaction changeRateTransaction = new Transaction();
        changeRateTransaction.setTimestamp(timestamp);
        changeRateTransaction.setDescription("Interest rate of the account changed to " + newRate);
        addTransaction(changeRateTransaction);
    }
}

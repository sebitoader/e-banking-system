package org.poo.data;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

/**
 * Reprezinta un cont bancar, cu proprietati precum IBAN, sold, moneda, tipul contului,
 * cardurile asociate si tranzactiile aferente.
 */
@Data
public class Account {
    private String iban;
    private double balance;
    private double minimumBalance;
    private String currency;
    private String type;
    private List<Card> cards = new ArrayList<>();
    private List<Transaction> transactions = new ArrayList<>();

    /**
     * Adauga fonduri in contul curent.
     *
     * @param amount Suma de adaugat.
     */
    public void addFunds(final double amount) {
        this.balance += amount;
    }

    /**
     * Deduce fonduri din contul curent.
     *
     * @param amount Suma de dedus.
     * @throws IllegalArgumentException Daca suma depaseste soldul curent.
     */
    public void deductFunds(final double amount) throws IllegalArgumentException {
        if (amount > this.balance) {
            throw new IllegalArgumentException("Insufficient funds");
        }
        this.balance -= amount;
    }

    /**
     * Adauga un card la lista de carduri asociate contului.
     *
     * @param card Cardul care trebuie adaugat.
     */
    public void addCard(final Card card) {
        cards.add(card);
    }

    /**
     * Adauga o tranzactie la lista de tranzactii ale contului.
     *
     * @param transaction Tranzactia care trebuie adaugata.
     */
    public void addTransaction(final Transaction transaction) {
        transactions.add(transaction);
    }

    /**
     * Obtine un card asociat contului pe baza numarului de card.
     *
     * @param cardNumber Numarul cardului cautat.
     * @return Cardul gasit sau null daca nu exista un card cu acest numar.
     */
    public Card getCardByNumber(final String cardNumber) {
        for (Card card : cards) {
            if (card.getCardNumber().equals(cardNumber)) {
                return card;
            }
        }
        return null;
    }

    /**
     * Modifica rata dobanzii pentru cont. Ea va fi implementata in
     * SavingsAccount.
     *
     * @param newRate Noua rata a dobanzii.
     * @param timestamp Momentul la care se face modificarea.
     */
    public void changeInterestRate(final double newRate, final int timestamp) {
    }

    /**
     * Adauga dobanda la soldul contului.Ea va fi implementata in
     * SavingsAccount
     *
     * @param timestamp Momentul la care se aplica dobanda.
     */
    public void addInterest(final int timestamp) {
    }
}

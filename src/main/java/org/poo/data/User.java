package org.poo.data;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

/**
 * Clasa care reprezinta un utilizator al sistemului bancar.
 * Contine informatii despre utilizator, inclusiv nume, email si conturile asociate.
 */
@Data
public class User {
    private String firstName; // Prenumele utilizatorului.
    private String lastName; // Numele de familie al utilizatorului.
    private String email; // Adresa de email a utilizatorului.
    private List<Account> accounts = new ArrayList<>(); // Lista conturilor asociate utilizatorului.

    /**
     * Constructor pentru initializarea unui utilizator.
     *
     * @param firstName Prenumele utilizatorului.
     * @param lastName  Numele de familie al utilizatorului.
     * @param email     Adresa de email a utilizatorului.
     */
    public User(final String firstName, final String lastName, final String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    /**
     * Adauga un cont nou la lista de conturi ale utilizatorului.
     *
     * @param account Contul care trebuie adaugat.
     */
    public void addAccount(final Account account) {
        accounts.add(account);
    }

    /**
     * Returneaza un cont pe baza IBAN-ului asociat.
     *
     * @param iban IBAN-ul contului cautat.
     * @return Contul gasit sau {@code null} daca IBAN-ul nu exista.
     */
    public Account getAccountByIban(final String iban) {
        for (Account account : accounts) {
            if (account.getIban().equals(iban)) {
                return account;
            }
        }
        return null;
    }

    /**
     * Sterge un cont pe baza IBAN-ului.
     *
     * @param iban IBAN-ul contului care trebuie sters.
     */
    public void deleteAccount(final String iban) {
        accounts.removeIf(account -> account.getIban().equals(iban));
    }
}

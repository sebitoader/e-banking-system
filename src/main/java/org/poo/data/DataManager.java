package org.poo.data;

import lombok.Data;
import lombok.Getter;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manager pentru datele sistemului, inclusiv utilizatori, cursuri de schimb si aliasuri.
 */
@Data
public final class DataManager {
    private static DataManager instance;
    private Map<String, User> users;
    private Map<String, Map<String, Double>> exchangeRates;
    @Getter
    private ExchangeRateGraph exchangeRateGraph;
    @Getter
    private Map<String, Map<String, String>> userAliases;

    /**
     * Constructor privat pentru a preveni crearea directa de instante.
     * Initializeaza structurile de date pentru utilizatori, cursuri de schimb si aliasuri.
     */
    private DataManager() {
        this.users = new LinkedHashMap<>();
        this.exchangeRates = new HashMap<>();
        this.userAliases = new HashMap<>();
    }

    /**
     * Obtine instanta unica a clasei DataManager.
     *
     * @return Instanta singleton a clasei DataManager.
     */
    public static DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    /**
     * Adauga un utilizator in sistem.
     *
     * @param user Obiectul utilizator ce trebuie adaugat.
     */
    public void addUser(final User user) {
        users.put(user.getEmail(), user);
    }

    /**
     * Obtine un utilizator pe baza adresei de email.
     *
     * @param email Adresa de email a utilizatorului.
     * @return Utilizatorul corespunzator adresei de email sau null daca nu exista.
     */
    public User getUserByEmail(final String email) {
        return users.get(email);
    }

    /**
     * Obtine un utilizator pe baza IBAN-ului unui cont.
     *
     * @param iban IBAN-ul contului.
     * @return Utilizatorul corespunzator sau null daca nu exista.
     */
    public User getUserbyIBAN(final String iban) {
        for (Map.Entry<String, User> entry : users.entrySet()) {
            User user = entry.getValue();
            for (Account account : user.getAccounts()) {
                if (account.getIban().equals(iban)) {
                    return user;
                }
            }
        }
        return null;
    }

    /**
     * Obtine un utilizator pe baza numarului unui card.
     *
     * @param cardNumber Numarul cardului.
     * @return Utilizatorul corespunzator sau null daca nu exista.
     */
    public User getUserByCardNumber(final String cardNumber) {
        for (User user : users.values()) {
            for (Account account : user.getAccounts()) {
                if (account.getCardByNumber(cardNumber) != null) {
                    return user;
                }
            }
        }
        return null;
    }

    /**
     * Obtine un cont pe baza numarului unui card.
     *
     * @param cardNumber Numarul cardului.
     * @return Contul corespunzator sau null daca nu exista.
     */
    public Account getAccountByCardNumber(final String cardNumber) {
        for (User user : users.values()) {
            for (Account account : user.getAccounts()) {
                if (account.getCardByNumber(cardNumber) != null) {
                    return account;
                }
            }
        }
        return null;
    }

    /**
     * Obtine un card pe baza numarului sau.
     *
     * @param cardNumber Numarul cardului.
     * @return Cardul corespunzator sau null daca nu exista.
     */
    public Card getCardByCardNumber(final String cardNumber) {
        for (User user : users.values()) {
            for (Account account : user.getAccounts()) {
                Card card = account.getCardByNumber(cardNumber);
                if (card != null) {
                    return card;
                }
            }
        }
        return null;
    }

    /**
     * Obtine un cont pe baza IBAN-ului.
     *
     * @param iban IBAN-ul contului.
     * @return Contul corespunzator sau null daca nu exista.
     */
    public Account getAccountByIBAN(final String iban) {
        for (User user : users.values()) {
            for (Account account : user.getAccounts()) {
                if (account.getIban().equals(iban)) {
                    return account;
                }
            }
        }
        return null;
    }

    /**
     * Obtine toti utilizatorii din sistem.
     *
     * @return Colectia de utilizatori.
     */
    public Collection<User> getUsers() {
        return users.values();
    }

    /**
     * Adauga un curs de schimb intre doua valute.
     *
     * @param from Moneda de plecare.
     * @param to Moneda tinta.
     * @param rate Rata de schimb.
     */
    public void addExchangeRate(final String from, final String to, final double rate) {
        exchangeRates.computeIfAbsent(from, k -> new HashMap<>()).put(to, rate);
    }

    /**
     * Obtine toate cursurile de schimb.
     *
     * @return O harta cu toate cursurile de schimb.
     */
    public Map<String, Map<String, Double>> getAllExchangeRates() {
        return exchangeRates;
    }

    /**
     * Adauga cursuri de schimb si construieste un graf pentru conversii.
     *
     * @param rates Harta cursurilor de schimb.
     */
    public void addExchangeRates(final Map<String, Map<String, Double>> rates) {
        this.exchangeRateGraph = new ExchangeRateGraph(rates);
    }

    /**
     * Adauga un alias pentru un IBAN.
     *
     * @param email Email-ul utilizatorului.
     * @param alias Alias-ul IBAN-ului.
     * @param iban IBAN-ul asociat alias-ului.
     */
    public void setAlias(final String email, final String alias, final String iban) {
        User user = users.get(email);
        if (user != null) {
            userAliases.putIfAbsent(email, new HashMap<>());
            Map<String, String> aliases = userAliases.get(email);
            aliases.put(alias, iban);
        }
    }

    /**
     * Reseteaza datele din sistem, eliminand utilizatorii, cursurile de schimb si aliasurile.
     */
    public void resetData() {
        users.clear();
        exchangeRates.clear();
        userAliases.clear();
    }
}

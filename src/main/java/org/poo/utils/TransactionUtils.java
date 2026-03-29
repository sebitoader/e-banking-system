package org.poo.utils;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.poo.data.Account;
import org.poo.data.Transaction;
import org.poo.data.User;
import java.util.List;

/**
 * Clasa TransactionUtils contine metode utile pentru procesarea
 * tranzactiilor intr-un sistem bancar.
 * Aceasta clasa include o metoda statica care proceseaza o lista de
 * tranzactii si le formateaza intr-un
 * obiect JSON, pe care il adauga intr-un ArrayNode pentru a fi ulterior
 * utilizat in diverse rapoarte sau
 * interfețe API.
 */
public final class TransactionUtils {

    // Constructor privat pentru a preveni instantierea clasei
    private TransactionUtils() {
    }

    /**
     * Proceseaza tranzactiile si le adauga intr-un ArrayNode in format JSON,
     * pe baza intervalului de timp
     * si a altor parametri specificati. Fiecare tranzactie este analizata si
     * descrierea acesteia este
     * adaugata in JSON-ul rezultat, inclusiv informatii suplimentare precum suma, moneda,
     * tipul transferului etc.
     *
     * @param transactions Lista de tranzactii ce urmeaza a fi procesate
     * @param account Contul asociat utilizatorului, pentru a adauga
     *                informatii precum IBAN
     * @param user Utilizatorul care efectueaza tranzactiile
     * @param startTimestamp Timpul de inceput al intervalului de tranzactii
     * @param endTimestamp Timpul de sfarsit al intervalului de tranzactii
     * @param transactionsArray ArrayNode in care vor fi adaugate
     *                          tranzactiile procesate
     * @param mapper Obiect ObjectMapper utilizat pentru crearea nodurilor JSON
     */
    public static void processTransactions(final List<Transaction> transactions,
                                           final Account account, final User user,
                                           final int startTimestamp, final int endTimestamp,
                                           final ArrayNode transactionsArray,
                                           final ObjectMapper mapper) {
        // Itereaza prin fiecare tranzactie din lista
        for (Transaction transaction : transactions) {
            // Verifica daca tranzactia se incadreaza in intervalul de timp specificat
            if (transaction.getTimestamp() >= startTimestamp
                    && transaction.getTimestamp() <= endTimestamp) {

                // Creeaza un nod JSON pentru tranzactie
                ObjectNode transactionNode = mapper.createObjectNode();
                transactionNode.put("timestamp", transaction.getTimestamp());

                // Adauga descrierea tranzactiei in functie de tipul acesteia
                switch (transaction.getDescription()) {
                    case "New account created":
                        transactionNode.put("description", "New account created");
                        break;
                    case "New card created":
                        transactionNode.put("description", "New card created");
                        transactionNode.put("account", account.getIban());
                        transactionNode.put("card", transaction.getCardNumber());
                        transactionNode.put("cardHolder", user.getEmail());
                        break;
                    case "The card has been destroyed":
                        transactionNode.put("description", "The card has been destroyed");
                        transactionNode.put("account", account.getIban());
                        transactionNode.put("card", transaction.getCardNumber());
                        transactionNode.put("cardHolder", user.getEmail());
                        break;
                    default:
                        transactionNode.put("description", transaction.getDescription());
                        break;
                }

                // Formateaza suma tranzactiei in functie de moneda si descriere
                if (transaction.getAmount() != 0.0) {
                    if ("Card payment".equals(transaction.getDescription())) {
                        double formattedAmount = Math.abs(transaction.getAmount());
                        transactionNode.put("amount", formattedAmount);
                        transactionNode.put("commerciant", transaction.getCommerciant());
                    } else if (transaction.getCurrency() != null) {
                        double formattedAmount = Math.abs(transaction.getAmount());
                        transactionNode.put("amount", formattedAmount);
                    } else {
                        String formattedAmount = Math.abs(transaction.getAmount())
                                + " " + account.getCurrency();
                        transactionNode.put("amount", formattedAmount);
                    }
                }

                // Adauga tipul transferului, daca este specificat
                if ("sendMoney".equals(transaction.getTransferType())) {
                    transactionNode.put("transferType", "sent");
                } else if (transaction.getTransferType() != null) {
                    transactionNode.put("transferType", transaction.getTransferType());
                }

                // Adauga moneda tranzactiei, daca este specificata
                if (transaction.getCurrency() != null) {
                    transactionNode.put("currency", transaction.getCurrency());
                }

                // Adauga conturile implicate in tranzactie
                if (transaction.getInvolvedAccounts() != null) {
                    ArrayNode involvedAccountsArray = mapper.createArrayNode();
                    for (String iban : transaction.getInvolvedAccounts()) {
                        involvedAccountsArray.add(iban);
                    }
                    transactionNode.set("involvedAccounts", involvedAccountsArray);
                }

                // Adauga IBAN-ul sender-ului si receiver-ului, daca este cazul
                if (transaction.getSenderIBAN() != null) {
                    transactionNode.put("senderIBAN", transaction.getSenderIBAN());
                }

                if (transaction.getReceiverIBAN() != null) {
                    transactionNode.put("receiverIBAN", transaction.getReceiverIBAN());
                }

                // Adauga eventualele erori ale tranzactiei
                if (transaction.getError() != null) {
                    transactionNode.put("error", transaction.getError());
                }

                // Adauga tranzactia procesata in ArrayNode
                transactionsArray.add(transactionNode);
            }
        }
    }
}

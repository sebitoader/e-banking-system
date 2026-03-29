package org.poo.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.fileio.CommandInput;
import org.poo.data.Account;
import org.poo.data.DataManager;
import org.poo.data.Transaction;
import org.poo.data.ExchangeRateGraph;
import java.util.ArrayList;
import java.util.List;

/**
 * Executa comanda de impartire a unei sume de bani intre mai multe conturi.

 */
public class SplitPaymentCommand implements Command {

    /**
     * Daca un cont nu are fonduri suficiente, va fi adaugata o tranzactie de eroare.
     *
     * @param input Datele necesare pentru executarea comenzii (conturile
     *              implicate, suma, moneda, timestamp).
     * @param dataManager Obiectul care gestioneaza datele utilizatorilor,
     *                    conturilor si cursurile de schimb.
     * @param output ArrayNode in care se vor adauga rezultatele comenzii.
     */
    @Override
    public void execute(final CommandInput input, final DataManager dataManager,
                        final ArrayNode output) {
        // Crearea obiectului de mapper si a structurii de rezultat
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode result = mapper.createObjectNode();
        result.put("command", "splitPayment");

        // Preluarea conturilor pentru impartire si a sumei totale
        List<String> accountsForSplit = input.getAccounts();
        double totalAmount = input.getAmount();
        String currency = input.getCurrency();
        int timestamp = input.getTimestamp();
        int numberOfAccounts = accountsForSplit.size();
        double amountPerAccount = totalAmount / numberOfAccounts;

        // Crearea unei liste de conturi
        List<Account> accountList = new ArrayList<>();
        for (String iban : accountsForSplit) {
            Account account = dataManager.getAccountByIBAN(iban);
            if (account == null) {
                addErrorResponse(input, output, "Account "
                        + iban + " not found");
                return;
            }
            accountList.add(account);
        }

        // Convertirea sumelor in monedele fiecarui cont
        ExchangeRateGraph exchangeRateGraph = dataManager.getExchangeRateGraph();
        List<Double> convertedAmounts = new ArrayList<>();
        try {
            for (Account account : accountList) {
                double convertedAmount = exchangeRateGraph.convertAmount(
                        currency, account.getCurrency(), amountPerAccount);
                convertedAmounts.add(convertedAmount);
            }
        } catch (IllegalArgumentException e) {
            addErrorResponse(input, output, e.getMessage());
            return;
        }

        // Verificarea disponibilitatii fondurilor in fiecare cont
        for (int i = accountList.size() - 1; i >= 0; i--) {
            Account account = accountList.get(i);
            double convertedAmount = convertedAmounts.get(i);
            if (account.getBalance() < convertedAmount) {
                // Daca un cont nu are suficienti bani, se adauga tranzactii de eroare
                for (Account acc : accountList) {
                    Transaction errorTransaction = new Transaction();
                    errorTransaction.setTimestamp(timestamp);
                    errorTransaction.setCurrency(currency);
                    errorTransaction.setDescription("Split payment of "
                            + String.format("%.2f", totalAmount) + " " + currency);
                    errorTransaction.setAmount(amountPerAccount);
                    errorTransaction.setInvolvedAccounts(accountsForSplit);
                    errorTransaction.setError("Account " + account.getIban()
                            + " has insufficient funds for a split payment.");
                    acc.addTransaction(errorTransaction);
                }
                return;
            }
        }

        // Deducerea fondurilor si adaugarea tranzactiilor pentru fiecare cont
        for (int i = 0; i < accountList.size(); i++) {
            Account account = accountList.get(i);
            double convertedAmount = convertedAmounts.get(i);
            account.deductFunds(convertedAmount);
            Transaction transaction = new Transaction();
            transaction.setTimestamp(timestamp);
            transaction.setCurrency(currency);
            transaction.setDescription("Split payment of "
                    + String.format("%.2f", totalAmount) + " " + currency);
            transaction.setAmount(amountPerAccount);
            transaction.setInvolvedAccounts(accountsForSplit);
            account.addTransaction(transaction);
        }
    }

    /**
     * Adauga un raspuns de eroare in cazul in care o comanda nu poate fi executata.
     *
     * @param input Datele necesare pentru a crea raspunsul de eroare (timestamp-ul comenzii).
     * @param output ArrayNode in care se va adauga raspunsul de eroare.
     * @param errorMessage Mesajul de eroare.
     */
    private void addErrorResponse(final CommandInput input, final ArrayNode output,
                                  final String errorMessage) {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode result = mapper.createObjectNode();
        result.put("command", "splitPayment");
        result.put("error", errorMessage);
        result.put("timestamp", input.getTimestamp());
        output.add(result);
    }
}

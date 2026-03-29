package org.poo.commands;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.poo.data.Account;
import org.poo.data.DataManager;
import org.poo.data.Transaction;
import org.poo.data.User;
import org.poo.fileio.CommandInput;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Executa comanda de generare a unui raport privind cheltuielile pe un cont bancar.
 */
public class SpendingsReportCommand implements Command {

    /**
     * Genereaza un raport cu cheltuielile efectuate de utilizator,
     * inclusiv tranzactiile cu comercianti.
     *
     * @param input Datele necesare pentru executarea comenzii (IBAN-ul contului, perioada de timp).
     * @param dataManager Obiectul care gestioneaza datele utilizatorilor si conturilor.
     * @param output ArrayNode in care se vor adauga rezultatele comenzii.
     */
    @Override
    public void execute(final CommandInput input, final DataManager dataManager,
                        final ArrayNode output) {
        // Crearea obiectului de mapper si a structurii de rezultat
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode result = mapper.createObjectNode();
        result.put("command", "spendingsReport");
        result.put("timestamp", input.getTimestamp());
        ArrayNode transactionsArray = mapper.createArrayNode();
        ArrayNode commerciantsArray = mapper.createArrayNode();

        // Cautarea contului pe baza IBAN-ului
        Account account = dataManager.getAccountByIBAN(input.getAccount());
        if (account == null) {
            // Daca contul nu exista, returneaza mesaj de eroare
            ObjectNode outputNode = mapper.createObjectNode();
            outputNode.put("description", "Account not found");
            outputNode.put("timestamp", input.getTimestamp());
            result.set("output", outputNode);
        } else if (account.getType().equals("savings")) {
            // Daca tipul contului este "savings", returneaza eroare
            ObjectNode outputNode = mapper.createObjectNode();
            outputNode.put("error", "This kind of report is not supported for a saving account");
            result.set("output", outputNode);
        } else {
            // Cautarea utilizatorului pe baza IBAN-ului
            User user = dataManager.getUserbyIBAN(input.getAccount());
            if (user != null) {
                // Prelucrarea tranzactiilor in intervalul specificat
                int startTimestamp = input.getStartTimestamp();
                int endTimestamp = input.getEndTimestamp();
                ObjectNode outputNode = mapper.createObjectNode();
                outputNode.put("IBAN", input.getAccount());
                outputNode.put("balance", account.getBalance());
                outputNode.put("currency", account.getCurrency());

                // Harta pentru totalul tranzactiilor pe comercianti
                Map<String, Double> commerciantTotals = new HashMap<>();
                for (Transaction transaction : account.getTransactions()) {
                    // Filtrarea tranzactiilor de tip "Card payment"
                    if ("Card payment".equals(transaction.getDescription())) {
                        int transactionTimestamp = transaction.getTimestamp();
                        if (transactionTimestamp >= startTimestamp
                                && transactionTimestamp <= endTimestamp) {
                            // Adaugarea tranzactiilor in raport
                            ObjectNode transactionNode = mapper.createObjectNode();
                            transactionNode.put("timestamp", transaction.getTimestamp());
                            transactionNode.put("description", transaction.getDescription());
                            transactionNode.put("amount", transaction.getAmount());
                            transactionNode.put("commerciant", transaction.getCommerciant());
                            transactionsArray.add(transactionNode);

                            // Calcularea totalurilor pe comercianti
                            String commerciant = transaction.getCommerciant();
                            double amount = transaction.getAmount();
                            commerciantTotals.put(commerciant, commerciantTotals.getOrDefault(
                                    commerciant, 0.0) + amount);
                        }
                    }
                }

                // Adaugarea tranzactiilor in raspuns
                outputNode.set("transactions", transactionsArray);

                // Sortarea comerciantilor dupa nume
                List<Map.Entry<String, Double>> sortedCommerciants =
                        new ArrayList<>(commerciantTotals.entrySet());
                Collections.sort(sortedCommerciants, (entry1, entry2)
                        -> entry1.getKey().compareTo(entry2.getKey()));

                // Adaugarea comerciantilor in raspuns
                for (Map.Entry<String, Double> entry : sortedCommerciants) {
                    ObjectNode commerciantNode = mapper.createObjectNode();
                    commerciantNode.put("commerciant", entry.getKey());
                    commerciantNode.put("total", entry.getValue());
                    commerciantsArray.add(commerciantNode);
                }

                outputNode.set("commerciants", commerciantsArray);
                result.set("output", outputNode);
            }
        }

        // Adaugarea rezultatului in output
        output.add(result);
    }
}

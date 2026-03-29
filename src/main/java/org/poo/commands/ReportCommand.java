package org.poo.commands;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.poo.data.Account;
import org.poo.data.DataManager;
import org.poo.data.Transaction;
import org.poo.data.User;
import org.poo.fileio.CommandInput;
import org.poo.utils.TransactionUtils;
import java.util.ArrayList;
import java.util.List;

/**
 * Comanda pentru generarea unui raport de tranzactii pentru un cont specific.
 * Se va returna un raport ce contine informatii despre cont, balanta si tranzactiile
 * efectuate intr-un interval de timp specificat.
 */
public class ReportCommand implements Command {

    /**
     * Executa logica pentru generarea raportului de tranzactii.
     *
     * @param input Datele necesare pentru executarea comenzii
     *              (IBAN, timestamp, intervalul de timp).
     * @param dataManager Obiectul care gestioneaza datele utilizatorilor si conturilor.
     * @param output ArrayNode in care se vor adauga rezultatele comenzii.
     */
    @Override
    public void execute(final CommandInput input, final DataManager dataManager,
                        final ArrayNode output) {
        // Creare obiect ObjectMapper pentru a construi raspunsul in format JSON
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode result = mapper.createObjectNode();
        result.put("command", "report");
        result.put("timestamp", input.getTimestamp());

        // Obtinere cont pe baza IBAN
        Account account = dataManager.getAccountByIBAN(input.getAccount());
        if (account == null) {
            // Daca contul nu exista, se adauga un mesaj de eroare in raspuns
            ObjectNode outputNode = mapper.createObjectNode();
            outputNode.put("description", "Account not found");
            outputNode.put("timestamp", input.getTimestamp());
            result.set("output", outputNode);
        } else {
            // Obtinere utilizator pe baza IBAN
            User user = dataManager.getUserbyIBAN(input.getAccount());
            if (user != null) {
                // Filtrarea tranzactiilor in intervalul de timp specificat
                int startTimestamp = input.getStartTimestamp();
                int endTimestamp = input.getEndTimestamp();
                ObjectNode outputNode = mapper.createObjectNode();
                outputNode.put("IBAN", input.getAccount());
                outputNode.put("balance", account.getBalance());
                outputNode.put("currency", account.getCurrency());

                // Filtrare tranzactii
                ArrayNode transactionsArray = mapper.createArrayNode();
                List<Transaction> filteredTransactions = new ArrayList<>();
                for (Transaction transaction : account.getTransactions()) {
                    if (transaction.getTimestamp() >= startTimestamp
                            && transaction.getTimestamp() <= endTimestamp) {
                        filteredTransactions.add(transaction);
                    }
                }

                // Procesarea tranzactiilor si adaugarea in raspuns
                TransactionUtils.processTransactions(
                        filteredTransactions,
                        account,
                        user,
                        startTimestamp,
                        endTimestamp,
                        transactionsArray,
                        mapper
                );
                outputNode.set("transactions", transactionsArray);
                result.set("output", outputNode);
            }
        }

        // Adaugare raspuns in output
        output.add(result);
    }
}

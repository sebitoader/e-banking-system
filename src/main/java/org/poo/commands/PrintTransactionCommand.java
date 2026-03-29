package org.poo.commands;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.poo.data.Account;
import org.poo.data.DataManager;
import org.poo.data.Transaction;
import org.poo.data.TransactionWithAccount;
import org.poo.data.User;
import org.poo.fileio.CommandInput;
import org.poo.utils.TransactionUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Clasa PrintTransactionCommand implementeaza comanda pentru afisarea tranzactiilor
 * asociate unui utilizator. Tranzactiile sunt sortate in functie de timestamp si procesate
 * pentru a fi incluse in rezultatele afisate.
 */
public class PrintTransactionCommand implements Command {

    /**
     * Executa comanda de afisare a tranzactiilor pentru un utilizator.
     *
     * @param input Datele necesare pentru identificarea utilizatorului (email).
     * @param dataManager Obiect care gestioneaza datele aplicatiei.
     * @param output ArrayNode in care se vor adauga rezultatele tranzactiilor.
     */
    @Override
    public void execute(final CommandInput input, final DataManager dataManager,
                        final ArrayNode output) {
        ObjectMapper mapper = new ObjectMapper(); // Creaza un obiect ObjectMapper pentru a
        // construi rezultatele in format JSON
        ObjectNode result = mapper.createObjectNode();
        result.put("command", "printTransactions");
        result.put("timestamp", input.getTimestamp()); // Adauga timestamp-ul comenzii

        ArrayNode transactionsArray = mapper.createArrayNode(); // ArrayNode in care vor fi
        // adaugate tranzactiile

        User user = dataManager.getUserByEmail(input.getEmail()); // Cauta utilizatorul dupa email
        if (user != null) {
            List<TransactionWithAccount> allTransactions = new ArrayList<>(); // Lista pentru a
            // pastra toate tranzactiile

            // Itereaza prin toate conturile utilizatorului si adauga tranzactiile acestora
            for (Account account : user.getAccounts()) {
                for (Transaction transaction : account.getTransactions()) {
                    // Creeaza un obiect TransactionWithAccount
                    allTransactions.add(new TransactionWithAccount(transaction, account));

                }
            }

            // Sorteaza tranzactiile dupa timestamp in ordine crescatoare
            allTransactions.sort(Comparator.comparingInt(t
                    -> t.getTransaction().getTimestamp()));

            // Proceseaza fiecare tranzactie
            for (TransactionWithAccount twa : allTransactions) {
                List<Transaction> singleTransactionList = new ArrayList<>();
                singleTransactionList.add(twa.getTransaction()); // Adauga tranzactia
                // intr-o lista pentru procesare

                // Aplica logica de procesare a tranzactiilor folosind TransactionUtils
                TransactionUtils.processTransactions(
                        singleTransactionList,
                        twa.getAccount(),
                        user,
                        0, Integer.MAX_VALUE,
                        transactionsArray,
                        mapper
                );
            }
        }
        result.set("output", transactionsArray); // Adauga tranzactiile procesate in
        // rezultatul final
        output.add(result); // Adauga rezultatul in output
    }
}

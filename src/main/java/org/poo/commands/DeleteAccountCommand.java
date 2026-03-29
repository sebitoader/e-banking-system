package org.poo.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.data.Account;
import org.poo.data.Transaction;
import org.poo.fileio.CommandInput;
import org.poo.data.DataManager;
import org.poo.data.User;

/**
 * Clasa DeleteAccountCommand implementeaza comanda de stergere a unui cont.
 */
public class DeleteAccountCommand implements Command {

    /**
     * Executa comanda de stergere a unui cont daca acesta nu are fonduri.
     *
     * @param input Datele necesare pentru a sterge contul (IBAN cont, email utilizator, timestamp).
     * @param dataManager Obiect care gestioneaza datele aplicatiei.
     * @param output ArrayNode in care se vor adauga rezultatele.
     */
    @Override
    public void execute(final CommandInput input, final DataManager dataManager,
                        final ArrayNode output) {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode result = mapper.createObjectNode();
        result.put("command", "deleteAccount");

        // Obtine IBAN-ul contului, email-ul utilizatorului si timestamp-ul
        String accountIban = input.getAccount();
        String email = input.getEmail();
        int timestamp = input.getTimestamp();

        // Cauta utilizatorul pe baza email-ului
        User user = dataManager.getUserByEmail(email);
        if (user != null) {
            // Cauta contul utilizatorului pe baza IBAN-ului
            Account accountToDelete = user.getAccountByIban(accountIban);
            ObjectNode outputNode = mapper.createObjectNode();

            // Verifica daca contul are fonduri (balance) si daca poate fi sters
            if (accountToDelete != null && accountToDelete.getBalance() == 0) {
                user.deleteAccount(accountIban); // Sterge contul
                outputNode.put("success", "Account deleted");
                outputNode.put("timestamp", timestamp);
            } else {
                // Daca exista fonduri in cont, se adauga o tranzactie de eroare
                if (accountToDelete.getBalance() != 0) {
                    Transaction errorTransaction = new Transaction();
                    errorTransaction.setTimestamp(timestamp);
                    errorTransaction.setDescription("Account couldn't be deleted - "
                            + "there are funds remaining");
                    accountToDelete.addTransaction(errorTransaction);
                }
                outputNode.put("error", "Account couldn't be deleted - "
                        + "see org.poo.transactions for details");
                outputNode.put("timestamp", timestamp);
            }
            result.set("output", outputNode);
        } else {
            // Daca utilizatorul nu este gasit, se adauga o eroare
            ObjectNode outputNode = mapper.createObjectNode();
            outputNode.put("error", "User not found");
            outputNode.put("timestamp", timestamp);
            result.set("output", outputNode);
        }

        result.put("timestamp", timestamp);
        output.add(result); // Adauga rezultatul final in output
    }
}

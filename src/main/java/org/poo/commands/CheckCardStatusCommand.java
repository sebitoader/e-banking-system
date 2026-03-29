package org.poo.commands;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.poo.data.Account;
import org.poo.data.Card;
import org.poo.data.DataManager;
import org.poo.data.Transaction;
import org.poo.data.User;
import org.poo.fileio.CommandInput;

/**
 * Clasa CheckCardStatusCommand implementeaza comanda de verificare a
 * statusului unui card.
 */
public class CheckCardStatusCommand implements Command {

    /**
     * Executa comanda de verificare a statusului unui card si il ingheata daca este
     * sub limita minima de balanta.
     *
     * @param input Datele necesare pentru a verifica statusul cardului (numar card, timestamp).
     * @param dataManager Obiect care gestioneaza datele aplicatiei.
     * @param output ArrayNode in care se vor adauga rezultatele.
     */
    @Override
    public void execute(final CommandInput input, final DataManager dataManager,
                        final ArrayNode output) {
        // Cauta utilizatorul pe baza numarului de card
        String cardNumber = input.getCardNumber();
        int timestamp = input.getTimestamp();
        User user = dataManager.getUserByCardNumber(cardNumber);
        if (user == null) {
            // Daca utilizatorul nu exista, adauga un raspuns de eroare
            addErrorResponse(input, output, "Card not found");
            return;
        }

        // Cauta contul asociat cu numarul de card
        Account account = dataManager.getAccountByCardNumber(cardNumber);
        Card card = account.getCardByNumber(cardNumber);
        double balance = account.getBalance();
        double minimumBalance = account.getMinimumBalance();

        // Verifica daca balanta contului este mai mica sau egala cu balanta minima
        if (balance <= minimumBalance) {
            // Daca da, ingheata cardul si adauga o tranzactie de notificare
            card.setStatus("frozen");
            Transaction transaction = new Transaction();
            transaction.setTimestamp(timestamp);
            transaction.setDescription("You have reached the minimum amount "
                    + "of funds, the card will be frozen");
            account.addTransaction(transaction);
        }
    }

    /**
     * Adauga un raspuns de eroare in output atunci cand cardul nu este gasit.
     *
     * @param input Datele necesare pentru a construi raspunsul (timestamp).
     * @param output ArrayNode in care se va adauga raspunsul.
     * @param description Descrierea erorii.
     */
    private void addErrorResponse(final CommandInput input, final ArrayNode output,
                                  final String description) {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode result = mapper.createObjectNode();
        result.put("command", "checkCardStatus");
        ObjectNode outputNode = mapper.createObjectNode();
        outputNode.put("timestamp", input.getTimestamp());
        outputNode.put("description", description);
        result.set("output", outputNode);
        result.put("timestamp", input.getTimestamp());
        output.add(result);
    }
}

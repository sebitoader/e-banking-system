package org.poo.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.fileio.CommandInput;
import org.poo.data.Account;
import org.poo.data.Card;
import org.poo.data.DataManager;
import org.poo.data.Transaction;
import org.poo.data.User;
import org.poo.data.ExchangeRateGraph;

/**
 * Clasa PayOnlineCommand implementeaza comanda de efectuare a unei plati online.
 */
public class PayOnlineCommand implements Command {

    /**
     * Executa comanda de plata online folosind un card si un cont de utilizator.
     *
     * @param input Datele necesare pentru plata online (email utilizator,
     *              numar card, suma, valuta).
     * @param dataManager Obiect care gestioneaza datele aplicatiei.
     * @param output ArrayNode in care se vor adauga rezultatele.
     */
    @Override
    public void execute(final CommandInput input, final DataManager dataManager,
                        final ArrayNode output) {
        User user = dataManager.getUserByEmail(input.getEmail()); // Obtine utilizatorul dupa email
        if (user == null) {
            return; // Daca utilizatorul nu exista, iesim din metoda
        }

        // Cauta cardul tinta
        Card targetCard = dataManager.getCardByCardNumber(input.getCardNumber());
        if (targetCard == null) {
            addErrorResponse(input, output, "Card not found"); // Adauga mesaj de eroare
            // daca nu exista cardul
            return;
        }

        Account account = dataManager.getAccountByCardNumber(
                input.getCardNumber()); // Obtine contul
        // asociat cardului
        if (account == null) {
            return; // Daca nu exista contul, iesim din metoda
        }

        Card card = account.getCardByNumber(input.getCardNumber()); // Obtine cardul din cont
        double amount = input.getAmount(); // Suma de platit
        String accountCurrency = account.getCurrency(); // Valuta contului
        String paymentCurrency = input.getCurrency(); // Valuta platii
        double convertedAmount; // Suma convertita

        try {
            ExchangeRateGraph exchangeRateGraph = dataManager.getExchangeRateGraph(); // Obtine
            // graficul de rate de schimb
            convertedAmount = exchangeRateGraph.convertAmount(
                    paymentCurrency,
                    accountCurrency,
                    amount
            ); // Convertește suma in valuta contului
        } catch (IllegalArgumentException e) {
            addErrorResponse(input, output, e.getMessage()); // Adauga eroare in caz de
            // probleme la conversie
            return;
        }

        if (card.getStatus().equals("frozen")) {
            // Daca cardul este blocat, adauga tranzactia de eroare
            Transaction transaction = new Transaction();
            transaction.setTimestamp(input.getTimestamp());
            transaction.setDescription("The card is frozen");
            account.addTransaction(transaction);
            return;
        }

        try {
            account.deductFunds(convertedAmount); // Deducta suma convertita din cont
            // Creeaza o tranzactie pentru plata
            Transaction transaction = new Transaction();
            transaction.setTimestamp(input.getTimestamp());
            transaction.setDescription("Card payment");
            transaction.setAmount(convertedAmount);
            transaction.setCommerciant(input.getCommerciant());
            account.addTransaction(transaction);
        } catch (IllegalArgumentException e) {
            // In caz de fonduri insuficiente, adauga tranzactia de eroare
            Transaction transaction = new Transaction();
            transaction.setTimestamp(input.getTimestamp());
            transaction.setDescription("Insufficient funds");
            account.addTransaction(transaction);
            return;
        }

        // Daca este un card de unica utilizare, il sterge si creeaza unul nou
        if (card.isOneTime()) {
            CommandInput deleteCardInput = new CommandInput();
            deleteCardInput.setCardNumber(card.getCardNumber());
            deleteCardInput.setTimestamp(input.getTimestamp());
            // Sterge cardul de unica utilizare
            new DeleteCardCommand().execute(deleteCardInput, dataManager, output);
            CommandInput createCardInput = new CommandInput();
            createCardInput.setEmail(input.getEmail());
            createCardInput.setAccount(account.getIban());
            createCardInput.setTimestamp(input.getTimestamp());
            // Creeaza un nou card de unica utilizare
            new CreateOneTimeCardCommand().execute(createCardInput, dataManager, output);
        }

    }

    /**
     * Adauga un raspuns de eroare in output in caz de probleme.
     *
     * @param input Datele necesare pentru eroare (timestamp, descriere).
     * @param output ArrayNode in care se va adauga rezultatul.
     * @param description Descrierea erorii.
     */
    private void addErrorResponse(final CommandInput input, final ArrayNode output,
                                  final String description) {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode result = mapper.createObjectNode();
        result.put("command", "payOnline");
        ObjectNode outputNode = mapper.createObjectNode();
        outputNode.put("timestamp", input.getTimestamp());
        outputNode.put("description", description); // Adauga descrierea erorii
        result.set("output", outputNode);
        result.put("timestamp", input.getTimestamp());
        output.add(result); // Adauga raspunsul de eroare in output
    }

}

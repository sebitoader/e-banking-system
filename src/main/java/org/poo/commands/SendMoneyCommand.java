package org.poo.commands;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.fileio.CommandInput;
import org.poo.data.Account;
import org.poo.data.DataManager;
import org.poo.data.Transaction;
import org.poo.data.User;
import org.poo.data.ExchangeRateGraph;

import java.util.Map;

/**
 * Executa comanda de transfer al banilor intre doua conturi.
 */
public class SendMoneyCommand implements Command {

    /**
     * Executa logica transferului de bani intre doua conturi.
     * Verifica existenta conturilor si aliasurilor, daca sunt necesare conversii de valuta,
     * si daca exista suficiente fonduri in contul expeditorului.
     *
     * @param input Datele necesare pentru executarea comenzii (contul expeditorului,
     *              contul destinatarului, suma, etc.).
     * @param dataManager Obiectul care gestioneaza datele utilizatorilor si conturilor.
     * @param output ArrayNode in care se vor adauga rezultatele comenzii.
     */
    @Override
    public void execute(final CommandInput input, final DataManager dataManager,
                        final ArrayNode output) {
        // Cautare utilizator expeditor
        User sender = dataManager.getUserByEmail(input.getEmail());
        if (sender == null) {
            return;
        }

        // Obtinere cont expeditor
        String senderIban = input.getAccount();
        Account senderAccount = dataManager.getAccountByIBAN(senderIban);
        if (senderAccount == null) {
            return;
        }

        // Obtinere IBAN destinatar si verificare alias, daca exista
        String receiverIban = input.getReceiver();
        String receiverAlias = findAlias(receiverIban, dataManager);
        if (receiverAlias != null) {
            receiverIban = receiverAlias;
        }

        // Cautare utilizator destinatar
        User receiver = dataManager.getUserbyIBAN(receiverIban);
        if (receiver == null) {
            return;
        }

        // Obtinere cont destinatar
        Account receiverAccount = dataManager.getAccountByIBAN(receiverIban);
        if (receiverAccount == null) {
            return;
        }

        // Verificare suma si conversie valuta, daca este necesar
        double amount = input.getAmount();
        double convertedAmount = amount;
        if (!senderAccount.getCurrency().equals(receiverAccount.getCurrency())) {
            try {
                ExchangeRateGraph exchangeRateGraph = dataManager.getExchangeRateGraph();
                convertedAmount = exchangeRateGraph.convertAmount(
                        senderAccount.getCurrency(),
                        receiverAccount.getCurrency(),
                        amount
                );
            } catch (IllegalArgumentException e) {
                return;
            }
        }

        // Verificare fonduri in contul expeditorului
        if (senderAccount.getBalance() < amount) {
            Transaction transaction = new Transaction();
            transaction.setTimestamp(input.getTimestamp());
            transaction.setDescription("Insufficient funds");
            senderAccount.addTransaction(transaction);
            return;
        }

        // Procesare transfer fonduri
        try {
            senderAccount.deductFunds(amount);
            receiverAccount.addFunds(convertedAmount);

            // Creare tranzactie pentru expeditor
            Transaction senderTransaction = new Transaction();
            senderTransaction.setTimestamp(input.getTimestamp());
            senderTransaction.setDescription(input.getDescription());
            senderTransaction.setSenderIBAN(senderAccount.getIban());
            senderTransaction.setReceiverIBAN(receiverAccount.getIban());
            senderTransaction.setAmount(amount);
            senderTransaction.setTransferType("sent");
            senderAccount.addTransaction(senderTransaction);

            // Creare tranzactie pentru destinatar
            Transaction receiverTransaction = new Transaction();
            receiverTransaction.setTimestamp(input.getTimestamp());
            receiverTransaction.setDescription(input.getDescription());
            receiverTransaction.setSenderIBAN(senderAccount.getIban());
            receiverTransaction.setReceiverIBAN(receiverAccount.getIban());
            receiverTransaction.setAmount(convertedAmount);
            receiverTransaction.setTransferType("received");
            receiverAccount.addTransaction(receiverTransaction);
        } catch (IllegalArgumentException e) {
            return;
        }
    }

    /**
     * Cauta un alias pentru un IBAN intr-un map de aliasuri.
     *
     * @param alias Aliasul cautat.
     * @param dataManager Obiectul care gestioneaza datele si aliasurile utilizatorilor.
     * @return IBAN-ul asociat aliasului sau null daca nu a fost gasit.
     */
    private String findAlias(final String alias, final DataManager dataManager) {
        // Parcurgere map de aliasuri pentru a gasi corespondenta
        for (Map.Entry<String, Map<String, String>> userEntry
                : dataManager.getUserAliases().entrySet()) {
            Map<String, String> aliases = userEntry.getValue();
            if (aliases.containsKey(alias)) {
                return aliases.get(alias);
            }
        }
        return null;
    }
}

package org.poo.commands;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.data.Account;
import org.poo.data.DataManager;
import org.poo.data.SavingsAccount;
import org.poo.data.Transaction;
import org.poo.data.User;
import org.poo.fileio.CommandInput;
import org.poo.utils.Utils;

/**
 * Clasa AddAccountCommand implementeaza comanda de adaugare a unui cont pentru un utilizator.
 */
public class AddAccountCommand implements Command {

    /**
     * Executa comanda de adaugare a unui cont pentru utilizatorul dat.
     *
     * @param input Datele necesare pentru a crea contul (email utilizator, tip cont, valuta, etc.).
     * @param dataManager Obiect care gestioneaza datele aplicatiei.
     * @param output ArrayNode in care se vor adauga rezultatele.
     */
    @Override
    public void execute(final CommandInput input, final DataManager dataManager,
                        final ArrayNode output) {
        // Cauta utilizatorul dupa email
        User user = dataManager.getUserByEmail(input.getEmail());
        if (user == null) {
            return; // Nu face nimic daca utilizatorul nu exista
        }

        // Creeaza un cont in functie de tipul solicitat (savings sau standard)
        Account account;
        if ("savings".equalsIgnoreCase(input.getAccountType())) {
            SavingsAccount savingsAccount = new SavingsAccount();
            savingsAccount.setInterestRate(input.getInterestRate());
            account = savingsAccount; // Cont de economii
        } else {
            account = new Account(); // Cont standard
        }

        // Seteaza detaliile contului
        account.setIban(Utils.generateIBAN());
        account.setCurrency(input.getCurrency());
        account.setType(input.getAccountType());
        account.setBalance(0); // Sold initial 0
        user.addAccount(account); // Adauga contul la utilizator

        // Creeaza o tranzactie pentru contul nou
        Transaction transaction = new Transaction();
        transaction.setTimestamp(input.getTimestamp());
        transaction.setDescription("New account created");
        account.addTransaction(transaction); // Adauga tranzactia la cont
    }
}

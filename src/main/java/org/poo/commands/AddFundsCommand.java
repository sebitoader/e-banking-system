package org.poo.commands;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.fileio.CommandInput;
import org.poo.data.Account;
import org.poo.data.DataManager;
import org.poo.data.User;

/**
 * Clasa AddFundsCommand implementeaza comanda de adaugare de fonduri intr-un cont existent.
 */
public class AddFundsCommand implements Command {

    /**
     * Executa comanda de adaugare de fonduri intr-un cont existent.
     *
     * @param input Datele necesare pentru a adauga fondurile (IBAN cont, suma de adaugat).
     * @param dataManager Obiect care gestioneaza datele aplicatiei.
     * @param output ArrayNode in care se vor adauga rezultatele.
     */
    @Override
    public void execute(final CommandInput input, final DataManager dataManager,
                        final ArrayNode output) {
        // Cauta utilizatorul pe baza IBAN-ului contului
        String iban = input.getAccount();
        User user = dataManager.getUserbyIBAN(iban);
        if (user == null) {
            return; // Nu face nimic daca utilizatorul nu exista
        }

        // Cauta contul utilizatorului pe baza IBAN-ului
        Account account = user.getAccountByIban(iban);
        if (account == null) {
            return; // Nu face nimic daca contul nu exista
        }

        // Adauga fondurile in contul gasit
        account.addFunds(input.getAmount());
    }
}

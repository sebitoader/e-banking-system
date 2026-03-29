package org.poo.commands;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.fileio.CommandInput;
import org.poo.data.Account;
import org.poo.data.DataManager;
import org.poo.data.User;

/**
 * Executa comanda de setare a soldului minim pentru un cont bancar.
 */
public class SetMinimumBalanceCommand implements Command {

    /**
     * Seteaza soldul minim pentru un cont bancar specificat.
     *
     * @param input Datele necesare pentru executarea comenzii (IBAN-ul contului si suma minima).
     * @param dataManager Obiectul care gestioneaza datele utilizatorilor si conturilor.
     * @param output ArrayNode in care se vor adauga rezultatele comenzii.
     */
    @Override
    public void execute(final CommandInput input, final DataManager dataManager,
                        final ArrayNode output) {
        // Obtinerea IBAN-ului si a soldului minim din input
        String iban = input.getAccount();
        double minimumBalance = input.getAmount();

        // Cautarea utilizatorului dupa IBAN
        User user = dataManager.getUserbyIBAN(iban);
        if (user == null) {
            return;
        }

        // Cautarea contului dupa IBAN
        Account account = dataManager.getAccountByIBAN(iban);
        if (account == null) {
            return;
        }

        // Setarea soldului minim pentru contul specificat
        account.setMinimumBalance(minimumBalance);
    }
}

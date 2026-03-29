package org.poo.commands;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.poo.data.Account;
import org.poo.data.DataManager;
import org.poo.data.User;
import org.poo.fileio.CommandInput;

/**
 * Clasa ChangeInterestRateCommand implementeaza comanda de modificare a dobanzii
 * pentru un cont de economii.
 */
public class ChangeInterestRateCommand implements Command {

    /**
     * Executa comanda de schimbare a dobanzii pentru un cont de economii.
     *
     * @param input Datele necesare pentru a modifica dobanda (IBAN cont, noua dobanda, timestamp).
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
        Account account = dataManager.getAccountByIBAN(iban);
        if (account == null) {
            return; // Nu face nimic daca contul nu exista
        }

        // Verifica daca contul este de tipul "savings" (economii)
        if (!"savings".equals(account.getType())) {
            // Daca nu este un cont de economii, adauga un mesaj de eroare in iesire
            ObjectMapper mapper = new ObjectMapper();
            ObjectNode result = mapper.createObjectNode();
            result.put("command", "changeInterestRate");
            result.put("timestamp", input.getTimestamp());
            ObjectNode outputObj = mapper.createObjectNode();
            outputObj.put("description", "This is not a savings account");
            outputObj.put("timestamp", input.getTimestamp());
            result.set("output", outputObj);
            output.add(result);
            return;
        }

        // Modifica dobanda contului de economii
        account.changeInterestRate(input.getInterestRate(), input.getTimestamp());
    }
}

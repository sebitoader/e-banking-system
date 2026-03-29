package org.poo.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.fileio.CommandInput;
import org.poo.data.DataManager;

/**
 * Executa comanda de setare a unui alias pentru un utilizator si un cont bancar.
 */
public class SetAliasCommand implements Command {

    /**
     * Seteaza un alias pentru un utilizator si un cont bancar specificat.
     *
     * @param input Datele necesare pentru executarea comenzii (email-ul
     *              utilizatorului, aliasul si IBAN-ul).
     * @param dataManager Obiectul care gestioneaza datele utilizatorilor si conturilor.
     * @param output ArrayNode in care se vor adauga rezultatele comenzii.
     */
    @Override
    public void execute(final CommandInput input, final DataManager dataManager,
                        final ArrayNode output) {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode result = mapper.createObjectNode();
        result.put("command", "setAlias");

        // Obtinerea valorilor din input
        String email = input.getEmail();
        String alias = input.getAlias();
        String iban = input.getAccount();

        // Setarea aliasului in DataManager
        dataManager.setAlias(email, alias, iban);
    }
}

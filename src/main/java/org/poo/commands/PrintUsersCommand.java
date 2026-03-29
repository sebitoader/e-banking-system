package org.poo.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.fileio.CommandInput;
import org.poo.data.DataManager;
import org.poo.data.User;

/**
 * Comanda care returneaza lista utilizatorilor, incluzand
 * detalii despre conturile si cardurile acestora.
 */
public class PrintUsersCommand implements Command {

    /**
     * Executa comanda de afisare a utilizatorilor si a informatiilor asociate acestora.
     *
     * @param input Datele necesare pentru executarea comenzii (timestamp).
     * @param dataManager Obiectul care gestioneaza datele utilizatorilor.
     * @param output ArrayNode in care se vor adauga rezultatele comenzii.
     */
    @Override
    public void execute(final CommandInput input, final DataManager dataManager,
                        final ArrayNode output) {
        ObjectMapper mapper = new ObjectMapper(); // Obiect pentru manipularea JSON
        ObjectNode result = mapper.createObjectNode(); // Nod principal pentru rezultatul comenzii
        result.put("command", "printUsers"); // Adauga comanda in raspuns
        ArrayNode usersArray = mapper.createArrayNode(); // Lista pentru utilizatori

        // Itereaza prin utilizatori si adauga informatii
        for (User user : dataManager.getUsers()) {
            ObjectNode userNode = mapper.createObjectNode(); // Nod pentru fiecare utilizator
            userNode.put("firstName", user.getFirstName()); // Prenume utilizator
            userNode.put("lastName", user.getLastName()); // Nume utilizator
            userNode.put("email", user.getEmail()); // Email utilizator

            ArrayNode accountsArray = mapper.createArrayNode(); // Lista conturilor utilizatorului

            // Itereaza prin conturi si adauga detalii
            user.getAccounts().forEach(account -> {
                ObjectNode accountNode = mapper.createObjectNode(); // Nod pentru fiecare cont
                accountNode.put("IBAN", account.getIban());
                accountNode.put("balance", account.getBalance());
                accountNode.put("currency", account.getCurrency());
                accountNode.put("type", account.getType());

                // Lista cardurilor asociate contului
                ArrayNode cardsArray = mapper.createArrayNode();

                // Adauga carduri asociate contului
                account.getCards().forEach(card -> {
                    ObjectNode cardNode = mapper.createObjectNode();
                    cardNode.put("cardNumber", card.getCardNumber());
                    cardNode.put("status", card.getStatus());
                    cardsArray.add(cardNode); // Adauga cardul in lista
                });

                accountNode.set("cards", cardsArray); // Asociaza cardurile contului
                accountsArray.add(accountNode); // Adauga contul in lista
            });

            userNode.set("accounts", accountsArray); // Asociaza conturile utilizatorului
            usersArray.add(userNode); // Adauga utilizatorul in lista
        }

        result.set("output", usersArray); // Seteaza rezultatul final
        result.put("timestamp", input.getTimestamp()); // Adauga timestamp-ul
        output.add(result); // Adauga raspunsul final in output
    }
}

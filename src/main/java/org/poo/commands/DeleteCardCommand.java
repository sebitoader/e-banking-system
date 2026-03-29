package org.poo.commands;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.fileio.CommandInput;
import org.poo.data.Account;
import org.poo.data.Card;
import org.poo.data.DataManager;
import org.poo.data.Transaction;
import org.poo.data.User;

/**
 * Clasa DeleteCardCommand implementeaza comanda de stergere a unui card.
 */
public class DeleteCardCommand implements Command {

    /**
     * Executa comanda de stergere a unui card dintr-un cont de utilizator.
     *
     * @param input Datele necesare pentru a sterge cardul (numar card, timestamp).
     * @param dataManager Obiect care gestioneaza datele aplicatiei.
     * @param output ArrayNode in care se vor adauga rezultatele.
     */
    @Override
    public void execute(final CommandInput input, final DataManager dataManager,
                        final ArrayNode output) {
        String cardNumber = input.getCardNumber(); // Obtine numarul cardului
        boolean cardDeleted = false; // Flag pentru a verifica daca cardul a fost sters

        // Parcurge toti utilizatorii si conturile lor
        for (User user : dataManager.getUsers()) {
            for (Account account : user.getAccounts()) {
                // Cauta cardul de sters in contul curent
                Card cardToDelete = account.getCardByNumber(cardNumber);
                if (cardToDelete != null) {
                    // Sterge cardul din lista de carduri a contului
                    account.getCards().remove(cardToDelete);
                    // Creeaza o tranzactie de distrugere a cardului
                    Transaction transaction = new Transaction();
                    transaction.setTimestamp(input.getTimestamp());
                    transaction.setDescription("The card has been destroyed");
                    transaction.setCardNumber(cardNumber);
                    transaction.setAmount(0.0);
                    account.addTransaction(transaction); // Adauga tranzactia la cont
                    cardDeleted = true; // Marcheaza ca cardul a fost sters
                    break;
                }
            }
            if (cardDeleted) {
                break; // Daca cardul a fost sters, iesim din bucle
            }
        }
    }
}

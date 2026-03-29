package org.poo.commands;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.fileio.CommandInput;
import org.poo.data.Account;
import org.poo.data.Card;
import org.poo.data.DataManager;
import org.poo.data.Transaction;
import org.poo.data.User;
import org.poo.utils.Utils;

/**
 * Clasa CreateCardCommand implementeaza comanda de creare a unui card nou pentru un cont.
 */
public class CreateCardCommand implements Command {

    /**
     * Executa comanda de creare a unui card pentru un utilizator si un cont specificat.
     *
     * @param input Datele necesare pentru a crea un card (email utilizator, IBAN cont, timestamp).
     * @param dataManager Obiect care gestioneaza datele aplicatiei.
     * @param output ArrayNode in care se vor adauga rezultatele.
     */
    @Override
    public void execute(final CommandInput input, final DataManager dataManager,
                        final ArrayNode output) {
        // Cauta utilizatorul pe baza adresei de email
        User user = dataManager.getUserByEmail(input.getEmail());
        if (user == null) {
            return; // Nu face nimic daca utilizatorul nu exista
        }

        // Cauta contul utilizatorului pe baza IBAN-ului
        String iban = input.getAccount();
        Account account = user.getAccountByIban(iban);
        if (account == null) {
            return; // Nu face nimic daca contul nu exista
        }

        // Creeaza un nou card si il adauga la cont
        Card card = new Card();
        card.setCardNumber(Utils.generateCardNumber()); // Genereaza un numar de card unic
        card.setOneTime(false); // Cardul nu este de tipul one-time
        account.addCard(card); // Adauga cardul la cont

        // Creeaza o tranzactie care sa reflecte crearea cardului
        Transaction transaction = new Transaction();
        transaction.setTimestamp(input.getTimestamp());
        transaction.setDescription("New card created"); // Descrierea tranzactiei
        transaction.setCardNumber(card.getCardNumber()); // Numarul cardului creat
        transaction.setAmount(0.0); // Suma tranzactiei (zero, deoarece este doar crearea cardului)
        account.addTransaction(transaction); // Adauga tranzactia la cont
    }
}

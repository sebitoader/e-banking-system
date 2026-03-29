package org.poo.commands;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.fileio.CommandInput;
import org.poo.utils.Utils;
import org.poo.data.Account;
import org.poo.data.Card;
import org.poo.data.DataManager;
import org.poo.data.Transaction;
import org.poo.data.User;

/**
 * Clasa CreateOneTimeCardCommand implementeaza comanda de creare a unui card de
 * unica folosinta.
 */
public class CreateOneTimeCardCommand implements Command {

    /**
     * Executa comanda de creare a unui card de unica folosinta pentru un utilizator
     * si un cont specificat.
     *
     * @param input Datele necesare pentru a crea un card de unica folosinta (email
     *              utilizator, IBAN cont, timestamp).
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

        // Creeaza un card de unica folosinta si il adauga la cont
        Card oneTimeCard = new Card();
        oneTimeCard.setCardNumber(Utils.generateCardNumber()); // Genereaza un numar de card unic
        oneTimeCard.setStatus("active"); // Seteaza cardul ca fiind activ
        oneTimeCard.setOneTime(true); // Marcheaza cardul ca fiind de unica folosinta
        account.addCard(oneTimeCard); // Adauga cardul la cont

        // Creeaza o tranzactie care sa reflecte crearea cardului
        Transaction transaction = new Transaction();
        transaction.setTimestamp(input.getTimestamp());
        transaction.setDescription("New card created"); // Descrierea tranzactiei
        transaction.setCardNumber(oneTimeCard.getCardNumber()); // Numarul cardului creat
        transaction.setAmount(0.0); // Suma tranzactiei (zero, deoarece este doar crearea cardului)
        account.addTransaction(transaction); // Adauga tranzactia la cont
    }
}

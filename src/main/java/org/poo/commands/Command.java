package org.poo.commands;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.fileio.CommandInput;
import org.poo.data.DataManager;

/**
 * Interfata Command defineste modelul pentru comenzi care vor fi
 * executate in cadrul aplicatiei.
 * Oricare implementare a acestei interfete trebuie sa furnizeze o
 * metoda de executie a comenzii
 * ce va manipula datele oferite si va adauga rezultatele intr-un
 * obiect ArrayNode pentru a fi procesate ulterior.
 */
public interface Command {

    /**
     * Executa comanda pe baza input-ului dat, manipuland datele si adaugand
     * rezultatul in ArrayNode-ul de iesire.
     *
     * @param input Obiect de tip CommandInput care contine informatiile necesare
     *             pentru executarea comenzii.
     * @param dataManager Obiect de tip DataManager care gestioneaza datele aplicatiei.
     * @param output ArrayNode in care vor fi adaugate rezultatele procesarii comenzii.
     */
    void execute(CommandInput input, DataManager dataManager, ArrayNode output);
}

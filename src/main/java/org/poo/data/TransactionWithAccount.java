package org.poo.data;

import lombok.Data;

/**
 * Clasa care reprezinta o asociere intre o tranzactie si un cont bancar.
 * Este utila pentru a lega o anumita tranzactie de contul implicat in aceasta.
 */
@Data
public class TransactionWithAccount {
    private Transaction transaction; // Tranzactia asociata.
    private Account account; // Contul asociat tranzactiei.

    /**
     * Constructor pentru crearea unei asocieri intre o tranzactie si un cont.
     *
     * @param transaction Tranzactia care trebuie asociata.
     * @param account     Contul asociat tranzactiei.
     */
    public TransactionWithAccount(final Transaction transaction, final Account account) {
        this.transaction = transaction;
        this.account = account;
    }
}

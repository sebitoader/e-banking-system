package org.poo.data;

import lombok.Data;

/**
 * Reprezinta un card bancar asociat unui cont.
 */
@Data
public class Card {
    private String cardNumber;
    private String status = "active";
    private boolean isOneTime = false;
}

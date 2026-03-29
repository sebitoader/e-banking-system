package org.poo.commands;

/**
 * Clasa  creeaza comenzi pe baza unui nume dat.
 */
public final class CommandManager {

    // Constructor privat pentru a preveni instantierea clasei
    private CommandManager() {
    }

    /**
     * Returneaza comanda corespunzatoare unui nume dat.
     *
     * @param commandName Numele comenzii.
     * @return Obiect Command corespunzator sau null daca nu exista.
     */
    public static Command getCommand(final String commandName) {
        // Returneaza comanda folosind un switch
        return switch (commandName) {
            case "addFunds" -> new AddFundsCommand();
            case "createCard" -> new CreateCardCommand();
            case "payOnline" -> new PayOnlineCommand();
            case "sendMoney" -> new SendMoneyCommand();
            case "printUsers" -> new PrintUsersCommand();
            case "report" -> new ReportCommand();
            case "addInterest" -> new AddInterestRateCommand();
            case "spendingsReport" -> new SpendingsReportCommand();
            case "splitPayment" -> new SplitPaymentCommand();
            case "setAlias" -> new SetAliasCommand();
            case "changeInterestRate" -> new ChangeInterestRateCommand();
            case "setMinimumBalance" -> new SetMinimumBalanceCommand();
            case "checkCardStatus" -> new CheckCardStatusCommand();
            case "printTransactions" -> new PrintTransactionCommand();
            case "deleteCard" -> new DeleteCardCommand();
            case "createOneTimeCard" -> new CreateOneTimeCardCommand();
            case "deleteAccount" -> new DeleteAccountCommand();
            case "addAccount" -> new AddAccountCommand();
            default -> null; // Returneaza null daca nu exista comanda
        };
    }
}

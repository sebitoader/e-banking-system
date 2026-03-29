package org.poo.main;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.checker.Checker;
import org.poo.checker.CheckerConstants;
import org.poo.commands.Command;
import org.poo.commands.CommandManager;
import org.poo.data.User;
import org.poo.fileio.ExchangeInput;
import org.poo.fileio.ObjectInput;
import org.poo.fileio.CommandInput;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;
import org.poo.data.DataManager;
import org.poo.fileio.UserInput;
import org.poo.utils.Utils;


public final class Main {
 
    private Main() {
    }

    public static void main(final String[] args) throws IOException {
        File directory = new File(CheckerConstants.TESTS_PATH);
        Path path = Paths.get(CheckerConstants.RESULT_PATH);

        if (Files.exists(path)) {
            File resultFile = new File(String.valueOf(path));
            for (File file : Objects.requireNonNull(resultFile.listFiles())) {
                file.delete();
            }
            resultFile.delete();
        }
        Files.createDirectories(path);

        var sortedFiles = Arrays.stream(Objects.requireNonNull(directory.listFiles())).
                sorted(Comparator.comparingInt(Main::fileConsumer))
                .toList();

        for (File file : sortedFiles) {
            String filepath = CheckerConstants.OUT_PATH + file.getName();
            File out = new File(filepath);
            boolean isCreated = out.createNewFile();
            if (isCreated) {
                action(file.getName(), filepath);
            }
        }

        Checker.calculateScore();
    }

    /**
     * @param filePath1 for input file
     * @param filePath2 for output file
     * @throws IOException in case of exceptions to reading / writing
     */
    public static void action(final String filePath1,
                              final String filePath2) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        File file = new File(CheckerConstants.TESTS_PATH + filePath1);
        ObjectInput inputData = objectMapper.readValue(file, ObjectInput.class);

        ArrayNode output = objectMapper.createArrayNode();

        DataManager dataManager = DataManager.getInstance();
        dataManager.resetData();

        UserInput[] userInputs = inputData.getUsers();
        for (UserInput userInput : userInputs) {
            User user = new User(userInput.getFirstName(), userInput.getLastName(),
                    userInput.getEmail());
            dataManager.addUser(user);
        }

        ExchangeInput[] exchangeInputs = inputData.getExchangeRates();
        for (ExchangeInput exchangeInput : exchangeInputs) {
            dataManager.addExchangeRate(exchangeInput.getFrom(), exchangeInput.getTo(),
                    exchangeInput.getRate());
        }
        dataManager.addExchangeRates(dataManager.getAllExchangeRates());

        for (CommandInput commandInput : inputData.getCommands()) {
            Command command = CommandManager.getCommand(commandInput.getCommand());
            if (command != null) {
                command.execute(commandInput, dataManager, output);
            } else {
                System.out.println("Comanda necunoscuta: " + commandInput.getCommand());
            }
        }
        Utils.resetRandom();
        ObjectWriter objectWriter = objectMapper.writerWithDefaultPrettyPrinter();
        objectWriter.writeValue(new File(filePath2), output);
    }

    /**
     * Method used for extracting the test number from the file name.
     *
     * @param file the input file
     * @return the extracted numbers
     */
    public static int fileConsumer(final File file) {
        String fileName = file.getName()
                .replaceAll(CheckerConstants.DIGIT_REGEX, CheckerConstants.EMPTY_STR);
        return Integer.parseInt(fileName.substring(0, 2));
    }
}

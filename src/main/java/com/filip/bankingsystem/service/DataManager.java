package com.filip.bankingsystem.service;
import com.filip.bankingsystem.model.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.io.InputStream;
import java.io.FileOutputStream;

/**
 * Handles saving and loading bank accounts from a JSON file.
 */
public class DataManager {

    private static final String FILE_PATH = "accounts.json";
    private static final String RESOURCE_FILE = "accounts.json";
    private static final String DATA_DIRECTORY = "data";
    private static final String DATA_FILE = "data/accounts.json";
    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    /**
     * Saves a bank account to the JSON file.
     *
     * @param account account to save
     */
    public DataManager() {
        initializeDataFile();
    }
    
    private void initializeDataFile() {

        try {
            File dataDir = new File(DATA_DIRECTORY);

            if (!dataDir.exists()) {
                dataDir.mkdirs();
            }

            File dataFile = new File(DATA_FILE);

            if (!dataFile.exists()) {

                try (InputStream input = getClass()
                        .getClassLoader()
                        .getResourceAsStream(RESOURCE_FILE);

                     FileOutputStream output = new FileOutputStream(dataFile)) {

                    if (input != null) {
                        input.transferTo(output);
                    } else {
                        output.write("[]".getBytes());
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Error while initializing data file: "
                    + e.getMessage());
        }
    }
    public void saveAccounts(List<BankAccount> accounts) {

        if (accounts == null) {
            return;
        }

        JsonArray jsonArray = new JsonArray();

        for (BankAccount account : accounts) {
            JsonObject jsonObject = gson.toJsonTree(account).getAsJsonObject();
            jsonObject.addProperty("accountType", determineAccountType(account));
            jsonArray.add(jsonObject);
        }

        try (FileWriter writer = new FileWriter(DATA_FILE)) {
            gson.toJson(jsonArray, writer);
            System.out.println("Accounts successfully saved to " + DATA_FILE);
        } catch (IOException e) {
            System.out.println("Error while saving accounts: " + e.getMessage());
        }
    }

    /**
     * Loads a bank account from the JSON file.
     *
     * @return loaded account or null if file is missing or invalid
     */
    public List<BankAccount> loadAccounts() {

        File file = new File(DATA_FILE);

        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }

        List<BankAccount> accounts = new ArrayList<>();

        try (FileReader reader = new FileReader(DATA_FILE)) {

            JsonElement root = JsonParser.parseReader(reader);

            if (!root.isJsonArray()) {
                return accounts;
            }

            JsonArray jsonArray = root.getAsJsonArray();

            for (JsonElement element : jsonArray) {
                JsonObject jsonObject = element.getAsJsonObject();

                if (!jsonObject.has("accountType")) {
                    continue;
                }

                String type = jsonObject.get("accountType").getAsString();

                BankAccount account = switch (type) {
                    case "CHECKING" ->
                            gson.fromJson(jsonObject, CheckingAccount.class);

                    case "SAVINGS" ->
                            gson.fromJson(jsonObject, SavingsAccount.class);

                    case "FOREIGN_CURRENCY" ->
                            gson.fromJson(jsonObject, ForeignCurrencyAccount.class);

                    case "FOREIGN_CURRENCY_SAVINGS" ->
                            gson.fromJson(jsonObject, ForeignCurrencySavingsAccount.class);

                    default -> null;
                };

                if (account != null) {
                    accounts.add(account);
                }
            }

        } catch (Exception e) {
            System.out.println("Invalid or corrupted accounts.json file.");
        }

        return accounts;
    }
    public void addAccount(BankAccount account) {
        List<BankAccount> accounts = loadAccounts();
        accounts.add(account);
        saveAccounts(accounts);
    }
    public BankAccount findByAccountNumber(String accountNumber) {

        return loadAccounts().stream()
                .filter(account -> account.getAccountNumber().equals(accountNumber))
                .findFirst()
                .orElse(null);
    }       
    public void updateAccount(BankAccount updatedAccount) {

        List<BankAccount> accounts = loadAccounts();

        for (int i = 0; i < accounts.size(); i++) {
            if (accounts.get(i).getAccountNumber().equals(updatedAccount.getAccountNumber())) {
                accounts.set(i, updatedAccount);
                saveAccounts(accounts);
                return;
            }
        }
    }    


    /**
     * Determines the account type for serialization.
     *
     * @param account bank account
     * @return account type identifier
     */
    private String determineAccountType(BankAccount account) {

        if (account instanceof ForeignCurrencySavingsAccount) {
            return "FOREIGN_CURRENCY_SAVINGS";
        }

        if (account instanceof ForeignCurrencyAccount) {
            return "FOREIGN_CURRENCY";
        }

        if (account instanceof SavingsAccount) {
            return "SAVINGS";
        }

        if (account instanceof CheckingAccount) {
            return "CHECKING";
        }

        throw new IllegalArgumentException("Unsupported account type: "
                + account.getClass().getSimpleName());
    }
}
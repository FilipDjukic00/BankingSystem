/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.filip.bankingsystem.service;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.filip.bankingsystem.model.TransactionRecord;
import java.time.LocalDateTime;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author UserUser
 */
public class TransactionHistoryService {
    private static final String FILE_PATH = "transactions.json";
    private final Gson gson = new GsonBuilder()
        .registerTypeAdapter(LocalDateTime.class,
                (com.google.gson.JsonSerializer<LocalDateTime>)
                        (src, typeOfSrc, context) ->
                                new com.google.gson.JsonPrimitive(src.toString()))
        .registerTypeAdapter(LocalDateTime.class,
                (com.google.gson.JsonDeserializer<LocalDateTime>)
                        (json, typeOfT, context) ->
                                LocalDateTime.parse(json.getAsString()))
            .setPrettyPrinting()
            .create();
    
    public void addTransaction(TransactionRecord transaction) {

        List<TransactionRecord> transactions = loadTransactions();

        transactions.add(transaction);

        saveTransactions(transactions);
    }  
    
    public List<TransactionRecord> loadTransactions() {

        File file = new File(FILE_PATH);

        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }

        try (FileReader reader = new FileReader(FILE_PATH)) {

            JsonElement root = JsonParser.parseReader(reader);

            if (!root.isJsonArray()) {
                return new ArrayList<>();
            }

            Type listType = new TypeToken<List<TransactionRecord>>() {}.getType();

            return gson.fromJson(root, listType);

        } catch (Exception e) {
            System.out.println("Unable to load transaction history.");
            return new ArrayList<>();
        }
    }
    
    private void saveTransactions(List<TransactionRecord> transactions) {

        try (FileWriter writer = new FileWriter(FILE_PATH)) {

            gson.toJson(transactions, writer);

        } catch (IOException e) {
            System.out.println("Unable to save transaction history.");
        }
    }
    
    public List<TransactionRecord> getLastTransactions(int count) {

        List<TransactionRecord> transactions = loadTransactions();

        int fromIndex = Math.max(0, transactions.size() - count);

        return transactions.subList(fromIndex, transactions.size());
    }
    
    public List<TransactionRecord> getTransactionsForAccount(String accountNumber) {

        return loadTransactions().stream()
                .filter(transaction ->
                        accountNumber.equals(transaction.getSenderAccount()) || accountNumber.equals(transaction.getReceiverAccount())).toList();
    }
}

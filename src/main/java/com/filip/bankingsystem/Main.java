package com.filip.bankingsystem;

import com.filip.bankingsystem.service.DataManager;
import com.filip.bankingsystem.ui.Client;

public class Main {

    public static void main(String[] args) {

        DataManager dataManager = new DataManager();
        Client client = new Client(dataManager);

        client.start();
    }

}

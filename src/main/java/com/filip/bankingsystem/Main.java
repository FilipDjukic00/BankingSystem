/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package com.filip.bankingsystem;
import com.filip.bankingsystem.service.DataManager;
import com.filip.bankingsystem.ui.Client;
/**
 *
 * @author UserUser
 */
public class Main {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        DataManager dataManager = new DataManager();
        Client client = new Client(dataManager);

        client.start();
    }
    
}

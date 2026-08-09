/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package com.filip.bankingsystem.database;
import java.sql.Connection;
/**
 *
 * @author UserUser
 */
public class DatabaseConnectionTest {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            System.out.println("Database connection successful!");

        } catch (Exception e) {

            System.out.println("Database connection failed.");

            e.printStackTrace();
        }
    }
}

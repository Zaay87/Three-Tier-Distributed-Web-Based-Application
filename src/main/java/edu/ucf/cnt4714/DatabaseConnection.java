/*
Name: Zachary Ayres
Course: CNT 4714 - Fall 2026 - Project Four
Assignment title: A Three-Tier Distributed Web-Based Application
Date: Friday December 4, 2026
*/

package edu.ucf.cnt4714;

import jakarta.servlet.ServletContext;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Establishes JDBC connections using the properties files
 * in the WEB-INF/conf directory
 */
public class DatabaseConnection {

    // Prevents instances of utility class from being created
    private DatabaseConnection() {
    }

    /**
     * Loads properties file and establishes
     * connection to appropriate MySQL database
     */
    public static Connection getConnection(ServletContext context, String propertiesFile) throws SQLException {

        Properties properties = new Properties();

        String filePath = "/WEB-INF/conf/" + propertiesFile;

        // Load database configuration from web application
        try (InputStream input = context.getResourceAsStream(filePath)) {

            if (input == null) {
                throw new SQLException("Properties file not found: " + filePath);
            }

            properties.load(input);

            // Load MySQL JDBC driver
            Class.forName(properties.getProperty("driver"));

            // Establish connection using configured account
            return DriverManager.getConnection(properties.getProperty("url"), properties.getProperty("username"), properties.getProperty("password"));

        } catch (IOException | ClassNotFoundException exception) {

            throw new SQLException("Unable to initialize database connection.", exception);
        }
    }
}
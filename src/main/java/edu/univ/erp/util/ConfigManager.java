package edu.univ.erp.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

//loads settings from config.properties
public class ConfigManager {

    private static ConfigManager instance;
    private Properties properties;

    //sets things up and loads the config file
    private ConfigManager() {
        properties = new Properties();
        loadProperties();
    }
    //gives the one and only ConfigManager
    public static ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }
    //reads the config.properties file
    private void loadProperties() {
        try {
            //try to load from classpath (resources folder)
            InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties");

            if (input == null) {
                System.out.println("ERROR: config.properties not found in resources folder!");
                System.out.println("Please create src/main/resources/config.properties");
                throw new RuntimeException("Configuration file not found");
            }

            properties.load(input);
            input.close();

            System.out.println("✓ Configuration loaded successfully");

        } catch (IOException e) {
            System.out.println("ERROR: Failed to load config.properties");
            throw new RuntimeException("Failed to load configuration", e);
        }
    }

    //gets the auth database link
    public String getAuthDbUrl() {
        return properties.getProperty("auth.db.url", "jdbc:mysql://localhost:3306/univ_auth_db");
    }
    //gets the auth database username
    public String getAuthDbUsername() {
        return properties.getProperty("auth.db.username", "root");
    }
    //gets the auth database password
    public String getAuthDbPassword() {
        return properties.getProperty("auth.db.password", "");
    }

    //gets the ERP database link
    public String getErpDbUrl() {
        return properties.getProperty("erp.db.url", "jdbc:mysql://localhost:3306/univ_erp_db");
    }
    //gets the ERP database username
    public String getErpDbUsername() {
        return properties.getProperty("erp.db.username", "root");
    }
    //gets the ERP database password
    public String getErpDbPassword() {
        return properties.getProperty("erp.db.password", "");
    }
    //password length that is minimum
    public int getPasswordMinLength() {
        return Integer.parseInt(properties.getProperty("password.min.length", "6"));
    }
    //max failed for password
    public int getMaxFailedAttempts() {
        return Integer.parseInt(properties.getProperty("password.max.failed.attempts", "5"));
    }
    //getter for properties
    public String getProperty(String key) {
        return properties.getProperty(key);
    }
    //reads a setting with fallback value
    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    //test database connections
    public void validateConfiguration() {
        System.out.println("\n========== Configuration Validation ==========");
        System.out.println("Auth DB URL: " + getAuthDbUrl());
        System.out.println("Auth DB User: " + getAuthDbUsername());
        System.out.println("ERP DB URL: " + getErpDbUrl());
        System.out.println("ERP DB User: " + getErpDbUsername());
        System.out.println("==============================================\n");
    }
}
// ================================================================
// File: src/main/java/com/inventaris/Main.java
// ================================================================
package com.inventaris;

import com.inventaris.config.DatabaseConfig;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Main Application Class
 * Entry point untuk aplikasi Inventaris Barang
 */
public class Main extends Application {
    
    private static Stage primaryStage;
    
    @Override
    public void start(Stage stage) {
        try {
            primaryStage = stage;
            
            // Test database connection
            System.out.println("=================================");
            System.out.println("  INVENTARIS BARANG SYSTEM");
            System.out.println("=================================");
            
            DatabaseConfig dbConfig = DatabaseConfig.getInstance();
            if (dbConfig.testConnection()) {
                System.out.println("✅ Database connection successful");
            } else {
                System.err.println("❌ Database connection failed!");
                showErrorAndExit("Database connection failed!\nPlease check your database configuration.");
                return;
            }
            
            // Load Login Screen
            showLoginScreen();
            
            // Stage configuration
            primaryStage.setTitle("Inventaris Barang - Login");
            primaryStage.setResizable(false);
            
            // Optional: Set application icon
            try {
                primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/images/icon.png")));
            } catch (Exception e) {
                System.out.println("⚠️  App icon not found, using default");
            }
            
            primaryStage.show();
            
            System.out.println("✅ Application started successfully");
            System.out.println("=================================\n");
            
        } catch (Exception e) {
            System.err.println("❌ Failed to start application");
            e.printStackTrace();
            showErrorAndExit("Failed to start application!\n" + e.getMessage());
        }
    }
    
    /**
     * Show login screen
     */
    public static void showLoginScreen() {
        System.out.println("Main.class file => " + Main.class.getResource("Main.class"));
        System.out.println("TEST 1 => " + Main.class.getResource("/"));
        System.out.println("TEST 2 => " + Main.class.getResource("/fxml/"));
        System.out.println("TEST 3 => " + Main.class.getResource("/fxml/Login.fxml"));

        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/Login.fxml"));
            Parent root = loader.load();
            
            Scene scene = new Scene(root);
            scene.getStylesheets().add(Main.class.getResource("/css/style.css").toExternalForm());
            
            primaryStage.setScene(scene);
            primaryStage.setTitle("Inventaris Barang - Login");
            primaryStage.centerOnScreen();
            
        } catch (Exception e) {
            System.err.println("❌ Error loading Login screen");
            e.printStackTrace();
        }
    }
    
    /**
     * Show dashboard screen
     */
    public static void showDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/Dashboard.fxml"));
            Parent root = loader.load();
            
            Scene scene = new Scene(root, 1200, 700);
            scene.getStylesheets().add(Main.class.getResource("/css/style.css").toExternalForm());
            
            primaryStage.setScene(scene);
            primaryStage.setTitle("Inventaris Barang - Dashboard");
            primaryStage.setResizable(true);
            primaryStage.centerOnScreen();
            
        } catch (Exception e) {
            System.err.println("❌ Error loading Dashboard screen");
            e.printStackTrace();
        }
    }
    
    /**
     * Show any screen with custom size
     */
    public static void showScreen(String fxmlFile, String title, double width, double height) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/" + fxmlFile));
            Parent root = loader.load();
            
            Scene scene = new Scene(root, width, height);
            scene.getStylesheets().add(Main.class.getResource("/css/style.css").toExternalForm());
            
            primaryStage.setScene(scene);
            primaryStage.setTitle("Inventaris Barang - " + title);
            primaryStage.centerOnScreen();
            
        } catch (Exception e) {
            System.err.println("❌ Error loading screen: " + fxmlFile);
            e.printStackTrace();
        }
    }
    
    /**
     * Get primary stage
     */
    public static Stage getPrimaryStage() {
        return primaryStage;
    }
    
    /**
     * Show error alert and exit
     */
    private void showErrorAndExit(String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
            javafx.scene.control.Alert.AlertType.ERROR
        );
        alert.setTitle("Error");
        alert.setHeaderText("Application Error");
        alert.setContentText(message);
        alert.showAndWait();
        System.exit(1);
    }
    
    @Override
    public void stop() {
        System.out.println("\n=================================");
        System.out.println("  APPLICATION SHUTTING DOWN");
        System.out.println("=================================");
        System.out.println("👋 Goodbye!");
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
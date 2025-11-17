// ================================================================
// File: src/main/java/com/inventaris/controller/DashboardController.java
// ================================================================
package com.inventaris.controller;

import com.inventaris.Main;
import com.inventaris.dao.BarangDAO;
import com.inventaris.dao.BorrowDAO;
import com.inventaris.model.Barang;
import com.inventaris.model.Borrow;
import com.inventaris.model.User;
import com.inventaris.util.AlertUtil;
import com.inventaris.util.LogActivityUtil;
import com.inventaris.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * DashboardController - Main dashboard controller
 */
public class DashboardController implements Initializable {
    
    @FXML private BorderPane mainPane;
    @FXML private Label welcomeLabel;
    @FXML private Label roleLabel;
    @FXML private Label totalBarangLabel;
    @FXML private Label tersediaLabel;
    @FXML private Label dipinjamLabel;
    @FXML private Label overdueLabel;
    
    @FXML private VBox sidebarMenu;
    @FXML private Button btnDashboard;
    @FXML private Button btnBarang;
    @FXML private Button btnPeminjaman;
    @FXML private Button btnLaporan;
    @FXML private Button btnUser;
    @FXML private Button btnLogout;
    
    @FXML private TableView<Borrow> recentBorrowTable;
    @FXML private TableColumn<Borrow, String> colPeminjam;
    @FXML private TableColumn<Borrow, String> colBarang;
    @FXML private TableColumn<Borrow, String> colTglPinjam;
    @FXML private TableColumn<Borrow, String> colDeadline;
    @FXML private TableColumn<Borrow, String> colStatus;
    
    private final SessionManager sessionManager = SessionManager.getInstance();
    private final BarangDAO barangDAO = new BarangDAO();
    private final BorrowDAO borrowDAO = new BorrowDAO();
    private Parent dashboardRoot; 

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        User currentUser = sessionManager.getCurrentUser();
        
        if (currentUser == null) {
            AlertUtil.showError("Error", "Session tidak valid!");
            handleLogout();
            return;
        }
        
        // Set welcome message
        if (welcomeLabel != null) {
            welcomeLabel.setText("Selamat Datang, " + currentUser.getNama());
        }
        if (roleLabel != null) {
            roleLabel.setText(getRoleDisplayName(currentUser.getRole()));
        }
        
        // Configure menu based on role
        configureMenuByRole(currentUser.getRole());
        
        // Load dashboard data
        loadDashboardStatistics();
        loadRecentBorrows();
        
        // Set active menu
        setActiveMenu(btnDashboard);
        
        if (mainPane != null) {
        dashboardRoot = (Parent) mainPane.getCenter();
        }
        
        
        System.out.println("✅ Dashboard initialized for: " + currentUser.getUsername());
    }
    
    /**
     * Configure menu visibility based on role
     */
    private void configureMenuByRole(String role) {
        switch (role) {
            case "admin":
                // Admin can access everything
                btnBarang.setVisible(true);
                btnPeminjaman.setVisible(true);
                btnLaporan.setVisible(true);
                btnUser.setVisible(true);
                break;
                
            case "peminjam":
                // Peminjam can only access their own borrowing
                btnBarang.setVisible(true);
                btnPeminjaman.setVisible(true);
                btnLaporan.setVisible(true);
                btnUser.setVisible(false);
                break;
                
            case "instansi":
                // Instansi similar to peminjam
                btnBarang.setVisible(true);
                btnPeminjaman.setVisible(true);
                btnLaporan.setVisible(true);
                btnUser.setVisible(false);
                break;
                
            default:
                btnBarang.setVisible(false);
                btnPeminjaman.setVisible(false);
                btnLaporan.setVisible(false);
                btnUser.setVisible(false);
        }
    }
    
    /**
     * Load dashboard statistics
     */
    private void loadDashboardStatistics() {
        try {
            List<Barang> allBarang = barangDAO.getAll();
            
            int total = allBarang.size();
            int tersedia = (int) allBarang.stream()
                .filter(b -> b.getJumlahTersedia() > 0 && "tersedia".equals(b.getStatus()))
                .count();
            
            List<Borrow> activeBorrows = borrowDAO.getActiveBorrows();
            int dipinjam = activeBorrows.size();
            
            List<Borrow> overdueBorrows = borrowDAO.getOverdueBorrows();
            int overdue = overdueBorrows.size();
            
            // Update labels
            if (totalBarangLabel != null) totalBarangLabel.setText(String.valueOf(total));
            if (tersediaLabel != null) tersediaLabel.setText(String.valueOf(tersedia));
            if (dipinjamLabel != null) dipinjamLabel.setText(String.valueOf(dipinjam));
            if (overdueLabel != null) overdueLabel.setText(String.valueOf(overdue));
            
        } catch (Exception e) {
            System.err.println("Error loading statistics: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Load recent borrows
     */
    private void loadRecentBorrows() {
        try {
            List<Borrow> borrows;
            
            if (sessionManager.isAdmin()) {
                borrows = borrowDAO.getActiveBorrows();
            } else {
                Integer peminjamId = sessionManager.getCurrentRoleId();
                if (peminjamId != null) {
                    borrows = borrowDAO.getByPeminjamId(peminjamId);
                } else {
                    borrows = FXCollections.observableArrayList();
                }
            }
            
            // Limit to 10 recent items
            if (borrows.size() > 10) {
                borrows = borrows.subList(0, 10);
            }
            
            ObservableList<Borrow> observableList = FXCollections.observableArrayList(borrows);
            
            if (recentBorrowTable != null) {
                recentBorrowTable.setItems(observableList);
                
                // Configure columns
                colPeminjam.setCellValueFactory(cellData -> 
                    new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNamaPeminjam()));
                colBarang.setCellValueFactory(cellData -> 
                    new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNamaBarang()));
                colTglPinjam.setCellValueFactory(cellData -> 
                    new javafx.beans.property.SimpleStringProperty(cellData.getValue().getTglPinjam().toString()));
                colDeadline.setCellValueFactory(cellData -> 
                    new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDlKembali().toString()));
                colStatus.setCellValueFactory(cellData -> 
                    new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatusBarang()));
            }
            
        } catch (Exception e) {
            System.err.println("Error loading recent borrows: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Handle menu navigation
     */
    @FXML
    private void handleDashboard() {
        setActiveMenu(btnDashboard);
        
        if (dashboardRoot != null) {
        mainPane.setCenter(dashboardRoot);
    }
        loadDashboardStatistics();
        loadRecentBorrows();
    }
    
    @FXML
    private void handleBarang() {
        setActiveMenu(btnBarang);
        loadScreen("Barang.fxml");
    }
    
    @FXML
    private void handlePeminjaman() {
        setActiveMenu(btnPeminjaman);
        loadScreen("Peminjaman.fxml");
    }
    
    @FXML
    private void handleLaporan() {
        setActiveMenu(btnLaporan);
        loadScreen("Laporan.fxml");
    }
    
    @FXML
    private void handleUser() {
        setActiveMenu(btnUser);
        loadScreen("User.fxml");
    }
    
    @FXML
    private void handleLogout() {
        if (AlertUtil.showLogoutConfirmation()) {
            User currentUser = sessionManager.getCurrentUser();
            if (currentUser != null) {
                LogActivityUtil.logLogout(currentUser.getUsername(), currentUser.getRole());
            }
            
            sessionManager.logout();
            Main.showLoginScreen();
        }
    }
    
    /**
     * Load screen into content area
     */
    private void loadScreen(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/" + fxmlFile));
            Parent screen = loader.load();
            
            if (mainPane != null) {
                mainPane.setCenter(screen);
            }
            
        } catch (Exception e) {
            System.err.println("Error loading screen: " + fxmlFile);
            e.printStackTrace();
            AlertUtil.showError("Error", "Gagal memuat halaman: " + fxmlFile);
        }
    }
    
    /**
     * Set active menu button
     */
    private void setActiveMenu(Button activeButton) {
        // Remove active class from all buttons
        btnDashboard.getStyleClass().remove("menu-button-active");
        btnBarang.getStyleClass().remove("menu-button-active");
        btnPeminjaman.getStyleClass().remove("menu-button-active");
        btnLaporan.getStyleClass().remove("menu-button-active");
        if (btnUser != null) btnUser.getStyleClass().remove("menu-button-active");
        
        // Add active class to current button
        if (!activeButton.getStyleClass().contains("menu-button-active")) {
            activeButton.getStyleClass().add("menu-button-active");
        }
    }
    
    /**
     * Get role display name
     */
    private String getRoleDisplayName(String role) {
        switch (role) {
            case "admin": return "Administrator";
            case "peminjam": return "Peminjam";
            case "instansi": return "Instansi";
            default: return role;
        }
    }
}
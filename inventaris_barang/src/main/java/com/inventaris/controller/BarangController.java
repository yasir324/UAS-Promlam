// ================================================================
// File: src/main/java/com/inventaris/controller/BarangController.java
// ================================================================
package com.inventaris.controller;

import com.inventaris.dao.BarangDAO;
import com.inventaris.model.Barang;
import com.inventaris.util.AlertUtil;
import com.inventaris.util.LogActivityUtil;
import com.inventaris.util.SessionManager;
import com.inventaris.util.ValidationUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * BarangController - Manage CRUD operations for Barang
 */
public class BarangController implements Initializable {
    
    // Form Fields
    @FXML private TextField kodeBarangField;
    @FXML private TextField namaBarangField;
    @FXML private TextField lokasiField;
    @FXML private TextField jumlahTotalField;
    @FXML private TextField jumlahTersediaField;
    @FXML private TextArea deskripsiArea;
    @FXML private ComboBox<String> kondisiCombo;
    @FXML private ComboBox<String> statusCombo;
    
    // Table
    @FXML private TableView<Barang> barangTable;
    @FXML private TableColumn<Barang, String> colKode;
    @FXML private TableColumn<Barang, String> colNama;
    @FXML private TableColumn<Barang, String> colLokasi;
    @FXML private TableColumn<Barang, Integer> colTotal;
    @FXML private TableColumn<Barang, Integer> colTersedia;
    @FXML private TableColumn<Barang, String> colKondisi;
    @FXML private TableColumn<Barang, String> colStatus;
    
    // Buttons
    @FXML private Button btnSave;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;
    @FXML private Button btnClear;
    @FXML private TextField searchField;
    
    private final BarangDAO barangDAO = new BarangDAO();
    private final SessionManager sessionManager = SessionManager.getInstance();
    private Barang selectedBarang;
    private boolean isEditMode = false;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize ComboBoxes
        kondisiCombo.setItems(FXCollections.observableArrayList(
            "baik", "rusak ringan", "rusak berat"
        ));
        kondisiCombo.setValue("baik");
        
        statusCombo.setItems(FXCollections.observableArrayList(
            "tersedia", "dipinjam", "rusak", "hilang"
        ));
        statusCombo.setValue("tersedia");
        
        // Configure table columns
        colKode.setCellValueFactory(new PropertyValueFactory<>("kodeBarang"));
        colNama.setCellValueFactory(new PropertyValueFactory<>("namaBarang"));
        colLokasi.setCellValueFactory(new PropertyValueFactory<>("lokasiBarang"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("jumlahTotal"));
        colTersedia.setCellValueFactory(new PropertyValueFactory<>("jumlahTersedia"));
        colKondisi.setCellValueFactory(new PropertyValueFactory<>("kondisiBarang"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        // Table selection listener
        barangTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    selectedBarang = newSelection;
                    populateForm(newSelection);
                    setEditMode(true);
                }
            }
        );
        
        // Load data
        loadBarangData();
        
        // Set initial button states
        setEditMode(false);
        
        // Check if admin
        if (!sessionManager.isAdmin()) {
            disableEditingForNonAdmin();
        }
        
        System.out.println("✅ Barang Controller initialized");
    }
    
    /**
     * Load all barang data
     */
    private void loadBarangData() {
        try {
            List<Barang> barangList = barangDAO.getAll();
            ObservableList<Barang> observableList = FXCollections.observableArrayList(barangList);
            barangTable.setItems(observableList);
        } catch (Exception e) {
            AlertUtil.showError("Error", "Gagal memuat data barang!");
            e.printStackTrace();
        }
    }
    
    /**
     * Populate form with selected barang
     */
    private void populateForm(Barang barang) {
        kodeBarangField.setText(barang.getKodeBarang());
        namaBarangField.setText(barang.getNamaBarang());
        lokasiField.setText(barang.getLokasiBarang());
        jumlahTotalField.setText(String.valueOf(barang.getJumlahTotal()));
        jumlahTersediaField.setText(String.valueOf(barang.getJumlahTersedia()));
        deskripsiArea.setText(barang.getDeskripsi());
        kondisiCombo.setValue(barang.getKondisiBarang());
        statusCombo.setValue(barang.getStatus());
    }
    
    /**
     * Handle save button - Create new barang
     */
    @FXML
    private void handleSave() {
        if (!validateInput()) {
            return;
        }
        
        try {
            Barang barang = new Barang();
            barang.setKodeBarang(kodeBarangField.getText().trim().toUpperCase());
            barang.setNamaBarang(namaBarangField.getText().trim());
            barang.setLokasiBarang(lokasiField.getText().trim());
            barang.setJumlahTotal(Integer.parseInt(jumlahTotalField.getText()));
            barang.setJumlahTersedia(Integer.parseInt(jumlahTersediaField.getText()));
            barang.setDeskripsi(deskripsiArea.getText().trim());
            barang.setKondisiBarang(kondisiCombo.getValue());
            barang.setStatus(statusCombo.getValue());
            
            if (barangDAO.create(barang)) {
                AlertUtil.showSuccess("Berhasil", "Barang berhasil ditambahkan!");
                
                // Log activity
                LogActivityUtil.logCreate(
                    sessionManager.getCurrentUsername(),
                    sessionManager.getCurrentRole(),
                    "barang",
                    barang.getKodeBarang() + " - " + barang.getNamaBarang()
                );
                
                clearForm();
                loadBarangData();
            } else {
                AlertUtil.showError("Gagal", "Gagal menambahkan barang!");
            }
            
        } catch (Exception e) {
            AlertUtil.showError("Error", "Terjadi kesalahan: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Handle update button - Update existing barang
     */
    @FXML
    private void handleUpdate() {
        if (selectedBarang == null) {
            AlertUtil.showWarning("Peringatan", "Pilih barang yang akan diupdate!");
            return;
        }
        
        if (!validateInput()) {
            return;
        }
        
        if (!AlertUtil.showConfirmation("Konfirmasi", "Update data barang ini?")) {
            return;
        }
        
        try {
            selectedBarang.setNamaBarang(namaBarangField.getText().trim());
            selectedBarang.setLokasiBarang(lokasiField.getText().trim());
            selectedBarang.setJumlahTotal(Integer.parseInt(jumlahTotalField.getText()));
            selectedBarang.setJumlahTersedia(Integer.parseInt(jumlahTersediaField.getText()));
            selectedBarang.setDeskripsi(deskripsiArea.getText().trim());
            selectedBarang.setKondisiBarang(kondisiCombo.getValue());
            selectedBarang.setStatus(statusCombo.getValue());
            
            if (barangDAO.update(selectedBarang)) {
                AlertUtil.showSuccess("Berhasil", "Barang berhasil diupdate!");
                
                // Log activity
                LogActivityUtil.logUpdate(
                    sessionManager.getCurrentUsername(),
                    sessionManager.getCurrentRole(),
                    "barang",
                    selectedBarang.getKodeBarang() + " - " + selectedBarang.getNamaBarang()
                );
                
                clearForm();
                loadBarangData();
                setEditMode(false);
            } else {
                AlertUtil.showError("Gagal", "Gagal mengupdate barang!");
            }
            
        } catch (Exception e) {
            AlertUtil.showError("Error", "Terjadi kesalahan: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Handle delete button
     */
    @FXML
    private void handleDelete() {
        if (selectedBarang == null) {
            AlertUtil.showWarning("Peringatan", "Pilih barang yang akan dihapus!");
            return;
        }
        
        if (!AlertUtil.showDeleteConfirmation(selectedBarang.getNamaBarang())) {
            return;
        }
        
        try {
            if (barangDAO.delete(selectedBarang.getKodeBarang())) {
                AlertUtil.showSuccess("Berhasil", "Barang berhasil dihapus!");
                
                // Log activity
                LogActivityUtil.logDelete(
                    sessionManager.getCurrentUsername(),
                    sessionManager.getCurrentRole(),
                    "barang",
                    selectedBarang.getKodeBarang() + " - " + selectedBarang.getNamaBarang()
                );
                
                clearForm();
                loadBarangData();
                setEditMode(false);
            } else {
                AlertUtil.showError("Gagal", "Gagal menghapus barang!");
            }
            
        } catch (Exception e) {
            AlertUtil.showError("Error", "Terjadi kesalahan: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Handle search
     */
    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().trim();
        
        if (keyword.isEmpty()) {
            loadBarangData();
            return;
        }
        
        try {
            List<Barang> results = barangDAO.search(keyword);
            ObservableList<Barang> observableList = FXCollections.observableArrayList(results);
            barangTable.setItems(observableList);
        } catch (Exception e) {
            AlertUtil.showError("Error", "Gagal melakukan pencarian!");
            e.printStackTrace();
        }
    }
    
    /**
     * Clear form
     */
    @FXML
    private void handleClear() {
        clearForm();
        setEditMode(false);
        barangTable.getSelectionModel().clearSelection();
    }
    
    /**
     * Clear all form fields
     */
    private void clearForm() {
        kodeBarangField.clear();
        namaBarangField.clear();
        lokasiField.clear();
        jumlahTotalField.clear();
        jumlahTersediaField.clear();
        deskripsiArea.clear();
        kondisiCombo.setValue("baik");
        statusCombo.setValue("tersedia");
        selectedBarang = null;
    }
    
    /**
     * Validate input
     */
    private boolean validateInput() {
        if (ValidationUtil.isEmpty(kodeBarangField.getText())) {
            AlertUtil.showWarning("Validasi", "Kode barang tidak boleh kosong!");
            kodeBarangField.requestFocus();
            return false;
        }
        
        if (!ValidationUtil.isValidKodeBarang(kodeBarangField.getText())) {
            AlertUtil.showWarning("Validasi", "Format kode barang tidak valid! (A-Z, 0-9, -)");
            kodeBarangField.requestFocus();
            return false;
        }
        
        if (ValidationUtil.isEmpty(namaBarangField.getText())) {
            AlertUtil.showWarning("Validasi", "Nama barang tidak boleh kosong!");
            namaBarangField.requestFocus();
            return false;
        }
        
        if (!ValidationUtil.isNonNegativeNumber(jumlahTotalField.getText())) {
            AlertUtil.showWarning("Validasi", "Jumlah total harus berupa angka positif!");
            jumlahTotalField.requestFocus();
            return false;
        }
        
        if (!ValidationUtil.isNonNegativeNumber(jumlahTersediaField.getText())) {
            AlertUtil.showWarning("Validasi", "Jumlah tersedia harus berupa angka positif!");
            jumlahTersediaField.requestFocus();
            return false;
        }
        
        int total = Integer.parseInt(jumlahTotalField.getText());
        int tersedia = Integer.parseInt(jumlahTersediaField.getText());
        
        if (tersedia > total) {
            AlertUtil.showWarning("Validasi", "Jumlah tersedia tidak boleh lebih dari jumlah total!");
            jumlahTersediaField.requestFocus();
            return false;
        }
        
        return true;
    }
    
    /**
     * Set edit mode
     */
    private void setEditMode(boolean editMode) {
        isEditMode = editMode;
        kodeBarangField.setDisable(editMode);
        btnSave.setDisable(editMode);
        btnUpdate.setDisable(!editMode);
        btnDelete.setDisable(!editMode);
    }
    
    /**
     * Disable editing for non-admin
     */
    private void disableEditingForNonAdmin() {
        btnSave.setDisable(true);
        btnUpdate.setDisable(true);
        btnDelete.setDisable(true);
        kodeBarangField.setDisable(true);
        namaBarangField.setDisable(true);
        lokasiField.setDisable(true);
        jumlahTotalField.setDisable(true);
        jumlahTersediaField.setDisable(true);
        deskripsiArea.setDisable(true);
        kondisiCombo.setDisable(true);
        statusCombo.setDisable(true);
    }
}
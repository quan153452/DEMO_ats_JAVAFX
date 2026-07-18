package org.ats.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.ats.dto.DepartmentDto;
import org.ats.entities.Department;
import org.ats.services.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
@Component
public class DepartmentFxController {

    @Autowired
    private DepartmentService departmentService;

    @FXML
    private TextField txtId;
    @FXML
    private TextField txtDepartmentName;
    @FXML
    private TextField txtDescription;

    @FXML
    private TableView<Department> tblDepartments;
    @FXML
    private TableColumn<Department, Long> colId;
    @FXML
    private TableColumn<Department, String> colName;
    @FXML
    private TableColumn<Department, String> colDescription;

    private final ObservableList<Department> departmentList = FXCollections.observableArrayList();


    @FXML
    public void initialize() {

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("departmentName"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        loadData();
    }

    private void loadData() {
        Task<List<Department>> task = new Task<>() {
            @Override
            protected List<Department> call() throws Exception {
                return departmentService.findAll();
            }
        };

        task.setOnSucceeded(event -> {
            List<Department> list = task.getValue();
            departmentList.clear();
            if (list != null) departmentList.addAll(list);
            tblDepartments.setItems(departmentList);
        });

        task.setOnFailed(event -> {
            showAlert(Alert.AlertType.ERROR, "Lỗi",
                    task.getException().getMessage());
        });

        new Thread(task).start();
    }

    @FXML
    private void handleCreate() {
        String name = txtDepartmentName.getText();
        String desc = txtDescription.getText();

        if (name == null || name.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Tên phòng ban không được bỏ trống!");
            return;
        }

        DepartmentDto dto = new DepartmentDto();
        dto.setDepartmentName(name);
        dto.setDescription(desc);

        try {

            departmentService.createDepartment(dto);

            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã thêm phòng ban mới thành công!");

            loadData();

            handleClear();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể thêm phòng ban: " + e.getMessage());
        }
    }

    // --- 3. CẬP NHẬT (UPDATE) ---
    @FXML
    private void handleUpdate() {
        String idStr = txtId.getText();
        String name = txtDepartmentName.getText();
        String desc = txtDescription.getText();

        if (idStr.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng chọn một phòng ban từ danh sách để cập nhật!");
            return;
        }

        if (name == null || name.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Tên phòng ban không được bỏ trống!");
            return;
        }

        try {
            Long id = Long.parseLong(idStr);

            // Build DTO từ UI
            DepartmentDto dto = new DepartmentDto();
            dto.setDepartmentName(name.trim());
            dto.setDescription(desc != null ? desc.trim() : null);

            // Gọi Service (Service lo transaction, DAO, validation business)
            departmentService.updateDepartment(id, dto);

            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã cập nhật phòng ban thành công!");
            loadData();
            handleClear();

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Mã phòng ban không hợp lệ!");
        } catch (RuntimeException e) {
            // Service ném RuntimeException cho các lỗi business
            showAlert(Alert.AlertType.ERROR, "Lỗi", e.getMessage());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể cập nhật: " + e.getMessage());
        }
    }

    // --- 4. XÓA (DELETE) ---
    @FXML
    private void handleDelete() {
        String idStr = txtId.getText();
        if (idStr.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng chọn một phòng ban để xóa!");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION,
                "Bạn có chắc chắn muốn xóa phòng ban này?", ButtonType.YES, ButtonType.NO);
        confirmAlert.setTitle("Xác nhận xóa");
        confirmAlert.setHeaderText(null);
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                try {
                    Long id = Long.parseLong(idStr);

                    // Gọi Service (Service lo check tồn tại, FK constraint, DAO delete)
                    departmentService.deleteDepartment(id);

                    showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã xóa phòng ban thành công!");
                    loadData();
                    handleClear();

                } catch (NumberFormatException e) {
                    showAlert(Alert.AlertType.ERROR, "Lỗi", "Mã phòng ban không hợp lệ!");
                } catch (RuntimeException e) {
                    // Service ném RuntimeException: not found, FK constraint, etc.
                    showAlert(Alert.AlertType.ERROR, "Lỗi", e.getMessage());
                } catch (Exception e) {
                    showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể xóa: " + e.getMessage());
                }
            }
        });
    }

    // Sự kiện Click chọn dòng trên TableView
    @FXML
    private void handleSelectRow() {
        Department selected = tblDepartments.getSelectionModel().getSelectedItem();
        if (selected != null) {
            txtId.setText(String.valueOf(selected.getId()));
            txtDepartmentName.setText(selected.getDepartmentName());
            txtDescription.setText(selected.getDescription());
        }
    }

    // Reset Form nhập về trạng thái trống
    @FXML
    private void handleClear() {
        txtId.clear();
        txtDepartmentName.clear();
        txtDescription.clear();
        tblDepartments.getSelectionModel().clearSelection();
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

}
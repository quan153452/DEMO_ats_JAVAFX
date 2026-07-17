package org.ats.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.ats.dto.SkillResponse;
import org.ats.services.SkillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SkillFxController {

    @FXML private TextField txtSkillId;
    @FXML private TextField txtSkillName;

    @FXML private TableView<SkillResponse> tblSkills;
    @FXML private TableColumn<SkillResponse, Long> colId;
    @FXML private TableColumn<SkillResponse, String> colSkillName;

    @Autowired
    private SkillService skillService;

    private ObservableList<SkillResponse> skillList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Cấu hình map thuộc tính của SkillResponse vào cột TableView
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colSkillName.setCellValueFactory(new PropertyValueFactory<>("skillName"));

        // Sự kiện khi click chọn dòng trên bảng
        tblSkills.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                txtSkillId.setText(String.valueOf(newSelection.getId()));
                txtSkillName.setText(newSelection.getSkillName());
            }
        });

        loadSkills();
    }

    private void loadSkills() {
        skillList.clear();
        try {
            skillList.addAll(skillService.findAll());
            tblSkills.setItems(skillList);
        } catch (Exception e) {
            showErrorAlert("Lỗi tải dữ liệu", "Không thể lấy danh sách kỹ năng từ cơ sở dữ liệu: " + e.getMessage());
        }
    }

    @FXML
    private void handleCreate() {
        String name = txtSkillName.getText().trim();
        if (name.isEmpty()) {
            showWarningAlert("Dữ liệu không hợp lệ", "Vui lòng nhập tên kỹ năng!");
            return;
        }

        try {
            skillService.save(name);
            showSuccessAlert("Thành công", "Đã thêm kỹ năng mới thành công!");
            handleClear();

            // FIX Ở ĐÂY: Thay vì chỉ gọi loadSkills(), ta tải lại toàn bộ để chắc chắn
            loadSkills();

        } catch (Exception e) {
            showErrorAlert("Thêm thất bại", "Có lỗi xảy ra: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        String idStr = txtSkillId.getText();
        String name = txtSkillName.getText().trim();

        if (idStr.isEmpty()) {
            showWarningAlert("Yêu cầu chọn dòng", "Vui lòng chọn kỹ năng cần cập nhật từ danh sách!");
            return;
        }
        if (name.isEmpty()) {
            showWarningAlert("Dữ liệu không hợp lệ", "Tên kỹ năng không được phép để trống!");
            return;
        }

        try {
            Long id = Long.parseLong(idStr);
            skillService.update(id, name);
            showSuccessAlert("Thành công", "Đã cập nhật thông tin kỹ năng!");
            handleClear();

            // FIX Ở ĐÂY: Load lại danh sách sau khi sửa
            loadSkills();

        } catch (Exception e) {
            showErrorAlert("Cập nhật thất bại", "Có lỗi xảy ra: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        String idStr = txtSkillId.getText();
        if (idStr.isEmpty()) {
            showWarningAlert("Yêu cầu chọn dòng", "Vui lòng chọn kỹ năng cần xóa từ danh sách!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Bạn có chắc chắn muốn xóa kỹ năng này?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait();

        if (confirm.getResult() == ButtonType.YES) {
            try {
                Long id = Long.parseLong(idStr);
                skillService.delete(id);
                showSuccessAlert("Thành công", "Đã xóa kỹ năng thành công!");
                handleClear();

                // FIX Ở ĐÂY: Load lại danh sách sau khi xóa
                loadSkills();

            } catch (Exception e) {
                showErrorAlert("Xóa thất bại", "Kỹ năng này có thể đang được liên kết với một Công việc (Job) nên không thể xóa!");
            }
        }
    }

    @FXML
    private void handleClear() {
        txtSkillId.clear();
        txtSkillName.clear();
        tblSkills.getSelectionModel().clearSelection();
    }

    private void showSuccessAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, content, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private void showWarningAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING, content, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private void showErrorAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR, content, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}

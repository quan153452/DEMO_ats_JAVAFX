package org.ats.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.ats.dto.DepartmentDto;
import org.ats.entities.Department;
import org.ats.services.DepartmentService;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DepartmentFxController {

    @Autowired
    private DepartmentService departmentService;

    // Tiêm SessionFactory trực tiếp để tự viết logic Update và Delete chuẩn Hibernate
    @Autowired
    private SessionFactory sessionFactory;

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
    private TableColumn<Department, String> colName; // Đổi tên hiển thị cho khớp fxml của bạn
    @FXML
    private TableColumn<Department, String> colDescription;

    private final ObservableList<Department> departmentList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Ánh xạ các cột trên giao diện TableView với các thuộc tính của Entity Department cô viết
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("departmentName")); // Phải là departmentName
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        loadData();
    }

    // --- 1. ĐỌC DỮ LIỆU (READ) ---
    private void loadData() {
        departmentList.clear();
        try {
            // Tận dụng hàm findAll() có sẵn của cô qua Service
            List<Department> list = departmentService.findAll();
            if (list != null) {
                departmentList.addAll(list);
            }
            tblDepartments.setItems(departmentList);
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi kết nối", "Không thể lấy danh sách phòng ban: " + e.getMessage());
        }
    }

    // --- 2. THÊM MỚI (CREATE) ---
    @FXML
    private void handleCreate() {
        String name = txtDepartmentName.getText();
        String desc = txtDescription.getText();

        if (name == null || name.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Tên phòng ban không được bỏ trống!");
            return;
        }

        // Khởi tạo Dto
        DepartmentDto dto = new DepartmentDto();
        dto.setDepartmentName(name);
        dto.setDescription(desc);

        try {
            // 1. Thực hiện lưu thông qua Service
            departmentService.createDepartment(dto);

            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã thêm phòng ban mới thành công!");

            // 2. Ép Hibernate/Spring hoàn tất việc ghi và tải lại danh sách mới nhất
            loadData();

            // 3. Clear form nhập liệu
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

        Transaction transaction = null;
        // Mở Session thủ công và chạy Transaction như cách cô thực hiện
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            Long id = Long.parseLong(idStr);
            // Tìm thực thể cần sửa đổi trực tiếp từ Database
            Department department = session.get(Department.class, id);

            if (department != null) {
                department.setDepartmentName(name);
                department.setDescription(desc);

                // Thực hiện thao tác merge/update trong Hibernate
                session.merge(department);

                transaction.commit(); // Lưu thay đổi vào DB

                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã cập nhật phòng ban thành công!");
                loadData();
                handleClear();
            } else {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Không tìm thấy phòng ban cần cập nhật!");
            }
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback(); // Hoàn tác nếu có lỗi xảy ra
            }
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

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION, "Bạn có chắc chắn muốn xóa phòng ban này?", ButtonType.YES, ButtonType.NO);
        confirmAlert.setTitle("Xác nhận xóa");
        confirmAlert.setHeaderText(null);
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                Transaction transaction = null;
                // Mở Session và chạy Transaction để đảm bảo dữ liệu xóa sạch khỏi DB
                try (Session session = sessionFactory.openSession()) {
                    transaction = session.beginTransaction();

                    Long id = Long.parseLong(idStr);
                    Department department = session.get(Department.class, id);

                    if (department != null) {
                        session.remove(department); // Thao tác xóa thực thể trong JPA/Hibernate

                        transaction.commit(); // Xác nhận xóa vĩnh viễn trên DB

                        showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã xóa phòng ban thành công!");
                        loadData();
                        handleClear();
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Lỗi", "Không tìm thấy dữ liệu để xóa!");
                    }
                } catch (Exception e) {
                    if (transaction != null) {
                        transaction.rollback();
                    }
                    showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể xóa (có thể phòng ban này đang chứa công việc liên kết): " + e.getMessage());
                }
            }
        });
    }

    // --- CÁC HÀM TRỢ GIÚP GIAO DIỆN ---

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
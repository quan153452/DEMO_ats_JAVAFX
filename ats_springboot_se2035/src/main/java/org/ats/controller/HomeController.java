package org.ats.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class HomeController {

    @FXML
    private StackPane contentArea;
    @FXML
    private BorderPane mainBorderPane;

    // Tiêm Spring Context để load các FXML Controller chứa các Bean @Autowired như Service thành công
    @Autowired
    private ApplicationContext springContext;

    // Hàm load động giao diện con và ném vào vùng contentArea bên phải
    private void setView(String fxmlPath) {
        try {
            // 1. Xóa sạch màn hình cũ đang hiển thị ở vùng bên phải
            contentArea.getChildren().clear();

            // 2. Tạo FXMLLoader mới
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));

            // Cấu hình để Spring quản lý việc tạo Controller
            loader.setControllerFactory(springContext::getBean);

            Parent view = loader.load();

            // 3. Thêm view mới trực tiếp vào StackPane contentArea
            contentArea.getChildren().add(view);

        } catch (Exception e) {
            e.printStackTrace(); // In log lỗi chi tiết ra Console để dễ kiểm soát
            showAlert(Alert.AlertType.ERROR, "Lỗi hệ thống", "Không thể tải giao diện:\n" + e.getMessage());
        }
    }

    @FXML
    private void showDepartmentView() {
        // Gọi file department-view.fxml của bạn
        setView("/view/department-view.fxml");
    }

    @FXML
    private void showJobView() {
        // Load trực tiếp giao diện Job-view vừa tạo
        setView("/view/job-view.fxml");
    }

    @FXML
    private void showSkillView() {
        // ĐÃ CẬP NHẬT: Load trực tiếp giao diện Skill vừa code xong
        setView("/view/skill-view.fxml");
    }

    @FXML
    private void handleLogout() {
        showAlert(Alert.AlertType.CONFIRMATION, "Xác nhận", "Bạn có chắc chắn muốn thoát ứng dụng không?");
        // Note: Bạn có thể đổi sang Alert CONFIRMATION để hỏi trước khi exit, hoặc giữ nguyên kiểu cũ tuỳ ý
        System.exit(0);
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
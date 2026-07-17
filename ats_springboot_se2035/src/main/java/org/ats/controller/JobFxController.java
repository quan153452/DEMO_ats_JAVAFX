package org.ats.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;
import org.ats.dto.JobRequest;
import org.ats.entities.Department;
import org.ats.entities.Job;
import org.ats.services.DepartmentService;
import org.ats.services.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

@Component
public class JobFxController implements Initializable {

    @FXML private TextField txtId, txtTitle, txtLocation, txtMinSalary, txtMaxSalary;
    @FXML private DatePicker dpDeadline;
    @FXML private ComboBox<Department> cbDepartment;
    @FXML private TextArea txtDescription;
    @FXML private TextField txtSearch;

    @FXML private TableView<Job> tblJobs;
    @FXML private TableColumn<Job, Long> colId;
    @FXML private TableColumn<Job, String> colTitle, colLocation, colMinSalary, colMaxSalary, colDeadline, colDepartment;

    @Autowired private JobService jobService;
    @Autowired private DepartmentService departmentService;

    private final ObservableList<Job> jobList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initTable();
        loadDepartments();
        loadJobs();
        initSearch();

        // Lắng nghe sự kiện click chọn dòng trên bảng TableView
        tblJobs.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                fillForm(newSelection);
            }
        });
    }

    private void initTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colLocation.setCellValueFactory(new PropertyValueFactory<>("location"));

        // Định dạng hiển thị tiền lương
        colMinSalary.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getMinSalary() != null ? String.format("%,.0f VNĐ", cellData.getValue().getMinSalary()) : ""));
        colMaxSalary.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getMaxSalary() != null ? String.format("%,.0f VNĐ", cellData.getValue().getMaxSalary()) : ""));

        // Định dạng hiển thị ngày hạn nộp
        colDeadline.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDeadline() != null ? cellData.getValue().getDeadline().toLocalDate().toString() : ""));

        // Định dạng hiển thị Tên phòng ban từ object Department quan hệ ngoại khóa
        // Thay thế đoạn cấu hình colDepartment cũ bằng đoạn này:
        colDepartment.setCellValueFactory(cellData -> {
            try {
                Department dept = cellData.getValue().getDepartment();
                if (dept != null) {
                    // Gọi một hàm bất kỳ để kiểm tra xem proxy đã được khởi tạo chưa
                    return new SimpleStringProperty(dept.getDepartmentName());
                }
            } catch (Exception e) {
                // Nếu bị LazyInitializationException, chương trình sẽ không bị sập mà hiển thị "N/A" hoặc ID tạm thời
                return new SimpleStringProperty("Chưa tải (Lazy)");
            }
            return new SimpleStringProperty("Không xác định");
        });

        tblJobs.setItems(jobList);
    }

    private void loadDepartments() {
        List<Department> departments = departmentService.findAll();
        cbDepartment.setItems(FXCollections.observableArrayList(departments));

        // Định dạng cho ComboBox chỉ hiển thị Tên phòng ban thay vì hiển thị dạng Object.toString()
        cbDepartment.setConverter(new StringConverter<Department>() {
            @Override
            public String toString(Department dept) {
                return dept != null ? dept.getDepartmentName() : "";
            }

            @Override
            public Department fromString(String string) {
                return null;
            }
        });
    }

    private void loadJobs() {
        jobList.clear();
        List<Job> jobs = jobService.getAll(null);
        jobList.addAll(jobs);
    }

    private void fillForm(Job job) {
        txtId.setText(String.valueOf(job.getId()));
        txtTitle.setText(job.getTitle());
        txtLocation.setText(job.getLocation());
        txtMinSalary.setText(job.getMinSalary() != null ? String.valueOf(job.getMinSalary().longValue()) : "");
        txtMaxSalary.setText(job.getMaxSalary() != null ? String.valueOf(job.getMaxSalary().longValue()) : "");
        txtDescription.setText(job.getDescription());
        if (job.getDeadline() != null) {
            dpDeadline.setValue(job.getDeadline().toLocalDate());
        } else {
            dpDeadline.setValue(null);
        }

        // Match và chọn đúng phòng ban tương ứng trong ComboBox
        if (job.getDepartment() != null) {
            for (Department d : cbDepartment.getItems()) {
                if (d.getId().equals(job.getDepartment().getId())) {
                    cbDepartment.getSelectionModel().select(d);
                    break;
                }
            }
        } else {
            cbDepartment.getSelectionModel().clearSelection();
        }
    }

    @FXML
    private void handleCreate() {
        try {
            JobRequest request = buildJobRequest();
            if (request == null) return;

            jobService.createJob(request);
            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Tạo tin tuyển dụng mới thành công!");
            loadJobs();
            handleClear();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi hệ thống", "Không thể thêm mới: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        if (txtId.getText().equals("Tự động tăng")) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng chọn một công việc từ danh sách để sửa!");
            return;
        }
        try {
            JobRequest request = buildJobRequest();
            if (request == null) return;
            request.setId(Long.parseLong(txtId.getText()));

            jobService.createJob(request);
            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Cập nhật công việc thành công!");
            loadJobs();
            handleClear();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi hệ thống", "Không thể cập nhật: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        if (txtId.getText().equals("Tự động tăng")) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng chọn một công việc từ danh sách để xóa!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Bạn có chắc chắn muốn xóa công việc này không?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait();
        if (confirm.getResult() == ButtonType.YES) {
            try {
                Long id = Long.parseLong(txtId.getText());
                jobService.delete(id);
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Xóa công việc thành công!");
                loadJobs();
                handleClear();
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Lỗi hệ thống", "Không thể xóa: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleClear() {
        txtId.setText("Tự động tăng");
        txtTitle.clear();
        txtLocation.clear();
        txtMinSalary.clear();
        txtMaxSalary.clear();
        dpDeadline.setValue(null);
        cbDepartment.getSelectionModel().clearSelection();
        txtDescription.clear();
        tblJobs.getSelectionModel().clearSelection();
    }

    private JobRequest buildJobRequest() {
        // 1. Validate trống các trường cơ bản
        if (txtTitle.getText().trim().isEmpty() || txtLocation.getText().trim().isEmpty() || dpDeadline.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Thiếu dữ liệu", "Vui lòng điền đầy đủ Tiêu đề, Địa điểm và Hạn nộp!");
            return null;
        }

        // Đảm bảo phần mô tả không bị null hoặc rỗng nếu DB yêu cầu NOT NULL
        String description = txtDescription.getText() != null ? txtDescription.getText().trim() : "";
        if (description.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Thiếu dữ liệu", "Vui lòng nhập mô tả chi tiết công việc!");
            return null;
        }

        // 2. Validate định dạng tiền lương (Tránh NumberFormatException)
        double minSalary = 0.0;
        double maxSalary = 0.0;

        try {
            if (!txtMinSalary.getText().trim().isEmpty()) {
                minSalary = Double.parseDouble(txtMinSalary.getText().trim());
                if (minSalary < 0) {
                    showAlert(Alert.AlertType.WARNING, "Dữ liệu không hợp lệ", "Lương tối thiểu không thể là số âm!");
                    return null;
                }
            }
            if (!txtMaxSalary.getText().trim().isEmpty()) {
                maxSalary = Double.parseDouble(txtMaxSalary.getText().trim());
                if (maxSalary < 0) {
                    showAlert(Alert.AlertType.WARNING, "Dữ liệu không hợp lệ", "Lương tối đa không thể là số âm!");
                    return null;
                }
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Sai định dạng", "Mức lương nhập vào phải là một số hợp lệ!");
            return null;
        }

        // 3. Validate logic lương tối thiểu <= lương tối đa
        if (minSalary > 0 && maxSalary > 0 && minSalary > maxSalary) {
            showAlert(Alert.AlertType.WARNING, "Dữ liệu không hợp lệ", "Lương tối đa phải lớn hơn hoặc bằng lương tối thiểu!");
            return null;
        }

        Department selectedDept = cbDepartment.getSelectionModel().getSelectedItem();
        Long deptId = selectedDept != null ? selectedDept.getId() : null;

        // Khởi tạo request đầy đủ các trường (Đã bổ sung description)
        return JobRequest.builder()
                .title(txtTitle.getText().trim())
                .location(txtLocation.getText().trim())
                .minSalary(minSalary)
                .maxSalary(maxSalary)
                .deadline(dpDeadline.getValue())
                .departmentId(deptId)
                .description(description) // <-- Đã được bổ sung sửa lỗi
                .skillIds(new ArrayList<>())
                .build();
    }
    private void initSearch() {
        // Lắng nghe sự kiện người dùng gõ chữ vào ô txtSearch
        txtSearch.textProperty().addListener((observable, oldValue, newValue) -> {
            filterJobs(newValue);
        });
    }

    private void filterJobs(String keyword) {
        jobList.clear(); // Xóa sạch danh sách hiện tại trên bảng

        // Gọi Service tìm dưới DB với từ khóa mới
        List<Job> filtered = jobService.getAll(keyword);

        jobList.addAll(filtered); // Đổ dữ liệu đã lọc ngược lại bảng
    }


    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
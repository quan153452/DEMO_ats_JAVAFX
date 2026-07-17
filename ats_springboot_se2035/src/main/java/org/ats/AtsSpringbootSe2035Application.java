package org.ats;

import javafx.application.Application;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AtsSpringbootSe2035Application {

	public static void main(String[] args) {
		// Chạy JavaFX, lớp này sẽ tự động khởi tạo Spring Boot ngầm ở tầng dưới
		Application.launch(JavaFxApplication.class, args);
	}
}

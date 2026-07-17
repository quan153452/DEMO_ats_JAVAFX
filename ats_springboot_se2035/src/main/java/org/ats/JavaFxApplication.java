package org.ats;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

public class JavaFxApplication extends Application {

    private ConfigurableApplicationContext springContext;

    @Override
    public void init() throws Exception {
        String[] args = getParameters().getRaw().toArray(new String[0]);
        this.springContext = new SpringApplicationBuilder()
                .sources(AtsSpringbootSe2035Application.class)
                .run(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(JavaFxApplication.class.getResource("/view/home-view.fxml"));

        loader.setControllerFactory(springContext::getBean);

        Parent root = loader.load();
        primaryStage.setTitle("Hệ thống quản lý ATS - Dashboard");

        primaryStage.setScene(new Scene(root, 950, 650));
        primaryStage.show();
    }

    @Override
    public void stop() throws Exception {
        this.springContext.close();
        Platform.exit();
    }
}
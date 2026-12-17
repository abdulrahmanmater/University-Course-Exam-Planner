package eg.edu.benha.ele331.app;

import eg.edu.benha.ele331.data.DataLoader;
import eg.edu.benha.ele331.data.JsonError;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JavaFX entry point for the desktop application.
 */
public class PlannerApplication extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            DataLoader.loadAll("data");
        } catch (JsonError error) {
            System.err.println("Could not load data: " + error.getMessage());
        }

        Label headerTitle = new Label();
        headerTitle.getStyleClass().add("header-title");
        headerTitle.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(headerTitle, Priority.ALWAYS);

        HBox header = new HBox(headerTitle);
        header.getStyleClass().add("header");
        header.setAlignment(Pos.CENTER_LEFT);

        StackPane contentArea = new StackPane();
        contentArea.getStyleClass().add("content-area");

        Map<String, Button> navButtons = new LinkedHashMap<>();
        ScreenRouter router = new ScreenRouter(
                headerTitle,
                contentArea,
                screenName -> updateSelectedButton(navButtons, screenName)
        );

        VBox sidebar = new VBox();
        sidebar.getStyleClass().add("sidebar");

        Label brand = new Label("University Planner");
        brand.getStyleClass().add("sidebar-brand");

        Label brandSubtitle = new Label("Course & Exam Planner");
        brandSubtitle.getStyleClass().add("sidebar-subtitle");

        VBox brandBox = new VBox(brand, brandSubtitle);
        brandBox.getStyleClass().add("sidebar-brand-box");
        sidebar.getChildren().add(brandBox);

        for (String screenName : ScreenRouter.screenNames()) {
            Button button = new Button(screenName);
            button.getStyleClass().add("nav-button");
            button.setMaxWidth(Double.MAX_VALUE);
            button.setAlignment(Pos.CENTER_LEFT);
            button.setOnAction(event -> router.show(screenName));

            navButtons.put(screenName, button);
            sidebar.getChildren().add(button);
        }

        VBox mainArea = new VBox(header, contentArea);
        VBox.setVgrow(contentArea, Priority.ALWAYS);

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");
        root.setLeft(sidebar);
        root.setCenter(mainArea);

        Scene scene = new Scene(root, 1100, 700);
        String stylesheet = getClass().getResource("/eg/edu/benha/ele331/app/app.css").toExternalForm();
        scene.getStylesheets().add(stylesheet);

        primaryStage.setTitle("University Course & Exam Planner");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);

        router.showDashboard();

        primaryStage.show();
    }

    private void updateSelectedButton(Map<String, Button> navButtons, String selectedScreen) {
        for (Map.Entry<String, Button> entry : navButtons.entrySet()) {
            Button button = entry.getValue();
            if (entry.getKey().equals(selectedScreen)) {
                if (!button.getStyleClass().contains("selected")) {
                    button.getStyleClass().add("selected");
                }
            } else {
                button.getStyleClass().remove("selected");
            }
        }
    }
}

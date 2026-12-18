package eg.edu.benha.ele331.app;

import eg.edu.benha.ele331.data.DataLoader;
import eg.edu.benha.ele331.data.JsonError;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JavaFX entry point for the desktop application.
 */
public class PlannerApplication extends Application {

    private static final String DATA_DIRECTORY = "data";

    @Override
    public void start(Stage primaryStage) {
        try {
            DataLoader.loadAll(DATA_DIRECTORY);
        } catch (JsonError | RuntimeException error) {
            logLoadFailure(error);
            showLoadError(primaryStage, error);
            return;
        }

        showMainShell(primaryStage);
    }

    private void showMainShell(Stage primaryStage) {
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

        primaryStage.setTitle("University Course & Exam Planner");
        primaryStage.setScene(createScene(root));
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);

        router.showDashboard();

        primaryStage.show();
    }

    private void showLoadError(Stage primaryStage, Throwable error) {
        Label title = new Label("Application Data Could Not Be Loaded");
        title.getStyleClass().add("dashboard-heading");
        title.setWrapText(true);

        Label explanation = new Label(
                "The application could not load the required data files. "
                + "Check that the data directory exists and contains valid "
                + "JSON files, then try again."
        );
        explanation.getStyleClass().add("dashboard-description");
        explanation.setWrapText(true);

        Label details = new Label();
        details.getStyleClass().add("empty-state");
        details.setWrapText(true);
        details.setMaxWidth(Double.MAX_VALUE);
        updateErrorDetails(details, error);

        Button retry = new Button("Retry");
        retry.getStyleClass().addAll(
                "course-action-button",
                "select-button"
        );
        retry.setOnAction(event -> retryLoad(primaryStage, details));

        Button exit = new Button("Exit");
        exit.getStyleClass().addAll(
                "course-action-button",
                "remove-button"
        );
        exit.setOnAction(event -> Platform.exit());

        HBox actions = new HBox(10, retry, exit);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(12, title, explanation, details, actions);
        card.getStyleClass().add("dashboard-card");
        card.setMaxWidth(720);
        card.setMaxHeight(Region.USE_PREF_SIZE);

        StackPane root = new StackPane(card);
        root.getStyleClass().add("app-root");
        root.setPadding(new Insets(40));

        primaryStage.setTitle("University Course & Exam Planner");
        primaryStage.setScene(createScene(root));
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    private void retryLoad(Stage primaryStage, Label details) {
        try {
            DataLoader.loadAll(DATA_DIRECTORY);
        } catch (JsonError | RuntimeException error) {
            logLoadFailure(error);
            updateErrorDetails(details, error);
            return;
        }

        showMainShell(primaryStage);
    }

    private void updateErrorDetails(Label details, Throwable error) {
        String message = error.getMessage();

        if (message == null || message.isBlank()) {
            message = "No additional details were provided.";
        }

        details.setText(
                "Technical details:\n"
                + error.getClass().getSimpleName()
                + ": "
                + message
        );
    }

    private void logLoadFailure(Throwable error) {
        System.err.println("Could not load application data.");
        error.printStackTrace(System.err);
    }

    private Scene createScene(Parent root) {
        Scene scene = new Scene(root, 1100, 700);
        String stylesheet = getClass()
                .getResource("/eg/edu/benha/ele331/app/app.css")
                .toExternalForm();
        scene.getStylesheets().add(stylesheet);
        return scene;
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

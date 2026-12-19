
package eg.edu.benha.ele331.ui;

import eg.edu.benha.ele331.services.PerformanceAnalysisService;
import javafx.concurrent.Task;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.beans.property.ReadOnlyStringWrapper;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Compares the execution time of sorting algorithms and data structures.
 * Benchmark execution is performed on background threads.
 */
public class PerformanceAnalysisView extends VBox {

    private static final int[] SORT_INPUT_SIZES = {1000, 2000, 4000, 8000};

    private final PerformanceAnalysisService service;

    private final VBox content = new VBox(20);
    private final ScrollPane scrollPane = new ScrollPane(content);

    private final TableView<ObservableList<String>> sortingTable = createTable(
            "Input Size",
            "Insertion Sort (ns)",
            "Merge Sort (ns)",
            "Heap Sort (ns)"
    );

    private final TableView<ObservableList<String>> ratiosTable = createTable(
            "Size Transition",
            "Insertion Sort",
            "Merge Sort",
            "Heap Sort"
    );

    private final TableView<ObservableList<String>> structuresTable = createTable(
            "Operation",
            "Execution Time"
    );

    private final Button sortingButton = new Button("Run Sorting Benchmark");
    private final Button structuresButton = new Button("Run Structure Benchmark");

    private final Label sortingStatus = new Label("Not run yet.");
    private final Label structuresStatus = new Label("Not run yet.");

    private final ComboBox<Integer> structureSizeSelector = new ComboBox<>();

    public PerformanceAnalysisView() {
        this(new PerformanceAnalysisService());
    }

    public PerformanceAnalysisView(PerformanceAnalysisService service) {
        this.service = service == null
                ? new PerformanceAnalysisService()
                : service;

        setMaxWidth(Double.MAX_VALUE);
        setMaxHeight(Double.MAX_VALUE);

        content.getStyleClass().add("dashboard-content");
        content.getStyleClass().add("performance-content");
        content.setPadding(new Insets(4, 4, 24, 4));
        content.setFillWidth(true);

        scrollPane.getStyleClass().add("dashboard-scroll");
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        configureTables();
        configureControls();

        content.getChildren().addAll(
                buildHeader(),
                buildSortingSection(),
                buildStructuresSection()
        );

        getChildren().add(scrollPane);
    }

    private void configureTables() {
        sortingTable.setPlaceholder(new Label("Run the benchmark to display results."));
        ratiosTable.setPlaceholder(new Label("Doubling ratios will appear after the benchmark."));
        structuresTable.setPlaceholder(new Label("Run the benchmark to display results."));

        sortingTable.setPrefHeight(220);
        ratiosTable.setPrefHeight(190);
        structuresTable.setPrefHeight(250);
    }

    private void configureControls() {
        sortingButton.getStyleClass().add("performance-run-button");
        sortingButton.setOnAction(event -> runSortingBenchmark());

        structuresButton.getStyleClass().add("performance-run-button");
        structuresButton.setOnAction(event -> runStructuresBenchmark());

        structureSizeSelector.getItems().setAll(250, 500, 1000);
        structureSizeSelector.setValue(500);
        structureSizeSelector.setPrefWidth(130);
    }

    private VBox buildHeader() {
        Label title = new Label("Performance Analysis");
        title.getStyleClass().add("dashboard-heading");

        Label description = new Label(
                "Measure and compare sorting algorithms and data structures "
                        + "using execution-time benchmarks."
        );
        description.getStyleClass().add("dashboard-description");
        description.setWrapText(true);

        VBox header = new VBox(7, title, description);
        header.getStyleClass().addAll(
                "dashboard-heading-section",
                "performance-heading-section"
        );

        return header;
    }

    private VBox buildSortingSection() {
        Label title = new Label("Sorting Algorithms");
        title.getStyleClass().add("section-title");

        Label description = new Label(
                "Compare Insertion Sort, Merge Sort, and Heap Sort using the same "
                        + "input size for each measurement."
        );
        description.getStyleClass().add("section-caption");
        description.setWrapText(true);

        Label sizes = new Label(
                "Input sizes: 1,000 → 2,000 → 4,000 → 8,000 elements"
        );
        sizes.getStyleClass().add("performance-info");

        HBox actionRow = new HBox(12, sortingButton, sortingStatus);
        actionRow.setAlignment(Pos.CENTER_LEFT);
        sortingStatus.getStyleClass().add("performance-status");

        Label timingsTitle = new Label("Execution Times");
        timingsTitle.getStyleClass().add("performance-subtitle");

        Label ratiosTitle = new Label("Doubling Ratios");
        ratiosTitle.getStyleClass().add("performance-subtitle");

        Label ratioExplanation = new Label(
                "Each ratio compares the measured time at an input size with the "
                        + "previous size. These are observed measurements, not a proof "
                        + "of theoretical time complexity."
        );
        ratioExplanation.getStyleClass().add("performance-info");
        ratioExplanation.setWrapText(true);

        VBox card = new VBox(
                13,
                title,
                description,
                sizes,
                actionRow,
                timingsTitle,
                sortingTable,
                ratiosTitle,
                ratioExplanation,
                ratiosTable
        );

        card.getStyleClass().addAll(
                "dashboard-card",
                "performance-section-card"
        );
        card.setMaxWidth(Double.MAX_VALUE);

        return card;
    }

    private VBox buildStructuresSection() {
        Label title = new Label("Data Structures");
        title.getStyleClass().add("section-title");

        Label description = new Label(
                "Compare insertion and search execution times for BST, LLRB, and HashTable."
        );
        description.getStyleClass().add("section-caption");
        description.setWrapText(true);

        Label sizeLabel = new Label("Number of elements:");
        sizeLabel.getStyleClass().add("student-label");

        HBox controls = new HBox(
                10,
                sizeLabel,
                structureSizeSelector,
                structuresButton,
                structuresStatus
        );
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.setSpacing(10);
        structuresStatus.getStyleClass().add("performance-status");

        VBox card = new VBox(
                13,
                title,
                description,
                controls,

                structuresTable
        );

        card.getStyleClass().addAll(
                "dashboard-card",
                "performance-section-card"
        );
        card.setMaxWidth(Double.MAX_VALUE);

        return card;
    }

    private void runSortingBenchmark() {
        sortingButton.setDisable(true);
        sortingStatus.setText("Running sorting benchmarks...");
        sortingStatus.getStyleClass().remove("performance-status-error");

        Task<SortingResult> task = new Task<>() {
            @Override
            protected SortingResult call() {
                long[][] timings = new long[3][SORT_INPUT_SIZES.length];

                for (int sizeIndex = 0; sizeIndex < SORT_INPUT_SIZES.length; sizeIndex++) {
                    long[] result = service.sortTimings(SORT_INPUT_SIZES[sizeIndex]);

                    if (result == null || result.length < 3) {
                        throw new IllegalStateException(
                                "The sorting service returned incomplete timing data."
                        );
                    }

                    for (int algorithmIndex = 0; algorithmIndex < 3; algorithmIndex++) {
                        timings[algorithmIndex][sizeIndex] = result[algorithmIndex];
                    }
                }

                double[][] ratios = new double[3][];

                for (int algorithmIndex = 0; algorithmIndex < 3; algorithmIndex++) {
                    try {
                        ratios[algorithmIndex] =
                                service.doublingRatios(timings[algorithmIndex]);
                    } catch (ArithmeticException exception) {
                        // A zero measurement makes the ratio undefined.
                        ratios[algorithmIndex] = null;
                    }
                }

                return new SortingResult(timings, ratios);
            }
        };

        task.setOnSucceeded(event -> {
            displaySortingResults(task.getValue());
            sortingStatus.setText("Benchmark completed.");
            sortingButton.setDisable(false);
        });

        task.setOnFailed(event -> {
            sortingStatus.setText("Benchmark failed: " + errorMessage(task.getException()));
            sortingStatus.getStyleClass().add("performance-status-error");
            sortingButton.setDisable(false);
        });

        startTask(task, "sorting-benchmark");
    }

    private void displaySortingResults(SortingResult result) {
        sortingTable.getItems().clear();

        for (int i = 0; i < SORT_INPUT_SIZES.length; i++) {
            sortingTable.getItems().add(FXCollections.observableArrayList(
                    formatInteger(SORT_INPUT_SIZES[i]),
                    formatInteger(result.timings[0][i]),
                    formatInteger(result.timings[1][i]),
                    formatInteger(result.timings[2][i])
            ));
        }

        ratiosTable.getItems().clear();

        for (int i = 0; i < SORT_INPUT_SIZES.length - 1; i++) {
            ratiosTable.getItems().add(FXCollections.observableArrayList(
                    formatInteger(SORT_INPUT_SIZES[i])
                            + " → "
                            + formatInteger(SORT_INPUT_SIZES[i + 1]),
                    formatRatio(result.ratios[0], i),
                    formatRatio(result.ratios[1], i),
                    formatRatio(result.ratios[2], i)
            ));
        }
    }

    private void runStructuresBenchmark() {
        Integer selectedSize = structureSizeSelector.getValue();

        if (selectedSize == null) {
            structuresStatus.setText("Choose an input size first.");
            return;
        }

        structuresButton.setDisable(true);
        structureSizeSelector.setDisable(true);
        structuresStatus.setText("Running data structure benchmarks...");
        structuresStatus.getStyleClass().remove("performance-status-error");

        Task<String[]> task = new Task<>() {
            @Override
            protected String[] call() {
                String[] results = service.structureComparison(selectedSize);

                if (results == null || results.length < 6) {
                    throw new IllegalStateException(
                            "The data structure service returned incomplete results."
                    );
                }

                return results;
            }
        };

        task.setOnSucceeded(event -> {
            displayStructureResults(task.getValue());
            structuresStatus.setText("Benchmark completed.");
            structuresButton.setDisable(false);
            structureSizeSelector.setDisable(false);
        });

        task.setOnFailed(event -> {
            structuresStatus.setText(
                    "Benchmark failed: " + errorMessage(task.getException())
            );
            structuresStatus.getStyleClass().add("performance-status-error");
            structuresButton.setDisable(false);
            structureSizeSelector.setDisable(false);
        });

        startTask(task, "structure-benchmark");
    }

    private void displayStructureResults(String[] results) {
        structuresTable.getItems().clear();

        if (results == null || results.length < 6) {
            structuresStatus.setText("The service returned incomplete results.");
            structuresStatus.getStyleClass().add("performance-status-error");
            return;
        }

        String[] operations = {
                "BST Insertion",
                "LLRB Insertion",
                "HashTable Insertion",
                "BST Search",
                "LLRB Search",
                "HashTable Search"
        };

        for (int i = 0; i < operations.length; i++) {
            structuresTable.getItems().add(FXCollections.observableArrayList(
                    operations[i],
                    extractMeasurement(results[i])
            ));
        }
    }

    private void startTask(Task<?> task, String threadName) {
        Thread thread = new Thread(task, threadName);
        thread.setDaemon(true);
        thread.start();
    }

    private static TableView<ObservableList<String>> createTable(String... headers) {
        TableView<ObservableList<String>> table = new TableView<>();
        table.getStyleClass().add("performance-results-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefWidth(Double.MAX_VALUE);

        for (int i = 0; i < headers.length; i++) {
            final int columnIndex = i;

            TableColumn<ObservableList<String>, String> column =
                    new TableColumn<>(headers[i]);

            column.setCellValueFactory(data ->
                    new ReadOnlyStringWrapper(data.getValue().get(columnIndex))
            );

            column.setMinWidth(100);
            table.getColumns().add(column);
        }

        return table;
    }

    private static String extractMeasurement(String result) {
        if (result == null) {
            return "N/A";
        }

        int separator = result.indexOf(':');

        if (separator < 0 || separator == result.length() - 1) {
            return result;
        }

        return result.substring(separator + 1).trim();
    }

    private static String formatInteger(long value) {
        return NumberFormat.getIntegerInstance(Locale.US).format(value);
    }

    private static String formatRatio(double[] ratios, int index) {
        if (ratios == null || index >= ratios.length) {
            return "N/A";
        }

        return String.format(Locale.US, "%.2fx", ratios[index]);
    }

    private static String errorMessage(Throwable throwable) {
        if (throwable == null || throwable.getMessage() == null
                || throwable.getMessage().isBlank()) {
            return "Unknown error.";
        }

        return throwable.getMessage();
    }

    private static final class SortingResult {
        private final long[][] timings;
        private final double[][] ratios;

        private SortingResult(long[][] timings, double[][] ratios) {
            this.timings = timings;
            this.ratios = ratios;
        }
    }
}

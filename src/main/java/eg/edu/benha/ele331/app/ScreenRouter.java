
package eg.edu.benha.ele331.app;

import eg.edu.benha.ele331.services.CourseService;
import eg.edu.benha.ele331.services.ExamSchedulingService;
import eg.edu.benha.ele331.ui.CampusNavigationView;
import eg.edu.benha.ele331.ui.CoursesView;
import eg.edu.benha.ele331.ui.Dashboard;
import eg.edu.benha.ele331.ui.ExamSchedulingView;
import eg.edu.benha.ele331.ui.ExamsView;
import eg.edu.benha.ele331.ui.PerformanceAnalysisView;
import eg.edu.benha.ele331.ui.PrerequisiteAnalyzerView;
import eg.edu.benha.ele331.ui.StudyPlannerView;
import eg.edu.benha.ele331.services.PrerequisiteService;
import eg.edu.benha.ele331.services.StudyPlannerService;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ScreenRouter {

    public static final String DASHBOARD = "Dashboard";

    private static final String COURSES = "Courses";
    private final StudyPlannerService studyPlannerService;
    private static final String EXAMS = "Exams";
    private static final String EXAM_SCHEDULING = "Exam Scheduling";
    private static final String STUDY_PLANNER = "Study Planner";
    private static final String PREREQUISITE_ANALYZER =
            "Prerequisite Analyzer";
    private static final String CAMPUS_NAVIGATION =
            "Campus Navigation";
    private static final String PERFORMANCE_ANALYSIS =
            "Performance Analysis";

    private final Label headerTitle;
    private final StackPane contentArea;
    private final Consumer<String> screenChangeListener;

    private final CourseService courseService;
    private final ExamSchedulingService examSchedulingService;

    private final Map<String, Supplier<Node>> screenFactories =
            new LinkedHashMap<>();

            
    public ScreenRouter(
            Label headerTitle,
            StackPane contentArea,
            Consumer<String> screenChangeListener
    ) {
        this.headerTitle = headerTitle;
        this.contentArea = contentArea;
        this.screenChangeListener = screenChangeListener;

        studyPlannerService = new StudyPlannerService(
                new PrerequisiteService()
        );
        courseService = new CourseService();
        examSchedulingService = new ExamSchedulingService();

        screenFactories.put(
                DASHBOARD,
                () -> new Dashboard(this::show, screenNames())
        );

        screenFactories.put(
                COURSES,
                () -> new CoursesView(courseService)
        );

        screenFactories.put(
                EXAMS,
                ExamsView::new
        );

        screenFactories.put(
                EXAM_SCHEDULING,
                () -> new ExamSchedulingView(examSchedulingService)
        );

        screenFactories.put(
                STUDY_PLANNER,
                () -> new StudyPlannerView(studyPlannerService)
        );

        screenFactories.put(
                PREREQUISITE_ANALYZER,
                PrerequisiteAnalyzerView::new
        );

        screenFactories.put(
                CAMPUS_NAVIGATION,
                CampusNavigationView::new
        );

        screenFactories.put(
                PERFORMANCE_ANALYSIS,
                PerformanceAnalysisView::new
        );
    }

    public static List<String> screenNames() {
        return List.of(
                DASHBOARD,
                COURSES,
                EXAMS,
                EXAM_SCHEDULING,
                STUDY_PLANNER,
                PREREQUISITE_ANALYZER,
                CAMPUS_NAVIGATION,
                PERFORMANCE_ANALYSIS
        );
    }

    public void showDashboard() {
        show(DASHBOARD);
    }

    public void show(String screenName) {
        Supplier<Node> factory = screenFactories.get(screenName);

        if (factory == null) {
            throw new IllegalArgumentException(
                    "Unknown screen: " + screenName
            );
        }

        headerTitle.setText(screenName);

        contentArea.getChildren().setAll(
                factory.get()
        );

        if (screenChangeListener != null) {
            screenChangeListener.accept(screenName);
        }
    }
}

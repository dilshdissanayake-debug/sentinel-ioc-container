
package com.sentinel.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.chart.PieChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.paint.Color;

import java.util.LinkedHashMap;
import java.util.Map;

public class SentinelDesktopApplication extends Application {

    private BorderPane root;
    private VBox sidebar;
    private VBox pageContent;
    private Scene scene;

    private boolean darkMode = true;
    private String currentPage = "overview";

    private final Map<String, Button> navigationButtons =
            new LinkedHashMap<>();

    private final Map<String, String> pageTitles = Map.of(
            "overview", "Overview",
            "applications", "Applications",
            "components", "Component Architecture",
            "nfr", "NFR Configuration",
            "dependencies", "Dependency Management",
            "monitor", "Execution Monitor",
            "logs", "System Logs"
    );

    @Override
    public void start(Stage stage) {

        root = new BorderPane();

        sidebar = createSidebar();

        scene = new Scene(root, 1280, 820);

        showPage("overview");
        applyTheme();

        stage.setTitle("SENTINEL | Component Composition Platform");
        stage.setMinWidth(1000);
        stage.setMinHeight(680);
        stage.setScene(scene);
        stage.show();
    }

    private VBox createSidebar() {

        VBox menu = new VBox(10);
        menu.getStyleClass().add("sidebar");
        menu.setPadding(new Insets(28, 16, 22, 16));
        menu.setPrefWidth(245);
        menu.setMinWidth(220);

        Label logo = new Label("◈ SENTINEL");
        logo.getStyleClass().add("logo");

        Label subtitle = new Label("COMPONENT COMPOSITION");
        subtitle.getStyleClass().add("sidebar-subtitle");

        VBox branding = new VBox(7, logo, subtitle);
        branding.setPadding(new Insets(0, 8, 24, 8));

        Label section = new Label("WORKSPACE");
        section.getStyleClass().add("sidebar-section");
        section.setPadding(new Insets(8, 8, 8, 8));

        menu.getChildren().addAll(branding, section);

        addNavigation(menu, "overview", "⌂   Overview");
        addNavigation(menu, "applications", "▣   Applications");
        addNavigation(menu, "components", "◈   Components");
        addNavigation(menu, "nfr", "◇   NFR Configuration");
        addNavigation(menu, "dependencies", "⌘   Dependencies");

        Label operations = new Label("OPERATIONS");
        operations.getStyleClass().add("sidebar-section");
        operations.setPadding(new Insets(22, 8, 8, 8));

        menu.getChildren().add(operations);

        addNavigation(menu, "monitor", "◷   Execution Monitor");
        addNavigation(menu, "logs", "≡   System Logs");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label version = new Label(
                "SENTINEL  •  v1.0.0\nJava 17  |  JavaFX 21"
        );
        version.getStyleClass().add("sidebar-footer");

        menu.getChildren().addAll(spacer, version);

        return menu;
    }

    private void addNavigation(
            VBox menu,
            String key,
            String text
    ) {

        Button button = new Button(text);

        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.getStyleClass().add("menu-button");

        button.setOnAction(event -> showPage(key));

        navigationButtons.put(key, button);
        menu.getChildren().add(button);
    }

    private void showPage(String key) {

        currentPage = key;

        navigationButtons.forEach((page, button) -> {
            button.getStyleClass().remove("menu-button-active");

            if (page.equals(key)) {
                button.getStyleClass().add("menu-button-active");
            }
        });

        pageContent = new VBox(24);
        pageContent.getStyleClass().add("page");
        pageContent.setPadding(new Insets(34, 38, 38, 38));

        pageContent.getChildren().add(createPageHeader(key));

        switch (key) {
            case "overview" -> buildOverview();
            case "applications" -> buildApplications();
            case "components" -> buildComponents();
            case "nfr" -> buildNfr();
            case "dependencies" -> buildDependencies();
            case "monitor" -> buildMonitor();
            case "logs" -> buildLogs();
            default -> buildOverview();
        }

        ScrollPane scrollPane = new ScrollPane(pageContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.getStyleClass().add("main-scroll");

        root.setLeft(sidebar);
        root.setCenter(scrollPane);

        applyTheme();
    }

    private HBox createPageHeader(String key) {

        VBox heading = new VBox(6);

        Label title = new Label(
                pageTitles.getOrDefault(key, "SENTINEL")
        );
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                getPageDescription(key)
        );
        subtitle.getStyleClass().add("description");

        heading.getChildren().addAll(title, subtitle);

        Button themeButton = new Button(
                darkMode ? "☼  Light mode" : "☾  Dark mode"
        );
        themeButton.getStyleClass().add("theme-button");

        themeButton.setOnAction(event -> {
            darkMode = !darkMode;
            showPage(currentPage);
        });

        HBox header = new HBox(heading, themeButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(20);

        HBox.setHgrow(heading, Priority.ALWAYS);

        return header;
    }

    private String getPageDescription(String key) {

        return switch (key) {
            case "overview" ->
                    "A central workspace for the SENTINEL IoC platform.";

            case "applications" ->
                    "Explore the two component-based demonstration applications.";

            case "components" ->
                    "Understand component registration and composition.";

            case "nfr" ->
                    "Review non-functional requirements and implementation selection.";

            case "dependencies" ->
                    "Understand constructor injection and dependency resolution.";

            case "monitor" ->
                    "Review the execution and monitoring architecture.";

            case "logs" ->
                    "Understand the diagnostic information provided by SENTINEL.";

            default -> "SENTINEL component composition platform.";
        };
    }

    private void buildOverview() {

        Label welcome = sectionTitle("Platform Overview");

        Label introduction = bodyText(
                "SENTINEL is a custom reflection-based Inversion of Control "
                        + "container. It discovers registered components, resolves "
                        + "dependencies and selects implementations according to "
                        + "declared non-functional requirements."
        );
        introduction.setWrapText(true);

        HBox statistics = new HBox(16);
        statistics.getChildren().addAll(
                statCard(
                        "DEMONSTRATION APPLICATIONS",
                        "02",
                        "Two application scenarios"
                ),
                statCard(
                        "IMPLEMENTATION SELECTION",
                        "NFR",
                        "Security and performance"
                ),
                statCard(
                        "DEPENDENCY INJECTION",
                        "DI",
                        "Constructor-based composition"
                )
        );

        Label applicationsTitle = sectionTitle(
                "Demonstration Applications"
        );

        HBox applications = new HBox(16);
        applications.getChildren().addAll(
                applicationCard(
                        "Secure AI Tool Gateway",
                        "Selects a tool implementation according to "
                                + "security and performance requirements.",
                        "HIGH SECURITY",
                        "gateway"
                ),
                applicationCard(
                        "Personal Data Protection",
                        "Demonstrates security-oriented processing "
                                + "of personal information.",
                        "HIGH SECURITY",
                        "privacy"
                )
        );

        VBox architecture = createCard();

        architecture.getChildren().addAll(
                cardTitle("Core Architecture"),
                bodyText(
                        "Component Registry  →  NFR Selector  →  "
                                + "Reflection Engine  →  Sentinel Container"
                ),
                bodyText(
                        "The container coordinates component discovery, "
                                + "implementation selection and dependency creation."
                )
        );

        pageContent.getChildren().addAll(
                welcome,
                introduction,
                statistics,
                applicationsTitle,
                applications,
                architecture
        );
    }

    private void buildApplications() {

        pageContent.getChildren().add(sectionTitle(
                "Application Portfolio"
        ));

        pageContent.getChildren().add(
                bodyText(
                        "SENTINEL demonstrates its component composition "
                                + "capabilities through two independent applications."
                )
        );

        pageContent.getChildren().add(
                applicationCard(
                        "Secure AI Tool Gateway",
                        "An AI-agent-facing tool service with alternative "
                                + "implementations and security-aware selection.",
                        "SECURITY: HIGH",
                        "gateway"
                )
        );

        pageContent.getChildren().add(
                applicationCard(
                        "Personal Data Protection",
                        "A data-processing application that selects a "
                                + "privacy-oriented implementation.",
                        "SECURITY: HIGH",
                        "privacy"
                )
        );
    }

    private void buildComponents() {

        pageContent.getChildren().add(sectionTitle(
                "Component Architecture"
        ));

        pageContent.getChildren().add(
                bodyText(
                        "The following classes form the main component "
                                + "composition structure of the project."
                )
        );

        VBox registry = createCard();

        registry.getChildren().addAll(
                cardTitle("Container Infrastructure"),
                informationRow(
                        "SentinelContainer",
                        "Coordinates dependency resolution."
                ),
                informationRow(
                        "ComponentRegistry",
                        "Maintains registered component types."
                ),
                informationRow(
                        "ReflectionEngine",
                        "Creates component instances through reflection."
                ),
                informationRow(
                        "NfrSelector",
                        "Selects eligible component implementations."
                )
        );

        VBox annotations = createCard();

        annotations.getChildren().addAll(
                cardTitle("Configuration Annotations"),
                informationRow(
                        "@SentinelComponent",
                        "Marks a class as a component."
                ),
                informationRow(
                        "@SentinelInject",
                        "Identifies an injection constructor."
                ),
                informationRow(
                        "@SentinelRequires",
                        "Declares dependency NFR requirements."
                ),
                informationRow(
                        "@SentinelCapability",
                        "Declares implementation capabilities."
                ),
                informationRow(
                        "@SentinelPrimary",
                        "Identifies a preferred implementation."
                )
        );

        pageContent.getChildren().addAll(registry, annotations);
    }

    private void buildNfr() {

        pageContent.getChildren().add(sectionTitle(
                "Non-Functional Requirements Analysis"
        ));

        Label introduction = bodyText(
                "Compare implementation capabilities and understand "
                        + "how SENTINEL selects components using NFR requirements."
        );
        introduction.setWrapText(true);

        // Actual Gateway implementation capabilities.
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Gateway Implementations");

        NumberAxis yAxis = new NumberAxis(0, 4, 1);
        yAxis.setLabel("Capability Level");

        BarChart<String, Number> chart =
                new BarChart<>(xAxis, yAxis);

        chart.setTitle("Gateway NFR Capability Comparison");
        chart.setLegendVisible(true);
        chart.setAnimated(true);
        chart.setCategoryGap(45);
        chart.setBarGap(10);
        chart.setPrefHeight(340);
        chart.setMinHeight(300);

        XYChart.Series<String, Number> security =
                new XYChart.Series<>();
        security.setName("Security");

        security.getData().add(
                new XYChart.Data<>("Standard Tool", 1)
        );

        security.getData().add(
                new XYChart.Data<>("Secure Tool", 3)
        );

        XYChart.Series<String, Number> performance =
                new XYChart.Series<>();
        performance.setName("Performance");

        performance.getData().add(
                new XYChart.Data<>("Standard Tool", 3)
        );

        performance.getData().add(
                new XYChart.Data<>("Secure Tool", 2)
        );

        chart.getData().addAll(security, performance);

        VBox chartCard = createCard();
        chartCard.getChildren().addAll(
                cardTitle("Implementation Capability Analysis"),
                bodyText(
                        "LOW = 1, MEDIUM = 2, HIGH = 3, CRITICAL = 4. "
                                + "Performance supports LOW, MEDIUM and HIGH."
                ),
                chart
        );

        HBox.setHgrow(chartCard, Priority.ALWAYS);

        VBox securityCard = createCard();
        securityCard.getChildren().addAll(
                cardTitle("Security Levels"),
                informationRow("LOW", "Basic security capability."),
                informationRow("MEDIUM", "Moderate security capability."),
                informationRow("HIGH", "High security capability."),
                informationRow("CRITICAL", "Critical security requirement.")
        );

        VBox performanceCard = createCard();
        performanceCard.getChildren().addAll(
                cardTitle("Performance Levels"),
                informationRow("LOW", "Lower performance capability."),
                informationRow("MEDIUM", "Moderate performance capability."),
                informationRow("HIGH", "High performance capability.")
        );

        HBox definitions = new HBox(16);
        definitions.getChildren().addAll(
                securityCard,
                performanceCard
        );

        VBox explanation = createCard();

        explanation.getChildren().addAll(
                cardTitle("Gateway Selection Example"),
                informationRow(
                        "StandardToolService",
                        "LOW security and HIGH performance."
                ),
                informationRow(
                        "SecureToolService",
                        "HIGH security and MEDIUM performance."
                ),
                informationRow(
                        "HIGH + HIGH",
                        "No eligible implementation. Selection is rejected."
                ),
                informationRow(
                        "HIGH + MEDIUM",
                        "SecureToolService is eligible and selected."
                )
        );

        pageContent.getChildren().addAll(
                introduction,
                chartCard,
                definitions,
                explanation
        );
    }

    private void buildDependencies() {

        pageContent.getChildren().add(sectionTitle(
                "Dependency Resolution"
        ));

        VBox flow = createCard();

        flow.getChildren().addAll(
                cardTitle("Container Resolution Process"),
                informationRow(
                        "01  Request",
                        "Client requests a component from the container."
                ),
                informationRow(
                        "02  Inspect",
                        "The container inspects constructor dependencies."
                ),
                informationRow(
                        "03  Select",
                        "The NFR selector chooses an eligible implementation."
                ),
                informationRow(
                        "04  Resolve",
                        "Dependencies are recursively resolved."
                ),
                informationRow(
                        "05  Instantiate",
                        "The reflection engine creates the component."
                ),
                informationRow(
                        "06  Cache",
                        "The container reuses the created instance."
                )
        );

        VBox validation = createCard();

        validation.getChildren().addAll(
                cardTitle("Dependency Validation"),
                informationRow(
                        "Missing dependency",
                        "A configuration error is raised when no suitable "
                                + "implementation can be resolved."
                ),
                informationRow(
                        "Circular dependency",
                        "A configuration error is raised when a dependency "
                                + "cycle is detected."
                ),
                informationRow(
                        "Transitive dependency",
                        "Nested constructor dependencies are resolved recursively."
                )
        );

        pageContent.getChildren().addAll(flow, validation);
    }

    private void buildMonitor() {

        pageContent.getChildren().add(sectionTitle(
                "Execution Monitor"
        ));

        VBox status = createCard();

        status.getChildren().addAll(
                cardTitle("Monitoring Capabilities"),
                bodyText(
                        "The project currently demonstrates component "
                                + "instantiation and dependency composition through "
                                + "console output and automated tests."
                ),
                informationRow(
                        "Component creation",
                        "Reported by the reflection engine."
                ),
                informationRow(
                        "NFR selection",
                        "Performed by the NFR selector."
                ),
                informationRow(
                        "Application execution",
                        "Demonstrated by the two application entry points."
                )
        );

        Label notice = bodyText(
                "Live execution events and metrics have not yet been "
                        + "connected to this desktop interface."
        );
        notice.setWrapText(true);

        pageContent.getChildren().addAll(status, notice);
    }

    private void buildLogs() {

        pageContent.getChildren().add(sectionTitle(
                "System Diagnostics"
        ));

        VBox logs = createCard();

        logs.getChildren().addAll(
                cardTitle("Current Diagnostic Design"),
                bodyText(
                        "SENTINEL currently reports component registration, "
                                + "instantiation and execution information through "
                                + "its Java console output."
                ),
                informationRow(
                        "Registration",
                        "[SENTINEL] Registered component messages."
                ),
                informationRow(
                        "Instantiation",
                        "[SENTINEL] Instantiated component messages."
                ),
                informationRow(
                        "Configuration errors",
                        "Reported through container exceptions."
                )
        );

        Label notice = bodyText(
                "A live log viewer will require a logging integration. "
                        + "This page currently documents the diagnostic approach "
                        + "and does not display captured runtime logs."
        );
        notice.setWrapText(true);

        pageContent.getChildren().addAll(logs, notice);
    }

    private VBox statCard(
            String heading,
            String value,
            String description
    ) {

        VBox card = createCard();

        Label title = new Label(heading);
        title.getStyleClass().add("stat-heading");

        Label number = new Label(value);
        number.getStyleClass().add("stat-value");

        Label detail = bodyText(description);

        card.getChildren().addAll(title, number, detail);
        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    private VBox applicationCard(
            String title,
            String description,
            String capability,
            String page
    ) {

        VBox card = createCard();

        Label name = cardTitle(title);

        Label details = bodyText(description);
        details.setWrapText(true);

        Label tag = new Label(capability);
        tag.getStyleClass().add("capability-tag");

        Button open = new Button("View architecture  →");
        open.setOnAction(event -> showApplicationDetails(page));

        card.getChildren().addAll(name, details, tag, open);
        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    private void showApplicationDetails(String application) {

        pageContent.getChildren().clear();

        String title;
        String description;
        String interfaceName;
        String implementation;

        if ("gateway".equals(application)) {
            title = "Secure AI Tool Gateway";
            description =
                    "An agent requests a ToolService implementation "
                            + "with HIGH security and MEDIUM performance.";
            interfaceName = "ToolService";
            implementation = "SecureToolService";
        } else {
            title = "Personal Data Protection";
            description =
                    "The data protection agent requests a DataProcessor "
                            + "implementation with HIGH security and MEDIUM performance.";
            interfaceName = "DataProcessor";
            implementation = "PrivateDataProcessor";
        }

        pageContent.getChildren().addAll(
                sectionTitle(title),
                bodyText(description)
        );

        VBox details = createCard();

        details.getChildren().addAll(
                cardTitle("Component Composition"),
                informationRow(
                        "Client component",
                        "Application agent"
                ),
                informationRow(
                        "Required interface",
                        interfaceName
                ),
                informationRow(
                        "Selected implementation",
                        implementation
                ),
                informationRow(
                        "Security requirement",
                        "HIGH"
                ),
                informationRow(
                        "Performance requirement",
                        "MEDIUM"
                )
        );

        Button back = new Button("← Back to applications");
        back.setOnAction(event -> showPage("applications"));

        pageContent.getChildren().addAll(details, back);
        applyTheme();
    }

    private VBox createCard() {

        VBox card = new VBox(14);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(22));

        return card;
    }

    private Label sectionTitle(String text) {

        Label label = new Label(text);
        label.getStyleClass().add("section-title");

        return label;
    }

    private Label cardTitle(String text) {

        Label label = new Label(text);
        label.getStyleClass().add("card-title");

        return label;
    }

    private Label bodyText(String text) {

        Label label = new Label(text);
        label.getStyleClass().add("description");

        return label;
    }

    private HBox informationRow(
            String heading,
            String description
    ) {

        Label name = new Label(heading);
        name.getStyleClass().add("information-heading");
        name.setMinWidth(175);

        Label detail = bodyText(description);
        detail.setWrapText(true);

        HBox row = new HBox(15, name, detail);
        row.setAlignment(Pos.TOP_LEFT);

        return row;
    }

    private void applyTheme() {

        String resource = darkMode
                ? "/styles/dark.css"
                : "/styles/light.css";

        var stylesheet = getClass().getResource(resource);

        if (stylesheet == null) {
            throw new IllegalStateException(
                    "Cannot find stylesheet: " + resource
            );
        }

        scene.getStylesheets().setAll(
                stylesheet.toExternalForm()
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}

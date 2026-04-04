package com.skillswap.exchange.fx;

import com.skillswap.exchange.fx.views.*;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Main application window: fixed sidebar + animated content area.
 */
public class MainWindow {

    private final Stage stage;
    private BorderPane root;
    private StackPane contentArea;
    private Button activeBtn;

    public MainWindow(Stage stage) {
        this.stage = stage;
    }

    public Scene buildScene() {
        root = new BorderPane();
        root.setLeft(buildSidebar());

        contentArea = new StackPane();
        contentArea.setStyle("-fx-background-color: #0D0F1A;");
        root.setCenter(contentArea);

        // Default view
        navigate(new DashboardView(), null);

        return new Scene(root, 1400, 860);
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(0);
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #060810;");

        // Logo area
        VBox logoBox = new VBox(4);
        logoBox.setPadding(new Insets(28, 20, 20, 20));
        logoBox.setAlignment(Pos.CENTER_LEFT);

        Label icon = new Label("⟳");
        icon.setStyle("-fx-font-size: 28px; -fx-text-fill: #FF6B35;");

        Label appName = new Label("SkillSwap");
        appName.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI';");

        Label tagline = new Label("Time-Credit Exchange");
        tagline.setStyle("-fx-text-fill: #666; -fx-font-size: 10px;");

        logoBox.getChildren().addAll(icon, appName, tagline);

        // Separator
        Region sep = new Region();
        sep.setPrefHeight(1);
        sep.setStyle("-fx-background-color: #1A1D2E;");

        VBox navLinks = new VBox(4);
        navLinks.setPadding(new Insets(12, 0, 0, 0));

        // Nav items: [label, icon]
        String[][] navItems = {
            {"Dashboard", "⊞"},
            {"Browse Skills", "⌕"},
            {"My Skills", "✦"},
            {"Requests", "✉"},
            {"Time Wallet", "⧗"},
            {"Community", "⊕"},
            {"Reviews", "★"},
            {"Settings", "⚙"}
        };

        Button[] btns = new Button[navItems.length];
        for (int i = 0; i < navItems.length; i++) {
            final int idx = i;
            Button btn = createNavButton(navItems[i][1], navItems[i][0]);
            btns[i] = btn;

            Node view = switch (i) {
                case 0 -> new DashboardView();
                case 1 -> new BrowseSkillsView();
                case 2 -> new MySkillsView();
                case 3 -> new RequestsView();
                case 4 -> new WalletView();
                case 5 -> new CommunityView();
                case 6 -> new ReviewsView();
                case 7 -> new SettingsView();
                default -> new DashboardView();
            };

            btn.setOnAction(e -> {
                for (Button b : btns) setNavInactive(b);
                setNavActive(btn);
                navigate(view, btn);
            });

            navLinks.getChildren().add(btn);
        }

        // Set Dashboard active initially
        setNavActive(btns[0]);
        activeBtn = btns[0];

        // Spacer
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // User card at bottom
        VBox userCard = buildUserCard();

        sidebar.getChildren().addAll(logoBox, sep, navLinks, spacer, userCard);
        return sidebar;
    }

    private Button createNavButton(String icon, String label) {
        Button btn = new Button(icon + "  " + label);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(11, 20, 11, 20));
        btn.setStyle(navStyle(false));
        btn.setOnMouseEntered(e -> { if (btn != activeBtn) btn.setStyle(navStyle("hover")); });
        btn.setOnMouseExited(e -> { if (btn != activeBtn) btn.setStyle(navStyle(false)); });
        return btn;
    }

    private void setNavActive(Button btn) {
        activeBtn = btn;
        btn.setStyle(navStyle(true));
    }

    private void setNavInactive(Button btn) {
        btn.setStyle(navStyle(false));
    }

    private String navStyle(boolean active) {
        if (active) return "-fx-background-color: #FF6B35; -fx-text-fill: white; -fx-font-size: 13px; -fx-font-family: 'Segoe UI'; -fx-cursor: hand; -fx-background-radius: 0;";
        return "-fx-background-color: transparent; -fx-text-fill: #888; -fx-font-size: 13px; -fx-font-family: 'Segoe UI'; -fx-cursor: hand; -fx-background-radius: 0;";
    }

    private String navStyle(String hover) {
        return "-fx-background-color: #1A1D2E; -fx-text-fill: #CCC; -fx-font-size: 13px; -fx-font-family: 'Segoe UI'; -fx-cursor: hand; -fx-background-radius: 0;";
    }

    private VBox buildUserCard() {
        VBox card = new VBox(6);
        card.setPadding(new Insets(16, 20, 20, 20));
        card.setStyle("-fx-background-color: #1A1D2E; -fx-border-color: #FF6B35; -fx-border-width: 1 0 0 0;");

        // Avatar circle
        Circle avatar = new Circle(18, Color.web("#FF6B35"));
        Label avatarLetter = new Label("J");
        avatarLetter.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");
        StackPane avatarPane = new StackPane(avatar, avatarLetter);

        Label name = new Label("John Doe");
        name.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Segoe UI';");

        Label credits = new Label("⧗ 12.5 hrs");
        credits.setStyle("-fx-text-fill: #F7931E; -fx-font-size: 11px;");

        HBox userInfo = new HBox(10, avatarPane, new VBox(2, name, credits));
        userInfo.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().add(userInfo);
        return card;
    }

    private void navigate(Node view, Button btn) {
        // Fade transition
        FadeTransition fadeOut = new FadeTransition(Duration.millis(120), contentArea);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.3);
        fadeOut.setOnFinished(e -> {
            contentArea.getChildren().setAll(view);
            FadeTransition fadeIn = new FadeTransition(Duration.millis(250), contentArea);
            fadeIn.setFromValue(0.3);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        });
        fadeOut.play();
    }
}

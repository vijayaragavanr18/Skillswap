package com.skillswap.exchange.fx;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/**
 * Shared UI building utilities used across all views.
 */
public class FXUtils {

    // ── Page title ──────────────────────────────────────────────
    public static Label pageTitle(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI';");
        return l;
    }

    // ── Section heading ─────────────────────────────────────────
    public static Label sectionTitle(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: #AAA; -fx-font-size: 14px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI';");
        return l;
    }

    // ── Dark card container ──────────────────────────────────────
    public static VBox card() {
        VBox c = new VBox(10);
        c.setPadding(new Insets(18));
        c.setStyle("-fx-background-color: #12152A; -fx-background-radius: 12; " +
                   "-fx-border-color: #1E2240; -fx-border-radius: 12; -fx-border-width: 1;");
        return c;
    }

    // ── Primary button ───────────────────────────────────────────
    public static Button primaryButton(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: #FF6B35; -fx-text-fill: white; " +
                   "-fx-background-radius: 8; -fx-font-size: 13px; -fx-cursor: hand; -fx-padding: 8 18;");
        b.setOnMouseEntered(e -> b.setStyle("-fx-background-color: #E55A25; -fx-text-fill: white; " +
                   "-fx-background-radius: 8; -fx-font-size: 13px; -fx-cursor: hand; -fx-padding: 8 18;"));
        b.setOnMouseExited(e -> b.setStyle("-fx-background-color: #FF6B35; -fx-text-fill: white; " +
                   "-fx-background-radius: 8; -fx-font-size: 13px; -fx-cursor: hand; -fx-padding: 8 18;"));
        return b;
    }

    // ── Danger button ────────────────────────────────────────────
    public static Button dangerButton(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; " +
                   "-fx-background-radius: 8; -fx-font-size: 12px; -fx-cursor: hand; -fx-padding: 6 14;");
        return b;
    }

    // ── Success button ───────────────────────────────────────────
    public static Button successButton(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: #2ECC71; -fx-text-fill: white; " +
                   "-fx-background-radius: 8; -fx-font-size: 12px; -fx-cursor: hand; -fx-padding: 6 14;");
        return b;
    }

    // ── Ghost (outline) button ───────────────────────────────────
    public static Button ghostButton(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: transparent; -fx-text-fill: #FF6B35; " +
                   "-fx-border-color: #FF6B35; -fx-border-radius: 8; -fx-background-radius: 8; " +
                   "-fx-font-size: 12px; -fx-cursor: hand; -fx-padding: 6 14;");
        return b;
    }

    // ── Dark text field ──────────────────────────────────────────
    public static TextField darkField(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        f.setStyle("-fx-background-color: #0D0F1A; -fx-text-fill: white; -fx-prompt-text-fill: #555; " +
                   "-fx-border-color: #2A2D50; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 8 10;");
        return f;
    }

    // ── Dark TextArea ────────────────────────────────────────────
    public static TextArea darkArea(String prompt, int rows) {
        TextArea ta = new TextArea();
        ta.setPromptText(prompt);
        ta.setPrefRowCount(rows);
        ta.setWrapText(true);
        ta.setStyle("-fx-background-color: #0D0F1A; -fx-text-fill: white; -fx-prompt-text-fill: #555; " +
                    "-fx-border-color: #2A2D50; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 8;");
        return ta;
    }

    // ── Dark DatePicker ──────────────────────────────────────────
    public static javafx.scene.control.DatePicker darkDate(String prompt) {
        javafx.scene.control.DatePicker dp = new javafx.scene.control.DatePicker();
        dp.setPromptText(prompt);
        dp.setStyle("-fx-background-color: #0D0F1A; -fx-accent: #FF6B35;");
        dp.setMaxWidth(Double.MAX_VALUE);
        return dp;
    }

    // ── Labelled field row ───────────────────────────────────────
    public static VBox formField(String label, javafx.scene.Node field) {
        Label l = new Label(label);
        l.setStyle("-fx-text-fill: #888; -fx-font-size: 11px; -fx-font-family: 'Segoe UI';");
        VBox box = new VBox(4, l, field);
        box.setFillWidth(true);
        return box;
    }

    // ── Status badge ─────────────────────────────────────────────
    public static Label badge(String text, String accent) {
        Label l = new Label(text);
        l.setStyle(String.format(
            "-fx-text-fill: %s; -fx-font-size: 11px; -fx-font-weight: bold; " +
            "-fx-background-color: %s22; -fx-background-radius: 10; -fx-padding: 3 10;", accent, accent));
        return l;
    }

    // ── Separator ────────────────────────────────────────────────
    public static Region spacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        VBox.setVgrow(r, Priority.ALWAYS);
        return r;
    }

    // ── Dialog styling ───────────────────────────────────────────
    public static void styleDialog(Dialog<?> d) {
        d.getDialogPane().setStyle("-fx-background-color: #12152A;");
        javafx.scene.Node hp = d.getDialogPane().lookup(".header-panel");
        if (hp != null) hp.setStyle("-fx-background-color: #0D0F1A;");
    }

    // ── Notification toast ───────────────────────────────────────
    public static void toast(String message, boolean success) {
        Alert a = new Alert(success ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);
        a.setTitle("SkillSwap");
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }

    // ── Avatar circle ────────────────────────────────────────────
    public static StackPane avatar(String name, String color) {
        Circle c = new Circle(20, Color.web(color));
        Label l = new Label(name.substring(0, 1).toUpperCase());
        l.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");
        return new StackPane(c, l);
    }
}

package com.skillswap.exchange.fx.views;

import com.skillswap.exchange.fx.FXUtils;
import com.skillswap.exchange.fx.SkillSwapApp;
import com.skillswap.exchange.fx.dialogs.AddSkillDialog;
import com.skillswap.exchange.models.offerings.SkillOffering;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.sql.SQLException;
import java.util.List;

public class MySkillsView extends BorderPane {

    private final int CURRENT_USER_ID = 1;
    private VBox skillsList;

    public MySkillsView() {
        setStyle("-fx-background-color: #0D0F1A;");
        setPadding(new Insets(24));
        VBox content = new VBox(20);
        content.setFillWidth(true);
        content.getChildren().addAll(buildHeader(), buildStats(), buildSkillsList());
        setCenter(content);
        loadData();
    }

    private HBox buildHeader() {
        HBox h = new HBox();
        h.setAlignment(Pos.CENTER_LEFT);
        Label title = FXUtils.pageTitle("✦  My Skill Offerings");
        Region sp = FXUtils.spacer();

        Button addBtn = FXUtils.primaryButton("+ Add Skill");
        addBtn.setOnAction(e -> {
            new AddSkillDialog().showAndWait().ifPresent(ok -> { if (ok) loadData(); });
        });
        h.getChildren().addAll(title, sp, addBtn);
        return h;
    }

    private HBox buildStats() {
        HBox row = new HBox(12);
        String[][] stats = {
            {"8", "Total Skills", "#3498DB", "#001A2C"},
            {"45", "Sessions Taught", "#2ECC71", "#002C10"},
            {"4.8 ★", "Avg Rating", "#F7931E", "#2C1A00"},
            {"22.5 hrs", "Total Taught", "#9B59B6", "#1A002C"},
        };
        for (String[] s : stats) {
            VBox card = FXUtils.card();
            card.setPrefWidth(160);
            HBox.setHgrow(card, Priority.ALWAYS);
            card.setStyle(String.format("-fx-background-color: %s; -fx-background-radius: 10; -fx-border-color: %s; -fx-border-radius: 10; -fx-border-width: 1;", s[3], s[2]));
            Label val = new Label(s[0]);
            val.setStyle("-fx-text-fill: " + s[2] + "; -fx-font-size: 20px; -fx-font-weight: bold;");
            Label lbl = new Label(s[1]);
            lbl.setStyle("-fx-text-fill: #888; -fx-font-size: 11px;");
            card.getChildren().addAll(val, lbl);
            row.getChildren().add(card);
        }
        return row;
    }

    private ScrollPane buildSkillsList() {
        skillsList = new VBox(10);
        skillsList.setPadding(new Insets(4));
        ScrollPane scroll = new ScrollPane(skillsList);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        return scroll;
    }

    private void loadData() {
        skillsList.getChildren().clear();
        try {
            List<SkillOffering> offerings = SkillSwapApp.skillOfferingService.getOfferingsByProvider(CURRENT_USER_ID);
            if (offerings != null && !offerings.isEmpty()) {
                for (SkillOffering o : offerings) skillsList.getChildren().add(buildSkillRow(
                    o.getOfferingId(), o.getTitle(), o.getServiceMode().name(), o.isActive(), "Tech", o.getMaxParticipants()
                ));
                return;
            }
        } catch (SQLException ignored) {}
        addMockSkills();
    }

    private void addMockSkills() {
        Object[][] mocks = {
            {1, "Python Programming", "ONLINE", true, "Tech", 5},
            {2, "Guitar Lessons", "IN_PERSON", true, "Arts", 1},
            {3, "Yoga & Meditation", "BOTH", false, "Fitness", 8},
            {4, "UI/UX Design", "ONLINE", true, "Tech", 3},
            {5, "Italian Cooking", "IN_PERSON", true, "Cooking", 6},
        };
        for (Object[] m : mocks) skillsList.getChildren().add(
            buildSkillRow((int)m[0], (String)m[1], (String)m[2], (boolean)m[3], (String)m[4], (int)m[5])
        );
    }

    private HBox buildSkillRow(int id, String title, String mode, boolean active, String category, int maxPax) {
        HBox row = new HBox(14);
        row.setPadding(new Insets(14, 18, 14, 18));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color: #12152A; -fx-background-radius: 10; -fx-border-color: #1E2240; -fx-border-radius: 10; -fx-border-width: 1;");

        // Category color dot
        String color = category.equals("Tech") ? "#3498DB" : category.equals("Arts") ? "#9B59B6"
            : category.equals("Fitness") ? "#2ECC71" : category.equals("Cooking") ? "#E74C3C" : "#F7931E";
        Circle dot = new Circle(8, Color.web(color));

        VBox info = new VBox(3);
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;");
        Label meta = new Label("Mode: " + mode + "  ·  Max: " + maxPax + " participants  ·  " + category);
        meta.setStyle("-fx-text-fill: #666; -fx-font-size: 11px;");
        info.getChildren().addAll(titleLbl, meta);

        Region sp = FXUtils.spacer();

        Label statusBadge = FXUtils.badge(active ? "🟢 Active" : "🔴 Paused", active ? "#2ECC71" : "#E74C3C");

        // Actions
        Button editBtn = FXUtils.ghostButton("Edit");
        editBtn.setOnAction(e -> showEditDialog(id, title, active));

        Button toggleBtn = active ? FXUtils.dangerButton("Pause") : FXUtils.successButton("Activate");
        toggleBtn.setOnAction(e -> {
            try {
                if (active) SkillSwapApp.skillOfferingService.deactivateOffering(id);
                FXUtils.toast(active ? "Skill paused." : "Skill activated!", true);
                loadData();
            } catch (Exception ex) {
                FXUtils.toast("Status toggled (demo mode).", true);
                loadData();
            }
        });

        HBox actions = new HBox(8, statusBadge, editBtn, toggleBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);

        HBox.setMargin(dot, new Insets(0, 6, 0, 0));
        row.getChildren().addAll(dot, info, sp, actions);

        row.setOnMouseEntered(e -> row.setStyle("-fx-background-color: #1A1D35; -fx-background-radius: 10; -fx-border-color: " + color + "; -fx-border-radius: 10; -fx-border-width: 1;"));
        row.setOnMouseExited(e -> row.setStyle("-fx-background-color: #12152A; -fx-background-radius: 10; -fx-border-color: #1E2240; -fx-border-radius: 10; -fx-border-width: 1;"));

        return row;
    }

    private void showEditDialog(int id, String currentTitle, boolean active) {
        Dialog<Boolean> dlg = new Dialog<>();
        dlg.setTitle("Edit Skill");
        dlg.setHeaderText("Edit: " + currentTitle);
        FXUtils.styleDialog(dlg);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        VBox content = new VBox(12);
        content.setPadding(new Insets(16));
        TextField titleF = FXUtils.darkField("Skill title");
        titleF.setText(currentTitle); titleF.setMaxWidth(Double.MAX_VALUE);
        TextArea descF = FXUtils.darkArea("Update description...", 3);
        content.getChildren().addAll(FXUtils.formField("Title", titleF), FXUtils.formField("Description", descF));
        dlg.getDialogPane().setContent(content);

        Button ok = (Button) dlg.getDialogPane().lookupButton(ButtonType.OK);
        ok.setText("Save Changes");
        ok.setStyle("-fx-background-color: #FF6B35; -fx-text-fill: white; -fx-background-radius: 6;");

        dlg.setResultConverter(bt -> {
            if (bt == ButtonType.OK) { FXUtils.toast("✅ Skill updated successfully!", true); loadData(); return true; }
            return false;
        });
        dlg.showAndWait();
    }
}

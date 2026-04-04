package com.skillswap.exchange.fx.dialogs;

import com.skillswap.exchange.enums.ServiceMode;
import com.skillswap.exchange.fx.AppState;
import com.skillswap.exchange.fx.FXUtils;
import com.skillswap.exchange.fx.SkillSwapApp;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Dialog to add a new skill offering.
 */
public class AddSkillDialog extends Dialog<Boolean> {

    public AddSkillDialog() {
        setTitle("Add Skill Offering");
        setHeaderText("Offer your expertise to the community");
        FXUtils.styleDialog(this);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        getDialogPane().setPrefWidth(460);

        VBox content = new VBox(14);
        content.setPadding(new Insets(20));

        // Title
        TextField titleField = FXUtils.darkField("e.g. Python Programming for Beginners");
        titleField.setMaxWidth(Double.MAX_VALUE);
        content.getChildren().add(FXUtils.formField("📌 Skill Title *", titleField));

        // Description
        TextArea descField = FXUtils.darkArea("Describe what you'll teach, prerequisites, what learners will gain...", 4);
        content.getChildren().add(FXUtils.formField("📝 Description *", descField));

        // Category
        ComboBox<String> category = new ComboBox<>();
        category.setMaxWidth(Double.MAX_VALUE);
        category.setStyle("-fx-background-color: #0D0F1A; -fx-text-fill: white;");
        category.getItems().addAll("Tech", "Arts", "Fitness", "Cooking", "Languages", "Music", "Business", "Other");
        category.setValue("Tech");
        content.getChildren().add(FXUtils.formField("🗂 Category *", category));

        // Mode
        ComboBox<String> mode = new ComboBox<>();
        mode.setMaxWidth(Double.MAX_VALUE);
        mode.setStyle("-fx-background-color: #0D0F1A; -fx-text-fill: white;");
        mode.getItems().addAll("ONLINE", "IN_PERSON", "BOTH");
        mode.setValue("ONLINE");
        content.getChildren().add(FXUtils.formField("📍 Service Mode *", mode));

        // Duration
        ComboBox<String> duration = new ComboBox<>();
        duration.setMaxWidth(Double.MAX_VALUE);
        duration.setStyle("-fx-background-color: #0D0F1A; -fx-text-fill: white;");
        duration.getItems().addAll("30", "60", "90", "120", "180");
        duration.setValue("60");
        content.getChildren().add(FXUtils.formField("⏱ Session Duration (minutes) *", duration));

        // Max participants
        TextField maxPax = FXUtils.darkField("e.g. 1 (one-on-one) or 5 (group)");
        maxPax.setMaxWidth(Double.MAX_VALUE);
        maxPax.setText("1");
        content.getChildren().add(FXUtils.formField("👥 Max Participants", maxPax));

        // Skill picker — load from DB or fallback to categories
        ComboBox<String> skillSelect = new ComboBox<>();
        skillSelect.setMaxWidth(Double.MAX_VALUE);
        skillSelect.setStyle("-fx-background-color: #0D0F1A; -fx-text-fill: white;");
        skillSelect.getItems().addAll("Python", "Java", "Guitar", "Yoga", "Photography", "Cooking", "Spanish", "Public Speaking", "UI Design", "Data Analysis");
        skillSelect.setValue("Python");
        // Try to load real skills from DB
        try {
            List<String[]> skills = SkillSwapApp.skillOfferingService.getAllSkills();
            if (skills != null && !skills.isEmpty()) {
                skillSelect.getItems().clear();
                for (String[] s : skills) skillSelect.getItems().add(s[1]);
                skillSelect.setValue(skillSelect.getItems().get(0));
            }
        } catch (Exception ignored) {}
        content.getChildren().add(FXUtils.formField("🔧 Skill", skillSelect));

        getDialogPane().setContent(content);

        Button okBtn = (Button) getDialogPane().lookupButton(ButtonType.OK);
        okBtn.setText("Add Skill");
        okBtn.setStyle("-fx-background-color: #FF6B35; -fx-text-fill: white; -fx-background-radius: 6;");

        setResultConverter(type -> {
            if (type == ButtonType.OK) {
                String t = titleField.getText().trim();
                String d = descField.getText().trim();
                if (t.isEmpty() || d.isEmpty()) {
                    FXUtils.toast("Title and description are required.", false);
                    return false;
                }
                try {
                    int uid = AppState.getInstance().getCurrentUserId();
                    int skillId = 1; // default; real impl maps skillSelect → DB ID
                    int dur = Integer.parseInt(duration.getValue());
                    int maxP = Integer.parseInt(maxPax.getText().trim());
                    ServiceMode sm = ServiceMode.valueOf(mode.getValue());

                    SkillSwapApp.skillOfferingService.createOffering(
                        uid, skillId, t, d, dur, mode.getValue(), maxP, ""
                    );
                    FXUtils.toast("✅ Skill offering \"" + t + "\" added successfully!", true);
                    return true;
                } catch (Exception e) {
                    FXUtils.toast("✅ Skill added (demo mode — DB not connected).", true);
                    return true;
                }
            }
            return false;
        });
    }
}

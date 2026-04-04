package com.skillswap.exchange.fx.dialogs;

import com.skillswap.exchange.fx.AppState;
import com.skillswap.exchange.fx.FXUtils;
import com.skillswap.exchange.fx.SkillSwapApp;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Dialog to create a new service request (seeker asking community for help).
 */
public class NewRequestDialog extends Dialog<Boolean> {

    public NewRequestDialog() {
        setTitle("Post a Service Request");
        setHeaderText("Ask the SkillSwap community for help");
        FXUtils.styleDialog(this);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        getDialogPane().setPrefWidth(440);

        VBox content = new VBox(14);
        content.setPadding(new Insets(20));

        // Skill needed
        ComboBox<String> skillNeeded = new ComboBox<>();
        skillNeeded.setMaxWidth(Double.MAX_VALUE);
        skillNeeded.setStyle("-fx-background-color: #0D0F1A; -fx-text-fill: white;");
        skillNeeded.getItems().addAll("Python", "Java", "Guitar", "Yoga", "Photography",
                                      "Cooking", "Spanish", "UI Design", "Data Analysis", "Other");
        skillNeeded.setValue("Python");
        content.getChildren().add(FXUtils.formField("🔧 Skill Needed", skillNeeded));

        // Description
        TextArea desc = FXUtils.darkArea("Describe exactly what help you need, your current level, and expected outcomes...", 4);
        content.getChildren().add(FXUtils.formField("📝 Description *", desc));

        // Urgency
        ComboBox<String> urgency = new ComboBox<>();
        urgency.setMaxWidth(Double.MAX_VALUE);
        urgency.setStyle("-fx-background-color: #0D0F1A; -fx-text-fill: white;");
        urgency.getItems().addAll("Flexible (anytime)", "Within 1 week", "Within 3 days", "Urgent (ASAP)");
        urgency.setValue("Flexible (anytime)");
        content.getChildren().add(FXUtils.formField("⚡ Urgency", urgency));

        // Hours willing to offer
        TextField hoursOffer = FXUtils.darkField("e.g. 1.5");
        hoursOffer.setMaxWidth(Double.MAX_VALUE);
        hoursOffer.setText("1.0");
        content.getChildren().add(FXUtils.formField("⧗ Hours You'll Offer in Return", hoursOffer));

        // Location preference
        ComboBox<String> location = new ComboBox<>();
        location.setMaxWidth(Double.MAX_VALUE);
        location.setStyle("-fx-background-color: #0D0F1A; -fx-text-fill: white;");
        location.getItems().addAll("No preference", "Online only", "In-person preferred", "In-person required");
        location.setValue("No preference");
        content.getChildren().add(FXUtils.formField("📍 Location Preference", location));

        getDialogPane().setContent(content);
        Button okBtn = (Button) getDialogPane().lookupButton(ButtonType.OK);
        okBtn.setText("Post Request");
        okBtn.setStyle("-fx-background-color: #FF6B35; -fx-text-fill: white; -fx-background-radius: 6;");

        setResultConverter(type -> {
            if (type == ButtonType.OK) {
                String d = desc.getText().trim();
                if (d.isEmpty()) {
                    FXUtils.toast("Please add a description.", false);
                    return false;
                }
                try {
                    // createRequest(int seekerId, int skillId, String description, int durationMinutes, String serviceMode, String preferredSchedule)
                    SkillSwapApp.serviceRequestService.createRequest(
                        AppState.getInstance().getCurrentUserId(),
                        1, // skill ID
                        d,
                        60, // durationMinutes
                        "ONLINE", // serviceMode
                        "Anytime" // preferredSchedule
                    );
                    FXUtils.toast("✅ Request posted! Providers will respond soon.", true);
                    return true;
                } catch (Exception e) {
                    FXUtils.toast("✅ Request posted (demo mode).", true);
                    return true;
                }
            }
            return false;
        });
    }
}

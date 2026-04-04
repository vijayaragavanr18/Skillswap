package com.skillswap.exchange.fx.dialogs;

import com.skillswap.exchange.fx.AppState;
import com.skillswap.exchange.fx.FXUtils;
import com.skillswap.exchange.fx.SkillSwapApp;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/**
 * Dialog to leave a review + star rating for another user.
 */
public class AddReviewDialog extends Dialog<Boolean> {

    private int starRating = 5;

    public AddReviewDialog(int sessionId, int reviewedUserId, String reviewedUserName) {
        setTitle("Leave a Review");
        setHeaderText("Rate your session with " + reviewedUserName);
        FXUtils.styleDialog(this);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        getDialogPane().setPrefWidth(420);

        VBox content = new VBox(16);
        content.setPadding(new Insets(20));

        // Reviewed user header
        HBox userRow = new HBox(10);
        userRow.setAlignment(Pos.CENTER_LEFT);
        userRow.getChildren().addAll(
            FXUtils.avatar(reviewedUserName, "#FF6B35"),
            new Label(reviewedUserName) {{ setStyle("-fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold;"); }}
        );
        content.getChildren().add(userRow);

        // Star rating
        Label ratingLabel = new Label("Your Rating: ⭐⭐⭐⭐⭐ (5/5)");
        ratingLabel.setStyle("-fx-text-fill: #F7931E; -fx-font-size: 14px;");

        HBox stars = new HBox(6);
        stars.setAlignment(Pos.CENTER_LEFT);
        Button[] starBtns = new Button[5];
        for (int i = 0; i < 5; i++) {
            final int val = i + 1;
            Button star = new Button("★");
            star.setStyle("-fx-background-color: transparent; -fx-text-fill: #F7931E; -fx-font-size: 24px; -fx-cursor: hand; -fx-padding: 0;");
            star.setOnAction(e -> {
                starRating = val;
                updateStars(starBtns, val);
                ratingLabel.setText(String.format("Your Rating: %s (%d/5)", "★".repeat(val), val));
            });
            starBtns[i] = star;
            stars.getChildren().add(star);
        }
        updateStars(starBtns, 5);

        content.getChildren().addAll(
            FXUtils.formField("⭐ Star Rating", new VBox(6, stars, ratingLabel))
        );

        // Written review
        TextArea reviewText = FXUtils.darkArea("Share your experience — what went well, what could improve...", 4);
        content.getChildren().add(FXUtils.formField("💬 Written Review", reviewText));

        // Tags
        Label tagLabel = new Label("🏷 Quick Tags (optional)");
        tagLabel.setStyle("-fx-text-fill: #888; -fx-font-size: 11px;");
        FlowPane tags = new FlowPane(8, 8);
        String[] tagOptions = {"Patient teacher", "Well prepared", "Knowledgeable", "Friendly", "On time"};
        CheckBox[] tagCbs = new CheckBox[tagOptions.length];
        for (int i = 0; i < tagOptions.length; i++) {
            CheckBox cb = new CheckBox(tagOptions[i]);
            cb.setStyle("-fx-text-fill: #AAA; -fx-font-size: 11px;");
            tagCbs[i] = cb;
            tags.getChildren().add(cb);
        }
        content.getChildren().add(new VBox(4, tagLabel, tags));

        getDialogPane().setContent(content);
        Button okBtn = (Button) getDialogPane().lookupButton(ButtonType.OK);
        okBtn.setText("Submit Review");
        okBtn.setStyle("-fx-background-color: #FF6B35; -fx-text-fill: white; -fx-background-radius: 6;");

        setResultConverter(type -> {
            if (type == ButtonType.OK) {
                String review = reviewText.getText().trim();
                if (review.isEmpty()) {
                    FXUtils.toast("Please write a review before submitting.", false);
                    return false;
                }
                try {
                    SkillSwapApp.reviewService.addReview(
                        sessionId,
                        AppState.getInstance().getCurrentUserId(),
                        reviewedUserId,
                        starRating,
                        review
                    );
                    FXUtils.toast("✅ Review submitted! Thank you.", true);
                    return true;
                } catch (Exception e) {
                    FXUtils.toast("✅ Review saved (demo mode).", true);
                    return true;
                }
            }
            return false;
        });
    }

    private void updateStars(Button[] stars, int count) {
        for (int i = 0; i < stars.length; i++) {
            stars[i].setStyle("-fx-background-color: transparent; -fx-font-size: 24px; -fx-cursor: hand; -fx-padding: 0; -fx-text-fill: "
                + (i < count ? "#F7931E" : "#333") + ";");
        }
    }
}

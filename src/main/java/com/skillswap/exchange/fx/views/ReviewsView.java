package com.skillswap.exchange.fx.views;

import com.skillswap.exchange.fx.AppState;
import com.skillswap.exchange.fx.FXUtils;
import com.skillswap.exchange.fx.SkillSwapApp;
import com.skillswap.exchange.fx.dialogs.AddReviewDialog;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

public class ReviewsView extends BorderPane {

    private VBox reviewList;

    public ReviewsView() {
        setStyle("-fx-background-color: #0D0F1A;");
        setPadding(new Insets(24));
        VBox content = new VBox(20);
        content.setFillWidth(true);
        content.getChildren().addAll(buildHeader(), buildScoreCard(), buildReviewSection());
        setCenter(content);
        loadData();
    }

    private HBox buildHeader() {
        HBox h = new HBox(); h.setAlignment(Pos.CENTER_LEFT);
        Label title = FXUtils.pageTitle("★  Trust Score & Reviews");
        Region sp = FXUtils.spacer();
        Button leaveBtn = FXUtils.primaryButton("+ Leave a Review");
        leaveBtn.setOnAction(e -> new AddReviewDialog(1, 2, "Alice M.").showAndWait().ifPresent(ok -> { if (ok) loadData(); }));
        h.getChildren().addAll(title, sp, leaveBtn);
        return h;
    }

    private HBox buildScoreCard() {
        HBox row = new HBox(20); row.setFillHeight(true);

        // Main score card
        VBox main = FXUtils.card();
        main.setPrefWidth(280);
        main.setStyle(main.getStyle() + " -fx-border-color: #F7931E; -fx-border-width: 1.5; -fx-padding: 24;");
        main.setAlignment(Pos.CENTER_LEFT);

        // Star rating from service
        double rating = 4.8;
        try {
            rating = SkillSwapApp.reviewService.getAverageRating(AppState.getInstance().getCurrentUserId());
        } catch (Exception ignored) {}

        Label stars = new Label(getStarStr(rating));
        stars.setStyle("-fx-text-fill: #F7931E; -fx-font-size: 26px;");
        Label score = new Label(String.format("%.1f / 5.0", rating) + "  ⭐");
        score.setStyle("-fx-text-fill: white; -fx-font-size: 36px; -fx-font-weight: bold;");
        Label based = new Label("Based on 45 reviews  ·  96% recommend");
        based.setStyle("-fx-text-fill: #888; -fx-font-size: 12px;");
        main.getChildren().addAll(stars, score, based);

        // breakdown
        VBox breakdown = FXUtils.card(); HBox.setHgrow(breakdown, Priority.ALWAYS);
        breakdown.getChildren().add(FXUtils.sectionTitle("Rating Breakdown"));
        int[][] bars = {{5, 80}, {4, 12}, {3, 5}, {2, 2}, {1, 1}};
        for (int[] b : bars) {
            HBox brow = new HBox(8); brow.setAlignment(Pos.CENTER_LEFT);
            Label starLbl = new Label(b[0] + "★");
            starLbl.setStyle("-fx-text-fill: #F7931E; -fx-font-size: 12px;"); starLbl.setMinWidth(24);
            ProgressBar pb = new ProgressBar(b[1] / 100.0);
            pb.setPrefWidth(180); pb.setPrefHeight(10);
            pb.setStyle("-fx-accent: #F7931E;");
            Label pct = new Label(b[1] + "%"); pct.setStyle("-fx-text-fill: #666; -fx-font-size: 11px;");
            brow.getChildren().addAll(starLbl, pb, pct);
            breakdown.getChildren().add(brow);
        }

        // Kudos tags
        VBox kudos = FXUtils.card(); kudos.setPrefWidth(200);
        kudos.getChildren().add(FXUtils.sectionTitle("🏷 Top Tags"));
        String[][] tags = {{"Patient teacher", "#2ECC71"}, {"Knowledgeable", "#3498DB"}, {"On time", "#F7931E"}, {"Friendly", "#9B59B6"}};
        for (String[] tag : tags) kudos.getChildren().add(FXUtils.badge("✦  " + tag[0], tag[1]));

        row.getChildren().addAll(main, breakdown, kudos);
        return row;
    }

    private String getStarStr(double rating) {
        int full = (int) rating;
        return "★".repeat(full) + (rating - full >= 0.5 ? "½" : "") + "☆".repeat(5 - full - (rating - full >= 0.5 ? 1 : 0));
    }

    private VBox buildReviewSection() {
        VBox section = new VBox(12); VBox.setVgrow(section, Priority.ALWAYS);
        HBox hdr = new HBox(); hdr.setAlignment(Pos.CENTER_LEFT);
        Label title = FXUtils.sectionTitle("📝  Reviews Received");
        Region sp = FXUtils.spacer();
        ComboBox<String> sort = new ComboBox<>();
        sort.getItems().addAll("Most Recent", "Highest Rated", "Lowest Rated");
        sort.setValue("Most Recent"); sort.setStyle("-fx-background-color: #12152A; -fx-text-fill: white;");
        hdr.getChildren().addAll(title, sp, sort);

        reviewList = new VBox(10); VBox.setVgrow(reviewList, Priority.ALWAYS);
        section.getChildren().addAll(hdr, reviewList);
        return section;
    }

    private void loadData() {
        reviewList.getChildren().clear();
        try {
            List<String[]> reviews = SkillSwapApp.reviewService.getReviewsForUser(AppState.getInstance().getCurrentUserId());
            if (reviews != null && !reviews.isEmpty()) {
                for (String[] r : reviews) reviewList.getChildren().add(buildReviewCard(r[0], r[1], r[2], 5.0));
                return;
            }
        } catch (Exception ignored) {}
        addMockReviews();
    }

    private void addMockReviews() {
        Object[][] reviews = {
            {"Alice M.", "Python Programming", "Sarah is an exceptional teacher! Very patient and explains concepts so clearly. Highly recommend.", 5},
            {"Bob K.", "Guitar Lesson", "Amazing energy and passion for teaching. I learned fingerpicking in just one session!", 5},
            {"Carol S.", "Yoga & Wellness", "Very professional and a calming presence. Will definitely book again.", 4},
            {"David R.", "Cooking Class", "Wonderful instructor — the pasta came out perfect! Really enjoyed the session.", 5},
        };
        for (Object[] r : reviews) reviewList.getChildren().add(
            buildReviewCard((String)r[0], (String)r[1], (String)r[2], (double)(int)r[3])
        );
    }

    private VBox buildReviewCard(String reviewer, String skillTitle, String comment, double rating) {
        VBox card = FXUtils.card();

        HBox header = new HBox(10); header.setAlignment(Pos.CENTER_LEFT);
        StackPane avatar = FXUtils.avatar(reviewer, "#FF6B35");
        VBox info = new VBox(2);
        Label name = new Label(reviewer); name.setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;");
        Label skill = new Label("Session: " + skillTitle); skill.setStyle("-fx-text-fill: #888; -fx-font-size: 11px;");
        info.getChildren().addAll(name, skill);
        Region sp = FXUtils.spacer();
        Label stars = new Label("★".repeat((int)rating) + (rating % 1 >= 0.5 ? "½" : ""));
        stars.setStyle("-fx-text-fill: #F7931E; -fx-font-size: 14px;");
        header.getChildren().addAll(avatar, info, sp, stars);

        Label commentLbl = new Label("\"" + comment + "\"");
        commentLbl.setWrapText(true);
        commentLbl.setStyle("-fx-text-fill: #AAA; -fx-font-size: 12px; -fx-font-style: italic;");

        // Endorse button
        Button endorseBtn = new Button("👍 Endorse");
        endorseBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #3498DB; -fx-border-color: #3498DB; -fx-border-radius: 6; -fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 4 10;");
        endorseBtn.setOnAction(e -> {
            try { SkillSwapApp.reviewService.addEndorsement(AppState.getInstance().getCurrentUserId(), 2, reviewer + "'s session"); }
            catch (Exception ex) { /* demo */ }
            FXUtils.toast("👍 Endorsement sent!", true);
        });

        card.getChildren().addAll(header, commentLbl, endorseBtn);
        return card;
    }
}

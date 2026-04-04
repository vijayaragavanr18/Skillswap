package com.skillswap.exchange.fx.views;

import com.skillswap.exchange.fx.AppState;
import com.skillswap.exchange.fx.FXUtils;
import com.skillswap.exchange.fx.SkillSwapApp;
import com.skillswap.exchange.fx.dialogs.BookingDialog;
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

public class BrowseSkillsView extends BorderPane {

    private FlowPane cardGrid;
    private TextField searchField;
    private String activeCategory = null;

    public BrowseSkillsView() {
        setStyle("-fx-background-color: #0D0F1A;");
        setPadding(new Insets(24));
        VBox content = new VBox(20);
        content.setFillWidth(true);
        content.getChildren().addAll(buildHeader(), buildFilters(), buildGrid());
        setCenter(content);
        loadData(null);
    }

    private HBox buildHeader() {
        HBox h = new HBox(12); h.setAlignment(Pos.CENTER_LEFT);
        Label title = FXUtils.pageTitle("⌕  Browse Skills");
        Region sp = FXUtils.spacer();
        searchField = FXUtils.darkField("Search title, category, provider...");
        searchField.setPrefWidth(300);
        searchField.textProperty().addListener((obs, o, val) -> loadData(val.isBlank() ? null : val));
        h.getChildren().addAll(title, sp, searchField);
        return h;
    }

    private HBox buildFilters() {
        HBox row = new HBox(8); row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label("Filter:"); lbl.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");
        row.getChildren().add(lbl);

        String[] filters = {"All", "Tech", "Arts", "Fitness", "Cooking", "Languages", "Music", "Business"};
        ToggleGroup tg = new ToggleGroup();
        for (String f : filters) {
            ToggleButton tb = new ToggleButton(f);
            tb.setToggleGroup(tg);
            if (f.equals("All")) tb.setSelected(true);
            tb.setStyle("-fx-background-color: #12152A; -fx-text-fill: #888; -fx-background-radius: 20; -fx-padding: 5 14; -fx-border-color: #1E2240; -fx-border-radius: 20; -fx-cursor: hand;");
            tb.selectedProperty().addListener((obs, o, selected) -> {
                if (selected) {
                    tb.setStyle("-fx-background-color: #FF6B35; -fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 5 14; -fx-cursor: hand;");
                    activeCategory = f.equals("All") ? null : f;
                    loadData(searchField.getText().isBlank() ? null : searchField.getText());
                } else {
                    tb.setStyle("-fx-background-color: #12152A; -fx-text-fill: #888; -fx-background-radius: 20; -fx-padding: 5 14; -fx-border-color: #1E2240; -fx-border-radius: 20; -fx-cursor: hand;");
                }
            });
            row.getChildren().add(tb);
        }
        return row;
    }

    private ScrollPane buildGrid() {
        cardGrid = new FlowPane(16, 16);
        cardGrid.setPadding(new Insets(4));
        ScrollPane sp = new ScrollPane(cardGrid);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(sp, Priority.ALWAYS);
        return sp;
    }

    private void loadData(String search) {
        cardGrid.getChildren().clear();
        try {
            List<SkillOffering> all = activeCategory != null
                ? SkillSwapApp.skillOfferingService.getOfferingsByCategory(activeCategory)
                : SkillSwapApp.skillOfferingService.getAllActiveOfferings();

            if (all != null && !all.isEmpty()) {
                for (SkillOffering o : all) {
                    if (search != null && !o.getTitle().toLowerCase().contains(search.toLowerCase())) continue;
                    cardGrid.getChildren().add(makeCard(o.getOfferingId(), o.getTitle(), o.getServiceMode().name(),
                        "Provider #" + o.getProviderId(), "Tech", "#3498DB", "★ 4.8", "1.0 hr"));
                }
                return;
            }
        } catch (SQLException ignored) {}
        addMockCards(search);
    }

    private void addMockCards(String search) {
        String[][] mocks = {
            {"Python Programming", "Online", "Alice M.", "Tech", "#3498DB", "★ 4.9", "2.0 hrs"},
            {"Guitar Lessons", "In-Person", "Bob K.", "Arts", "#9B59B6", "★ 4.8", "1.0 hr"},
            {"Yoga & Meditation", "Both", "Carol S.", "Fitness", "#2ECC71", "★ 5.0", "1.5 hrs"},
            {"Italian Cooking", "In-Person", "David R.", "Cooking", "#E74C3C", "★ 4.7", "2.0 hrs"},
            {"UI/UX Design", "Online", "Eva L.", "Tech", "#FF6B35", "★ 4.9", "1.0 hr"},
            {"Spanish Language", "Online", "Frank J.", "Languages", "#F7931E", "★ 4.6", "1.0 hr"},
            {"Photography", "In-Person", "Grace H.", "Arts", "#E91E63", "★ 4.8", "2.5 hrs"},
            {"Data Analysis", "Online", "Henry W.", "Tech", "#00BCD4", "★ 4.7", "1.5 hrs"},
        };
        for (String[] m : mocks) {
            if (search != null && !m[0].toLowerCase().contains(search.toLowerCase()) && !m[3].toLowerCase().contains(search.toLowerCase())) continue;
            if (activeCategory != null && !m[3].equalsIgnoreCase(activeCategory)) continue;
            cardGrid.getChildren().add(makeCard(1, m[0], m[1], m[2], m[3], m[4], m[5], m[6]));
        }
    }

    private VBox makeCard(int offeringId, String title, String mode, String provider, String cat, String accent, String rating, String duration) {
        VBox card = new VBox(10);
        card.setPrefWidth(230);
        card.setPadding(new Insets(18));
        card.setStyle("-fx-background-color: #12152A; -fx-background-radius: 14; -fx-border-color: #1E2240; -fx-border-radius: 14; -fx-border-width: 1; -fx-cursor: hand;");

        Label catBadge = FXUtils.badge(cat, accent);
        catBadge.setStyle(catBadge.getStyle() + " -fx-font-size: 9px;");

        // Avatar + provider
        StackPane av = FXUtils.avatar(provider, accent);
        Label provLbl = new Label(provider); provLbl.setStyle("-fx-text-fill: #888; -fx-font-size: 11px;");
        HBox provRow = new HBox(8, av, provLbl); provRow.setAlignment(Pos.CENTER_LEFT);

        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        titleLbl.setWrapText(true);

        Label modeLbl = new Label("📍 " + mode);
        modeLbl.setStyle("-fx-text-fill: #666; -fx-font-size: 11px;");

        HBox meta = new HBox(12,
            new Label(rating) {{ setStyle("-fx-text-fill: #F7931E; -fx-font-size: 12px;"); }},
            new Label("⧗ " + duration) {{ setStyle("-fx-text-fill: #3498DB; -fx-font-size: 12px;"); }}
        );

        Button bookBtn = FXUtils.primaryButton("Book Session");
        bookBtn.setMaxWidth(Double.MAX_VALUE);
        bookBtn.setOnAction(e -> new BookingDialog(offeringId, 2, title).showAndWait());

        card.getChildren().addAll(catBadge, provRow, titleLbl, modeLbl, meta, bookBtn);

        card.setOnMouseEntered(e -> {
            card.setStyle("-fx-background-color: #1A1D35; -fx-background-radius: 14; -fx-border-color: " + accent + "; -fx-border-radius: 14; -fx-border-width: 1.5; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, " + accent + ", 14, 0.3, 0, 4);");
            ScaleTransition sc = new ScaleTransition(Duration.millis(120), card); sc.setToX(1.03); sc.setToY(1.03); sc.play();
        });
        card.setOnMouseExited(e -> {
            card.setStyle("-fx-background-color: #12152A; -fx-background-radius: 14; -fx-border-color: #1E2240; -fx-border-radius: 14; -fx-border-width: 1; -fx-cursor: hand;");
            ScaleTransition sc = new ScaleTransition(Duration.millis(120), card); sc.setToX(1.0); sc.setToY(1.0); sc.play();
        });

        return card;
    }
}

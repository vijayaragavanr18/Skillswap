package com.skillswap.exchange.fx.views;

import com.skillswap.exchange.fx.AppState;
import com.skillswap.exchange.fx.FXUtils;
import com.skillswap.exchange.fx.SkillSwapApp;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

public class CommunityView extends BorderPane {

    public CommunityView() {
        setStyle("-fx-background-color: #0D0F1A;");
        setPadding(new Insets(24));
        VBox content = new VBox(20);
        content.setFillWidth(true);

        HBox header = new HBox(); header.setAlignment(Pos.CENTER_LEFT);
        Label title = FXUtils.pageTitle("⊕  Community");
        Region sp = FXUtils.spacer();
        Button createCircleBtn = FXUtils.primaryButton("+ Create Circle");
        createCircleBtn.setOnAction(e -> showCreateCircleDialog());
        Button createEventBtn = FXUtils.ghostButton("+ Host Event");
        createEventBtn.setOnAction(e -> showCreateEventDialog());
        header.getChildren().addAll(title, sp, new HBox(10, createCircleBtn, createEventBtn));

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabs, Priority.ALWAYS);

        tabs.getTabs().addAll(
            new Tab("🔵 Skill Circles", buildCirclesTab()),
            new Tab("📅 Events", buildEventsTab()),
            new Tab("💬 Discussions", buildDiscussionsTab()),
            new Tab("🏆 Success Stories", buildStoriesTab())
        );

        content.getChildren().addAll(header, tabs);
        setCenter(content);
    }

    private ScrollPane buildCirclesTab() {
        VBox list = new VBox(12); list.setPadding(new Insets(16));
        list.setStyle("-fx-background-color: #0D0F1A;");

        // Load from service
        try {
            List<String[]> circles = SkillSwapApp.communityService.getSkillCircles();
            if (circles != null && !circles.isEmpty()) {
                for (String[] c : circles) list.getChildren().add(buildCircleCard(Integer.parseInt(c[0]), c[1], c[2], c[3], "#3498DB", false));
                return scroll(list);
            }
        } catch (Exception ignored) {}

        // Mock
        Object[][] mocks = {
            {1, "Digital Artists Collective", "Share, critique, and grow together as digital creators.", "42 members", "#9B59B6"},
            {2, "Python Learners Hub", "From basics to advanced Python — all levels welcome!", "87 members", "#3498DB"},
            {3, "Fitness & Wellness Circle", "Daily motivation, workout plans, and wellness tips.", "31 members", "#2ECC71"},
            {4, "Language Exchange Club", "Practice languages with native speakers worldwide.", "55 members", "#F7931E"},
        };
        for (Object[] m : mocks)
            list.getChildren().add(buildCircleCard((int)m[0], (String)m[1], (String)m[2], (String)m[3], (String)m[4], false));

        return scroll(list);
    }

    private VBox buildCircleCard(int id, String name, String desc, String members, String accent, boolean joined) {
        VBox card = FXUtils.card();

        HBox header = new HBox(10); header.setAlignment(Pos.CENTER_LEFT);
        Label name_ = new Label(name); name_.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        Region sp = FXUtils.spacer();
        Label membersLbl = FXUtils.badge(members, accent);
        header.getChildren().addAll(name_, sp, membersLbl);

        Label descLbl = new Label(desc); descLbl.setWrapText(true); descLbl.setStyle("-fx-text-fill: #888; -fx-font-size: 12px;");

        HBox actRow = new HBox(10); actRow.setAlignment(Pos.CENTER_RIGHT);
        Button viewBtn = FXUtils.ghostButton("View");
        Button joinBtn = joined ? FXUtils.dangerButton("Leave") : FXUtils.successButton("Join Circle");
        joinBtn.setOnAction(e -> {
            try { SkillSwapApp.communityService.joinSkillCircle(id, AppState.getInstance().getCurrentUserId(), "member"); }
            catch (Exception ex) { /* demo */ }
            FXUtils.toast(joined ? "Left the circle." : "✅ You joined " + name + "!", true);
        });
        actRow.getChildren().addAll(viewBtn, joinBtn);

        card.getChildren().addAll(header, descLbl, actRow);
        return card;
    }

    private ScrollPane buildEventsTab() {
        VBox list = new VBox(12); list.setPadding(new Insets(16));
        list.setStyle("-fx-background-color: #0D0F1A;");

        try {
            List<String[]> events = SkillSwapApp.communityService.getUpcomingEvents();
            if (events != null && !events.isEmpty()) {
                for (String[] e : events) list.getChildren().add(buildEventCard(Integer.parseInt(e[0]), e[1], e[2], e[3], "#FF6B35"));
                return scroll(list);
            }
        } catch (Exception ignored) {}

        Object[][] mocks = {
            {1, "Guitar Jam Session", "Apr 10 · 6:00 PM  ·  Online", "Bob K.  ·  24 attending", "#F7931E"},
            {2, "Python Workshop", "Apr 12 · 3:00 PM  ·  Online", "Alice M.  ·  67 attending", "#3498DB"},
            {3, "Community Yoga", "Apr 14 · 8:00 AM  ·  Central Park", "Carol S.  ·  15 attending", "#2ECC71"},
            {4, "Photography Walk", "Apr 18 · 7:00 AM  ·  Downtown", "Grace H.  ·  9 attending", "#E91E63"},
        };
        for (Object[] m : mocks)
            list.getChildren().add(buildEventCard((int)m[0], (String)m[1], (String)m[2], (String)m[3], (String)m[4]));

        return scroll(list);
    }

    private VBox buildEventCard(int id, String name, String when, String meta, String accent) {
        VBox card = FXUtils.card();

        HBox header = new HBox(10); header.setAlignment(Pos.CENTER_LEFT);
        Label nameL = new Label(name); nameL.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        Region sp = FXUtils.spacer();
        Button rsvpBtn = FXUtils.primaryButton("RSVP");
        rsvpBtn.setStyle("-fx-background-color: " + accent + "; -fx-text-fill: white; -fx-background-radius: 8; -fx-cursor: hand; -fx-padding: 6 14;");
        rsvpBtn.setOnAction(e -> {
            try { SkillSwapApp.communityService.joinEvent(id, AppState.getInstance().getCurrentUserId()); }
            catch (Exception ex) { /* demo */ }
            FXUtils.toast("✅ You're going to " + name + "!", true);
        });
        header.getChildren().addAll(nameL, sp, rsvpBtn);

        Label whenL = new Label("🗓  " + when); whenL.setStyle("-fx-text-fill: #888; -fx-font-size: 12px;");
        Label metaL = new Label("👥  " + meta); metaL.setStyle("-fx-text-fill: #888; -fx-font-size: 12px;");
        card.getChildren().addAll(header, whenL, metaL);
        return card;
    }

    private ScrollPane buildDiscussionsTab() {
        VBox list = new VBox(12); list.setPadding(new Insets(16));
        list.setStyle("-fx-background-color: #0D0F1A;");

        Button newDiscBtn = FXUtils.ghostButton("+ Start Discussion");
        newDiscBtn.setOnAction(e -> FXUtils.toast("Discussion forum coming soon!", true));
        list.getChildren().add(new HBox(newDiscBtn));

        String[][] discussions = {
            {"Best resources to learn React in 2026?", "Alice M.", "12 replies", "Tech Tips"},
            {"How do you handle session no-shows?", "Bob K.", "8 replies", "Community"},
            {"Tips for teaching yoga online?", "Carol S.", "5 replies", "Fitness"},
        };
        for (String[] d : discussions) {
            VBox card = FXUtils.card();
            Label t = new Label(d[0]); t.setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;"); t.setWrapText(true);
            Label meta = new Label("By " + d[1] + "  ·  " + d[2] + "  ·  " + d[3]);
            meta.setStyle("-fx-text-fill: #888; -fx-font-size: 11px;");
            Button viewDisc = FXUtils.ghostButton("View Thread");
            viewDisc.setOnAction(e -> FXUtils.toast("Thread: " + d[0] + "\nBy " + d[1], true));
            HBox row = new HBox(10, new VBox(4, t, meta), FXUtils.spacer(), viewDisc);
            row.setAlignment(Pos.CENTER_LEFT); card.getChildren().add(row);
            list.getChildren().add(card);
        }
        return scroll(list);
    }

    private ScrollPane buildStoriesTab() {
        VBox list = new VBox(12); list.setPadding(new Insets(16));
        list.setStyle("-fx-background-color: #0D0F1A;");

        try {
            List<String[]> stories = SkillSwapApp.communityService.getSuccessStories();
            if (stories != null && !stories.isEmpty()) {
                for (String[] s : stories) {
                    VBox card = FXUtils.card();
                    Label t = new Label(s[1]); t.setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;");
                    Label body = new Label(s[2]); body.setWrapText(true); body.setStyle("-fx-text-fill: #AAA; -fx-font-size: 12px;");
                    card.getChildren().addAll(t, body);
                    list.getChildren().add(card);
                }
                return scroll(list);
            }
        } catch (Exception ignored) {}

        String[][] stories = {
            {"From Zero to Developer in 3 Months", "Alice M.", "I joined SkillSwap knowing almost nothing about coding. After 12 sessions with John, I landed my first dev internship!"},
            {"Teaching Guitar Changed My Life", "Bob K.", "I was about to give up the guitar when a student told me I'd inspired them to start. That feedback was priceless."},
        };
        for (String[] s : stories) {
            VBox card = FXUtils.card();
            card.setStyle(card.getStyle().replace("#1E2240", "#F7931E").replace("border-width: 1", "border-width: 1.5"));
            Label t = new Label("🏆  " + s[0]); t.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
            Label author = new Label("— " + s[1]); author.setStyle("-fx-text-fill: #F7931E; -fx-font-size: 11px;");
            Label body = new Label(s[2]); body.setWrapText(true); body.setStyle("-fx-text-fill: #AAA; -fx-font-size: 12px; -fx-font-style: italic;");
            card.getChildren().addAll(t, author, body);
            list.getChildren().add(card);
        }
        return scroll(list);
    }

    private ScrollPane scroll(VBox content) {
        ScrollPane sp = new ScrollPane(content); sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent; -fx-background: #0D0F1A;");
        return sp;
    }

    private void showCreateCircleDialog() {
        Dialog<Boolean> dlg = new Dialog<>(); dlg.setTitle("Create Skill Circle");
        FXUtils.styleDialog(dlg);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        VBox c = new VBox(12); c.setPadding(new Insets(16));
        TextField nameF = FXUtils.darkField("Circle name"); nameF.setMaxWidth(Double.MAX_VALUE);
        TextArea descF = FXUtils.darkArea("What is this circle about?", 3);
        ComboBox<String> cat = new ComboBox<>(); cat.setMaxWidth(Double.MAX_VALUE);
        cat.getItems().addAll("Tech", "Arts", "Fitness", "Languages", "Cooking", "Business");
        cat.setValue("Tech"); cat.setStyle("-fx-background-color: #0D0F1A; -fx-text-fill: white;");
        c.getChildren().addAll(FXUtils.formField("Circle Name", nameF), FXUtils.formField("Description", descF), FXUtils.formField("Category", cat));
        dlg.getDialogPane().setContent(c);
        Button ok = (Button) dlg.getDialogPane().lookupButton(ButtonType.OK);
        ok.setText("Create Circle"); ok.setStyle("-fx-background-color: #FF6B35; -fx-text-fill: white; -fx-background-radius: 6;");
        dlg.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                try { SkillSwapApp.communityService.createSkillCircle(nameF.getText(), descF.getText(), cat.getValue(), AppState.getInstance().getCurrentUserId()); }
                catch (Exception ex) { /* demo */ }
                FXUtils.toast("✅ Circle \"" + nameF.getText() + "\" created!", true);
                return true;
            }
            return false;
        });
        dlg.showAndWait();
    }

    private void showCreateEventDialog() {
        Dialog<Boolean> dlg = new Dialog<>(); dlg.setTitle("Host an Event");
        FXUtils.styleDialog(dlg);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        VBox c = new VBox(12); c.setPadding(new Insets(16));
        TextField titleF = FXUtils.darkField("Event title"); titleF.setMaxWidth(Double.MAX_VALUE);
        TextArea descF = FXUtils.darkArea("What happens at this event?", 3);
        DatePicker datePicker = FXUtils.darkDate("Event date");
        c.getChildren().addAll(FXUtils.formField("Title", titleF), FXUtils.formField("Description", descF), FXUtils.formField("Date", datePicker));
        dlg.getDialogPane().setContent(c);
        Button ok = (Button) dlg.getDialogPane().lookupButton(ButtonType.OK);
        ok.setText("Create Event"); ok.setStyle("-fx-background-color: #FF6B35; -fx-text-fill: white; -fx-background-radius: 6;");
        dlg.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                FXUtils.toast("✅ Event \"" + titleF.getText() + "\" created!", true);
                return true;
            }
            return false;
        });
        dlg.showAndWait();
    }
}

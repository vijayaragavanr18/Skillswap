package com.skillswap.exchange.fx.views;

import com.skillswap.exchange.fx.AppState;
import com.skillswap.exchange.fx.FXUtils;
import com.skillswap.exchange.fx.SkillSwapApp;
import com.skillswap.exchange.fx.dialogs.NewRequestDialog;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class RequestsView extends BorderPane {

    private VBox requestList;

    public RequestsView() {
        setStyle("-fx-background-color: #0D0F1A;");
        setPadding(new Insets(24));
        VBox content = new VBox(20);
        content.setFillWidth(true);
        content.getChildren().addAll(buildHeader(), buildTabs());
        setCenter(content);
    }

    private HBox buildHeader() {
        HBox h = new HBox(); h.setAlignment(Pos.CENTER_LEFT);
        Label title = FXUtils.pageTitle("✉  Service Requests");
        Region sp = FXUtils.spacer();
        Button newBtn = FXUtils.primaryButton("+ Post Request");
        newBtn.setOnAction(e -> new NewRequestDialog().showAndWait().ifPresent(ok -> { if (ok) loadData("All"); }));
        h.getChildren().addAll(title, sp, newBtn);
        return h;
    }

    private TabPane buildTabs() {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setStyle("-fx-background-color: #12152A;");
        VBox.setVgrow(tabs, Priority.ALWAYS);

        requestList = new VBox(10);

        Tab incoming = new Tab("📥 Incoming", buildScrollable(requestList, "incoming"));
        Tab myPosts = new Tab("📤 My Requests", buildScrollable(new VBox(10) {{ getChildren().addAll(
            buildAddItems()); }}, "mine"));
        Tab open = new Tab("🌐 Open Market", buildScrollable(buildOpenMarket(), "open"));

        tabs.getTabs().addAll(incoming, myPosts, open);
        tabs.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) loadData(n.getText());
        });
        loadData("Incoming");
        return tabs;
    }

    private ScrollPane buildScrollable(VBox list, String key) {
        ScrollPane sp = new ScrollPane(list); sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent; -fx-background: #0D0F1A;");
        sp.setPadding(new Insets(12));
        return sp;
    }

    private void loadData(String tab) {
        requestList.getChildren().clear();
        // Try DB first
        try {
            var reqs = SkillSwapApp.serviceRequestService.getOpenRequests();
            if (reqs != null && !reqs.isEmpty()) {
                for (var r : reqs) {
                    requestList.getChildren().add(buildRequestCard(
                        r.getRequestId(), "Skill Request #" + r.getRequestId(), r.getDescription(), "Pending", "#F7931E", "Unknown"
                    ));
                }
                return;
            }
        } catch (Exception e) { /* fall through to mock */ }
        addMockRequests();
    }

    private void addMockRequests() {
        Object[][] mocks = {
            {1, "Alice wants Python help", "Need help learning OOP in Python. 2 hour session.", "Pending", "#F7931E", "Alice M."},
            {2, "Bob wants Guitar session", "Learning fingerstyle guitar — I'm a beginner. 1hr session.", "Pending", "#F7931E", "Bob K."},
            {3, "Carol — Yoga request", "Looking for morning yoga 3x per week. Can offer cooking lessons.", "Accepted", "#2ECC71", "Carol S."},
            {4, "David — Cooking class", "Want to learn pasta from scratch. Will teach guitar in return.", "Declined", "#E74C3C", "David R."},
        };
        for (Object[] m : mocks) {
            requestList.getChildren().add(buildRequestCard(
                (int)m[0], (String)m[1], (String)m[2], (String)m[3], (String)m[4], (String)m[5]
            ));
        }
    }

    private VBox buildRequestCard(int id, String title, String desc, String status, String accent, String from) {
        VBox card = FXUtils.card();

        HBox header = new HBox(10); header.setAlignment(Pos.CENTER_LEFT);
        Circle dot = new Circle(7, Color.web(accent));
        VBox info = new VBox(3);
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;");
        Label fromLbl = new Label("From: " + from);
        fromLbl.setStyle("-fx-text-fill: #666; -fx-font-size: 11px;");
        info.getChildren().addAll(titleLbl, fromLbl);
        Region sp = FXUtils.spacer();
        Label statusBadge = FXUtils.badge(status, accent);
        header.getChildren().addAll(dot, info, sp, statusBadge);

        Label descLbl = new Label(desc);
        descLbl.setWrapText(true);
        descLbl.setStyle("-fx-text-fill: #999; -fx-font-size: 12px;");

        card.getChildren().addAll(header, descLbl);

        // Action buttons only for Pending
        if (status.equals("Pending")) {
            HBox actions = new HBox(10);
            actions.setAlignment(Pos.CENTER_RIGHT);

            Button acceptBtn = FXUtils.successButton("✓ Accept & Book");
            acceptBtn.setOnAction(e -> {
                try {
                    SkillSwapApp.serviceRequestService.updateRequestStatus(
                        id, com.skillswap.exchange.enums.RequestStatus.IN_PROGRESS
                    );
                } catch (Exception ex) { /* demo */ }
                FXUtils.toast("✅ You've accepted this request! Schedule a session.", true);
                loadData("Incoming");
            });

            Button declineBtn = FXUtils.dangerButton("✗ Decline");
            declineBtn.setOnAction(e -> {
                Alert conf = new Alert(Alert.AlertType.CONFIRMATION, "Decline this request?", ButtonType.YES, ButtonType.NO);
                conf.setHeaderText(null); conf.setTitle("SkillSwap");
                conf.showAndWait().ifPresent(bt -> {
                    if (bt == ButtonType.YES) {
                        try {
                            SkillSwapApp.serviceRequestService.updateRequestStatus(id, com.skillswap.exchange.enums.RequestStatus.CANCELLED);
                        } catch (Exception ex) { /* demo */ }
                        FXUtils.toast("Request declined.", false);
                        loadData("Incoming");
                    }
                });
            });
            actions.getChildren().addAll(acceptBtn, declineBtn);
            card.getChildren().add(actions);
        }

        return card;
    }

    private java.util.List<javafx.scene.Node> buildAddItems() {
        String[][] myReqs = {
            {"Learn Spanish — 2 hrs/week", "Open", "#3498DB", "Frank J. responded"},
            {"Guitar beginner help needed", "Fulfilled", "#2ECC71", "Bob K. is teaching me"},
        };
        java.util.List<javafx.scene.Node> list = new java.util.ArrayList<>();
        for (String[] r : myReqs) {
            VBox card = FXUtils.card();
            Label t = new Label(r[0]); t.setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;");
            HBox row = new HBox(10, t, FXUtils.spacer(), FXUtils.badge(r[1], r[2]));
            Label note = new Label(r[3]); note.setStyle("-fx-text-fill: #888; -fx-font-size: 11px;");
            card.getChildren().addAll(row, note);
            list.add(card);
        }
        return list;
    }

    private VBox buildOpenMarket() {
        VBox v = new VBox(10);
        v.setPadding(new Insets(12));
        String[][] open = {
            {"Need Data Analysis tutor", "Henry W.", "1 week", "#00BCD4"},
            {"Looking for Yoga instructor", "Grace H.", "ASAP", "#E91E63"},
            {"Photography basics wanted", "Nina P.", "Flexible", "#FF6B35"},
        };
        for (String[] o : open) {
            VBox card = FXUtils.card();
            Label t = new Label(o[0]); t.setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;");
            Label meta = new Label("By: " + o[1] + "  ·  Urgency: " + o[2]);
            meta.setStyle("-fx-text-fill: #888; -fx-font-size: 11px;");
            Button offerBtn = FXUtils.primaryButton("Offer Help");
            offerBtn.setOnAction(e -> FXUtils.toast("✅ Offer sent to " + o[1] + "!", true));
            HBox row = new HBox(10, new VBox(3, t, meta), FXUtils.spacer(), offerBtn);
            row.setAlignment(Pos.CENTER_LEFT);
            card.getChildren().add(row);
            v.getChildren().add(card);
        }
        return v;
    }
}

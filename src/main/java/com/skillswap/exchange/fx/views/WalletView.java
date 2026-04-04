package com.skillswap.exchange.fx.views;

import com.skillswap.exchange.fx.AppState;
import com.skillswap.exchange.fx.FXUtils;
import com.skillswap.exchange.fx.SkillSwapApp;
import com.skillswap.exchange.fx.dialogs.TransferDialog;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.util.List;

public class WalletView extends BorderPane {

    private Label balanceLabel;
    private VBox txList;

    public WalletView() {
        setStyle("-fx-background-color: #0D0F1A;");
        setPadding(new Insets(24));
        VBox content = new VBox(20);
        content.setFillWidth(true);
        content.getChildren().addAll(buildHeader(), buildHeroRow(), buildTransactionSection());
        setCenter(content);
        loadData();
    }

    private HBox buildHeader() {
        HBox h = new HBox(); h.setAlignment(Pos.CENTER_LEFT);
        Label title = FXUtils.pageTitle("⧗  Time Wallet");
        Region sp = FXUtils.spacer();
        Button txBtn = FXUtils.primaryButton("Transfer Credits");
        txBtn.setOnAction(e -> { new TransferDialog().showAndWait(); loadData(); });
        h.getChildren().addAll(title, sp, txBtn);
        return h;
    }

    private HBox buildHeroRow() {
        HBox row = new HBox(20); row.setFillHeight(true);

        // Balance hero card
        VBox hero = new VBox(10);
        hero.setPadding(new Insets(28, 32, 28, 32));
        hero.setStyle("-fx-background-color: #1A0D00; -fx-background-radius: 18; -fx-border-color: #F7931E; -fx-border-radius: 18; -fx-border-width: 1;");
        hero.setPrefWidth(340);

        Label balTitle = new Label("Current Balance");
        balTitle.setStyle("-fx-text-fill: #F7931E; -fx-font-size: 12px;");

        balanceLabel = new Label("12.5 hrs");
        balanceLabel.setStyle("-fx-text-fill: white; -fx-font-size: 42px; -fx-font-weight: bold; -fx-font-family: 'Courier New';");

        // Count-up animation
        final double[] v = {0};
        double target = AppState.getInstance().getCurrentBalance();
        Timeline counter = new Timeline(new KeyFrame(Duration.millis(22), e -> {
            v[0] = Math.min(v[0] + target / 45, target);
            balanceLabel.setText(String.format("%.1f hrs", v[0]));
        }));
        counter.setCycleCount(50); counter.play();

        Label subLbl = new Label("⟳  Lifetime earned: 45.0 hrs  |  Spent: 32.5 hrs");
        subLbl.setStyle("-fx-text-fill: #888; -fx-font-size: 11px;");

        HBox actions = new HBox(10);
        Button sendBtn = FXUtils.primaryButton("Send Credits");
        sendBtn.setOnAction(e -> { new TransferDialog().showAndWait(); loadData(); });
        Button earnBtn = FXUtils.ghostButton("How to Earn");
        earnBtn.setOnAction(e -> FXUtils.toast("Offer a skill session to earn credits!\nEach hour taught = 1 time credit.", true));
        actions.getChildren().addAll(sendBtn, earnBtn);

        hero.getChildren().addAll(balTitle, balanceLabel, subLbl, actions);

        // Mini stat cards
        VBox stats = new VBox(12); HBox.setHgrow(stats, Priority.ALWAYS);
        stats.getChildren().addAll(
            miniStat("↑ Earned This Month", "8.5 hrs", "#2ECC71", "#002C10"),
            miniStat("↓ Spent This Month", "3.0 hrs", "#E74C3C", "#2C0000"),
            miniStat("⟳ Pending Settlement", "2.5 hrs", "#3498DB", "#001A2C"),
            miniStat("🎁 Bonus Credits", "1.5 hrs", "#9B59B6", "#1A002C")
        );

        row.getChildren().addAll(hero, stats);
        return row;
    }

    private VBox miniStat(String label, String value, String accent, String bg) {
        VBox c = new VBox(4); c.setPadding(new Insets(14, 18, 14, 18));
        c.setStyle(String.format("-fx-background-color: %s; -fx-background-radius: 10; -fx-border-color: %s; -fx-border-radius: 10; -fx-border-width: 1;", bg, accent));
        HBox.setHgrow(c, Priority.ALWAYS); c.setPrefWidth(0);
        Label l = new Label(label); l.setStyle("-fx-text-fill: #888; -fx-font-size: 11px;");
        Label v = new Label(value); v.setStyle("-fx-text-fill: " + accent + "; -fx-font-size: 18px; -fx-font-weight: bold;");
        c.getChildren().addAll(l, v);
        return c;
    }

    private VBox buildTransactionSection() {
        VBox section = new VBox(12); VBox.setVgrow(section, Priority.ALWAYS);
        HBox hdr = new HBox(); hdr.setAlignment(Pos.CENTER_LEFT);
        Label title = FXUtils.sectionTitle("📋  Transaction History");
        Region sp = FXUtils.spacer();
        ComboBox<String> filter = new ComboBox<>();
        filter.getItems().addAll("All", "Earned", "Spent");
        filter.setValue("All");
        filter.setStyle("-fx-background-color: #12152A; -fx-text-fill: white;");
        filter.setOnAction(e -> loadData());
        hdr.getChildren().addAll(title, sp, filter);

        txList = new VBox(8); VBox.setVgrow(txList, Priority.ALWAYS);
        section.getChildren().addAll(hdr, txList);
        return section;
    }

    private void loadData() {
        // Update balance label
        try {
            double bal = SkillSwapApp.timeWalletService.getBalance(AppState.getInstance().getCurrentUserId());
            balanceLabel.setText(String.format("%.1f hrs", bal));
            AppState.getInstance().setCurrentBalance(bal);
        } catch (Exception ignored) {}

        txList.getChildren().clear();
        try {
            List<String[]> txns = SkillSwapApp.timeWalletService.getTransactionHistory(AppState.getInstance().getCurrentUserId());
            if (txns != null && !txns.isEmpty()) {
                for (String[] t : txns) txList.getChildren().add(buildTxRow(t[0], t[1], t[2], t[3]));
                return;
            }
        } catch (Exception ignored) {}
        addMockTransactions();
    }

    private void addMockTransactions() {
        Object[][] txns = {
            {"Python Session with Alice", "+2.0 hrs", "Apr 3, 2026", "#2ECC71"},
            {"Yoga Class with Carol", "-1.5 hrs", "Apr 1, 2026", "#E74C3C"},
            {"Guitar Lesson with Bob", "+1.0 hr", "Mar 30, 2026", "#2ECC71"},
            {"Credits Transfer to David", "-0.5 hrs", "Mar 29, 2026", "#E74C3C"},
            {"UI Design Session with Eva", "+2.0 hrs", "Mar 28, 2026", "#2ECC71"},
            {"Cooking Class with David", "-2.0 hrs", "Mar 26, 2026", "#E74C3C"},
            {"Bonus Credits (Community)", "+1.5 hrs", "Mar 24, 2026", "#9B59B6"},
        };
        for (Object[] t : txns)
            txList.getChildren().add(buildTxRow((String)t[0], (String)t[1], (String)t[2], (String)t[3]));
    }

    private HBox buildTxRow(String desc, String amount, String date, String accent) {
        HBox row = new HBox(); row.setPadding(new Insets(12, 16, 12, 16));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color: #12152A; -fx-background-radius: 10; -fx-border-color: #1E2240; -fx-border-radius: 10; -fx-border-width: 1;");

        Circle dot = new Circle(5, Color.web(accent));
        HBox.setMargin(dot, new Insets(0, 12, 0, 0));

        Label descLbl = new Label(desc); descLbl.setStyle("-fx-text-fill: #CCC; -fx-font-size: 13px;");
        Region sp = FXUtils.spacer();
        Label dateLbl = new Label(date); dateLbl.setStyle("-fx-text-fill: #555; -fx-font-size: 11px; -fx-padding: 0 16 0 0;");
        Label amtLbl = new Label(amount);
        amtLbl.setStyle("-fx-text-fill: " + accent + "; -fx-font-size: 14px; -fx-font-weight: bold; -fx-font-family: 'Courier New';");

        row.getChildren().addAll(dot, descLbl, sp, dateLbl, amtLbl);
        row.setOnMouseEntered(e -> row.setStyle("-fx-background-color: #1A1D35; -fx-background-radius: 10; -fx-border-color: " + accent + "; -fx-border-radius: 10; -fx-border-width: 1;"));
        row.setOnMouseExited(e -> row.setStyle("-fx-background-color: #12152A; -fx-background-radius: 10; -fx-border-color: #1E2240; -fx-border-radius: 10; -fx-border-width: 1;"));
        return row;
    }
}

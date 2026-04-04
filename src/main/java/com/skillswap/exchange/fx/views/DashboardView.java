package com.skillswap.exchange.fx.views;

import com.skillswap.exchange.fx.AppState;
import com.skillswap.exchange.fx.FXUtils;
import com.skillswap.exchange.fx.SkillSwapApp;
import com.skillswap.exchange.fx.dialogs.AddSkillDialog;
import com.skillswap.exchange.fx.dialogs.BookingDialog;
import com.skillswap.exchange.fx.dialogs.TransferDialog;
import com.skillswap.exchange.models.scheduling.Booking;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Point3D;
import javafx.geometry.Pos;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

import java.util.List;

public class DashboardView extends BorderPane {

    private Label balanceLabel;
    private Label pendingLabel;
    private VBox sessionList;

    public DashboardView() {
        setStyle("-fx-background-color: #0D0F1A;");
        setPadding(new Insets(20));

        VBox content = new VBox(24);
        content.setFillWidth(true);
        content.getChildren().addAll(buildHeader(), buildMainRow(), buildBottomRow());
        setCenter(content);

        loadLiveData();
    }

    private HBox buildHeader() {
        HBox h = new HBox();
        h.setAlignment(Pos.CENTER_LEFT);

        VBox tb = new VBox(2);
        Label greet = new Label("Good Evening, " + AppState.getInstance().getCurrentUserName() + " 👋");
        greet.setStyle("-fx-text-fill: #666; -fx-font-size: 13px;");
        Label title = new Label("Your SkillSwap Hub");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 26px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI';");
        tb.getChildren().addAll(greet, title);

        Region sp = FXUtils.spacer();

        Button addBtn = FXUtils.primaryButton("+ Add Skill");
        addBtn.setOnAction(e -> new AddSkillDialog().showAndWait());
        Button transferBtn = FXUtils.ghostButton("⧗ Transfer Credits");
        transferBtn.setOnAction(e -> { new TransferDialog().showAndWait(); loadLiveData(); });

        Label live = new Label("● LIVE");
        live.setStyle("-fx-text-fill: #2ECC71; -fx-font-size: 12px; -fx-padding: 0 0 0 10;");
        FadeTransition pulse = new FadeTransition(Duration.millis(900), live);
        pulse.setFromValue(1); pulse.setToValue(0.2);
        pulse.setCycleCount(Animation.INDEFINITE); pulse.setAutoReverse(true); pulse.play();

        HBox actions = new HBox(10, addBtn, transferBtn, live);
        actions.setAlignment(Pos.CENTER_RIGHT);
        h.getChildren().addAll(tb, sp, actions);
        return h;
    }

    private HBox buildMainRow() {
        HBox row = new HBox(20);
        row.setFillHeight(true);
        SubScene s3d = build3DScene();
        HBox.setHgrow(s3d, Priority.ALWAYS);
        row.getChildren().addAll(s3d, buildStatPanel());
        return row;
    }

    private SubScene build3DScene() {
        Group world = new Group();
        world.getChildren().addAll(
            makeLight("#FF6B35", 220, -180, -250),
            makeLight("#004E89", -200, 120, -180),
            new AmbientLight(Color.web("#151830"))
        );

        // Central cube — Time Credits
        Box cube = new Box(58, 58, 58);
        cube.setMaterial(glowMat("#F7931E", 0.9));
        animRotate(cube, 4, new Point3D(1, 1, 0.5));
        ScaleTransition sc = new ScaleTransition(Duration.seconds(2), cube);
        sc.setFromX(1); sc.setToX(1.12); sc.setCycleCount(Animation.INDEFINITE); sc.setAutoReverse(true); sc.play();
        world.getChildren().add(cube);

        // Rings
        Cylinder ring1 = new Cylinder(88, 7); ring1.setMaterial(glowMat("#FF6B35", 0.7)); ring1.setTranslateZ(-40);
        animRotate(ring1, 6, new Point3D(0.3, 1, 0.2));
        Cylinder ring2 = new Cylinder(130, 5); ring2.setMaterial(glowMat("#004E89", 0.5)); ring2.setTranslateZ(-25);
        animRotate(ring2, 10, new Point3D(-0.5, 1, 0.3));
        world.getChildren().addAll(ring1, ring2);

        // Orbiting spheres
        addOrbit(world, 160, 18, "#2ECC71", 5.0, 0);
        addOrbit(world, 160, 16, "#E74C3C", 5.0, 120);
        addOrbit(world, 160, 20, "#9B59B6", 5.0, 240);

        PerspectiveCamera cam = new PerspectiveCamera(true);
        cam.setTranslateZ(-500); cam.setNearClip(0.1); cam.setFarClip(2000);

        SubScene sub = new SubScene(world, 650, 340, true, SceneAntialiasing.BALANCED);
        sub.setCamera(cam); sub.setFill(Color.TRANSPARENT);

        final double[] drag = {0, 0};
        Rotate rx = new Rotate(18, Rotate.X_AXIS), ry = new Rotate(0, Rotate.Y_AXIS);
        world.getTransforms().addAll(rx, ry);
        sub.setOnMousePressed(e -> { drag[0] = e.getSceneX(); drag[1] = e.getSceneY(); });
        sub.setOnMouseDragged(e -> {
            ry.setAngle(ry.getAngle() + (e.getSceneX() - drag[0]) * 0.4);
            rx.setAngle(rx.getAngle() - (e.getSceneY() - drag[1]) * 0.4);
            drag[0] = e.getSceneX(); drag[1] = e.getSceneY();
        });
        return sub;
    }

    private PointLight makeLight(String hex, double x, double y, double z) {
        PointLight l = new PointLight(Color.web(hex));
        l.setTranslateX(x); l.setTranslateY(y); l.setTranslateZ(z);
        return l;
    }

    private PhongMaterial glowMat(String hex, double b) {
        PhongMaterial m = new PhongMaterial();
        m.setDiffuseColor(Color.web(hex, b));
        m.setSpecularColor(Color.web(hex));
        m.setSpecularPower(28);
        return m;
    }

    private void animRotate(Node n, double secs, Point3D axis) {
        RotateTransition r = new RotateTransition(Duration.seconds(secs), n);
        r.setAxis(axis); r.setByAngle(360);
        r.setCycleCount(Animation.INDEFINITE); r.setInterpolator(Interpolator.LINEAR); r.play();
    }

    private void addOrbit(Group world, double r, double size, String color, double speed, double start) {
        Sphere sp = new Sphere(size);
        sp.setMaterial(glowMat(color, 0.85));
        world.getChildren().add(sp);
        final double[] a = {start};
        Timeline orbit = new Timeline(new KeyFrame(Duration.millis(16), e -> {
            a[0] += speed * 0.3;
            double rad = Math.toRadians(a[0]);
            sp.setTranslateX(Math.cos(rad) * r);
            sp.setTranslateZ(Math.sin(rad) * r - 40);
            sp.setTranslateY(Math.sin(rad * 1.5) * 28);
        }));
        orbit.setCycleCount(Animation.INDEFINITE);
        orbit.play();
    }

    private VBox buildStatPanel() {
        VBox panel = new VBox(12);
        panel.setPrefWidth(240);

        balanceLabel = new Label("Loading...");
        balanceLabel.setStyle("-fx-text-fill: #F7931E; -fx-font-size: 18px; -fx-font-weight: bold;");

        pendingLabel = new Label("...");
        pendingLabel.setStyle("-fx-text-fill: #E74C3C; -fx-font-size: 18px; -fx-font-weight: bold;");

        panel.getChildren().addAll(
            statCard("⧗", "Time Credits", balanceLabel, "#F7931E", "#2C1A00"),
            statCard("✦", "Skills Offered", new Label("8") {{ setStyle("-fx-text-fill: #3498DB; -fx-font-size: 18px; -fx-font-weight: bold;"); }}, "#3498DB", "#001A2C"),
            statCard("✉", "Pending Requests", pendingLabel, "#E74C3C", "#2C0000"),
            statCard("★", "Trust Score", new Label("4.8 / 5.0") {{ setStyle("-fx-text-fill: #2ECC71; -fx-font-size: 18px; -fx-font-weight: bold;"); }}, "#2ECC71", "#002C10")
        );
        return panel;
    }

    private VBox statCard(String icon, String title, Label valueLabel, String accent, String bg) {
        VBox c = new VBox(5);
        c.setPadding(new Insets(14, 18, 14, 18));
        c.setStyle(String.format("-fx-background-color: %s; -fx-background-radius: 12; -fx-border-color: %s; -fx-border-radius: 12; -fx-border-width: 1;", bg, accent));
        c.setPrefWidth(220);

        Label ico = new Label(icon);
        ico.setStyle("-fx-text-fill: " + accent + "; -fx-font-size: 20px;");
        Label ttl = new Label(title);
        ttl.setStyle("-fx-text-fill: #888; -fx-font-size: 11px;");

        c.getChildren().addAll(ico, ttl, valueLabel);
        c.setOnMouseEntered(e -> c.setStyle(String.format(
            "-fx-background-color: %s; -fx-background-radius: 12; -fx-border-color: %s; -fx-border-radius: 12; -fx-border-width: 2; -fx-effect: dropshadow(gaussian, %s, 14, 0.4, 0, 0);", bg, accent, accent)));
        c.setOnMouseExited(e -> c.setStyle(String.format(
            "-fx-background-color: %s; -fx-background-radius: 12; -fx-border-color: %s; -fx-border-radius: 12; -fx-border-width: 1;", bg, accent)));
        return c;
    }

    private HBox buildBottomRow() {
        HBox row = new HBox(16);

        // Upcoming sessions
        VBox sessCard = FXUtils.card();
        HBox.setHgrow(sessCard, Priority.ALWAYS);
        sessionList = new VBox(8);
        sessCard.getChildren().addAll(FXUtils.sectionTitle("📅 Upcoming Bookings"), sessionList);

        // Quick actions
        VBox quickCard = FXUtils.card();
        quickCard.setPrefWidth(240);
        quickCard.getChildren().add(FXUtils.sectionTitle("⚡ Quick Actions"));

        String[][] actions = {
            {"+ Book a Session", "#FF6B35"},
            {"+ Post Request", "#3498DB"},
            {"→ Transfer Credits", "#F7931E"},
            {"★ Leave Review", "#2ECC71"}
        };
        for (String[] a : actions) {
            Button b = new Button(a[0]);
            b.setMaxWidth(Double.MAX_VALUE);
            b.setStyle(String.format("-fx-background-color: %s22; -fx-text-fill: %s; -fx-border-color: %s; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 8 0; -fx-cursor: hand;", a[1], a[1], a[1]));
            if (a[0].contains("Book")) b.setOnAction(e -> new BookingDialog(1, 2, "Explore Skills").showAndWait());
            if (a[0].contains("Transfer")) b.setOnAction(e -> new TransferDialog().showAndWait());
            if (a[0].contains("Review")) b.setOnAction(e -> new com.skillswap.exchange.fx.dialogs.AddReviewDialog(1, 2, "Alice M.").showAndWait());
            if (a[0].contains("Request")) b.setOnAction(e -> new com.skillswap.exchange.fx.dialogs.NewRequestDialog().showAndWait());
            quickCard.getChildren().add(b);
        }

        row.getChildren().addAll(sessCard, quickCard);
        return row;
    }

    private void loadLiveData() {
        // Balance
        try {
            double bal = SkillSwapApp.timeWalletService.getBalance(AppState.getInstance().getCurrentUserId());
            balanceLabel.setText(String.format("%.1f hrs", bal));
            AppState.getInstance().setCurrentBalance(bal);
        } catch (Exception e) {
            balanceLabel.setText(String.format("%.1f hrs", AppState.getInstance().getCurrentBalance()));
        }

        // Pending requests
        try {
            var reqs = SkillSwapApp.serviceRequestService.getOpenRequests();
            pendingLabel.setText(String.valueOf(reqs != null ? reqs.size() : 0));
        } catch (Exception e) {
            pendingLabel.setText("3");
        }

        // Upcoming sessions
        sessionList.getChildren().clear();
        try {
            List<Booking> bookings = SkillSwapApp.bookingService.getUpcomingBookings(AppState.getInstance().getCurrentUserId());
            if (bookings != null && !bookings.isEmpty()) {
                for (Booking b : bookings) {
                    HBox row = new HBox(10);
                    Label lbl = new Label("• Booking #" + b.getBookingId() + " — " + b.getBookingDate());
                    lbl.setStyle("-fx-text-fill: #CCC; -fx-font-size: 12px;");
                    row.getChildren().add(lbl);
                    sessionList.getChildren().add(row);
                }
            } else {
                addMockSessions();
            }
        } catch (Exception e) {
            addMockSessions();
        }
    }

    private void addMockSessions() {
        String[][] sessions = {
            {"Python Tutorial with Alice", "Today 3:00 PM", "#3498DB"},
            {"Guitar Jam with Bob", "Tomorrow 11:00 AM", "#9B59B6"},
            {"Yoga with Carol", "Sat 8:00 AM", "#2ECC71"}
        };
        for (String[] s : sessions) {
            HBox row = new HBox(10); row.setAlignment(Pos.CENTER_LEFT);
            Circle dot = new Circle(5, Color.web(s[2]));
            Label lbl = new Label(s[0]); lbl.setStyle("-fx-text-fill: #CCC; -fx-font-size: 12px;");
            Region sp = FXUtils.spacer();
            Label time = new Label(s[1]); time.setStyle("-fx-text-fill: " + s[2] + "; -fx-font-size: 11px;");
            row.getChildren().addAll(dot, lbl, sp, time);
            sessionList.getChildren().add(row);
        }
    }
}

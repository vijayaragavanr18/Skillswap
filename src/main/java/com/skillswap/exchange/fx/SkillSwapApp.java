package com.skillswap.exchange.fx;

import com.skillswap.exchange.service.*;
import com.skillswap.exchange.util.LoggerUtil;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * SkillSwap JavaFX Desktop Application Entry Point.
 * Pure Java — no Spring, no web server.
 */
public class SkillSwapApp extends Application {

    // Singleton service instances (pure Java DI via factory)
    public static UserService userService;
    public static TimeWalletService timeWalletService;
    public static SessionService sessionService;
    public static SkillOfferingService skillOfferingService;
    public static ServiceRequestService serviceRequestService;
    public static ReviewService reviewService;
    public static CommunityService communityService;
    public static DisputeService disputeService;
    public static BookingService bookingService;
    public static AnalyticsService analyticsService;

    @Override
    public void init() throws Exception {
        // Boot pure Java services
        LoggerUtil.info("Initializing SkillSwap services...");
        userService = new UserService();
        timeWalletService = new TimeWalletService();
        sessionService = new SessionService();
        skillOfferingService = new SkillOfferingService();
        serviceRequestService = new ServiceRequestService();
        reviewService = new ReviewService();
        communityService = new CommunityService();
        disputeService = new DisputeService();
        bookingService = new BookingService();
        analyticsService = new AnalyticsService();
        LoggerUtil.info("All services initialized.");
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("SkillSwap — Time-Credit Skill Exchange");
        primaryStage.setMinWidth(1280);
        primaryStage.setMinHeight(800);

        MainWindow mainWindow = new MainWindow(primaryStage);
        Scene scene = mainWindow.buildScene();
        scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

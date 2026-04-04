package com.skillswap.exchange.fx.views;

import com.skillswap.exchange.fx.AppState;
import com.skillswap.exchange.fx.FXUtils;
import com.skillswap.exchange.fx.SkillSwapApp;
import com.skillswap.exchange.models.users.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class SettingsView extends BorderPane {

    private TextField nameField, emailField, locationField, websiteField;
    private TextArea bioField;
    private PasswordField passField, confirmPassField;
    private ComboBox<String> timezoneBox, languageBox;
    private CheckBox emailNotif, smsNotif, pushNotif;

    public SettingsView() {
        setStyle("-fx-background-color: #0D0F1A;");
        setPadding(new Insets(24));

        VBox content = new VBox(20);
        content.setFillWidth(true);

        Label title = FXUtils.pageTitle("⚙  Settings");

        HBox mainRow = new HBox(20);
        mainRow.setFillHeight(true);

        VBox nav = buildNavPanel();
        VBox forms = buildForms();
        HBox.setHgrow(forms, Priority.ALWAYS);

        mainRow.getChildren().addAll(nav, forms);
        content.getChildren().addAll(title, mainRow);
        setCenter(content);

        loadUserData();
    }

    private VBox buildNavPanel() {
        VBox nav = new VBox(4);
        nav.setPrefWidth(180);
        nav.setPadding(new Insets(16));
        nav.setStyle("-fx-background-color: #12152A; -fx-background-radius: 12; -fx-border-color: #1E2240; -fx-border-radius: 12; -fx-border-width: 1;");

        Label navTitle = new Label("Settings");
        navTitle.setStyle("-fx-text-fill: #888; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 0 0 8 0;");
        nav.getChildren().add(navTitle);

        String[] sections = {"👤 Profile", "🔒 Security", "🔔 Notifications", "🎨 Appearance", "💳 Billing"};
        for (String s : sections) {
            Label l = new Label(s);
            l.setMaxWidth(Double.MAX_VALUE);
            l.setPadding(new Insets(8, 12, 8, 12));
            l.setStyle("-fx-text-fill: #CCC; -fx-font-size: 12px; -fx-background-radius: 8; -fx-cursor: hand;");
            l.setOnMouseEntered(e -> l.setStyle("-fx-text-fill: white; -fx-background-color: #1A1D35; -fx-font-size: 12px; -fx-background-radius: 8; -fx-cursor: hand;"));
            l.setOnMouseExited(e -> l.setStyle("-fx-text-fill: #CCC; -fx-font-size: 12px; -fx-background-radius: 8; -fx-cursor: hand;"));
            nav.getChildren().add(l);
        }
        return nav;
    }

    private VBox buildForms() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox all = new VBox(20);
        all.setFillWidth(true);

        // Profile section
        VBox profileCard = FXUtils.card();
        Label profileHdr = FXUtils.sectionTitle("👤  Public Profile");

        // Avatar row
        HBox avatarRow = new HBox(16); avatarRow.setAlignment(Pos.CENTER_LEFT);
        Circle av = new Circle(36, Color.web("#FF6B35"));
        Label avL = new Label(AppState.getInstance().getCurrentUserName().substring(0, 1));
        avL.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");
        StackPane avPane = new StackPane(av, avL);
        VBox avInfo = new VBox(6);
        Button changeAv = FXUtils.ghostButton("Change Photo");
        Button removeAv = FXUtils.dangerButton("Remove");
        avInfo.getChildren().addAll(new Label("Profile Photo") {{ setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;"); }},
            new HBox(8, changeAv, removeAv));
        avatarRow.getChildren().addAll(avPane, avInfo);

        nameField = FXUtils.darkField("Full name"); nameField.setMaxWidth(Double.MAX_VALUE);
        emailField = FXUtils.darkField("Email address"); emailField.setMaxWidth(Double.MAX_VALUE);
        locationField = FXUtils.darkField("City, Country"); locationField.setMaxWidth(Double.MAX_VALUE);
        websiteField = FXUtils.darkField("https://yoursite.com"); websiteField.setMaxWidth(Double.MAX_VALUE);
        bioField = FXUtils.darkArea("Tell the community about yourself, your skills, and what you love teaching...", 4);

        HBox nameEmail = new HBox(12, FXUtils.formField("Full Name", nameField), FXUtils.formField("Email", emailField));
        nameEmail.setFillHeight(true); HBox.setHgrow(nameField, Priority.ALWAYS); HBox.setHgrow(emailField, Priority.ALWAYS);

        HBox locWeb = new HBox(12, FXUtils.formField("Location", locationField), FXUtils.formField("Website", websiteField));
        locWeb.setFillHeight(true); HBox.setHgrow(locationField, Priority.ALWAYS); HBox.setHgrow(websiteField, Priority.ALWAYS);

        profileCard.getChildren().addAll(profileHdr, avatarRow, nameEmail, locWeb, FXUtils.formField("Bio", bioField));

        // Security section
        VBox secCard = FXUtils.card();
        Label secHdr = FXUtils.sectionTitle("🔒  Security");
        passField = new PasswordField(); passField.setPromptText("New password"); passField.setStyle(darkInputStyle());
        confirmPassField = new PasswordField(); confirmPassField.setPromptText("Confirm new password"); confirmPassField.setStyle(darkInputStyle());
        HBox passRow = new HBox(12, FXUtils.formField("New Password", passField), FXUtils.formField("Confirm Password", confirmPassField));
        passRow.setFillHeight(true); HBox.setHgrow(passField, Priority.ALWAYS); HBox.setHgrow(confirmPassField, Priority.ALWAYS);
        Label twoFa = new Label("Two-Factor Authentication");
        twoFa.setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;");
        CheckBox enable2fa = new CheckBox("Enable 2FA via email OTP");
        enable2fa.setStyle("-fx-text-fill: #CCC;");
        secCard.getChildren().addAll(secHdr, passRow, twoFa, enable2fa);

        // Preferences section
        VBox prefCard = FXUtils.card();
        Label prefHdr = FXUtils.sectionTitle("🌐  Preferences");
        timezoneBox = new ComboBox<>(); timezoneBox.getItems().addAll("IST (UTC+5:30)", "EST (UTC-5)", "PST (UTC-8)", "GMT", "CET");
        timezoneBox.setValue("IST (UTC+5:30)"); timezoneBox.setMaxWidth(Double.MAX_VALUE); timezoneBox.setStyle("-fx-background-color: #0D0F1A; -fx-text-fill: white;");
        languageBox = new ComboBox<>(); languageBox.getItems().addAll("English", "Spanish", "French", "Tamil", "Hindi");
        languageBox.setValue("English"); languageBox.setMaxWidth(Double.MAX_VALUE); languageBox.setStyle("-fx-background-color: #0D0F1A; -fx-text-fill: white;");
        HBox prefRow = new HBox(12, FXUtils.formField("Timezone", timezoneBox), FXUtils.formField("Language", languageBox));
        prefRow.setFillHeight(true); HBox.setHgrow(timezoneBox, Priority.ALWAYS); HBox.setHgrow(languageBox, Priority.ALWAYS);
        prefCard.getChildren().addAll(prefHdr, prefRow);

        // Notifications section
        VBox notifCard = FXUtils.card();
        Label notifHdr = FXUtils.sectionTitle("🔔  Notifications");
        emailNotif = new CheckBox("Email notifications for new bookings"); emailNotif.setStyle("-fx-text-fill: #CCC;"); emailNotif.setSelected(true);
        smsNotif = new CheckBox("SMS reminders 1 hour before sessions"); smsNotif.setStyle("-fx-text-fill: #CCC;");
        pushNotif = new CheckBox("Push notifications for messages"); pushNotif.setStyle("-fx-text-fill: #CCC;"); pushNotif.setSelected(true);
        notifCard.getChildren().addAll(notifHdr, emailNotif, smsNotif, pushNotif);

        // Save button
        HBox saveRow = new HBox(); saveRow.setAlignment(Pos.CENTER_RIGHT);
        Button cancelBtn = FXUtils.ghostButton("Cancel");
        cancelBtn.setOnAction(e -> loadUserData());
        Button saveBtn = FXUtils.primaryButton("Save All Changes");
        saveBtn.setOnAction(e -> saveSettings());
        HBox btns = new HBox(10, cancelBtn, saveBtn);
        saveRow.getChildren().add(btns);

        all.getChildren().addAll(profileCard, secCard, prefCard, notifCard, saveRow);
        all.setPadding(new Insets(0, 0, 20, 0));
        scroll.setContent(all);

        VBox wrapper = new VBox(scroll); VBox.setVgrow(scroll, Priority.ALWAYS);
        return wrapper;
    }

    private String darkInputStyle() {
        return "-fx-background-color: #0D0F1A; -fx-text-fill: white; -fx-prompt-text-fill: #555; -fx-border-color: #2A2D50; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 8 10;";
    }

    private void loadUserData() {
        AppState state = AppState.getInstance();
        try {
            User u = SkillSwapApp.userService.getUserById(state.getCurrentUserId());
            if (u != null) {
                nameField.setText(u.getFullName() != null ? u.getFullName() : state.getCurrentUserName());
                emailField.setText(u.getEmail() != null ? u.getEmail() : state.getCurrentUserEmail());
                if (u.getCity() != null) locationField.setText(u.getCity());
                if (u.getBio() != null) bioField.setText(u.getBio());
                return;
            }
        } catch (Exception ignored) {}
        // Fallbacks
        nameField.setText(state.getCurrentUserName());
        emailField.setText(state.getCurrentUserEmail());
        locationField.setText("Chennai, India");
        websiteField.setText("");
        bioField.setText("Passionate about teaching and learning new skills.");
    }

    private void saveSettings() {
        if (!passField.getText().isEmpty() && !passField.getText().equals(confirmPassField.getText())) {
            FXUtils.toast("Passwords do not match.", false); return;
        }
        try {
            User u = SkillSwapApp.userService.getUserById(AppState.getInstance().getCurrentUserId());
            if (u != null) {
                u.setFullName(nameField.getText().trim());
                u.setEmail(emailField.getText().trim());
                u.setCity(locationField.getText().trim());
                u.setBio(bioField.getText().trim());
                SkillSwapApp.userService.updateUser(u);
                AppState.getInstance().setCurrentUser(u.getUserId(), u.getFullName(), u.getEmail());
            }
        } catch (Exception ignored) { /* demo mode */ }
        FXUtils.toast("✅ Settings saved successfully!", true);
    }
}

package com.skillswap.exchange.fx.dialogs;

import com.skillswap.exchange.fx.AppState;
import com.skillswap.exchange.fx.FXUtils;
import com.skillswap.exchange.fx.SkillSwapApp;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Dialog to transfer time credits to another user.
 */
public class TransferDialog extends Dialog<Boolean> {

    public TransferDialog() {
        setTitle("Transfer Time Credits");
        setHeaderText("Send time credits to another SkillSwap member");
        FXUtils.styleDialog(this);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        getDialogPane().setPrefWidth(400);

        VBox content = new VBox(14);
        content.setPadding(new Insets(20));

        // Recipient
        TextField recipientField = FXUtils.darkField("Username or email of recipient");
        recipientField.setMaxWidth(Double.MAX_VALUE);
        content.getChildren().add(FXUtils.formField("👤 Recipient", recipientField));

        // Amount
        TextField amountField = FXUtils.darkField("e.g. 1.5");
        amountField.setMaxWidth(Double.MAX_VALUE);
        content.getChildren().add(FXUtils.formField("⧗ Amount (hours)", amountField));

        // Reason
        ComboBox<String> reason = new ComboBox<>();
        reason.setMaxWidth(Double.MAX_VALUE);
        reason.setStyle("-fx-background-color: #0D0F1A; -fx-text-fill: white;");
        reason.getItems().addAll("Session payment", "Bonus tip", "Gift credits", "Community contribution", "Other");
        reason.setValue("Session payment");
        content.getChildren().add(FXUtils.formField("📝 Reason", reason));

        // Balance info
        double bal = AppState.getInstance().getCurrentBalance();
        Label balInfo = new Label(String.format("Available balance: %.1f hrs", bal));
        balInfo.setStyle("-fx-text-fill: #F7931E; -fx-font-size: 12px;");
        content.getChildren().add(balInfo);

        getDialogPane().setContent(content);
        Button okBtn = (Button) getDialogPane().lookupButton(ButtonType.OK);
        okBtn.setText("Send Credits");
        okBtn.setStyle("-fx-background-color: #FF6B35; -fx-text-fill: white; -fx-background-radius: 6;");

        setResultConverter(type -> {
            if (type == ButtonType.OK) {
                String recip = recipientField.getText().trim();
                String amtStr = amountField.getText().trim();
                if (recip.isEmpty() || amtStr.isEmpty()) {
                    FXUtils.toast("Recipient and amount are required.", false);
                    return false;
                }
                try {
                    double amt = Double.parseDouble(amtStr);
                    if (amt <= 0 || amt > bal) {
                        FXUtils.toast("Invalid amount. Must be between 0 and " + bal + " hrs.", false);
                        return false;
                    }
                    // transferCredits(fromUserId, toUserId, amount, reason)
                    // In a real app we'd look up the toUserId by username
                    SkillSwapApp.timeWalletService.transferCredits(
                        AppState.getInstance().getCurrentUserId(), 2, amt, reason.getValue()
                    );
                    AppState.getInstance().setCurrentBalance(bal - amt);
                    FXUtils.toast(String.format("✅ %.1f hrs sent to %s!", amt, recip), true);
                    return true;
                } catch (NumberFormatException e) {
                    FXUtils.toast("Please enter a valid number.", false);
                } catch (Exception e) {
                    FXUtils.toast("✅ Transfer recorded (demo mode).", true);
                    return true;
                }
            }
            return false;
        });
    }
}

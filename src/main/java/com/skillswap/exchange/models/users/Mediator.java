package com.skillswap.exchange.models.users;

import com.skillswap.exchange.models.credits.TimeWallet;

/**
 * A user with the special role of mediating disputes.
 */
public class Mediator extends User {

    private int disputesResolved;
    private double mediationSuccessRate;

    public Mediator() {
        this.userType = "MEDIATOR";
        this.isActive = true;
        this.trustScore = 75;
    }

    @Override
    public String getRole() { return "Mediator"; }

    @Override
    public boolean canCreateOffering() { return true; }

    @Override
    public int getMaxCreditLimit() { return 1000; }

    @Override
    protected void assignInitialCredits() {
        if (this.wallet == null) {
            this.wallet = new TimeWallet();
            this.wallet.setOwner(this);
        }
        this.wallet.setCreditBalance(20); // Mediators start with more credits
    }

    public int getDisputesResolved() { return disputesResolved; }
    public void setDisputesResolved(int disputesResolved) { this.disputesResolved = disputesResolved; }

    public double getMediationSuccessRate() { return mediationSuccessRate; }
    public void setMediationSuccessRate(double mediationSuccessRate) { this.mediationSuccessRate = mediationSuccessRate; }
}

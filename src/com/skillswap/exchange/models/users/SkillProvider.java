package com.skillswap.exchange.models.users;

import com.skillswap.exchange.models.credits.TimeWallet;

/**
 * A user focused on providing skills/services to others.
 */
public class SkillProvider extends User {

    private int totalSessionsProvided;
    private int totalHoursTaught;

    public SkillProvider() {
        this.userType = "PROVIDER";
        this.isActive = true;
        this.trustScore = 50;
    }

    @Override
    public String getRole() { return "Skill Provider"; }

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
        this.wallet.setCreditBalance(10);
    }

    public int getTotalSessionsProvided() { return totalSessionsProvided; }
    public void setTotalSessionsProvided(int totalSessionsProvided) { this.totalSessionsProvided = totalSessionsProvided; }

    public int getTotalHoursTaught() { return totalHoursTaught; }
    public void setTotalHoursTaught(int totalHoursTaught) { this.totalHoursTaught = totalHoursTaught; }
}

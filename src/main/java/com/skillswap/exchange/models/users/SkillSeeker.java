package com.skillswap.exchange.models.users;

import com.skillswap.exchange.models.credits.TimeWallet;

/**
 * A user focused on seeking/learning skills from others.
 */
public class SkillSeeker extends User {

    private int totalSessionsReceived;
    private int totalHoursLearned;

    public SkillSeeker() {
        this.userType = "SEEKER";
        this.isActive = true;
        this.trustScore = 50;
    }

    @Override
    public String getRole() { return "Skill Seeker"; }

    @Override
    public boolean canCreateOffering() { return false; }

    @Override
    public int getMaxCreditLimit() { return 500; }

    @Override
    protected void assignInitialCredits() {
        if (this.wallet == null) {
            this.wallet = new TimeWallet();
            this.wallet.setOwner(this);
        }
        this.wallet.setCreditBalance(15); // Seekers get slightly more to start
    }

    public int getTotalSessionsReceived() { return totalSessionsReceived; }
    public void setTotalSessionsReceived(int totalSessionsReceived) { this.totalSessionsReceived = totalSessionsReceived; }

    public int getTotalHoursLearned() { return totalHoursLearned; }
    public void setTotalHoursLearned(int totalHoursLearned) { this.totalHoursLearned = totalHoursLearned; }
}

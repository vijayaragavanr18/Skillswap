package com.skillswap.exchange.models.exchange;

import com.skillswap.exchange.enums.ExchangeType;

/**
 * A one-on-one skill exchange between two users.
 */
public class SkillExchange extends Exchange {
    private int skillOfferedId;
    private int skillRequestedId;

    public SkillExchange() {
        this.exchangeType = ExchangeType.ONE_ON_ONE;
        this.status = "PROPOSED";
    }

    @Override
    public void initiateExchange() {
        this.status = "IN_PROGRESS";
    }

    @Override
    public void completeExchange() {
        this.status = "COMPLETED";
    }

    @Override
    public int calculateTimeCredits() {
        return creditsInvolved > 0 ? creditsInvolved : 1;
    }

    public int getSkillOfferedId() { return skillOfferedId; }
    public void setSkillOfferedId(int skillOfferedId) { this.skillOfferedId = skillOfferedId; }

    public int getSkillRequestedId() { return skillRequestedId; }
    public void setSkillRequestedId(int skillRequestedId) { this.skillRequestedId = skillRequestedId; }
}

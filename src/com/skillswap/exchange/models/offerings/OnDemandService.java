package com.skillswap.exchange.models.offerings;

/**
 * An on-demand service offering.
 */
public class OnDemandService extends SkillOffering {
    private int responseTimeMinutes;
    private boolean isUrgentAvailable;

    public int getResponseTimeMinutes() { return responseTimeMinutes; }
    public void setResponseTimeMinutes(int responseTimeMinutes) { this.responseTimeMinutes = responseTimeMinutes; }

    public boolean isUrgentAvailable() { return isUrgentAvailable; }
    public void setUrgentAvailable(boolean urgentAvailable) { isUrgentAvailable = urgentAvailable; }
}

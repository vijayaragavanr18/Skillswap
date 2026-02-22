package com.skillswap.exchange.models.offerings;

/**
 * A general service offering (extends SkillOffering concept).
 */
public class ServiceOffering extends SkillOffering {
    private String serviceType;
    private boolean isRecurring;

    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }

    public boolean isRecurring() { return isRecurring; }
    public void setRecurring(boolean recurring) { isRecurring = recurring; }
}

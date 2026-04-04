package com.skillswap.exchange.models.exchange;

import com.skillswap.exchange.enums.ExchangeType;

/**
 * A service-based exchange (one user provides a service).
 */
public class ServiceExchange extends Exchange {
    private int serviceOfferingId;
    private String serviceDescription;

    public ServiceExchange() {
        this.exchangeType = ExchangeType.TASK_BASED;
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

    public int getServiceOfferingId() { return serviceOfferingId; }
    public void setServiceOfferingId(int serviceOfferingId) { this.serviceOfferingId = serviceOfferingId; }

    public String getServiceDescription() { return serviceDescription; }
    public void setServiceDescription(String serviceDescription) { this.serviceDescription = serviceDescription; }
}

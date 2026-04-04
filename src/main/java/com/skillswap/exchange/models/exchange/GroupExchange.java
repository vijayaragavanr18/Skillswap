package com.skillswap.exchange.models.exchange;

import com.skillswap.exchange.enums.ExchangeType;
import java.util.ArrayList;
import java.util.List;

/**
 * A group-based exchange (workshop or group session).
 */
public class GroupExchange extends Exchange {
    private List<Integer> participantIds;
    private int maxParticipants;

    public GroupExchange() {
        this.exchangeType = ExchangeType.GROUP;
        this.status = "PROPOSED";
        this.participantIds = new ArrayList<>();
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
        // Group sessions: credits divided among participants
        int total = creditsInvolved > 0 ? creditsInvolved : 1;
        return participantIds.isEmpty() ? total : total;
    }

    public List<Integer> getParticipantIds() { return participantIds; }
    public void setParticipantIds(List<Integer> participantIds) { this.participantIds = participantIds; }

    public void addParticipant(int userId) {
        if (participantIds.size() < maxParticipants) {
            participantIds.add(userId);
        }
    }

    public int getMaxParticipants() { return maxParticipants; }
    public void setMaxParticipants(int maxParticipants) { this.maxParticipants = maxParticipants; }
}

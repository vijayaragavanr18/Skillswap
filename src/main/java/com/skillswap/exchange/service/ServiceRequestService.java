package com.skillswap.exchange.service;

import com.skillswap.exchange.dao.impl.ServiceRequestDAOImpl;
import com.skillswap.exchange.enums.RequestStatus;
import com.skillswap.exchange.enums.ServiceMode;
import com.skillswap.exchange.models.requests.ServiceRequest;
import com.skillswap.exchange.util.LoggerUtil;

import java.sql.SQLException;
import java.util.List;

/**
 * Service layer for managing service requests.
 */
public class ServiceRequestService {
    private ServiceRequestDAOImpl requestDAO;

    public ServiceRequestService() {
        this.requestDAO = new ServiceRequestDAOImpl();
    }

    public ServiceRequest createRequest(int seekerId, int skillId, String description,
                                        int durationMinutes, String serviceMode,
                                        String preferredSchedule) throws SQLException {
        ServiceRequest request = new ServiceRequest();
        request.setSeekerId(seekerId);
        request.setSkillId(skillId);
        request.setDescription(description);
        request.setDurationMinutes(durationMinutes);
        try {
            request.setServiceMode(ServiceMode.valueOf(serviceMode.toUpperCase()));
        } catch (Exception e) {
            request.setServiceMode(ServiceMode.ONLINE);
        }
        request.setPreferredSchedule(preferredSchedule);
        request.setStatus(RequestStatus.OPEN);

        requestDAO.createRequest(request);
        LoggerUtil.info("Service request created: " + request.getRequestId() + " by seeker " + seekerId);
        return request;
    }

    public ServiceRequest getRequestById(int requestId) throws SQLException {
        return requestDAO.getRequestById(requestId);
    }

    public List<ServiceRequest> getRequestsBySeeker(int seekerId) throws SQLException {
        return requestDAO.getRequestsByUser(seekerId);
    }

    public List<ServiceRequest> getOpenRequests() throws SQLException {
        return requestDAO.getOpenRequests();
    }

    public void updateRequestStatus(int requestId, RequestStatus newStatus) throws SQLException {
        ServiceRequest request = requestDAO.getRequestById(requestId);
        if (request == null) {
            throw new IllegalArgumentException("Request not found: " + requestId);
        }
        if (!request.getStatus().canTransitionTo(newStatus)) {
            throw new IllegalStateException("Cannot transition from " + request.getStatus() + " to " + newStatus);
        }
        request.setStatus(newStatus);
        requestDAO.updateRequest(request);
        LoggerUtil.info("Request " + requestId + " status updated to " + newStatus);
    }

    public void cancelRequest(int requestId, int seekerId) throws SQLException {
        ServiceRequest request = requestDAO.getRequestById(requestId);
        if (request == null) {
            throw new IllegalArgumentException("Request not found: " + requestId);
        }
        if (request.getSeekerId() != seekerId) {
            throw new IllegalStateException("Only the seeker can cancel their request");
        }
        updateRequestStatus(requestId, RequestStatus.CANCELLED);
    }
}

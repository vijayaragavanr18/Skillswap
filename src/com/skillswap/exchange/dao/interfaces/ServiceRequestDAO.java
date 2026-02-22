package com.skillswap.exchange.dao.interfaces;

import com.skillswap.exchange.enums.RequestStatus;
import com.skillswap.exchange.models.requests.ServiceRequest;

import java.sql.SQLException;
import java.util.List;

/**
 * DAO interface for CRUD operations on service requests.
 */
public interface ServiceRequestDAO {

    void createRequest(ServiceRequest request) throws SQLException;

    ServiceRequest getRequestById(int requestId) throws SQLException;

    List<ServiceRequest> getRequestsByUser(int userId) throws SQLException;

    List<ServiceRequest> getOpenRequests() throws SQLException;

    List<ServiceRequest> getExpiredRequests() throws SQLException;

    void updateRequest(ServiceRequest request) throws SQLException;

    void deleteRequest(int requestId) throws SQLException;

    void updateStatus(int requestId, RequestStatus status) throws SQLException;
}

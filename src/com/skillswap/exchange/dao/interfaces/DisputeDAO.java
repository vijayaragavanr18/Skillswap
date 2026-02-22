package com.skillswap.exchange.dao.interfaces;

import com.skillswap.exchange.models.disputes.Dispute;

import java.sql.SQLException;
import java.util.List;

/**
 * DAO interface for CRUD operations on disputes.
 */
public interface DisputeDAO {

    void createDispute(Dispute dispute) throws SQLException;

    Dispute getDisputeById(int disputeId) throws SQLException;

    List<Dispute> getDisputesByUser(int userId) throws SQLException;

    List<Dispute> getDisputesBySession(int sessionId) throws SQLException;

    void updateDispute(Dispute dispute) throws SQLException;

    List<Dispute> getOpenDisputes() throws SQLException;
}

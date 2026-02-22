package com.skillswap.exchange.dao.interfaces;

import com.skillswap.exchange.enums.SessionStatus;
import com.skillswap.exchange.models.sessions.Session;

import java.sql.SQLException;
import java.util.List;

/**
 * DAO interface for CRUD operations on sessions.
 */
public interface SessionDAO {

    void createSession(Session session) throws SQLException;

    Session getSessionById(int sessionId) throws SQLException;

    List<Session> getSessionsByProvider(int providerId) throws SQLException;

    List<Session> getSessionsByReceiver(int receiverId) throws SQLException;

    List<Session> getUpcomingSessions() throws SQLException;

    void updateSession(Session session) throws SQLException;

    void updateSessionStatus(int sessionId, SessionStatus status) throws SQLException;

    List<Session> getSessionsInNext24Hours() throws SQLException;
}

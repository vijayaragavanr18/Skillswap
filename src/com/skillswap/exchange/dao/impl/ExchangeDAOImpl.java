package com.skillswap.exchange.dao.impl;

import com.skillswap.exchange.dao.interfaces.ExchangeDAO;
import com.skillswap.exchange.models.exchange.Exchange;
import com.skillswap.exchange.util.LoggerUtil;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * In-memory placeholder implementation of ExchangeDAO.
 * Uses an ArrayList since there is no dedicated exchanges table in the schema
 * (exchanges are tracked via sessions/bookings).
 */
public class ExchangeDAOImpl implements ExchangeDAO {
    private final List<Exchange> exchanges = new ArrayList<>();
    private int nextId = 1;

    @Override
    public void createExchange(Exchange exchange) throws SQLException {
        exchange.setExchangeId(nextId++);
        exchanges.add(exchange);
        LoggerUtil.info("Exchange created in-memory: ID " + exchange.getExchangeId()
                + " (Initiator: " + exchange.getInitiatorId() + " -> Receiver: " + exchange.getReceiverId() + ")");
    }

    @Override
    public Exchange getExchangeById(int exchangeId) throws SQLException {
        return exchanges.stream()
                .filter(e -> e.getExchangeId() == exchangeId)
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Exchange> getExchangesByUser(int userId) throws SQLException {
        return exchanges.stream()
                .filter(e -> e.getInitiatorId() == userId || e.getReceiverId() == userId)
                .collect(Collectors.toList());
    }

    @Override
    public void updateExchange(Exchange exchange) throws SQLException {
        for (int i = 0; i < exchanges.size(); i++) {
            if (exchanges.get(i).getExchangeId() == exchange.getExchangeId()) {
                exchanges.set(i, exchange);
                LoggerUtil.info("Exchange updated in-memory: ID " + exchange.getExchangeId());
                return;
            }
        }
        LoggerUtil.warn("Exchange not found for update: ID " + exchange.getExchangeId());
    }
}

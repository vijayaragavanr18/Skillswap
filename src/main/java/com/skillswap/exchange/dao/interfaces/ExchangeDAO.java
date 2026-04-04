package com.skillswap.exchange.dao.interfaces;

import com.skillswap.exchange.models.exchange.Exchange;

import java.sql.SQLException;
import java.util.List;

/**
 * DAO interface for CRUD operations on exchanges.
 */
public interface ExchangeDAO {

    void createExchange(Exchange exchange) throws SQLException;

    Exchange getExchangeById(int exchangeId) throws SQLException;

    List<Exchange> getExchangesByUser(int userId) throws SQLException;

    void updateExchange(Exchange exchange) throws SQLException;
}

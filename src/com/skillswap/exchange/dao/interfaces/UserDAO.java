package com.skillswap.exchange.dao.interfaces;

import com.skillswap.exchange.models.users.User;

import java.sql.SQLException;
import java.util.List;

/**
 * DAO interface for CRUD operations on users.
 */
public interface UserDAO {

    User createUser(User user) throws SQLException;

    User getUserById(int userId) throws SQLException;

    User getUserByUsername(String username) throws SQLException;

    User getUserByEmail(String email) throws SQLException;

    List<User> getAllUsers() throws SQLException;

    void updateUser(User user) throws SQLException;

    void deleteUser(int userId) throws SQLException;

    User searchUser(int userId) throws SQLException;

    User searchUser(String username) throws SQLException;

    List<User> searchUser(String category, String location) throws SQLException;
}

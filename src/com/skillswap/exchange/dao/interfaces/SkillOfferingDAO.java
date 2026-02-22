package com.skillswap.exchange.dao.interfaces;

import com.skillswap.exchange.models.offerings.SkillOffering;

import java.sql.SQLException;
import java.util.List;

/**
 * DAO interface for CRUD operations on skill offerings.
 */
public interface SkillOfferingDAO {

    SkillOffering createOffering(SkillOffering offering) throws SQLException;

    SkillOffering getOfferingById(int offeringId) throws SQLException;

    List<SkillOffering> getOfferingsByProvider(int providerId) throws SQLException;

    List<SkillOffering> getOfferingsBySkillCategory(String skillCategory) throws SQLException;

    List<SkillOffering> getAllActiveOfferings() throws SQLException;

    void updateOffering(SkillOffering offering) throws SQLException;

    void deleteOffering(int offeringId) throws SQLException;

    void updateRating(int offeringId, double newRating) throws SQLException;
}

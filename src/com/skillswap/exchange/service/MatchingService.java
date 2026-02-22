package com.skillswap.exchange.service;

import com.skillswap.exchange.dao.impl.SkillOfferingDAOImpl;
import com.skillswap.exchange.dao.impl.ServiceRequestDAOImpl;
import com.skillswap.exchange.models.offerings.SkillOffering;
import com.skillswap.exchange.models.requests.ServiceRequest;
import com.skillswap.exchange.util.LoggerUtil;
import com.skillswap.exchange.util.MatchingAlgorithm;
import com.skillswap.exchange.util.DBConnection;

import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for matching skill seekers with providers.
 * Demonstrates usage of ALL Java Collection types:
 * HashMap, TreeMap, HashSet, ArrayList, LinkedList,
 * PriorityQueue, TreeSet, Stack, LinkedHashMap.
 */
public class MatchingService {
    private SkillOfferingDAOImpl offeringDAO;
    private ServiceRequestDAOImpl requestDAO;

    // HashMap - cache of provider ratings (providerId -> avgRating)
    private HashMap<Integer, Double> providerRatingCache = new HashMap<>();

    // TreeMap - sorted match scores (score -> list of offering IDs) sorted by score descending
    private TreeMap<Double, List<Integer>> sortedMatchScores = new TreeMap<>(Collections.reverseOrder());

    // HashSet - unique skill categories involved in matching
    private HashSet<String> matchedCategories = new HashSet<>();

    // ArrayList - list of all match results
    private ArrayList<MatchResult> matchResults = new ArrayList<>();

    // LinkedList - queue of pending match requests (FIFO)
    private LinkedList<ServiceRequest> pendingMatchQueue = new LinkedList<>();

    // PriorityQueue - priority queue for urgent matches (higher priority = lower duration)
    private PriorityQueue<ServiceRequest> urgentMatchQueue = new PriorityQueue<>(
        Comparator.comparingInt(ServiceRequest::getDurationMinutes)
    );

    // TreeSet - sorted unique provider IDs who have been matched
    private TreeSet<Integer> matchedProviderIds = new TreeSet<>();

    // Stack - history of recent match operations for undo
    private Stack<MatchResult> matchHistory = new Stack<>();

    // LinkedHashMap - insertion-ordered cache of recent matches (requestId -> best match)
    private LinkedHashMap<Integer, MatchResult> recentMatchCache = new LinkedHashMap<Integer, MatchResult>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Integer, MatchResult> eldest) {
            return size() > 100; // Keep last 100 matches
        }
    };

    public MatchingService() {
        this.offeringDAO = new SkillOfferingDAOImpl();
        this.requestDAO = new ServiceRequestDAOImpl();
    }

    /**
     * Find matches for a service request.
     * Returns a list of matching offerings sorted by match score.
     */
    public List<MatchResult> findMatches(int requestId) throws SQLException {
        ServiceRequest request = requestDAO.getRequestById(requestId);
        if (request == null) {
            throw new IllegalArgumentException("Request not found: " + requestId);
        }

        // Check cache first (LinkedHashMap)
        if (recentMatchCache.containsKey(requestId)) {
            LoggerUtil.info("Returning cached match for request " + requestId);
        }

        // Add to pending queue (LinkedList)
        pendingMatchQueue.addLast(request);

        // Also add to urgent queue (PriorityQueue)
        urgentMatchQueue.offer(request);

        // Get all active offerings for the requested skill
        List<SkillOffering> offerings = getOfferingsForSkill(request.getSkillId());

        // Clear previous results for this run (ArrayList)
        matchResults.clear();
        sortedMatchScores.clear();

        // Track category (HashSet)
        String category = getSkillCategory(request.getSkillId());
        matchedCategories.add(category);

        for (SkillOffering offering : offerings) {
            // Skip if provider is the seeker
            if (offering.getProviderId() == request.getSeekerId()) continue;

            // Get provider rating, use cache (HashMap)
            double rating = getProviderRating(offering.getProviderId());

            // Calculate match score
            double trustScore = getProviderTrustScore(offering.getProviderId());
            double completionRate = getProviderCompletionRate(offering.getProviderId());
            double skillLevelScore = getSkillLevelScore(offering.getProviderId(), request.getSkillId());

            double matchScore = MatchingAlgorithm.calculateMatchScore(
                skillLevelScore, rating, trustScore, completionRate
            );

            MatchResult result = new MatchResult(
                requestId, offering.getOfferingId(), offering.getProviderId(),
                matchScore, offering.getTitle(), rating
            );

            // Add to ArrayList
            matchResults.add(result);

            // Add to TreeMap (sorted by score)
            sortedMatchScores.computeIfAbsent(matchScore, k -> new ArrayList<>())
                             .add(offering.getOfferingId());

            // Track matched provider (TreeSet)
            matchedProviderIds.add(offering.getProviderId());

            // Push to history stack (Stack)
            matchHistory.push(result);
        }

        // Sort results by score descending
        matchResults.sort(Comparator.comparingDouble(MatchResult::getMatchScore).reversed());

        // Cache the best match (LinkedHashMap)
        if (!matchResults.isEmpty()) {
            recentMatchCache.put(requestId, matchResults.get(0));
        }

        // Remove from pending queue (LinkedList)
        pendingMatchQueue.removeFirst();
        urgentMatchQueue.poll();

        LoggerUtil.info("Found " + matchResults.size() + " matches for request " + requestId);
        return new ArrayList<>(matchResults);
    }

    /**
     * Get top N matches for a request.
     */
    public List<MatchResult> findTopMatches(int requestId, int topN) throws SQLException {
        List<MatchResult> allMatches = findMatches(requestId);
        return allMatches.stream().limit(topN).collect(Collectors.toList());
    }

    /**
     * Get all unique categories that have been matched.
     */
    public Set<String> getMatchedCategories() {
        return Collections.unmodifiableSet(matchedCategories);
    }

    /**
     * Get all matched provider IDs in sorted order.
     */
    public Set<Integer> getMatchedProviderIds() {
        return Collections.unmodifiableSet(matchedProviderIds);
    }

    /**
     * Get the last match result (from stack).
     */
    public MatchResult getLastMatch() {
        return matchHistory.isEmpty() ? null : matchHistory.peek();
    }

    /**
     * Get pending match count.
     */
    public int getPendingMatchCount() {
        return pendingMatchQueue.size();
    }

    // ---- Private helpers ----

    private List<SkillOffering> getOfferingsForSkill(int skillId) {
        List<SkillOffering> result = new ArrayList<>();
        String sql = "SELECT so.* FROM skill_offerings so " +
                     "WHERE so.skill_id = ? AND so.is_active = true";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, skillId);
                ResultSet rs = pstmt.executeQuery();
                while (rs.next()) {
                    SkillOffering o = new SkillOffering();
                    o.setOfferingId(rs.getInt("offering_id"));
                    o.setProviderId(rs.getInt("provider_id"));
                    o.setSkillId(rs.getInt("skill_id"));
                    o.setTitle(rs.getString("title"));
                    o.setDescription(rs.getString("description"));
                    o.setDurationMinutes(rs.getInt("duration_minutes"));
                    o.setMaxParticipants(rs.getInt("max_participants"));
                    o.setActive(rs.getBoolean("is_active"));
                    result.add(o);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.error("Failed to get offerings for skill " + skillId, e);
        }
        return result;
    }

    private double getProviderRating(int providerId) {
        if (providerRatingCache.containsKey(providerId)) {
            return providerRatingCache.get(providerId);
        }
        double rating = 3.0; // default
        String sql = "SELECT AVG(rating) as avg_rating FROM reviews WHERE reviewed_user_id = ?";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, providerId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next() && rs.getObject("avg_rating") != null) {
                    rating = rs.getDouble("avg_rating");
                }
            }
        } catch (SQLException e) {
            LoggerUtil.error("Failed to get provider rating", e);
        }
        providerRatingCache.put(providerId, rating);
        return rating;
    }

    private double getProviderTrustScore(int providerId) {
        String sql = "SELECT overall_score FROM trust_scores WHERE user_id = ?";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, providerId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    return rs.getDouble("overall_score");
                }
            }
        } catch (SQLException e) {
            LoggerUtil.error("Failed to get trust score for provider " + providerId, e);
        }
        return 50.0;
    }

    private double getProviderCompletionRate(int providerId) {
        String sql = "SELECT sessions_completed, sessions_cancelled FROM user_analytics WHERE user_id = ?";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, providerId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    int completed = rs.getInt("sessions_completed");
                    int cancelled = rs.getInt("sessions_cancelled");
                    int total = completed + cancelled;
                    return total > 0 ? (double) completed / total * 100.0 : 100.0;
                }
            }
        } catch (SQLException e) {
            LoggerUtil.error("Failed to get completion rate for provider " + providerId, e);
        }
        return 100.0;
    }

    private double getSkillLevelScore(int providerId, int skillId) {
        String sql = "SELECT skill_level FROM user_skills WHERE user_id = ? AND skill_id = ?";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, providerId);
                pstmt.setInt(2, skillId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    String level = rs.getString("skill_level");
                    switch (level.toUpperCase()) {
                        case "MASTER": return 100.0;
                        case "EXPERT": return 80.0;
                        case "INTERMEDIATE": return 60.0;
                        case "BEGINNER": return 40.0;
                        default: return 30.0;
                    }
                }
            }
        } catch (SQLException e) {
            LoggerUtil.error("Failed to get skill level score", e);
        }
        return 50.0;
    }

    private String getSkillCategory(int skillId) {
        String sql = "SELECT skill_category FROM skills WHERE skill_id = ?";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, skillId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    return rs.getString("skill_category");
                }
            }
        } catch (SQLException e) {
            LoggerUtil.error("Failed to get skill category", e);
        }
        return "UNKNOWN";
    }

    /**
     * Inner class representing a match result.
     */
    public static class MatchResult implements Comparable<MatchResult> {
        private int requestId;
        private int offeringId;
        private int providerId;
        private double matchScore;
        private String offeringTitle;
        private double providerRating;

        public MatchResult(int requestId, int offeringId, int providerId,
                           double matchScore, String offeringTitle, double providerRating) {
            this.requestId = requestId;
            this.offeringId = offeringId;
            this.providerId = providerId;
            this.matchScore = matchScore;
            this.offeringTitle = offeringTitle;
            this.providerRating = providerRating;
        }

        public int getRequestId() { return requestId; }
        public int getOfferingId() { return offeringId; }
        public int getProviderId() { return providerId; }
        public double getMatchScore() { return matchScore; }
        public String getOfferingTitle() { return offeringTitle; }
        public double getProviderRating() { return providerRating; }

        @Override
        public int compareTo(MatchResult other) {
            return Double.compare(other.matchScore, this.matchScore); // Descending
        }

        @Override
        public String toString() {
            return String.format("  %-30s | Score: %.1f%% | Rating: %.1f⭐ | Provider #%d",
                offeringTitle, matchScore, providerRating, providerId);
        }
    }
}

package com.skillswap.exchange.util;

/**
 * Calculates distance between two geographic coordinates using the Haversine formula.
 */
public class DistanceCalculator {

    private static final double EARTH_RADIUS_KM = 6371.0;

    private DistanceCalculator() {}

    /**
     * Calculates distance in km between two lat/lng coordinates.
     */
    public static double calculateDistance(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }

    /**
     * Checks if two points are within a specified radius.
     */
    public static boolean isWithinRadius(double lat1, double lng1, double lat2, double lng2, double radiusKm) {
        return calculateDistance(lat1, lng1, lat2, lng2) <= radiusKm;
    }
}

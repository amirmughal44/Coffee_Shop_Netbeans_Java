package CoffeeShopManagementSystem.util;

import java.util.*;

/**
 * In-memory favorite manager for products
 */
public class FavoriteManager {
    
    private static Map<Integer, Set<Integer>> userFavorites = new HashMap<>();
    
    /**
     * Add product to user's favorites
     */
    public static void addFavorite(int userId, int productId) {
        userFavorites.computeIfAbsent(userId, k -> new HashSet<>()).add(productId);
    }
    
    /**
     * Remove product from user's favorites
     */
    public static void removeFavorite(int userId, int productId) {
        Set<Integer> favorites = userFavorites.get(userId);
        if (favorites != null) {
            favorites.remove(productId);
        }
    }
    
    /**
     * Check if product is in user's favorites
     */
    public static boolean isFavorite(int userId, int productId) {
        Set<Integer> favorites = userFavorites.get(userId);
        return favorites != null && favorites.contains(productId);
    }
    
    /**
     * Get all favorite product IDs for a user
     */
    public static Set<Integer> getUserFavorites(int userId) {
        return userFavorites.getOrDefault(userId, new HashSet<>());
    }
}


package com.chatapp.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Assigns a consistent color hex string to each username.
 * Colors are drawn from a curated palette that looks good on dark backgrounds.
 */
public class ColorUtil {

    private static final String[] PALETTE = {
        "#64FFDA", // teal
        "#FF6B6B", // coral
        "#FFD93D", // amber
        "#6BCB77", // green
        "#4D96FF", // blue
        "#FF922B", // orange
        "#CC5DE8", // purple
        "#F06595", // pink
        "#38D9A9", // mint
        "#FFA94D", // peach
    };

    private static final Map<String, String> userColors = new ConcurrentHashMap<>();
    private static int colorIndex = 0;

    /**
     * Returns a consistent hex color for a given username.
     */
    public static synchronized String colorFor(String username) {
        return userColors.computeIfAbsent(username, u -> {
            String color = PALETTE[colorIndex % PALETTE.length];
            colorIndex++;
            return color;
        });
    }

    /**
     * Returns a JavaFX-compatible CSS color string.
     */
    public static String cssColorFor(String username) {
        return colorFor(username);
    }
}

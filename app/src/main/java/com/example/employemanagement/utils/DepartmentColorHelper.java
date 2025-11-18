package com.example.employemanagement.utils;

import com.example.employemanagement.R;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class to map departments to specific colors for consistent styling
 */
public class DepartmentColorHelper {
    
    private static final Map<String, Integer> departmentColorMap = new HashMap<>();
    
    static {
        // Map common departments to colors
        departmentColorMap.put("Manager", R.color.card_orange);
        departmentColorMap.put("Software", R.color.card_blue);
        departmentColorMap.put("HR", R.color.card_purple);
        departmentColorMap.put("Intern", R.color.card_green);
        departmentColorMap.put("Sales", R.color.card_light_blue);
        departmentColorMap.put("Marketing", R.color.card_orange);
        departmentColorMap.put("Finance", R.color.card_purple);
        departmentColorMap.put("IT", R.color.card_blue);
        departmentColorMap.put("Operations", R.color.card_green);
    }
    
    // Default colors array for departments not in the map
    private static final int[] defaultColors = {
        R.color.card_orange,
        R.color.card_green,
        R.color.card_purple,
        R.color.card_blue,
        R.color.card_light_blue
    };
    
    /**
     * Get color resource ID for a department
     * @param department Department name
     * @return Color resource ID
     */
    public static int getDepartmentColor(String department) {
        if (department == null || department.isEmpty()) {
            return defaultColors[0];
        }
        
        // Check if department exists in map (case-insensitive)
        for (Map.Entry<String, Integer> entry : departmentColorMap.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(department)) {
                return entry.getValue();
            }
        }
        
        // Use hash-based color selection for unknown departments
        int hash = department.hashCode();
        int index = Math.abs(hash) % defaultColors.length;
        return defaultColors[index];
    }
    
    /**
     * Get color resource ID for a department by index (for consistent ordering)
     * @param department Department name
     * @param index Position index
     * @return Color resource ID
     */
    public static int getDepartmentColorByIndex(String department, int index) {
        if (department == null || department.isEmpty()) {
            return defaultColors[index % defaultColors.length];
        }
        
        // Check if department exists in map (case-insensitive)
        for (Map.Entry<String, Integer> entry : departmentColorMap.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(department)) {
                return entry.getValue();
            }
        }
        
        // Use index-based color selection
        return defaultColors[index % defaultColors.length];
    }
}


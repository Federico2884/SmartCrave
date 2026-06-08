package com.federico.FoodRecommendationApp.ml;

import com.federico.FoodRecommendationApp.model.Food;
import com.federico.FoodRecommendationApp.model.UserProfile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RecommendationEngine {

    // Bobot scoring
    private static final float W_SIMILARITY = 0.6f;
    private static final float W_HEALTH = 0.3f;
    private static final float W_BONUS = 0.1f;

    /** Filter + Rank -> top-N rekomendasi */
    public static List<Food> recommend(List<Food> allFoods, float[] similarities, UserProfile profile, int topN) {
        float targetProtein = getTargetProtein(profile);
        float targetFat = getTargetFat(profile);

        List<Food> candidates = new ArrayList<>();
        for (int i = 0; i < allFoods.size(); i++) {
            Food food = allFoods.get(i);
            if (!passesFilter(food, profile)) continue;

            float sim = similarities[i];
            float hs = food.health_score / 100f;
            float bonus = food.is_healthy_subset == 1 ? 1f : 0f;

            food.similarityScore = sim;
            food.finalScore = W_SIMILARITY * sim + W_HEALTH * hs + W_BONUS * bonus;
            food.explanation = buildExplanation(food, targetProtein, targetFat, profile.goal);
            candidates.add(food);
        }

        Collections.sort(candidates, (a, b) -> Float.compare(b.finalScore, a.finalScore));
        return candidates.subList(0, Math.min(topN, candidates.size()));
    }

    // --------------------------- Filter ----------------------------------

    private static boolean passesFilter(Food food, UserProfile p) {
        if (p.allergens != null) {
            for (String a : p.allergens) {
                switch (a) {
                    case "gluten": if (food.contains_gluten == 1) return false; break;
                    case "dairy": if (food.contains_dairy == 1) return false; break;
                    case "nuts": if (food.contains_nuts == 1) return false; break;
                    case "soy": if (food.contains_soy == 1) return false; break;
                    case "eggs": if (food.contains_eggs == 1) return false; break;
                    case "fish": if (food.contains_fish == 1) return false; break;
                }
            }
        }
        if (p.diet != null) {
            switch (p.diet) {
                case "vegetarian": if (food.is_vegetarian == 0) return false; break;
                case "vegan": if (food.is_vegan == 0) return false; break;
            }
        }
        return true;
    }

    // ----------------------- Explanation -----------------------------------------

    private static String buildExplanation(Food f, float tp, float tf, String goal) {
        List<String> reasons = new ArrayList<>();
        if (f.protein_g >= tp * 0.7f) reasons.add(String.format("tinggi protein (%.0fg)", f.protein_g));
        if (f.fat_g <= tf * 0.5f) reasons.add(String.format("rendah lemak (%.1fg)", f.fat_g));
        if (f.fiber_g >= 5.0) reasons.add(String.format("kaya serat (%.1fg)", f.fiber_g));
        if (f.sugar_g <= 5.0) reasons.add(String.format("rendah gula (%.1fg)", f.sugar_g));
        if (f.health_score >= 65) reasons.add("health score tinggi (" + f.health_score + ")");
        if (reasons.isEmpty()) reasons.add("profil nutrisi seimbang");

        String goalText;
        switch (goal) {
            case "lose_weight": goalText = "turunkan berat badan"; break;
            case "gain_muscle": goalText = "tambah massa otot"; break;
            default: goalText = "menjaga kesehatan"; break;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(3, reasons.size()); i++) {
            if (i > 0) sb.append(", ");
            sb.append(reasons.get(i));
        }
        String s = sb.toString();
        s = Character.toUpperCase(s.charAt(0)) + s.substring(1);
        return s + " — cocok untuk " + goalText;
    }

    private static float getTargetProtein(UserProfile p) {
        float mealCal = p.dailyCalorieTarget * 0.33f;
        float ratio = (p.goal.equals("lose_weight") || p.goal.equals("gain_muscle")) ? 0.30f : 0.20f;
        return (mealCal * ratio) / 4f;
    }

    private static float getTargetFat(UserProfile p) {
        float mealCal = p.dailyCalorieTarget * 0.33f;
        float ratio;
        switch (p.goal) {
            case "gain_muscle": ratio = 0.20f; break;
            default: ratio = 0.30f; break;
        }
        return (mealCal * ratio) / 9f;
    }
}

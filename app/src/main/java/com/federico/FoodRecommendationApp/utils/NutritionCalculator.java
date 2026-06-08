package com.federico.FoodRecommendationApp.utils;

import com.federico.FoodRecommendationApp.model.UserProfile;

public class NutritionCalculator {

    // Dari metadata.json feature_order
    public static final String[] FEATURE_ORDER = {
        "calories", "carbs_g", "calcium_mg", "fat_g", "protein_g",
        "saturated_fat_g", "vitamin_c_mg", "fiber_g", "iron_mg",
        "sodium_mg", "sugar_g", "cholesterol_mg"
    };

    /** Hitung BMI dan kategori */
    public static void calculateBMI(UserProfile p) {
        float h = p.heightCm / 100f;
        p.bmi = p.weightKg / (h * h);
        if (p.bmi < 18.5f) p.bmiStatus = "Kurus";
        else if (p.bmi < 25f) p.bmiStatus = "Normal";
        else if (p.bmi < 30f) p.bmiStatus = "Gemuk";
        else p.bmiStatus = "Obesitas";
    }

    /** Harris-Benedict revised → BMR & TDEE & target kalori harian */
    public static void calculateTDEE(UserProfile p) {
        float bmr;
        if (p.gender.equalsIgnoreCase("M")) {
            bmr = 66.5f + 13.75f * p.weightKg + 5.003f * p.heightCm - 6.755f * p.age;
        } else {
            bmr = 655.1f + 9.563f * p.weightKg + 1.850f * p.heightCm - 4.676f * p.age;
        }
        p.bmr = bmr;

        float mult;
        switch (p.activity) {
            case "light": mult = 1.375f; break;
            case "moderate": mult = 1.55f;  break;
            case "active": mult = 1.725f; break;
            case "very_active": mult = 1.9f;   break;
            default: mult = 1.2f;   break;
        }
        p.tdee = bmr * mult;

        switch (p.goal) {
            case "lose_weight": p.dailyCalorieTarget = p.tdee - 500; break;
            case "gain_muscle": p.dailyCalorieTarget = p.tdee + 300; break;
            default: p.dailyCalorieTarget = p.tdee; break;
        }
    }

    /**
     * Bangun target nutrition per meal (asumsi 3 makan/hari = 33% kalori).
     * URUTAN OUTPUT WAJIB SESUAI FEATURE_ORDER.
     */
    public static float[] buildTargetNutritionVector(UserProfile p) {
        float mealCal = p.dailyCalorieTarget * 0.33f;

        float pr, cr, fr; // ratio protein, carbs, fat
        switch (p.goal) {
            case "lose_weight": pr = 0.30f; cr = 0.40f; fr = 0.30f; break;
            case "gain_muscle": pr = 0.30f; cr = 0.50f; fr = 0.20f; break;
            default: pr = 0.20f; cr = 0.50f; fr = 0.30f; break;
        }

        float targetProtein = (mealCal * pr) / 4f;
        float targetCarbs = (mealCal * cr) / 4f;
        float targetFat = (mealCal * fr) / 9f;

        return new float[]{
            mealCal, // calories
            targetCarbs, // carbs_g
            100f, // calcium_mg
            targetFat, // fat_g
            targetProtein, // protein_g
            targetFat * 0.3f, // saturated_fat_g
            20f, // vitamin_c_mg
            8f, // fiber_g
            3f, // iron_mg
            700f, // sodium_mg
            mealCal * 0.10f / 4f, // sugar_g
            100f // cholesterol_mg
        };
    }
}

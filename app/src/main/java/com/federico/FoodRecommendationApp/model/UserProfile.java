package com.federico.FoodRecommendationApp.model;

import java.io.Serializable;
import java.util.List;

public class UserProfile implements Serializable {
    public int age;
    public float weightKg;
    public float heightCm;
    public String gender; // M atau F
    public String activity; // sedentary/light/moderate/active/very_active
    public String goal; // lose_weight/maintain/gain_muscle
    public List<String> allergens; // gluten/dairy/nuts/soy/eggs/fish
    public String diet; // none/vegetarian/vegan

    // Hasil kalkulasi
    public float bmi;
    public String bmiStatus;
    public float bmr;
    public float tdee;
    public float dailyCalorieTarget;
}

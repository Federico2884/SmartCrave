package com.federico.FoodRecommendationApp.model;

public class Food {
    public int id;
    public String name;
    public String category;
    public String type;
    public int health_score;

    // Diet flags
    public int is_healthy_subset;
    public int is_vegetarian;
    public int is_vegan;

    // Allergen flags
    public int contains_gluten;
    public int contains_dairy;
    public int contains_nuts;
    public int contains_soy;
    public int contains_eggs;
    public int contains_fish;
    public int contains_meat;

    // Nutrition (urutan sesuai metadata.json feature_order)
    public double calories;
    public double carbs_g;
    public double calcium_mg;
    public double fat_g;
    public double protein_g;
    public double saturated_fat_g;
    public double vitamin_c_mg;
    public double fiber_g;
    public double iron_mg;
    public double sodium_mg;
    public double sugar_g;
    public double cholesterol_mg;

    // Runtime fields (tidak di JSON, diisi saat scoring)
    public transient float similarityScore;
    public transient float finalScore;
    public transient String explanation;
}

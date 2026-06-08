package com.federico.FoodRecommendationApp;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.federico.FoodRecommendationApp.model.Food;
import com.google.gson.Gson;

public class DetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        Food food = new Gson().fromJson(getIntent().getStringExtra("food_json"), Food.class);

        if (getSupportActionBar() != null)
            getSupportActionBar().setTitle("Detail Makanan");

        ((TextView) findViewById(R.id.tv_detail_name)).setText(food.name);
        ((TextView) findViewById(R.id.tv_detail_type)).setText((food.type != null ? food.type : "-") + (food.category != null ? "  ·  " + food.category : ""));
        ((TextView) findViewById(R.id.tv_detail_health_score)).setText("Health Score: " + food.health_score + " / 100");
        ((TextView) findViewById(R.id.tv_detail_explanation)).setText(food.explanation != null ? food.explanation : "");

        // Tabel nutrisi
        set(R.id.tv_calories, String.format("%.0f kcal", food.calories));
        set(R.id.tv_protein, String.format("%.1f g", food.protein_g));
        set(R.id.tv_carbs, String.format("%.1f g", food.carbs_g));
        set(R.id.tv_fat, String.format("%.1f g", food.fat_g));
        set(R.id.tv_sat_fat, String.format("%.1f g", food.saturated_fat_g));
        set(R.id.tv_fiber, String.format("%.1f g", food.fiber_g));
        set(R.id.tv_sugar, String.format("%.1f g", food.sugar_g));
        set(R.id.tv_sodium, String.format("%.0f mg", food.sodium_mg));
        set(R.id.tv_calcium, String.format("%.0f mg", food.calcium_mg));
        set(R.id.tv_iron, String.format("%.1f mg", food.iron_mg));
        set(R.id.tv_vitamin_c, String.format("%.1f mg", food.vitamin_c_mg));
        set(R.id.tv_cholesterol, String.format("%.0f mg", food.cholesterol_mg));

        // Flags
        flag(R.id.tv_flag_gluten, "Gluten", food.contains_gluten == 1);
        flag(R.id.tv_flag_dairy, "Dairy", food.contains_dairy == 1);
        flag(R.id.tv_flag_nuts, "Kacang", food.contains_nuts == 1);
        flag(R.id.tv_flag_soy, "Kedelai", food.contains_soy == 1);
        flag(R.id.tv_flag_eggs, "Telur", food.contains_eggs == 1);
        flag(R.id.tv_flag_fish, "Ikan", food.contains_fish == 1);
        flag(R.id.tv_flag_meat, "Daging", food.contains_meat == 1);
        flag(R.id.tv_flag_veg, "Vegetarian", food.is_vegetarian == 1);
        flag(R.id.tv_flag_vegan, "Vegan", food.is_vegan == 1);
    }

    private void set(int id, String text) {
        ((TextView) findViewById(id)).setText(text);
    }

    /** Flag chip merah (untuk allergen), hijau (diet flag aktif) */
    private void flag(int id, String label, boolean active) {
        TextView tv = findViewById(id);
        tv.setText(label);
        if (active) {
            tv.setBackgroundResource(R.drawable.chip_red);
            tv.setTextColor(0xFFFFFFFF);
        } else {
            tv.setBackgroundResource(R.drawable.chip_gray);
            tv.setTextColor(0xFF757575);
        }
    }
}

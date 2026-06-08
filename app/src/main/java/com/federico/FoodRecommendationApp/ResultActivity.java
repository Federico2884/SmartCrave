package com.federico.FoodRecommendationApp;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.federico.FoodRecommendationApp.model.Food;
import com.federico.FoodRecommendationApp.model.UserProfile;
import com.federico.FoodRecommendationApp.ui.adapter.FoodAdapter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;

public class ResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        if (getSupportActionBar() != null)
            getSupportActionBar().setTitle("Rekomendasi Makanan");

        Gson gson = new Gson();

        UserProfile profile = gson.fromJson(getIntent().getStringExtra("profile_json"), UserProfile.class);

        Type listType = new TypeToken<List<Food>>(){}.getType();
        List<Food> results = gson.fromJson(getIntent().getStringExtra("results_json"), listType);

        TextView tvBMI = findViewById(R.id.tv_bmi);
        TextView tvCalTarget = findViewById(R.id.tv_calorie_target);
        TextView tvGoal = findViewById(R.id.tv_goal_summary);

        tvBMI.setText(String.format("BMI: %.1f (%s)", profile.bmi, profile.bmiStatus));
        tvCalTarget.setText(String.format("%.0f kcal/hari", profile.dailyCalorieTarget));

        String goalLabel;
        switch (profile.goal) {
            case "lose_weight": goalLabel = "Turunkan Berat Badan"; break;
            case "gain_muscle": goalLabel = "Tambah Massa Otot"; break;
            default: goalLabel = "Jaga Kesehatan"; break;
        }
        tvGoal.setText("Goal: " + goalLabel);

        RecyclerView rv = findViewById(R.id.recycler_results);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(new FoodAdapter(this, results));
    }
}

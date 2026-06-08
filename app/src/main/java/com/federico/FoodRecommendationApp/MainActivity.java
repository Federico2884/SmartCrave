package com.federico.FoodRecommendationApp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.federico.FoodRecommendationApp.ml.OnnxRecommender;
import com.federico.FoodRecommendationApp.ml.RecommendationEngine;
import com.federico.FoodRecommendationApp.model.Food;
import com.federico.FoodRecommendationApp.model.UserProfile;
import com.federico.FoodRecommendationApp.utils.AssetLoader;
import com.federico.FoodRecommendationApp.utils.NutritionCalculator;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private EditText etAge, etWeight, etHeight;
    private RadioGroup rgGender, rgGoal, rgDiet;
    private Spinner spActivity;
    private CheckBox cbGluten, cbDairy, cbNuts, cbSoy, cbEggs, cbFish;
    private Button btnRecommend;
    private ProgressBar progressBar;
    private TextView tvStatus;

    private OnnxRecommender recommender;
    private List<Food> allFoods;
    private boolean dataLoaded = false;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        bindViews();
        setupActivitySpinner();
        loadDataInBackground();
    }

    private void bindViews() {
        etAge = findViewById(R.id.et_age);
        etWeight = findViewById(R.id.et_weight);
        etHeight = findViewById(R.id.et_height);
        rgGender = findViewById(R.id.rg_gender);
        rgGoal = findViewById(R.id.rg_goal);
        rgDiet = findViewById(R.id.rg_diet);
        spActivity = findViewById(R.id.sp_activity);
        cbGluten = findViewById(R.id.cb_gluten);
        cbDairy = findViewById(R.id.cb_dairy);
        cbNuts = findViewById(R.id.cb_nuts);
        cbSoy = findViewById(R.id.cb_soy);
        cbEggs = findViewById(R.id.cb_eggs);
        cbFish = findViewById(R.id.cb_fish);
        btnRecommend = findViewById(R.id.btn_recommend);
        progressBar = findViewById(R.id.progress_bar);
        tvStatus = findViewById(R.id.tv_status);

        btnRecommend.setEnabled(false);
        btnRecommend.setOnClickListener(v -> onRecommendClicked());
    }

    private void setupActivitySpinner() {
        String[] labels = {
            "Sedentary (sedikit gerak)",
            "Light (1-3x/minggu)",
            "Moderate (3-5x/minggu)",
            "Active (6-7x/minggu)",
            "Very Active (atlet)"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, labels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spActivity.setAdapter(adapter);
        spActivity.setSelection(2);
    }

    private void loadDataInBackground() {
        tvStatus.setText("Memuat model ONNX...");
        progressBar.setVisibility(View.VISIBLE);

        executor.execute(() -> {
            try {
                recommender = new OnnxRecommender();
                recommender.load(getApplicationContext());

                mainHandler.post(() -> tvStatus.setText("Memuat database makanan..."));

                allFoods = AssetLoader.loadFoods(getApplicationContext());
                dataLoaded = true;

                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    tvStatus.setText(allFoods.size() + " makanan siap · isi profil di bawah");
                    btnRecommend.setEnabled(true);
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    tvStatus.setText("❌ Gagal: " + e.getMessage());
                });
            }
        });
    }

    private void onRecommendClicked() {
        if (!dataLoaded) {
            Toast.makeText(this, "Database belum siap", Toast.LENGTH_SHORT).show();
            return;
        }

        String ageStr = etAge.getText().toString().trim();
        String wStr = etWeight.getText().toString().trim();
        String hStr = etHeight.getText().toString().trim();
        if (ageStr.isEmpty() || wStr.isEmpty() || hStr.isEmpty()) {
            Toast.makeText(this, "Lengkapi usia, berat, tinggi", Toast.LENGTH_SHORT).show();
            return;
        }

        UserProfile p = new UserProfile();
        try {
            p.age = Integer.parseInt(ageStr);
            p.weightKg = Float.parseFloat(wStr);
            p.heightCm = Float.parseFloat(hStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Format angka tidak valid", Toast.LENGTH_SHORT).show();
            return;
        }

        p.gender = (rgGender.getCheckedRadioButtonId() == R.id.rb_male) ? "M" : "F";

        String[] activityKeys = {"sedentary", "light", "moderate", "active", "very_active"};
        p.activity = activityKeys[spActivity.getSelectedItemPosition()];

        int g = rgGoal.getCheckedRadioButtonId();
        if (g == R.id.rb_lose) p.goal = "lose_weight";
        else if (g == R.id.rb_muscle) p.goal = "gain_muscle";
        else p.goal = "maintain";

        List<String> allergens = new ArrayList<>();
        if (cbGluten.isChecked()) allergens.add("gluten");
        if (cbDairy.isChecked()) allergens.add("dairy");
        if (cbNuts.isChecked()) allergens.add("nuts");
        if (cbSoy.isChecked()) allergens.add("soy");
        if (cbEggs.isChecked()) allergens.add("eggs");
        if (cbFish.isChecked()) allergens.add("fish");
        p.allergens = allergens;

        int d = rgDiet.getCheckedRadioButtonId();
        if (d == R.id.rb_vegetarian) p.diet = "vegetarian";
        else if (d == R.id.rb_vegan) p.diet = "vegan";
        else p.diet = "none";

        NutritionCalculator.calculateBMI(p);
        NutritionCalculator.calculateTDEE(p);

        btnRecommend.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        tvStatus.setText("Menghitung rekomendasi...");

        final UserProfile profile = p;
        executor.execute(() -> {
            try {
                float[] target = NutritionCalculator.buildTargetNutritionVector(profile);
                float[] sims = recommender.getSimilarities(target);
                List<Food> results = RecommendationEngine.recommend(allFoods, sims, profile, 20);

                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    btnRecommend.setEnabled(true);
                    tvStatus.setText(allFoods.size() + " makanan siap");

                    Intent intent = new Intent(MainActivity.this, ResultActivity.class);
                    intent.putExtra("profile_json", new Gson().toJson(profile));
                    intent.putExtra("results_json", new Gson().toJson(results));
                    startActivity(intent);
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    btnRecommend.setEnabled(true);
                    Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
        if (recommender != null) recommender.close();
    }
}

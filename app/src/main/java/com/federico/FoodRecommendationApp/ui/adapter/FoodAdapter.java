package com.federico.FoodRecommendationApp.ui.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.federico.FoodRecommendationApp.DetailActivity;
import com.federico.FoodRecommendationApp.R;
import com.federico.FoodRecommendationApp.model.Food;
import com.google.gson.Gson;

import java.util.List;

public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.FoodVH> {

    private final List<Food> foods;
    private final Context ctx;
    public FoodAdapter(Context context, List<Food> foods) {
        this.ctx = context;
        this.foods = foods;
    }

    @NonNull @Override
    public FoodVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_food_card, parent, false);
        return new FoodVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodVH h, int position) {
        Food food = foods.get(position);

        h.tvRank.setText(String.valueOf(position + 1));
        h.tvName.setText(food.name);
        h.tvType.setText(food.type != null ? food.type : "-");
        h.tvCalories.setText(String.format("%.0f kcal", food.calories));
        h.tvMacros.setText(String.format("P: %.1fg  ·  C: %.1fg  ·  F: %.1fg", food.protein_g, food.carbs_g, food.fat_g));
        h.tvHealthScore.setText("HS " + food.health_score);
        h.tvExplanation.setText(food.explanation != null ? food.explanation : "");

        // Health score badge color
        int color;
        if (food.health_score >= 65) color = 0xFF43A047; // hijau
        else if (food.health_score >= 45) color = 0xFFFB8C00; // oranye
        else color = 0xFFE53935; // merah
        h.tvHealthScore.setBackgroundColor(color);

        h.cardView.setOnClickListener(v -> {
            Intent intent = new Intent(ctx, DetailActivity.class);
            intent.putExtra("food_json", new Gson().toJson(food));
            ctx.startActivity(intent);
        });
    }

    @Override public int getItemCount() { return foods.size(); }

    static class FoodVH extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvRank, tvName, tvType, tvCalories, tvMacros, tvHealthScore, tvExplanation;

        FoodVH(@NonNull View v) {
            super(v);
            cardView = (CardView) v;
            tvRank = v.findViewById(R.id.tv_rank);
            tvName = v.findViewById(R.id.tv_food_name);
            tvType = v.findViewById(R.id.tv_food_type);
            tvCalories = v.findViewById(R.id.tv_calories);
            tvMacros = v.findViewById(R.id.tv_macros);
            tvHealthScore = v.findViewById(R.id.tv_health_score);
            tvExplanation = v.findViewById(R.id.tv_explanation);
        }
    }
}

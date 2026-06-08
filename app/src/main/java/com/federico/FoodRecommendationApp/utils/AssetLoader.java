package com.federico.FoodRecommendationApp.utils;

import android.content.Context;

import com.federico.FoodRecommendationApp.model.Food;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.List;

public class AssetLoader {

    /** Load foods.json dari assets */
    public static List<Food> loadFoods(Context context) throws IOException {
        InputStream is = context.getAssets().open("foods.json");
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) sb.append(line);
        reader.close();

        Type listType = new TypeToken<List<Food>>() {}.getType();
        return new Gson().fromJson(sb.toString(), listType);
    }

    /** Load file bytes dari assets (untuk ONNX model) */
    public static byte[] loadBytes(Context context, String fileName) throws IOException {
        InputStream is = context.getAssets().open(fileName);
        byte[] buffer = new byte[is.available()];
        is.read(buffer);
        is.close();
        return buffer;
    }
}

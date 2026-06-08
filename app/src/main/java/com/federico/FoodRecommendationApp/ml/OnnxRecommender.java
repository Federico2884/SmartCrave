package com.federico.FoodRecommendationApp.ml;

import android.content.Context;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;

import com.federico.FoodRecommendationApp.utils.AssetLoader;

import java.io.IOException;
import java.nio.FloatBuffer;
import java.util.Collections;

public class OnnxRecommender {

    private static final String MODEL_FILE  = "food_recommender.onnx";
    private static final String INPUT_NAME  = "target_nutrition";
    private static final String OUTPUT_NAME = "similarities";
    private static final int    N_FEATURES  = 12;

    private OrtEnvironment env;
    private OrtSession session;
    private boolean isReady = false;

    /** Load model dari assets (panggil dari thread background) */
    public void load(Context context) throws IOException, OrtException {
        byte[] modelBytes = AssetLoader.loadBytes(context, MODEL_FILE);
        env = OrtEnvironment.getEnvironment();
        OrtSession.SessionOptions opts = new OrtSession.SessionOptions();
        opts.setIntraOpNumThreads(2);
        session = env.createSession(modelBytes, opts);
        isReady = true;
    }

    /**
     * Jalankan ONNX inference.
     * @param nutritionVector float[12] sesuai urutan FEATURE_ORDER
     * @return float[N] — cosine similarity terhadap semua makanan
     */
    public float[] getSimilarities(float[] nutritionVector) throws OrtException {
        if (!isReady) throw new IllegalStateException("Model belum diload. Panggil load() dulu.");
        if (nutritionVector.length != N_FEATURES)
            throw new IllegalArgumentException("Input harus " + N_FEATURES + " fitur, dapat " + nutritionVector.length);

        long[] shape = {N_FEATURES};
        OnnxTensor input = OnnxTensor.createTensor(env, FloatBuffer.wrap(nutritionVector), shape);

        OrtSession.Result result = session.run(Collections.singletonMap(INPUT_NAME, input));
        float[] sims = (float[]) result.get(OUTPUT_NAME).get().getValue();

        input.close();
        result.close();
        return sims;
    }

    public boolean isReady() { return isReady; }

    public void close() {
        try {
            if (session != null) session.close();
            if (env != null)     env.close();
        } catch (OrtException ignored) {}
        isReady = false;
    }
}

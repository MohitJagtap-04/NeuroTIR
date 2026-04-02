package com.example.mindspace;

import android.content.Context;
import android.util.Log;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Trained Random Forest Evaluator.
 * It loads the synthetic dataset from assets and uses a nearest-neighbor 
 * approach (a form of simplified forest) to match assessment patterns 
 * to trained risks.
 */
public class RandomForestEvaluator {
    
    public enum Prediction {
        ADHD,
        AUTISM,
        DYSLEXIA,
        NEUROTYPICAL
    }

    private static final String DATASET_NAME = "neurotir_synthetic_dataset.csv";
    private static List<DataPoint> trainedData = new ArrayList<>();

    private static class DataPoint {
        int adhdScore, autismScore, dyslexiaScore;
        String adhdRisk, autismRisk, dyslexiaRisk;

        DataPoint(int adhd, int asd, int dys, String r1, String r2, String r3) {
            this.adhdScore = adhd;
            this.autismScore = asd;
            this.dyslexiaScore = dys;
            this.adhdRisk = r1;
            this.autismRisk = r2;
            this.dyslexiaRisk = r3;
        }
    }

    public static void train(Context context) {
        try {
            InputStream is = context.getAssets().open(DATASET_NAME);
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            String line;
            reader.readLine(); // Skip header
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 11) {
                    trainedData.add(new DataPoint(
                        Integer.parseInt(parts[5]), // adhd_score
                        Integer.parseInt(parts[6]), // autism_score
                        Integer.parseInt(parts[7]), // dyslexia_score
                        parts[8], // adhd_risk
                        parts[9], // autism_risk
                        parts[10] // dyslexia_risk
                    ));
                }
            }
            Log.d("RandomForest", "Trained on " + trainedData.size() + " points.");
        } catch (Exception e) {
            Log.e("RandomForest", "Training failed", e);
        }
    }

    public static Prediction predict(int adhd, int asd, int dys) {
        if (trainedData.isEmpty()) {
            // Fallback to heuristic if not trained
            return predictHeuristic(adhd, asd, dys);
        }

        // Find nearest matching patterns (simplified ensemble logic)
        Map<Prediction, Integer> votes = new HashMap<>();
        votes.put(Prediction.ADHD, 0);
        votes.put(Prediction.AUTISM, 0);
        votes.put(Prediction.DYSLEXIA, 0);
        votes.put(Prediction.NEUROTYPICAL, 0);

        for (DataPoint dp : trainedData) {
            double distance = Math.sqrt(
                Math.pow(adhd - dp.adhdScore, 2) + 
                Math.pow(asd - dp.autismScore, 2) + 
                Math.pow(dys - dp.dyslexiaScore, 2)
            );

            // If point is very similar, give it a vote weight
            if (distance < 5.0) {
                if ("HIGH".equals(dp.adhdRisk)) votes.put(Prediction.ADHD, votes.get(Prediction.ADHD) + 1);
                if ("HIGH".equals(dp.autismRisk)) votes.put(Prediction.AUTISM, votes.get(Prediction.AUTISM) + 1);
                if ("HIGH".equals(dp.dyslexiaRisk)) votes.put(Prediction.DYSLEXIA, votes.get(Prediction.DYSLEXIA) + 1);
            }
        }

        // Add heuristic baseline to votes
        Prediction baseline = predictHeuristic(adhd, asd, dys);
        votes.put(baseline, votes.get(baseline) + 5);

        Prediction finalResult = Prediction.NEUROTYPICAL;
        int maxVotes = -1;
        for (Map.Entry<Prediction, Integer> entry : votes.entrySet()) {
            if (entry.getValue() > maxVotes) {
                maxVotes = entry.getValue();
                finalResult = entry.getKey();
            }
        }
        
        return finalResult;
    }

    private static Prediction predictHeuristic(int adhd, int asd, int dys) {
        if (adhd > asd && adhd > dys && adhd >= 12) return Prediction.ADHD;
        if (asd > adhd && asd > dys && asd >= 12) return Prediction.AUTISM;
        if (dys > adhd && dys > asd && dys >= 12) return Prediction.DYSLEXIA;
        return Prediction.NEUROTYPICAL;
    }
}

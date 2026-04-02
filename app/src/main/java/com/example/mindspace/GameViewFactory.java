package com.example.mindspace;

import android.content.Context;
import android.view.View;

public class GameViewFactory {
    public static View createGameView(Context context, String gameId, int level, BaseGameActivity.GameCallback callback) {
        switch (gameId) {
            // Group 1
            case "g1": return new RedLightGreenLightView(context, level, callback);
            case "g2": return new SimonsSequenceView(context, level, callback);
            case "g3": return new BubblePopView(context, level, callback);
            case "g4": return new FaceMatchView(context, level, callback);
            case "g5": return new MorningTrainView(context, level, callback);
            case "g6": return new CosmicSandView(context, level, callback);
            case "g7": return new LetterCatcherView(context, level, callback);
            case "g8": return new RhymeTrainView(context, level, callback);
            case "g9": return new LetterTraceView(context, level, callback);
            
            // Group 2
            case "g10": return new ShapeShifterView(context, level, callback);
            case "g11": return new MeteorShieldView(context, level, callback);
            case "g12": return new MazeMasterPlannerView(context, level, callback);
            case "g13": return new ChatChoicesView(context, level, callback);
            case "g14": return new DetectiveDeskView(context, level, callback);
            case "g15": return new FractalPuzzlesView(context, level, callback);
            case "g16": return new ScrollingStoryView(context, level, callback);
            case "g17": return new WordBuilderView(context, level, callback);
            case "g18": return new TetriWordsView(context, level, callback);

            // Group 3
            case "g19": return new CafeManagerView(context, level, callback);
            case "g20": return new NBackChallengeView(context, level, callback);
            case "g21": return new BinauralFlowView(context, level, callback);
            case "g22": return new InterviewSimulatorView(context, level, callback);
            case "g23": return new RuleBreakerView(context, level, callback);
            case "g24": return new ToneReaderView(context, level, callback);
            case "g25": return new RapidWordDisplayView(context, level, callback);
            case "g26": return new RootWeaverView(context, level, callback);
            case "g27": return new MindMapMakerView(context, level, callback);

            default: return null;
        }
    }
}

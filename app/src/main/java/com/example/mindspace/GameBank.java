package com.example.mindspace;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class GameBank {
    private static List<GameInfo> games = new ArrayList<>();

    static {
        // --- Age Group 1: 5-10 Years (Child) ---
        // ADHD
        games.add(new GameInfo("g1", "Red Light, Green Light", "Trains impulse control and reaction time.", "Child", "ADHD", BaseGameActivity.class, R.drawable.redlight_greenlight_tapper));
        games.add(new GameInfo("g2", "Simon's Space Sequence", "Improves short-term working memory.", "Child", "ADHD", BaseGameActivity.class, R.drawable.space));
        games.add(new GameInfo("g3", "Target Bubble Pop", "Enhances selective attention.", "Child", "ADHD", BaseGameActivity.class, R.drawable.bubble));
        // Autism
        games.add(new GameInfo("g4", "Face Match Maker", "Aids in recognizing facial expressions.", "Child", "AUTISM", BaseGameActivity.class, R.drawable.face_match_maker));
        games.add(new GameInfo("g5", "Morning Train", "Supports comfort in routines and sequencing.", "Child", "AUTISM", BaseGameActivity.class, R.drawable.morning_train));
        games.add(new GameInfo("g6", "Cosmic Sand", "Sensory regulation and decompression.", "Child", "AUTISM", BaseGameActivity.class, R.drawable.cosmic));
        // Dyslexia
        games.add(new GameInfo("g7", "Letter Catcher", "Differentiate commonly confused letters.", "Child", "DYSLEXIA", BaseGameActivity.class, R.drawable.letter));
        games.add(new GameInfo("g8", "Rhyme Train", "Builds phonological awareness.", "Child", "DYSLEXIA", BaseGameActivity.class, R.drawable.rhyme_train));
        games.add(new GameInfo("g9", "Magic Letter Trace", "Reinforces motor memory for letter shapes.", "Child", "DYSLEXIA", BaseGameActivity.class, R.drawable.magic));

        // --- Age Group 2: 11-15 Years (Teen) ---
        // ADHD
        games.add(new GameInfo("g10", "Shape Shifter", "Trains cognitive flexibility.", "Teen", "ADHD", BaseGameActivity.class, R.drawable.shapelifter));
        games.add(new GameInfo("g11", "Meteor Shield", "Builds sustained attention span.", "Teen", "ADHD", BaseGameActivity.class, R.drawable.meteor));
        games.add(new GameInfo("g12", "Maze Master Planner", "Develops forward-planning.", "Teen", "ADHD", BaseGameActivity.class, R.drawable.maze));
        // Autism
        games.add(new GameInfo("g13", "Chat Choices", "Safe practice for social communication.", "Teen", "AUTISM", BaseGameActivity.class, R.drawable.chat));
        games.add(new GameInfo("g14", "Detective Desk", "Practices perspective-taking.", "Teen", "AUTISM", BaseGameActivity.class, R.drawable.detective));
        games.add(new GameInfo("g15", "Fractal Puzzles", "Structured, logic-based puzzles.", "Teen", "AUTISM", BaseGameActivity.class, R.drawable.puzzles));
        // Dyslexia
        games.add(new GameInfo("g16", "Scrolling Story", "Trains smooth visual tracking.", "Teen", "DYSLEXIA", BaseGameActivity.class, R.drawable.morning_train)); // Reusing relevant icon if specific one not listed
        games.add(new GameInfo("g17", "Word Builder", "Teaches morphological awareness.", "Teen", "DYSLEXIA", BaseGameActivity.class, R.drawable.word_builder));
        games.add(new GameInfo("g18", "Tetri-Words", "Enhances spatial awareness in text.", "Teen", "DYSLEXIA", BaseGameActivity.class, R.drawable.tetra));

        // --- Age Group 3: 16-20 Years (YoungAdult) ---
        // ADHD
        games.add(new GameInfo("g19", "Cafe Manager", "Real-world prioritization practice.", "YoungAdult", "ADHD", BaseGameActivity.class, R.drawable.cafe));
        games.add(new GameInfo("g20", "N-Back Challenge", "Stretches working memory capacity.", "YoungAdult", "ADHD", BaseGameActivity.class, R.drawable.n_bank_challange));
        games.add(new GameInfo("g21", "Binaural Flow", "Trains deep, sustained focus.", "YoungAdult", "ADHD", BaseGameActivity.class, R.drawable.binaural_flow));
        // Autism
        games.add(new GameInfo("g22", "Interview Simulator", "Prepares for real-world social interactions.", "YoungAdult", "AUTISM", BaseGameActivity.class, R.drawable.interview));
        games.add(new GameInfo("g23", "Rule Breaker", "Encourages flexible thinking.", "YoungAdult", "AUTISM", BaseGameActivity.class, R.drawable.rule_breaker));
        games.add(new GameInfo("g24", "Tone Reader", "Bridges gap in vocal inflections.", "YoungAdult", "AUTISM", BaseGameActivity.class, R.drawable.tone_breaker));
        // Dyslexia
        games.add(new GameInfo("g25", "Rapid Word Display", "Builds sight-word recognition.", "YoungAdult", "DYSLEXIA", BaseGameActivity.class, R.drawable.rapid_word_display));
        games.add(new GameInfo("g26", "Root Weaver", "Logical approach to large words.", "YoungAdult", "DYSLEXIA", BaseGameActivity.class, R.drawable.rootweaver));
        games.add(new GameInfo("g27", "Mind Map Maker", "Aids in essay planning.", "YoungAdult", "DYSLEXIA", BaseGameActivity.class, R.drawable.mind_map_maker));
    }

    public static List<GameInfo> getFilteredGames(String ageGroup, String condition) {
        return games.stream()
                .filter(g -> g.getAgeGroup().equalsIgnoreCase(ageGroup) && g.getCondition().equalsIgnoreCase(condition))
                .collect(Collectors.toList());
    }
}

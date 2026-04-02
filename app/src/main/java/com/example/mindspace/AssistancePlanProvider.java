package com.example.mindspace;

public class AssistancePlanProvider {

    public static String getPlan(String prediction, String ageGroup) {
        if (prediction == null) return "Please complete the assessment to receive your plan.";

        switch (prediction) {
            case "ADHD":
                return getADHDPlan(ageGroup);
            case "AUTISM":
                return getAutismPlan(ageGroup);
            case "DYSLEXIA":
                return getDyslexiaPlan(ageGroup);
            default:
                return "Your profile is neurotypical. Continue using our cognitive games to maintain and sharpen your mental focus and memory!";
        }
    }

    private static String getADHDPlan(String age) {
        if ("Child".equals(age)) {
            return "ADHD Assistance Plan (Ages 5-10):\n" +
                   "1. Interactive Play: Use 'Red Light, Green Light' for 10 mins daily to improve impulse control.\n" +
                   "2. Visual Timers: Use timers for homework to build time awareness.\n" +
                   "3. Movement Breaks: 5-minute 'wiggle breaks' between learning tasks.\n" +
                   "4. Reward System: Small immediate rewards for task completion.";
        } else if ("Teen".equals(age)) {
            return "ADHD Assistance Plan (Ages 11-15):\n" +
                   "1. Cognitive Flexibility: Play 'Shape Shifter' to practice task switching.\n" +
                   "2. Chunking: Break large projects into 3 clear steps.\n" +
                   "3. Digital Focus: Use 'Meteor Shield' to build sustained attention.\n" +
                   "4. Organization: Use a planner for daily school assignments.";
        } else {
            return "ADHD Assistance Plan (Ages 16-20):\n" +
                   "1. Executive Function: Use 'Cafe Manager' to practice real-world prioritization.\n" +
                   "2. N-Back Training: 15 mins of 'N-Back Challenge' to expand working memory.\n" +
                   "3. Deep Focus: 'Binaural Flow' sessions while studying to reduce distractibility.\n" +
                   "4. Prioritization: Rank tasks by urgency and effort every morning.";
        }
    }

    private static String getAutismPlan(String age) {
        if ("Child".equals(age)) {
            return "Autism Assistance Plan (Ages 5-10):\n" +
                   "1. Emotion Recognition: 'Face Match Maker' to identify primary expressions.\n" +
                   "2. Predictability: Use 'Morning Train' to visualize daily routines.\n" +
                   "3. Sensory Regulation: 'Cosmic Sand' sessions whenever feeling overwhelmed.\n" +
                   "4. Social Stories: Practice simple 'Hello' and 'Goodbye' scenarios.";
        } else if ("Teen".equals(age)) {
            return "Autism Assistance Plan (Ages 11-15):\n" +
                   "1. Social Communication: 'Chat Choices' to practice socially appropriate replies.\n" +
                   "2. Perspective Taking: 'Detective Desk' to deduce how others might feel.\n" +
                   "3. Structured Logic: 'Fractal Puzzles' for calming, pattern-based focus.\n" +
                   "4. Routine Prep: Visualize schedule changes 24 hours in advance.";
        } else {
            return "Autism Assistance Plan (Ages 16-20):\n" +
                   "1. Professional Skills: 'Interview Simulator' to practice subtle social cues.\n" +
                   "2. Tone Interpretation: 'Tone Reader' to identify sarcasm and inflections.\n" +
                   "3. Cognitive Flexibility: 'Rule Breaker' to adapt to sudden change.\n" +
                   "4. Workplace Readiness: Practice advocating for sensory needs in professional settings.";
        }
    }

    private static String getDyslexiaPlan(String age) {
        if ("Child".equals(age)) {
            return "Dyslexia Assistance Plan (Ages 5-10):\n" +
                   "1. Visual Discrimination: 'Letter Catcher' to distinguish mirrored letters (b/d).\n" +
                   "2. Phonemic Awareness: 'Rhyme Train' to build sound-letter associations.\n" +
                   "3. Motor Memory: 'Magic Letter Trace' for foundational writing flow.\n" +
                   "4. Multisensory Reading: Use fingers to follow words while reading aloud.";
        } else if ("Teen".equals(age)) {
            return "Dyslexia Assistance Plan (Ages 11-15):\n" +
                   "1. Visual Tracking: 'Scrolling Story' to practice smooth line transitions.\n" +
                   "2. Word Structure: 'Word Builder' to master prefixes and suffixes.\n" +
                   "3. Spatial Text: 'Tetri-Words' to recognize word shapes and lengths.\n" +
                   "4. Audio Integration: Use text-to-speech for long school chapters.";
        } else {
            return "Dyslexia Assistance Plan (Ages 16-20):\n" +
                   "1. Reading Fluency: 'Rapid Word Display (RSVP)' to increase sight-word speed.\n" +
                   "2. Advanced Vocabulary: 'Root Weaver' to connect Greek/Latin origins.\n" +
                   "3. Thought Organization: 'Mind Map Maker' for essay and project planning.\n" +
                   "4. Structural Reading: Highlight main ideas vs. supporting details in different colors.";
        }
    }
}

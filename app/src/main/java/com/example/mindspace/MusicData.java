package com.example.mindspace;

import java.util.ArrayList;
import java.util.List;

public class MusicData {
    public static List<Song> getSongs() {
        List<Song> songs = new ArrayList<>();
        
        // Use direct MP3 URLs for in-app playback
        String baseMp3 = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-";

        // ADHD - Child (5-10)
        songs.add(new Song("Focus & Flow", "NeuroBeats", baseMp3 + "1.mp3", "ADHD", "Child", R.drawable.ic_adhd_small));
        songs.add(new Song("Concentration Wave", "MindTune", baseMp3 + "2.mp3", "ADHD", "Child", R.drawable.ic_adhd_small));
        songs.add(new Song("Steady Mind", "Focus Studio", baseMp3 + "3.mp3", "ADHD", "Child", R.drawable.ic_adhd_small));
        songs.add(new Song("Quiet Time", "Calm Kids", baseMp3 + "4.mp3", "ADHD", "Child", R.drawable.ic_adhd_small));
        songs.add(new Song("Active Listening", "Alpha Waves", baseMp3 + "5.mp3", "ADHD", "Child", R.drawable.ic_adhd_small));
        songs.add(new Song("Zen Garden", "Nature Sounds", baseMp3 + "6.mp3", "ADHD", "Child", R.drawable.ic_adhd_small));
        songs.add(new Song("Brain Power", "NeuroTIR", baseMp3 + "7.mp3", "ADHD", "Child", R.drawable.ic_adhd_small));
        songs.add(new Song("Gentle Rhythm", "Soft Beats", baseMp3 + "8.mp3", "ADHD", "Child", R.drawable.ic_adhd_small));
        songs.add(new Song("Pure Focus", "Deep Concentration", baseMp3 + "9.mp3", "ADHD", "Child", R.drawable.ic_adhd_small));
        songs.add(new Song("Cloud Nine", "Dreamscape", baseMp3 + "10.mp3", "ADHD", "Child", R.drawable.ic_adhd_small));

        // Autism - Child (5-10)
        songs.add(new Song("Calm Breeze", "NeuroHarmony", baseMp3 + "11.mp3", "AUTISM", "Child", R.drawable.ic_autism_small));
        songs.add(new Song("Gentle Echoes", "Peaceful Mind", baseMp3 + "12.mp3", "AUTISM", "Child", R.drawable.ic_autism_small));
        songs.add(new Song("Soft Rain", "Zen Nature", baseMp3 + "13.mp3", "AUTISM", "Child", R.drawable.ic_autism_small));
        songs.add(new Song("Moonlight Path", "Starlight Melodies", baseMp3 + "14.mp3", "AUTISM", "Child", R.drawable.ic_autism_small));
        songs.add(new Song("Quiet Ripple", "Ocean Dreams", baseMp3 + "15.mp3", "AUTISM", "Child", R.drawable.ic_autism_small));
        songs.add(new Song("Warm Hug", "Comfort Sound", baseMp3 + "16.mp3", "AUTISM", "Child", R.drawable.ic_autism_small));
        songs.add(new Song("Safe Space", "Serenity", baseMp3 + "1.mp3", "AUTISM", "Child", R.drawable.ic_autism_small));
        songs.add(new Song("Floating Clouds", "Dreamer", baseMp3 + "2.mp3", "AUTISM", "Child", R.drawable.ic_autism_small));
        songs.add(new Song("Inner Peace", "Soul Balance", baseMp3 + "3.mp3", "AUTISM", "Child", R.drawable.ic_autism_small));
        songs.add(new Song("Golden Light", "Ambient Flow", baseMp3 + "4.mp3", "AUTISM", "Child", R.drawable.ic_autism_small));

        // Dyslexia - Child (5-10)
        songs.add(new Song("Reading Flow", "Alpha Mind", baseMp3 + "5.mp3", "DYSLEXIA", "Child", R.drawable.ic_dyslexia_small));
        songs.add(new Song("Rhythmic Words", "Study Beats", baseMp3 + "6.mp3", "DYSLEXIA", "Child", R.drawable.ic_dyslexia_small));
        songs.add(new Song("Clear Path", "Focus Audio", baseMp3 + "7.mp3", "DYSLEXIA", "Child", R.drawable.ic_dyslexia_small));
        songs.add(new Song("Gentle Literacy", "Brain Waves", baseMp3 + "8.mp3", "DYSLEXIA", "Child", R.drawable.ic_dyslexia_small));
        songs.add(new Song("Steady Pace", "Reading Buddy", baseMp3 + "9.mp3", "DYSLEXIA", "Child", R.drawable.ic_dyslexia_small));
        songs.add(new Song("Word Bridge", "CogniFlow", baseMp3 + "10.mp3", "DYSLEXIA", "Child", R.drawable.ic_dyslexia_small));
        songs.add(new Song("Sound Association", "PhonoPlay", baseMp3 + "11.mp3", "DYSLEXIA", "Child", R.drawable.ic_dyslexia_small));
        songs.add(new Song("Letter Balance", "Zen Study", baseMp3 + "12.mp3", "DYSLEXIA", "Child", R.drawable.ic_dyslexia_small));
        songs.add(new Song("Focus Field", "Deep Mind", baseMp3 + "13.mp3", "DYSLEXIA", "Child", R.drawable.ic_dyslexia_small));
        songs.add(new Song("Success Story", "Ambient Learning", baseMp3 + "14.mp3", "DYSLEXIA", "Child", R.drawable.ic_dyslexia_small));

        // ADHD - Teen (11-15)
        songs.add(new Song("Teen Focus", "BeatLab", baseMp3 + "15.mp3", "ADHD", "Teen", R.drawable.ic_adhd_teen));
        songs.add(new Song("Sustained Attention", "Focus Master", baseMp3 + "16.mp3", "ADHD", "Teen", R.drawable.ic_adhd_teen));
        songs.add(new Song("Cognitive Flow", "Neural Beams", baseMp3 + "1.mp3", "ADHD", "Teen", R.drawable.ic_adhd_teen));
        songs.add(new Song("Concentration Hub", "Alpha Teen", baseMp3 + "2.mp3", "ADHD", "Teen", R.drawable.ic_adhd_teen));
        songs.add(new Song("Mindful Study", "Study Zone", baseMp3 + "3.mp3", "ADHD", "Teen", R.drawable.ic_adhd_teen));
        songs.add(new Song("Mental Clarity", "Zen Teen", baseMp3 + "4.mp3", "ADHD", "Teen", R.drawable.ic_adhd_teen));
        songs.add(new Song("Deep Concentration", "Brain Hub", baseMp3 + "5.mp3", "ADHD", "Teen", R.drawable.ic_adhd_teen));
        songs.add(new Song("Focused Pulse", "Rhythm Labs", baseMp3 + "6.mp3", "ADHD", "Teen", R.drawable.ic_adhd_teen));
        songs.add(new Song("Alpha Study", "Peak State", baseMp3 + "7.mp3", "ADHD", "Teen", R.drawable.ic_adhd_teen));
        songs.add(new Song("Synapse Flow", "Focus Lab", baseMp3 + "8.mp3", "ADHD", "Teen", R.drawable.ic_adhd_teen));

        // Autism - Teen (11-15)
        songs.add(new Song("Steps To Mindfulness", "Calm", baseMp3 + "9.mp3", "AUTISM", "Teen", R.drawable.ic_autism_teen));
        songs.add(new Song("Comfortable under the Surface", "Hanna Li", baseMp3 + "10.mp3", "AUTISM", "Teen", R.drawable.ic_autism_teen));
        songs.add(new Song("Open Air", "Helmut Schenker", baseMp3 + "11.mp3", "AUTISM", "Teen", R.drawable.ic_autism_teen));
        songs.add(new Song("Shape of Your Breathing", "Hanna Li", baseMp3 + "12.mp3", "AUTISM", "Teen", R.drawable.ic_autism_teen));
        songs.add(new Song("Garden of Night", "Hanna Li", baseMp3 + "13.mp3", "AUTISM", "Teen", R.drawable.ic_autism_teen));
        songs.add(new Song("Alleviated Mind", "Hanna Li", baseMp3 + "14.mp3", "AUTISM", "Teen", R.drawable.ic_autism_teen));
        songs.add(new Song("Fire Light", "The Golden Peacock", baseMp3 + "15.mp3", "AUTISM", "Teen", R.drawable.ic_autism_teen));
        songs.add(new Song("The Alabaster Coast", "Hanna Li", baseMp3 + "16.mp3", "AUTISM", "Teen", R.drawable.ic_autism_teen));
        songs.add(new Song("Sikhiya", "369", baseMp3 + "1.mp3", "AUTISM", "Teen", R.drawable.ic_autism_teen));
        songs.add(new Song("Celestial Repose", "Amber", baseMp3 + "2.mp3", "AUTISM", "Teen", R.drawable.ic_autism_teen));

        // Dyslexia - Teen (11-15)
        songs.add(new Song("Gavotte des Papillons", "Diana", baseMp3 + "3.mp3", "DYSLEXIA", "Teen", R.drawable.ic_dyslexia_teen));
        songs.add(new Song("J. S. Bach: Cello Suite No. 2", "Bach", baseMp3 + "4.mp3", "DYSLEXIA", "Teen", R.drawable.ic_dyslexia_teen));
        songs.add(new Song("Vivaldi: The Four Seasons", "Vivaldi", baseMp3 + "5.mp3", "DYSLEXIA", "Teen", R.drawable.ic_dyslexia_teen));
        songs.add(new Song("Fugue in G", "Bach", baseMp3 + "6.mp3", "DYSLEXIA", "Teen", R.drawable.ic_dyslexia_teen));
        songs.add(new Song("Mozart: Violin Sonata in E", "Mozart", baseMp3 + "7.mp3", "DYSLEXIA", "Teen", R.drawable.ic_dyslexia_teen));
        songs.add(new Song("Nocturne in E-Flat", "Chopin", baseMp3 + "8.mp3", "DYSLEXIA", "Teen", R.drawable.ic_dyslexia_teen));
        songs.add(new Song("Gymnopedie No. 1", "Satie", baseMp3 + "9.mp3", "DYSLEXIA", "Teen", R.drawable.ic_dyslexia_teen));
        songs.add(new Song("Clair de Lune", "Debussy", baseMp3 + "10.mp3", "DYSLEXIA", "Teen", R.drawable.ic_dyslexia_teen));
        songs.add(new Song("Adagio for Strings", "Barber", baseMp3 + "11.mp3", "DYSLEXIA", "Teen", R.drawable.ic_dyslexia_teen));
        songs.add(new Song("Moonlight Sonata", "Beethoven", baseMp3 + "12.mp3", "DYSLEXIA", "Teen", R.drawable.ic_dyslexia_teen));

        // ADHD - YoungAdult (16-20)
        songs.add(new Song("Before I Wake", "Mizlo", baseMp3 + "13.mp3", "ADHD", "YoungAdult", R.drawable.ic_adhd_big));
        songs.add(new Song("Faded in Florence", "Guustav", baseMp3 + "14.mp3", "ADHD", "YoungAdult", R.drawable.ic_adhd_big));
        songs.add(new Song("sockervadd", "bomull", baseMp3 + "15.mp3", "ADHD", "YoungAdult", R.drawable.ic_adhd_big));
        songs.add(new Song("Staying Inside Tonight", "Guustav", baseMp3 + "16.mp3", "ADHD", "YoungAdult", R.drawable.ic_adhd_big));
        songs.add(new Song("Nurtured Nature", "Guustav", baseMp3 + "1.mp3", "ADHD", "YoungAdult", R.drawable.ic_adhd_big));
        songs.add(new Song("Turquoise Daydream", "Jobii", baseMp3 + "2.mp3", "ADHD", "YoungAdult", R.drawable.ic_adhd_big));
        songs.add(new Song("Sweet Dreams", "Mizlo", baseMp3 + "3.mp3", "ADHD", "YoungAdult", R.drawable.ic_adhd_big));
        songs.add(new Song("Tea Tree", "Jobii", baseMp3 + "4.mp3", "ADHD", "YoungAdult", R.drawable.ic_adhd_big));
        songs.add(new Song("The Girl From Boo", "Henyat", baseMp3 + "5.mp3", "ADHD", "YoungAdult", R.drawable.ic_adhd_big));
        songs.add(new Song("Last Minute Study", "Matt L", baseMp3 + "6.mp3", "ADHD", "YoungAdult", R.drawable.ic_adhd_big));

        // Autism - YoungAdult (16-20)
        songs.add(new Song("Says Dava", "Lotus", baseMp3 + "7.mp3", "AUTISM", "YoungAdult", R.drawable.ic_autism_big));
        songs.add(new Song("The Crimson Tide", "Calm Seas", baseMp3 + "8.mp3", "AUTISM", "YoungAdult", R.drawable.ic_autism_big));
        songs.add(new Song("Slow Dancing on Water", "Chill", baseMp3 + "9.mp3", "AUTISM", "YoungAdult", R.drawable.ic_autism_big));
        songs.add(new Song("Mijas", "Lotus", baseMp3 + "10.mp3", "AUTISM", "YoungAdult", R.drawable.ic_autism_big));
        songs.add(new Song("432 Water Crystals", "369", baseMp3 + "11.mp3", "AUTISM", "YoungAdult", R.drawable.ic_autism_big));
        songs.add(new Song("Laisse moi partir", "Lo Mimite", baseMp3 + "12.mp3", "AUTISM", "YoungAdult", R.drawable.ic_autism_big));
        songs.add(new Song("Letter to a Friend", "Lotus", baseMp3 + "13.mp3", "AUTISM", "YoungAdult", R.drawable.ic_autism_big));
        songs.add(new Song("Profound", "Rannar Sillard", baseMp3 + "14.mp3", "AUTISM", "YoungAdult", R.drawable.ic_autism_big));
        songs.add(new Song("Beach House", "Mochas", baseMp3 + "15.mp3", "AUTISM", "YoungAdult", R.drawable.ic_autism_big));
        songs.add(new Song("Staying on the Sideline", "Hanna Li", baseMp3 + "16.mp3", "AUTISM", "YoungAdult", R.drawable.ic_autism_big));

        // Dyslexia - YoungAdult (16-20)
        songs.add(new Song("This Close", "Myysk", baseMp3 + "1.mp3", "DYSLEXIA", "YoungAdult", R.drawable.ic_dyslexia_big));
        songs.add(new Song("Retrograde", "Auxjack", baseMp3 + "2.mp3", "DYSLEXIA", "YoungAdult", R.drawable.ic_dyslexia_big));
        songs.add(new Song("Sun Screen", "Timothy Infinite", baseMp3 + "3.mp3", "DYSLEXIA", "YoungAdult", R.drawable.ic_dyslexia_big));
        songs.add(new Song("Allergy Season", "Guustavv", baseMp3 + "4.mp3", "DYSLEXIA", "YoungAdult", R.drawable.ic_dyslexia_big));
        songs.add(new Song("Grounded", "Smartface", baseMp3 + "5.mp3", "DYSLEXIA", "YoungAdult", R.drawable.ic_dyslexia_big));
        songs.add(new Song("Breathing Room", "Dylan Sitts", baseMp3 + "6.mp3", "DYSLEXIA", "YoungAdult", R.drawable.ic_dyslexia_big));
        songs.add(new Song("Infinite Abyss", "Auxjack", baseMp3 + "7.mp3", "DYSLEXIA", "YoungAdult", R.drawable.ic_dyslexia_big));
        songs.add(new Song("Drifter", "Jobii", baseMp3 + "8.mp3", "DYSLEXIA", "YoungAdult", R.drawable.ic_dyslexia_big));
        songs.add(new Song("älv", "bomull", baseMp3 + "9.mp3", "DYSLEXIA", "YoungAdult", R.drawable.ic_dyslexia_big));
        songs.add(new Song("D.W.B (Instrumental Version)", "Matt Large", baseMp3 + "10.mp3", "DYSLEXIA", "YoungAdult", R.drawable.ic_dyslexia_big));

        return songs;
    }
}

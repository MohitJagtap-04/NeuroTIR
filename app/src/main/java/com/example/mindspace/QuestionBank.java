package com.example.mindspace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuestionBank {

    public static List<Question> getQuestionsForAge(String ageGroup) {
        List<Question> list = new ArrayList<>();

        if (ageGroup != null) {
            switch (ageGroup) {
                case "Child":
                    list.addAll(getChildQuestions());
                    break;
                case "YoungAdult":
                    list.addAll(getYoungAdultQuestions());
                    break;
                default:
                    list.addAll(getTeenQuestions());
                    break;
            }
        }

        Collections.shuffle(list);
        return list;
    }

    private static List<Question> getChildQuestions() {
        List<Question> list = new ArrayList<>();
        // ADHD (10)
        list.add(new Question("Do you find yourself interrupting others while they are speaking?", "ADHD"));
        list.add(new Question("If someone gives you two things to do at once (a 2-step instruction), can you do both?", "ADHD"));
        list.add(new Question("What is happening in this picture indicating?", "ADHD", R.drawable.adhd_a, "distracted|daydreaming|looking away|not listening"));
        list.add(new Question("How would you describe the person's behavior in this image?", "ADHD", R.drawable.adhd_b, "restless|fidgeting|moving|climbing|active"));
        list.add(new Question("How often do you lose your things (like toys or school supplies)?", "ADHD"));
        list.add(new Question("Do you feel like your mind 'wanders off' when a teacher is talking?", "ADHD"));
        list.add(new Question("Do you get frustrated easily if you can't finish a task perfectly?", "ADHD"));
        list.add(new Question("Do you forget to brush your teeth unless reminded?", "ADHD"));
        list.add(new Question("Do you climb or run where you shouldn't?", "ADHD"));
        list.add(new Question("Do you make careless mistakes in homework?", "ADHD"));

        // ASD (10)
        list.add(new Question("When talking to others, is your speech usually appropriate for the situation?", "ASD"));
        list.add(new Question("Describe what is happening in this social interaction.", "ASD", R.drawable.autism_a, "sharing|giving|playing together|cooperation|kindness"));
        list.add(new Question("What is the person in this picture feeling?", "ASD", R.drawable.autism_b, "overwhelmed|loud|noise|covering ears|sensitive|upset"));
        list.add(new Question("How clear are your sentences when you try to explain something to an adult?", "ASD"));
        list.add(new Question("Do loud noises or bright lights ever make you feel very upset?", "ASD"));
        list.add(new Question("Do you enjoy playing 'make-believe' or pretend games with others?", "ASD"));
        list.add(new Question("Is it easy for you to make new friends at school or the park?", "ASD"));
        list.add(new Question("Do you find it easy to follow the rules of a new board game?", "ASD"));
        list.add(new Question("Do you get upset if your routine changes?", "ASD"));
        list.add(new Question("Is it hard to look people in the eye?", "ASD"));

        // Dyslexia (10)
        list.add(new Question("Do you ever mix up letters like 'b' and 'd' or 'p' and 'q' while reading?", "DYS"));
        list.add(new Question("How easy is it for you to find a specific object in a very busy or cluttered picture?", "DYS"));
        list.add(new Question("Do words ever seem to reverse or flip around when you are trying to read them?", "DYS"));
        list.add(new Question("Can you retell a simple story after hearing it once?", "DYS"));
        list.add(new Question("Can you draw a simple shape (like a star or a house) clearly?", "DYS"));
        
        // Updated Audio Questions for Child (5-10)
        list.add(new Question("Type what you hear", "DYS", "dyslexia_a.mpeg", "The small blue bird flew over the green tree"));
        list.add(new Question("Type what you hear", "DYS", "dyslexia_b.mpeg", "My little dog plays with three red balls"));
        
        list.add(new Question("Do letters look like they are moving?", "DYS"));
        list.add(new Question("Is it hard to think of rhyming words?", "DYS"));
        list.add(new Question("Do you hate reading out loud?", "DYS"));
        
        return list;
    }

    private static List<Question> getTeenQuestions() {
        List<Question> list = new ArrayList<>();
        // ADHD (10)
        list.add(new Question("If given a complex 3-step instruction, how much can you complete correctly?", "ADHD"));
        list.add(new Question("Do you 'hyperfocus' on one activity for hours, ignoring everything else around you?", "ADHD"));
        list.add(new Question("What is this picture indicating about focus?", "ADHD", R.drawable.adhd_c, "unfocused|messy|disorganized|cluttered|distracted"));
        list.add(new Question("Describe the emotional state of the person in this image.", "ADHD", R.drawable.adhd_d, "anxious|worried|stressed|nervous|impatient"));
        list.add(new Question("How often do you feel 'restless,' like you need to keep moving?", "ADHD"));
        list.add(new Question("Do you struggle to start a project because you don't know which step comes first?", "ADHD"));
        list.add(new Question("How often do you forget to bring the right books or tools to class?", "ADHD"));
        list.add(new Question("Do you find it hard to keep your bedroom or locker organized?", "ADHD"));
        list.add(new Question("Can you stay focused on a conversation even if there is music playing nearby?", "ADHD"));
        list.add(new Question("Do you ever feel like you talk 'too much' compared to your friends?", "ADHD"));

        // ASD (10)
        list.add(new Question("Can you look at a social scene and accurately explain the 'vibe' or situation?", "ASD"));
        list.add(new Question("What is this person feeling based on their expression?", "ASD", R.drawable.autism_c, "sad|lonely|unhappy|isolated|depressed"));
        list.add(new Question("What social situation is being depicted here?", "ASD", R.drawable.autism_d, "avoidance|ignoring|looking away|no eye contact|shy"));
        list.add(new Question("Do you feel overwhelmed when there is a sudden change in your daily schedule?", "ASD"));
        list.add(new Question("Can you easily tell the difference between 'sarcasm' and someone being serious?", "ASD"));
        list.add(new Question("Is eye contact exhausting?", "ASD"));
        list.add(new Question("Do you struggle with social rules?", "ASD"));
        list.add(new Question("Do you have a special interest you obsess over?", "ASD"));
        list.add(new Question("Is it hard to read body language?", "ASD"));
        list.add(new Question("Do you take things very literally?", "ASD"));

        // Dyslexia (10)
        list.add(new Question("Do you ever skip lines or lose your place while reading a page of text?", "DYS"));
        list.add(new Question("Do you have a lot of difficulty remembering how to spell common words?", "DYS"));
        list.add(new Question("After listening to a short audio clip, can you summarize the main point?", "DYS"));
        list.add(new Question("How successful are you at locating specific items in a very cluttered image?", "DYS"));
        list.add(new Question("Are you able to summarize a long chapter of a book into just a few sentences?", "DYS"));
        
        // Updated Audio Questions for Teen (11-15)
        list.add(new Question("Type what you hear", "DYS", "dyslexia_c.mpeg", "The curious scientist carefully recorded the results in her notebook"));
        list.add(new Question("Type what you hear", "DYS", "dyslexia_d.mpeg", "After school, my friends and I practiced basketball before sunset"));
        
        list.add(new Question("Do you read slowly?", "DYS"));
        list.add(new Question("Is your spelling inconsistent?", "DYS"));
        list.add(new Question("Is your handwriting messy?", "DYS"));

        return list;
    }

    private static List<Question> getYoungAdultQuestions() {
        List<Question> list = new ArrayList<>();
        // ADHD (10)
        list.add(new Question("When telling a personal story, do you stay on track or do you tend to drift off-topic?", "ADHD"));
        list.add(new Question("Do you frequently forget to complete or keep track of your daily tasks?", "ADHD"));
        list.add(new Question("What does this picture suggest about task management?", "ADHD", R.drawable.adhd_e, "procrastination|waiting|sleeping|lazy|avoiding"));
        list.add(new Question("Describe the person's level of engagement in this image.", "ADHD", R.drawable.adhd_f, "bored|tired|disengaged|staring|uninterested"));
        list.add(new Question("Do you find it hard to prioritize tasks when you have a long 'to-do' list?", "ADHD"));
        list.add(new Question("Do you often find yourself 'zoning out' even when someone is looking at you?", "ADHD"));
        list.add(new Question("Do you struggle to finish the last details of a project once the 'hard part' is done?", "ADHD"));
        list.add(new Question("Do you often make 'careless' mistakes on tasks that you actually find quite easy?", "ADHD"));
        list.add(new Question("How well can you ignore background noise (like a TV or music) while studying?", "ADHD"));
        list.add(new Question("Do you find it difficult to wait your turn to speak during a group discussion?", "ADHD"));

        // ASD (10)
        list.add(new Question("Do you find it difficult to pick up on sarcasm or metaphors in a conversation?", "ASD"));
        list.add(new Question("Identify the emotion being shown in this picture.", "ASD", R.drawable.autism_e, "anger|frustrated|mad|upset|furious"));
        list.add(new Question("What is the social cue being missed in this image?", "ASD", R.drawable.autism_f, "disinterest|boredom|ignoring|distracted|rude"));
        list.add(new Question("Do you get upset or anxious when your established daily routine changes unexpectedly?", "ASD"));
        list.add(new Question("Can you follow a fast-paced conversation involving three or more people?", "ASD"));
        list.add(new Question("How often do you misinterpret the 'tone of voice' someone uses with you?", "ASD"));
        list.add(new Question("Do you feel like you are 'acting' to fit in?", "ASD"));
        list.add(new Question("Do you find small talk pointless?", "ASD"));
        list.add(new Question("Are you very sensitive to textures (food/clothes)?", "ASD"));
        list.add(new Question("Do you experience sensory overload?", "ASD"));

        // Dyslexia (10)
        list.add(new Question("How accurately can you read a paragraph and summarize the main idea immediately?", "DYS"));
        list.add(new Question("Do you ever confuse words that sound similar or have similar meanings?", "DYS"));
        list.add(new Question("How difficult is it for you to organize your thoughts into a clear written essay?", "DYS"));
        list.add(new Question("Do you feel like you have to re-read the same page of a book multiple times to understand it?", "DYS"));
        
        // Updated Audio Questions for Young Adult (16-20)
        list.add(new Question("Type what you hear", "DYS", "dyslexia_e.mpeg", "Despite feeling nervous, the student confidently presented the research findings to the audience"));
        list.add(new Question("Type what you hear", "DYS", "dyslexia_f.mpeg", "Managing time effectively becomes important when balancing studies, hobbies, and personal responsibilities"));

        list.add(new Question("Do you rely on spell-check for everything?", "DYS"));
        list.add(new Question("Is map reading difficult for you?", "DYS"));
        list.add(new Question("Do you switch numbers (read 54 as 45)?", "DYS"));
        list.add(new Question("Does text blur after reading for a while?", "DYS"));

        return list;
    }
}

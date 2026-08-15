package com.example.homeworkouttrainer.data.entity;

/**
 * Plain data model describing a single exercise. Not a Room @Entity —
 * this content ships with the app and never changes at runtime.
 */
public class Exercise {

    private final int id;
    private final String name;
    private final Category category;
    private final ExerciseType type;
    private final String description;
    private final String difficulty;
    private final String activeMuscles;
    private final int recommendedSets;
    private final int recommendedReps;
    private final int restTimeSeconds;
    private final String[] instructions;
    private final String[] commonMistakes;
    private final String[] safetyTips;
    private final String videoUrl;
    private final int imageResId;

    public Exercise(int id, String name, Category category, ExerciseType type, String description, String difficulty,
                     String activeMuscles, int recommendedSets, int recommendedReps, int restTimeSeconds,
                     String[] instructions, String[] commonMistakes, String[] safetyTips,
                     String videoUrl, int imageResId) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.type = type;
        this.description = description;
        this.difficulty = difficulty;
        this.activeMuscles = activeMuscles;
        this.recommendedSets = recommendedSets;
        this.recommendedReps = recommendedReps;
        this.restTimeSeconds = restTimeSeconds;
        this.instructions = instructions;
        this.commonMistakes = commonMistakes;
        this.safetyTips = safetyTips;
        this.videoUrl = videoUrl;
        this.imageResId = imageResId;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public Category getCategory() { return category; }
    public ExerciseType getType() { return type; }
    public String getDescription() { return description; }
    public String getDifficulty() { return difficulty; }
    public String getActiveMuscles() { return activeMuscles; }
    public int getRecommendedSets() { return recommendedSets; }
    public int getRecommendedReps() { return recommendedReps; }
    public int getRestTimeSeconds() { return restTimeSeconds; }
    public String[] getInstructions() { return instructions; }
    public String[] getCommonMistakes() { return commonMistakes; }
    public String[] getSafetyTips() { return safetyTips; }
    public String getVideoUrl() { return videoUrl; }
    public int getImageResId() { return imageResId; }
}

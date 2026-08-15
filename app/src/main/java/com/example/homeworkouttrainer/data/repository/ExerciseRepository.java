package com.example.homeworkouttrainer.data.repository;

import com.example.homeworkouttrainer.R;
import com.example.homeworkouttrainer.data.entity.Category;
import com.example.homeworkouttrainer.data.entity.Exercise;
import com.example.homeworkouttrainer.data.entity.ExerciseType;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides the fixed list of exercises bundled with the app.
 */
public class ExerciseRepository {

    private static List<Exercise> ALL_EXERCISES;

    public static synchronized List<Exercise> getAll() {
        if (ALL_EXERCISES == null) {
            ALL_EXERCISES = buildExercises();
        }
        return ALL_EXERCISES;
    }

    public static List<Exercise> getByCategory(Category category) {
        List<Exercise> result = new ArrayList<>();
        for (Exercise e : getAll()) {
            if (e.getCategory() == category) result.add(e);
        }
        return result;
    }

    public static Exercise getById(int id) {
        for (Exercise e : getAll()) {
            if (e.getId() == id) return e;
        }
        return null;
    }

    private static List<Exercise> buildExercises() {
        List<Exercise> list = new ArrayList<>();

        list.add(new Exercise(
                1, "Push-up", Category.WITHOUT_EQUIPMENT, ExerciseType.REPS,
                "A classic bodyweight exercise that builds pushing strength in the chest, shoulders, and triceps.",
                "Beginner", "Chest, Shoulders, Triceps, Core",
                3, 12, 60,
                new String[]{
                        "Start in a plank position with hands slightly wider than shoulder-width.",
                        "Keep your body in a straight line from head to heels.",
                        "Lower your chest toward the floor by bending your elbows.",
                        "Push back up to the starting position without locking your elbows."
                },
                new String[]{
                        "Letting the hips sag or pike up.",
                        "Flaring elbows out to 90 degrees.",
                        "Not going through a full range of motion."
                },
                new String[]{
                        "Keep your core braced throughout the movement.",
                        "Stop if you feel sharp pain in the shoulders or wrists."
                },
                "https://www.youtube.com/results?search_query=proper+push+up+form",
                R.drawable.ic_exercise_placeholder
        ));

        list.add(new Exercise(
                2, "Pull-up", Category.WITHOUT_EQUIPMENT, ExerciseType.REPS,
                "An upper-body pulling exercise performed on a bar that builds back and bicep strength.",
                "Advanced", "Back (Lats), Biceps, Shoulders",
                3, 8, 90,
                new String[]{
                        "Hang from a bar with an overhand grip, slightly wider than shoulders.",
                        "Engage your shoulder blades and pull your chest toward the bar.",
                        "Pull until your chin clears the bar.",
                        "Lower yourself under control back to a full hang."
                },
                new String[]{
                        "Using momentum or kipping instead of controlled strength.",
                        "Not achieving a full range of motion (partial reps).",
                        "Shrugging shoulders up toward the ears."
                },
                new String[]{
                        "Warm up your shoulders before attempting max-effort sets.",
                        "Use an assisted pull-up band if you can't yet do a full rep."
                },
                "https://www.youtube.com/results?search_query=proper+pull+up+form",
                R.drawable.ic_exercise_placeholder
        ));

        list.add(new Exercise(
                3, "Squat", Category.WITHOUT_EQUIPMENT, ExerciseType.REPS,
                "A fundamental lower-body exercise that builds strength in the legs and glutes.",
                "Beginner", "Quadriceps, Glutes, Hamstrings, Core",
                4, 15, 60,
                new String[]{
                        "Stand with feet shoulder-width apart, toes slightly turned out.",
                        "Brace your core and push your hips back as you bend your knees.",
                        "Lower until your thighs are at least parallel to the floor.",
                        "Drive through your heels to stand back up."
                },
                new String[]{
                        "Letting the knees cave inward.",
                        "Lifting the heels off the ground.",
                        "Rounding the lower back at the bottom."
                },
                new String[]{
                        "Keep your chest up and spine neutral throughout.",
                        "Only squat as deep as your mobility comfortably allows."
                },
                "https://www.youtube.com/results?search_query=proper+bodyweight+squat+form",
                R.drawable.ic_exercise_placeholder
        ));

        list.add(new Exercise(
                4, "Plank", Category.WITHOUT_EQUIPMENT, ExerciseType.DURATION,
                "An isometric core hold that builds deep core, shoulder, and glute stability.",
                "Beginner", "Core, Shoulders, Glutes",
                3, 0, 45,
                new String[]{
                        "Rest on your forearms and toes, elbows directly under your shoulders.",
                        "Keep your body in a straight line from head to heels.",
                        "Brace your core and squeeze your glutes.",
                        "Hold the position, breathing steadily, for as long as you can with good form."
                },
                new String[]{
                        "Letting the hips sag toward the floor.",
                        "Piking the hips up too high.",
                        "Holding your breath instead of breathing steadily."
                },
                new String[]{
                        "Stop the hold the moment your lower back starts to sag.",
                        "Keep your neck neutral — don't crane it up to look forward."
                },
                "https://www.youtube.com/results?search_query=proper+plank+form",
                R.drawable.ic_exercise_placeholder
        ));

        list.add(new Exercise(
                5, "Sit-ups", Category.WITHOUT_EQUIPMENT, ExerciseType.REPS,
                "A classic core exercise that targets the abdominals through a full flexion movement.",
                "Beginner", "Abdominals, Hip Flexors",
                3, 15, 45,
                new String[]{
                        "Lie on your back with knees bent, feet flat on the floor.",
                        "Cross your arms over your chest or place hands lightly behind your head.",
                        "Engage your core and curl your torso up toward your knees.",
                        "Lower back down under control to the starting position."
                },
                new String[]{
                        "Pulling on the neck with your hands.",
                        "Using momentum by swinging the arms or torso.",
                        "Anchoring the feet under something heavy and relying on hip flexors instead of abs."
                },
                new String[]{
                        "Keep the motion slow and controlled rather than fast and jerky.",
                        "Stop if you feel strain in your neck or lower back."
                },
                "https://www.youtube.com/results?search_query=proper+sit+up+form",
                R.drawable.ic_exercise_placeholder
        ));

        list.add(new Exercise(
                6, "Super Jump", Category.WITHOUT_EQUIPMENT, ExerciseType.REPS,
                "An explosive full-body jump exercise (jump squats) that builds power and gets your heart rate up fast.",
                "Intermediate", "Quadriceps, Glutes, Calves, Cardiovascular System",
                3, 12, 60,
                new String[]{
                        "Stand with feet shoulder-width apart.",
                        "Lower into a quarter squat, swinging your arms back.",
                        "Explosively jump straight up as high as you can, swinging your arms overhead.",
                        "Land softly on the balls of your feet, bending your knees to absorb impact."
                },
                new String[]{
                        "Landing stiff-legged instead of absorbing impact through the knees.",
                        "Not resetting your stance between jumps.",
                        "Rushing consecutive jumps without controlling the landing first."
                },
                new String[]{
                        "Land as quietly and softly as possible to protect your knees.",
                        "Stop if you feel any joint discomfort — this is a high-impact movement."
                },
                "https://www.youtube.com/results?search_query=proper+jump+squat+form",
                R.drawable.ic_exercise_placeholder
        ));

        list.add(new Exercise(
                7, "Walking", Category.WITHOUT_EQUIPMENT, ExerciseType.DISTANCE,
                "Low-impact cardio that builds endurance and burns calories with minimal joint stress. Steps and distance are tracked automatically using your phone's step counter.",
                "Beginner", "Legs, Cardiovascular System",
                1, 0, 0,
                new String[]{
                        "Warm up with a slow pace for the first few minutes.",
                        "Walk at a brisk pace where you can talk but feel your heart rate elevated.",
                        "Keep your posture tall and swing your arms naturally.",
                        "Cool down with a slower pace for the last few minutes."
                },
                new String[]{
                        "Slouching or looking down at your phone the whole walk.",
                        "Wearing worn-out or unsupportive shoes.",
                        "Not staying hydrated on longer walks."
                },
                new String[]{
                        "Wear reflective clothing if walking in low light.",
                        "Stay aware of your surroundings, especially near traffic."
                },
                "https://www.youtube.com/results?search_query=proper+walking+form+technique",
                R.drawable.ic_exercise_placeholder
        ));

        list.add(new Exercise(
                8, "Dumbbell Biceps Curl", Category.WITH_EQUIPMENT, ExerciseType.REPS,
                "An isolation exercise that targets the biceps using a pair of dumbbells.",
                "Beginner", "Biceps, Forearms",
                3, 12, 45,
                new String[]{
                        "Stand tall holding a dumbbell in each hand, arms fully extended.",
                        "Keep your elbows pinned to your sides.",
                        "Curl the weights up toward your shoulders, squeezing the biceps.",
                        "Lower back down slowly to the starting position."
                },
                new String[]{
                        "Swinging the body to generate momentum.",
                        "Letting the elbows drift forward.",
                        "Using a weight that's too heavy to control."
                },
                new String[]{
                        "Choose a weight you can lift with strict form for all reps.",
                        "Avoid locking out the elbows aggressively at the bottom."
                },
                "https://www.youtube.com/results?search_query=proper+dumbbell+biceps+curl+form",
                R.drawable.ic_exercise_placeholder
        ));

        list.add(new Exercise(
                9, "Dumbbell Triceps Extension", Category.WITH_EQUIPMENT, ExerciseType.REPS,
                "An isolation exercise that targets the triceps using a single or pair of dumbbells overhead.",
                "Intermediate", "Triceps",
                3, 12, 45,
                new String[]{
                        "Hold a dumbbell with both hands and raise it overhead.",
                        "Keep your upper arms close to your head and stationary.",
                        "Lower the dumbbell behind your head by bending the elbows.",
                        "Extend your arms back up to full extension."
                },
                new String[]{
                        "Letting the elbows flare outward.",
                        "Using too much weight and losing control on the way down.",
                        "Arching the lower back excessively."
                },
                new String[]{
                        "Keep a slight bend in the elbows at full extension.",
                        "Use a spotter or lighter weight when training close to fatigue."
                },
                "https://www.youtube.com/results?search_query=proper+dumbbell+triceps+extension+form",
                R.drawable.ic_exercise_placeholder
        ));

        list.add(new Exercise(
                10, "Bulgarian Split Squat", Category.WITH_EQUIPMENT, ExerciseType.REPS,
                "A single-leg exercise using dumbbells and a bench that builds leg strength and balance.",
                "Intermediate", "Quadriceps, Glutes, Hamstrings",
                3, 10, 60,
                new String[]{
                        "Stand a couple of feet in front of a bench, holding a dumbbell in each hand.",
                        "Rest the top of one foot on the bench behind you.",
                        "Lower your back knee toward the floor by bending the front leg.",
                        "Push through the front heel to return to standing."
                },
                new String[]{
                        "Letting the front knee travel too far past the toes.",
                        "Placing the front foot too close to the bench.",
                        "Losing balance from rushing the movement."
                },
                new String[]{
                        "Start with bodyweight only until balance feels solid.",
                        "Keep a wall or chair nearby for support while learning the movement."
                },
                "https://www.youtube.com/results?search_query=proper+bulgarian+split+squat+form",
                R.drawable.ic_exercise_placeholder
        ));

        list.add(new Exercise(
                11, "Dumbbell Bent-Over Row", Category.WITH_EQUIPMENT, ExerciseType.REPS,
                "A back-building pulling exercise performed hinged forward with dumbbells hanging at arm's length.",
                "Intermediate", "Back (Lats, Rhomboids), Biceps, Rear Shoulders",
                3, 12, 60,
                new String[]{
                        "Hold a dumbbell in each hand and hinge forward at the hips, back flat, knees soft.",
                        "Let the dumbbells hang straight down below your shoulders.",
                        "Pull the dumbbells up toward your waist, squeezing your shoulder blades together.",
                        "Lower the dumbbells back down under control."
                },
                new String[]{
                        "Rounding the lower back instead of keeping it flat.",
                        "Using momentum by jerking the torso upright.",
                        "Shrugging the shoulders instead of pulling with the back."
                },
                new String[]{
                        "Keep your neck in a neutral position — don't crane it up.",
                        "Choose a weight that lets you keep your back flat for every rep."
                },
                "https://www.youtube.com/results?search_query=proper+dumbbell+bent+over+row+form",
                R.drawable.ic_exercise_placeholder
        ));

        list.add(new Exercise(
                12, "Dumbbell Single-Arm Row", Category.WITH_EQUIPMENT, ExerciseType.REPS,
                "A unilateral back exercise performed one arm at a time, bracing on a bench for stability.",
                "Beginner", "Back (Lats), Biceps, Core",
                3, 12, 60,
                new String[]{
                        "Place one knee and hand on a bench, holding a dumbbell in the opposite hand.",
                        "Keep your back flat and parallel to the floor.",
                        "Pull the dumbbell up toward your hip, driving your elbow past your torso.",
                        "Lower the dumbbell back down under control and repeat, then switch sides."
                },
                new String[]{
                        "Rotating the torso to help lift the weight.",
                        "Using a weight so heavy the range of motion shortens.",
                        "Letting the supporting arm collapse instead of staying braced."
                },
                new String[]{
                        "Keep your core engaged to avoid twisting through the spine.",
                        "Train both arms evenly to avoid muscle imbalances."
                },
                "https://www.youtube.com/results?search_query=proper+dumbbell+single+arm+row+form",
                R.drawable.ic_exercise_placeholder
        ));

        list.add(new Exercise(
                13, "Dumbbell Reverse Curl", Category.WITH_EQUIPMENT, ExerciseType.REPS,
                "A biceps and forearm curl variation performed with an overhand (pronated) grip.",
                "Beginner", "Forearms, Brachialis, Biceps",
                3, 12, 45,
                new String[]{
                        "Stand tall holding a dumbbell in each hand with palms facing down (overhand grip).",
                        "Keep your elbows pinned to your sides.",
                        "Curl the weights up toward your shoulders, keeping wrists straight.",
                        "Lower back down slowly to the starting position."
                },
                new String[]{
                        "Letting the wrists bend instead of staying locked straight.",
                        "Using a weight too heavy to control, causing the elbows to swing.",
                        "Rushing the lowering phase instead of controlling it."
                },
                new String[]{
                        "Use a lighter weight than your regular curl — this grip is naturally weaker.",
                        "Stop if you feel strain in the wrists rather than the forearms."
                },
                "https://www.youtube.com/results?search_query=proper+dumbbell+reverse+curl+form",
                R.drawable.ic_exercise_placeholder
        ));

        list.add(new Exercise(
                14, "Dumbbell Wrist Curl", Category.WITH_EQUIPMENT, ExerciseType.REPS,
                "A targeted forearm isolation exercise that builds grip and wrist strength.",
                "Beginner", "Forearms (Wrist Flexors)",
                3, 15, 30,
                new String[]{
                        "Sit down and rest your forearms on your thighs, wrists hanging just past your knees.",
                        "Hold a dumbbell in each hand with palms facing up.",
                        "Let the dumbbells roll down to your fingertips, then curl them back up by flexing your wrists.",
                        "Squeeze at the top, then lower back down under control."
                },
                new String[]{
                        "Using the forearms/elbows to swing the weight instead of isolating the wrist.",
                        "Using too much weight, which limits range of motion.",
                        "Moving too fast and skipping the controlled lowering phase."
                },
                new String[]{
                        "Use light weight — the wrist flexors are a small muscle group.",
                        "Stop if you feel any sharp wrist pain rather than muscular fatigue."
                },
                "https://www.youtube.com/results?search_query=proper+dumbbell+wrist+curl+form",
                R.drawable.ic_exercise_placeholder
        ));

        return list;
    }
}

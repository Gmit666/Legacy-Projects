package Dice;

import java.util.Arrays;
import java.util.List;

public class DiceLogic {
    private static final int[] FACE_SCORES = {
            0,
            100,
            20,
            30,
            40,
            50,
            60
    };
    public enum ScoreBonusType {
        NONE(0),
        THREE_OF_A_KIND(100),
        FOUR_OF_A_KIND(200),
        FIVE_OF_A_KIND(300),
        FULL_HOUSE(400);
        private final int bonus;

        ScoreBonusType(int bonus) {
            this.bonus = bonus;
        }

        public int getBonus() {
            return bonus;
        }
    }

    private int[] values;

    public DiceLogic() {
        this.values = new int[6];
        rollDice(); // initial roll
    }

    public void rollDice() {
        for (int i = 0; i < values.length; i++) {
            values[i] = (int) (Math.random() * 6) + 1;
        }
    }

    public int[] getValues() {
        return values;
    }

    public int getValue(int index) {
        return values[index];
    }
    public boolean Bust(){
        for (int i = 0; i < values.length; i++) {
            if(values[i] == 5){
                return false;
            }
            if(values[i] == 1)
            {
                return false;
            }
        }
        return true;
    }
    public boolean isValidSelection(int[] selection) {
        if (selection == null || selection.length == 0) return false;

        int[] counts = new int[7]; // 1–6
        for (int val : selection) {
            if (val < 1 || val > 6) return false; // invalid die
            counts[val]++;
        }

        int unique = (int) Arrays.stream(selection).distinct().count();

        // Rule 1: only 1s and/or 5s
        boolean only1sAnd5s = Arrays.stream(selection).allMatch(v -> v == 1 || v == 5);
        if (only1sAnd5s) return true;

        // Rule 2: 3+ of any kind
        for (int c : counts) {
            if (c >= 3) return true;
        }

        // Rule 3: 1–5 straight
        if (matchesStraight(counts, 1, 5)) return true;

        // Rule 4: 2–6 straight
        if (matchesStraight(counts, 2, 6)) return true;

        // Rule 5: 1–6 straight
        if (matchesStraight(counts, 1, 6)) return true;

        return false;
    }

    private boolean matchesStraight(int[] counts, int from, int to) {
        for (int i = from; i <= to; i++) {
            if (counts[i] < 1) return false;
        }
        return true;
    }
    public ScoreBonusType detectBonus(List<Integer> selectedValues) {
        int[] counts = new int[7];

        for (int value : selectedValues) {
            counts[value]++;
        }

        for (int count : counts) {
            if (count == 6) return ScoreBonusType.FULL_HOUSE;
            if (count == 5) return ScoreBonusType.FIVE_OF_A_KIND;
            if (count == 4) return ScoreBonusType.FOUR_OF_A_KIND;
            if (count == 3) return ScoreBonusType.THREE_OF_A_KIND;
        }

        return ScoreBonusType.NONE;
    }

    public int CalculateScore(List<Integer> selectedValues){
        ScoreBonusType bonus = detectBonus(selectedValues);
        int bonusScore = bonus.getBonus();
        int score = 0;
        for (int value : selectedValues) {
            score += FACE_SCORES[value];
        }
        score*=bonusScore;
        return score;
    }
}

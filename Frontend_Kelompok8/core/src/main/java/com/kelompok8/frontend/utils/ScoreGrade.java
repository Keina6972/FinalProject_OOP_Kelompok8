package com.kelompok8.frontend.utils;

import com.badlogic.gdx.graphics.Color;

public enum ScoreGrade {
    S("S", new Color(1.0f, 0.84f, 0.28f, 1f)),
    A("A", new Color(0.35f, 0.88f, 0.48f, 1f)),
    B("B", new Color(0.38f, 0.72f, 1.0f, 1f)),
    C("C", new Color(1.0f, 0.62f, 0.24f, 1f)),
    D("D", new Color(0.95f, 0.30f, 0.35f, 1f));

    private final String label;
    private final Color color;

    ScoreGrade(String label, Color color) {
        this.label = label;
        this.color = color;
    }

    public String getLabel() {
        return label;
    }

    public Color getColor() {
        return color;
    }

    public static ScoreGrade fromRemainingHp(double remainingHp) {
        if (remainingHp >= 80.0) {
            return S;
        }
        if (remainingHp >= 60.0) {
            return A;
        }
        if (remainingHp >= 40.0) {
            return B;
        }
        if (remainingHp >= 20.0) {
            return C;
        }
        return D;
    }
}

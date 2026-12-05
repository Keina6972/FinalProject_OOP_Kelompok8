package com.kelompok8.frontend.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.kelompok8.frontend.states.GameState;
import com.kelompok8.frontend.utils.WorldConfig;

public class ScreenTransition {
    public enum Style {
        ABYSS_FADE(new Color(0.03f, 0.02f, 0.04f, 1f), new Color(0.75f, 0.12f, 0.15f, 1f)),
        CRIMSON_FADE(new Color(0.16f, 0.02f, 0.03f, 1f), new Color(0.92f, 0.16f, 0.18f, 1f)),
        EMBER_VEIL(new Color(0.05f, 0.03f, 0.03f, 1f), new Color(0.96f, 0.66f, 0.38f, 1f));

        public final Color baseColor;
        public final Color accentColor;

        Style(Color baseColor, Color accentColor) {
            this.baseColor = baseColor;
            this.accentColor = accentColor;
        }
    }

    private enum Phase {
        IDLE,
        FADING_OUT,
        FADING_IN
    }

    private Phase phase = Phase.IDLE;
    private Style style = Style.ABYSS_FADE;
    private GameState pendingState;
    private boolean readyToSwap = false;

    private float timer = 0f;
    private float fadeOutDuration = 0.40f;
    private float fadeInDuration = 0.40f;
    private float alpha = 0f;

    public void start(GameState nextState, Style style, float fadeOutDuration, float fadeInDuration) {
        if (nextState == null) return;

        // Cegah double-trigger saat tirai sedang menutup
        if (phase == Phase.FADING_OUT) {
            if (pendingState != null && pendingState != nextState) {
                nextState.dispose();
            }
            return;
        }

        if (pendingState != null && pendingState != nextState) {
            pendingState.dispose();
        }

        this.pendingState = nextState;
        this.style = (style != null) ? style : Style.ABYSS_FADE;
        this.fadeOutDuration = Math.max(0.05f, fadeOutDuration);
        this.fadeInDuration = Math.max(0.05f, fadeInDuration);
        this.timer = 0f;
        this.readyToSwap = false;
        this.phase = Phase.FADING_OUT;
    }

    public void update(float dt) {
        if (phase == Phase.IDLE) return;

        timer += dt;

        if (phase == Phase.FADING_OUT) {
            float progress = MathUtils.clamp(timer / fadeOutDuration, 0f, 1f);
            alpha = easeInOut(progress);
            if (progress >= 1f) {
                alpha = 1f;
                readyToSwap = true;
            }
        } else if (phase == Phase.FADING_IN) {
            float progress = MathUtils.clamp(timer / fadeInDuration, 0f, 1f);
            alpha = 1f - easeInOut(progress);
            if (progress >= 1f) {
                alpha = 0f;
                phase = Phase.IDLE;
            }
        }
    }

    public boolean consumeReadyToSwap() {
        if (!readyToSwap) return false;
        readyToSwap = false;
        phase = Phase.FADING_IN;
        timer = 0f;
        return true;
    }

    public GameState takeNextState() {
        GameState next = pendingState;
        pendingState = null;
        return next;
    }

    public boolean isActive() {
        return phase != Phase.IDLE;
    }

    public boolean isFadingOut() {
        return phase == Phase.FADING_OUT;
    }

    public void cancel() {
        if (pendingState != null) {
            pendingState.dispose();
            pendingState = null;
        }
        readyToSwap = false;
        phase = Phase.IDLE;
        alpha = 0f;
        timer = 0f;
    }

    public void render(ShapeRenderer shape) {
        if (phase == Phase.IDLE || alpha <= 0.001f) return;

        float w = WorldConfig.WORLD_WIDTH;
        float h = WorldConfig.WORLD_HEIGHT;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shape.begin(ShapeRenderer.ShapeType.Filled);
        Color base = style.baseColor;
        shape.setColor(base.r, base.g, base.b, alpha);
        shape.rect(0f, 0f, w, h);

        // Garis tipis sinematik di tepi atas & bawah saat tirai mendekati gelap penuh
        float rimAlpha = MathUtils.clamp((alpha - 0.35f) / 0.65f, 0f, 1f) * 0.45f;
        if (rimAlpha > 0.01f) {
            Color accent = style.accentColor;
            shape.setColor(accent.r, accent.g, accent.b, rimAlpha);
            shape.rect(0f, 0f, w, 3f);
            shape.rect(0f, h - 3f, w, 3f);
        }
        shape.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private static float easeInOut(float t) {
        t = MathUtils.clamp(t, 0f, 1f);
        return t < 0.5f
            ? 4f * t * t * t
            : 1f - (float) Math.pow(-2f * t + 2f, 3) / 2f;
    }
}

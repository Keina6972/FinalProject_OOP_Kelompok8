package com.kelompok8.frontend.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;

public class AnimatedLogo {
    public enum Phase {
        ENTERING,
        IDLE,
        EXITING,
        FINISHED
    }

    private static final float ENTER_DURATION = 0.65f;
    private static final float EXIT_DURATION = 0.45f;

    private Phase phase = Phase.ENTERING;
    private float timer = 0f;

    private float scale = 1.35f;
    private float alpha = 0f;
    private float offsetY = 28f;
    private float glowAlpha = 0f;
    private float uiAlpha = 0f;

    public AnimatedLogo() {
        reset();
    }

    public void reset() {
        phase = Phase.ENTERING;
        timer = 0f;
        scale = 1.35f;
        alpha = 0f;
        offsetY = 28f;
        glowAlpha = 0f;
        uiAlpha = 0f;
    }

    public void startExit() {
        if (phase != Phase.EXITING && phase != Phase.FINISHED) {
            phase = Phase.EXITING;
            timer = 0f;
        }
    }

    public boolean isExiting() {
        return phase == Phase.EXITING || phase == Phase.FINISHED;
    }

    public boolean isExitFinished() {
        return phase == Phase.FINISHED;
    }

    public float getUiAlpha() {
        return uiAlpha;
    }

    public void update(float dt) {
        timer += dt;

        switch (phase) {
            case ENTERING: {
                float progress = Math.min(1f, timer / ENTER_DURATION);
                float eased = Interpolation.pow3Out.apply(progress);

                alpha = Interpolation.fade.apply(progress);
                scale = MathUtils.lerp(1.35f, 1.0f, eased);
                offsetY = MathUtils.lerp(28f, 0f, eased);
                uiAlpha = MathUtils.clamp((progress - 0.35f) / 0.65f, 0f, 1f);

                // Kilatan cahaya merah saat logo mendarat di posisi
                glowAlpha = (progress > 0.6f)
                    ? MathUtils.sin(((progress - 0.6f) / 0.4f) * MathUtils.PI) * 0.35f
                    : 0f;

                if (progress >= 1f) {
                    phase = Phase.IDLE;
                    timer = 0f;
                }
                break;
            }

            case IDLE: {
                alpha = 1f;
                uiAlpha = 1f;
                offsetY = MathUtils.sin(timer * 2.2f) * 5f;
                scale = 1.0f + MathUtils.sin(timer * 2.2f - 0.5f) * 0.018f;

                float pulse = (MathUtils.sin(timer * 3.0f) + 1f) * 0.5f;
                glowAlpha = 0.08f + (pulse * 0.16f);
                break;
            }

            case EXITING: {
                float progress = Math.min(1f, timer / EXIT_DURATION);
                float eased = Interpolation.pow2In.apply(progress);

                alpha = 1f - eased;
                uiAlpha = Math.max(0f, 1f - (progress * 2.2f));
                scale = MathUtils.lerp(1.0f, 1.28f, eased);
                offsetY = MathUtils.lerp(0f, 24f, eased);
                glowAlpha = (1f - progress) * 0.25f;

                if (progress >= 1f) {
                    phase = Phase.FINISHED;
                }
                break;
            }

            case FINISHED: {
                alpha = 0f;
                uiAlpha = 0f;
                glowAlpha = 0f;
                break;
            }
        }
    }

    public void render(SpriteBatch batch, Texture logoTex, float centerX, float centerY, float targetWidth) {
        if (logoTex == null || alpha <= 0.001f) return;

        float aspect = (float) logoTex.getHeight() / (float) logoTex.getWidth();
        float drawW = targetWidth;
        float drawH = targetWidth * aspect;

        float originX = drawW / 2f;
        float originY = drawH / 2f;
        float drawX = centerX - originX;
        float drawY = (centerY + offsetY) - originY;

        int texW = logoTex.getWidth();
        int texH = logoTex.getHeight();

        // 1. Gambar Logo Utama
        batch.setColor(1f, 1f, 1f, alpha);
        batch.draw(
            logoTex,
            drawX, drawY,
            originX, originY,
            drawW, drawH,
            scale, scale,
            0f,
            0, 0, texW, texH,
            false, false
        );

        // 2. Gambar Efek Glow/Aura Merah Berdenyut (Additive Blending)
        if (glowAlpha > 0.005f) {
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
            batch.setColor(1f, 0.25f, 0.25f, glowAlpha * alpha);
            batch.draw(
                logoTex,
                drawX, drawY,
                originX, originY,
                drawW, drawH,
                scale * 1.02f, scale * 1.02f,
                0f,
                0, 0, texW, texH,
                false, false
            );
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        }

        batch.setColor(Color.WHITE);
    }
}

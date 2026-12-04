package com.kelompok8.frontend.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.kelompok8.frontend.utils.WorldConfig;

public class AnimatedMenuBackground {

    private static class Ember {
        float x, y;
        float vx, vy;
        float size;
        float life, maxLife;
        float phase;
        float r, g, b;
    }

    private static class MistWisp {
        float x, y;
        float speedX;
        float width, height;
        float alpha;
        float phase;
    }

    private static final int EMBER_COUNT = 55;
    private static final int MIST_COUNT = 7;

    private final Texture pixelTex;
    private final Texture glowTex;
    private final Ember[] embers;
    private final MistWisp[] mists;

    private float stateTime = 0f;
    private float currentOffsetX = 0f;
    private float currentOffsetY = 0f;

    // Timer untuk kilat merah di sekitar gerhana
    private float lightningTimer = 2.5f;
    private float lightningAlpha = 0f;
    private float lightningX = 940f;

    public AnimatedMenuBackground() {
        this.pixelTex = createPixelTexture();
        this.glowTex = createRadialGlowTexture(128);

        this.embers = new Ember[EMBER_COUNT];
        for (int i = 0; i < EMBER_COUNT; i++) {
            embers[i] = new Ember();
            resetEmber(embers[i], true);
        }

        this.mists = new MistWisp[MIST_COUNT];
        for (int i = 0; i < MIST_COUNT; i++) {
            mists[i] = new MistWisp();
            initMist(mists[i], i);
        }
    }

    private Texture createPixelTexture() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        Texture tex = new Texture(pixmap);
        tex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pixmap.dispose();
        return tex;
    }

    private Texture createRadialGlowTexture(int size) {
        Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        float half = size / 2f;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float dx = (x - half + 0.5f) / half;
                float dy = (y - half + 0.5f) / half;
                float dist = (float) Math.sqrt(dx * dx + dy * dy);
                float alpha = MathUtils.clamp(1f - dist, 0f, 1f);
                // Falloff kuadratik agar gradasi cahaya lembut
                alpha = alpha * alpha * alpha;
                pixmap.setColor(1f, 1f, 1f, alpha);
                pixmap.drawPixel(x, y);
            }
        }
        Texture tex = new Texture(pixmap);
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pixmap.dispose();
        return tex;
    }

    private void resetEmber(Ember e, boolean randomY) {
        float w = WorldConfig.WORLD_WIDTH;
        float h = WorldConfig.WORLD_HEIGHT;

        // Muncul dari area jurang lava & kota terbakar (tengah hingga kanan)
        e.x = MathUtils.random(w * 0.36f, w * 1.02f);
        e.y = randomY ? MathUtils.random(0f, h * 0.85f) : MathUtils.random(-10f, h * 0.28f);
        e.vx = MathUtils.random(-22f, -4f);
        e.vy = MathUtils.random(24f, 62f);
        e.size = MathUtils.randomBoolean(0.65f) ? 3f : 2f;
        e.maxLife = MathUtils.random(3.5f, 7.5f);
        e.life = randomY ? MathUtils.random(0f, e.maxLife) : 0f;
        e.phase = MathUtils.random(0f, MathUtils.PI2);

        // Variasi warna bara: emas terang, oranye api, merah crimson
        float colorRoll = MathUtils.random();
        if (colorRoll < 0.30f) {
            e.r = 1.0f; e.g = 0.82f; e.b = 0.35f;
        } else if (colorRoll < 0.75f) {
            e.r = 1.0f; e.g = 0.42f; e.b = 0.12f;
        } else {
            e.r = 0.92f; e.g = 0.16f; e.b = 0.14f;
        }
    }

    private void initMist(MistWisp m, int index) {
        float w = WorldConfig.WORLD_WIDTH;
        float h = WorldConfig.WORLD_HEIGHT;
        m.x = (w / MIST_COUNT) * index + MathUtils.random(-60f, 60f);
        m.y = MathUtils.random(h * 0.04f, h * 0.34f);
        m.speedX = MathUtils.random(8f, 18f);
        m.width = MathUtils.random(260f, 440f);
        m.height = MathUtils.random(70f, 130f);
        m.alpha = MathUtils.random(0.08f, 0.16f);
        m.phase = MathUtils.random(0f, MathUtils.PI2);
    }

    public void update(float dt, Vector2 mouseWorldPos) {
        stateTime += dt;

        // 1. Parallax kamera halus mengikuti kursor mouse
        float targetX = 0f;
        float targetY = 0f;
        if (mouseWorldPos != null) {
            float normX = MathUtils.clamp((mouseWorldPos.x / WorldConfig.WORLD_WIDTH) - 0.5f, -0.5f, 0.5f);
            float normY = MathUtils.clamp((mouseWorldPos.y / WorldConfig.WORLD_HEIGHT) - 0.5f, -0.5f, 0.5f);
            targetX = -normX * 22f;
            targetY = -normY * 12f;
        }
        currentOffsetX = MathUtils.lerp(currentOffsetX, targetX, Math.min(1f, dt * 3.5f));
        currentOffsetY = MathUtils.lerp(currentOffsetY, targetY, Math.min(1f, dt * 3.5f));

        // 2. Update bara api
        for (Ember e : embers) {
            e.life += dt;
            if (e.life >= e.maxLife || e.y > WorldConfig.WORLD_HEIGHT + 15f || e.x < -15f) {
                resetEmber(e, false);
                continue;
            }
            float sway = MathUtils.sin(stateTime * 2.2f + e.phase) * 14f;
            e.x += (e.vx + sway) * dt;
            e.y += e.vy * dt;
        }

        // 3. Update kabut ungu lembah
        for (MistWisp m : mists) {
            m.x += m.speedX * dt;
            if (m.x - m.width * 0.5f > WorldConfig.WORLD_WIDTH * 0.72f) {
                m.x = -m.width * 0.45f;
            }
        }

        // 4. Update kilat merah sesekali di langit gerhana
        lightningTimer -= dt;
        if (lightningTimer <= 0f) {
            lightningAlpha = MathUtils.random(0.22f, 0.38f);
            lightningX = MathUtils.random(WorldConfig.WORLD_WIDTH * 0.28f, WorldConfig.WORLD_WIDTH * 0.85f);
            lightningTimer = MathUtils.random(4.5f, 9.5f);
        }
        if (lightningAlpha > 0f) {
            lightningAlpha = Math.max(0f, lightningAlpha - dt * 1.4f);
        }
    }

    public void render(SpriteBatch batch, Texture bgTexture, float screenW, float screenH) {
        if (bgTexture == null) return;

        // Breathing zoom (1.022x - 1.034x) agar tepi gambar tidak pernah bocor saat parallax
        float breathZoom = 1.028f + 0.006f * MathUtils.sin(stateTime * 0.55f);
        float drawW = screenW * breathZoom;
        float drawH = screenH * breathZoom;

        float maxShiftX = (drawW - screenW) * 0.45f;
        float maxShiftY = (drawH - screenH) * 0.45f;
        float shiftX = MathUtils.clamp(currentOffsetX, -maxShiftX, maxShiftX);
        float shiftY = MathUtils.clamp(currentOffsetY, -maxShiftY, maxShiftY);

        float drawX = (screenW - drawW) * 0.5f + shiftX;
        float drawY = (screenH - drawH) * 0.5f + shiftY;

        // Layer 1: Gambar background utama
        batch.setColor(Color.WHITE);
        batch.draw(bgTexture, drawX, drawY, drawW, drawH);

        // Layer 2: Kabut ungu tipis di lembah kiri-bawah
        for (MistWisp m : mists) {
            float pulse = 0.75f + 0.25f * MathUtils.sin(stateTime * 0.9f + m.phase);
            batch.setColor(0.42f, 0.22f, 0.55f, m.alpha * pulse);
            batch.draw(
                glowTex,
                drawX + (m.x - m.width * 0.5f) * breathZoom,
                drawY + (m.y - m.height * 0.5f) * breathZoom,
                m.width * breathZoom,
                m.height * breathZoom
            );
        }

        // Layer 3: Additive glow (lentera, aura gerhana, kobaran api kota, kilat)
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);

        // 3a. Kedipan cahaya lentera karakter di tebing kiri (posisi ~33.8% X, ~30.5% Y)
        float lanternFlicker = 0.82f
            + 0.12f * MathUtils.sin(stateTime * 7.5f)
            + 0.06f * MathUtils.cos(stateTime * 13.0f);
        float lanternX = drawX + drawW * 0.338f;
        float lanternY = drawY + drawH * 0.305f;
        float lanternRadius = 115f * breathZoom * lanternFlicker;
        batch.setColor(1.0f, 0.68f, 0.22f, 0.42f * lanternFlicker);
        batch.draw(glowTex, lanternX - lanternRadius * 0.5f, lanternY - lanternRadius * 0.5f, lanternRadius, lanternRadius);

        // 3b. Denyut aura merah di cincin gerhana (posisi ~73.5% X, ~78.5% Y)
        float eclipsePulse = 0.85f + 0.15f * MathUtils.sin(stateTime * 1.4f);
        float eclipseX = drawX + drawW * 0.735f;
        float eclipseY = drawY + drawH * 0.785f;
        float eclipseRadius = 310f * breathZoom * eclipsePulse;
        batch.setColor(0.95f, 0.16f, 0.12f, 0.26f * eclipsePulse);
        batch.draw(glowTex, eclipseX - eclipseRadius * 0.5f, eclipseY - eclipseRadius * 0.5f, eclipseRadius, eclipseRadius);

        // 3c. Kilau bara api di kota/katedral terbakar (sisi kanan)
        float firePulse = 0.80f + 0.20f * MathUtils.sin(stateTime * 4.3f);
        float cityFireX = drawX + drawW * 0.87f;
        float cityFireY = drawY + drawH * 0.42f;
        float cityFireSize = 360f * breathZoom;
        batch.setColor(1.0f, 0.32f, 0.08f, 0.22f * firePulse);
        batch.draw(glowTex, cityFireX - cityFireSize * 0.5f, cityFireY - cityFireSize * 0.5f, cityFireSize, cityFireSize);

        // 3d. Kilatan petir merah sesekali di langit
        if (lightningAlpha > 0f) {
            float boltX = drawX + (lightningX / screenW) * drawW;
            float boltY = drawY + drawH * 0.78f;
            float boltSize = 520f * breathZoom;
            batch.setColor(1.0f, 0.28f, 0.25f, lightningAlpha);
            batch.draw(glowTex, boltX - boltSize * 0.5f, boltY - boltSize * 0.5f, boltSize, boltSize);
        }

        // 3e. Partikel bara api (embers) yang melayang naik
        for (Ember e : embers) {
            float lifeRatio = e.life / e.maxLife;
            float fade = MathUtils.sin(lifeRatio * MathUtils.PI);
            float twinkle = 0.65f + 0.35f * MathUtils.sin(stateTime * 9f + e.phase);
            float alpha = MathUtils.clamp(fade * twinkle * 0.9f, 0f, 1f);

            float px = drawX + (e.x / screenW) * drawW;
            float py = drawY + (e.y / screenH) * drawH;
            float pSize = e.size * breathZoom;

            // Halo tipis di sekitar bara
            batch.setColor(e.r, e.g, e.b, alpha * 0.35f);
            batch.draw(glowTex, px - pSize * 2f, py - pSize * 2f, pSize * 4f, pSize * 4f);

            // Inti piksel bara api
            batch.setColor(e.r, e.g, e.b, alpha);
            batch.draw(pixelTex, px, py, pSize, pSize);
        }

        // Kembalikan blend mode standar untuk logo & tombol UI
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        batch.setColor(Color.WHITE);
    }

    public void dispose() {
        pixelTex.dispose();
        glowTex.dispose();
    }
}

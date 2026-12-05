package com.kelompok8.frontend.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;

public class UIAssets {
    private static UIAssets instance;

    private Texture tilesheetTex;
    private Texture keyboardTex;
    private Texture penanceBtnTex;
    private Texture penanceCardTex;
    private Texture penanceHpBarTex;
    private Texture penanceWeaponBadgeTex;
    private Texture solidPixelTex;
    private TextureRegion solidPixelRegion;

    public Texture mainMenuBg;
    public Texture cardSelectBg;
    public Texture gameOverBg;
    public Texture victoryBg;
    public Texture gameLogo;

    // Button, Card & HUD Frame Assets
    public NinePatch btnNormalPatch;
    public NinePatch btnHoverPatch;
    public NinePatch cardFramePatch;
    public TextureRegion cardFrameRegion;
    public TextureRegion hpBarFrameRegion;
    public TextureRegion weaponBadgeRegion;

    // Health Bar NinePatches (fallback dari 32x32-Tilesheet.png)
    public NinePatch hpFramePatch;
    public NinePatch hpFillRedPatch;
    public NinePatch hpFillGreenPatch;
    public NinePatch hpFillBluePatch;

    // Keyboard Key Icons 16x16 (dari kb_light_all.png)
    public TextureRegion keyUp;
    public TextureRegion keyDown;
    public TextureRegion keyLeft;
    public TextureRegion keyRight;
    public TextureRegion keyZ;
    public TextureRegion keyX;
    public TextureRegion keyTab;
    public TextureRegion keyShift;
    public TextureRegion keySpace;

    private UIAssets() {}

    public static UIAssets getInstance() {
        if (instance == null) {
            instance = new UIAssets();
        }
        return instance;
    }

    public void loadAll() {
        tilesheetTex = loadTextureSafe("ui/32x32-Tilesheet.png");
        keyboardTex = loadTextureSafe("ui/kb_light_all.png");
        mainMenuBg = loadTextureSafe("ui/main_menu.jpeg");
        cardSelectBg = loadTextureSmooth("ui/card_select_bg.jpeg");
        gameOverBg = loadTextureSmooth("ui/game_over.jpeg");
        victoryBg = loadTextureSmooth("ui/victory.jpeg");
        gameLogo = loadTextureSmooth("ui/game_logo.png");

        Pixmap px = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        px.setColor(Color.WHITE);
        px.fill();
        solidPixelTex = new Texture(px);
        px.dispose();
        solidPixelRegion = new TextureRegion(solidPixelTex);

        NinePatch customBtn = loadCustomButtonPatch("ui/btn_penance.png", 54f);
        if (customBtn != null) {
            btnNormalPatch = customBtn;
            btnHoverPatch = customBtn;
        }

        penanceCardTex = loadTextureSmooth("ui/card_penance.png");
        cardFrameRegion = cropOpaqueRegion(penanceCardTex, "ui/card_penance.png");

        penanceHpBarTex = loadTextureSmooth("ui/hp_bar_penance.png");
        hpBarFrameRegion = cropOpaqueRegion(penanceHpBarTex, "ui/hp_bar_penance.png");

        penanceWeaponBadgeTex = loadTextureSmooth("ui/weapon_badge_penance.png");
        weaponBadgeRegion = cropOpaqueRegion(penanceWeaponBadgeTex, "ui/weapon_badge_penance.png");

        if (tilesheetTex != null) {
            TextureRegion cardRegion = new TextureRegion(tilesheetTex, 0, 0, 96, 96);
            cardFramePatch = new NinePatch(cardRegion, 24, 24, 24, 24);

            if (btnNormalPatch == null) {
                TextureRegion normalRegion = new TextureRegion(tilesheetTex, 0, 96, 64, 32);
                btnNormalPatch = new NinePatch(normalRegion, 14, 14, 10, 10);

                TextureRegion hoverRegion = new TextureRegion(tilesheetTex, 64, 96, 64, 32);
                btnHoverPatch = new NinePatch(hoverRegion, 14, 14, 10, 10);
            }

            TextureRegion hpFrameRegion = new TextureRegion(tilesheetTex, 96, 138, 96, 12);
            hpFramePatch = new NinePatch(hpFrameRegion, 14, 14, 3, 3);
            hpFramePatch.scale(2f, 2f);

            TextureRegion redRegion = new TextureRegion(tilesheetTex, 199, 173, 86, 6);
            hpFillRedPatch = new NinePatch(redRegion, 2, 2, 1, 1);
            hpFillRedPatch.scale(2f, 2f);

            TextureRegion greenRegion = new TextureRegion(tilesheetTex, 295, 173, 86, 6);
            hpFillGreenPatch = new NinePatch(greenRegion, 2, 2, 1, 1);
            hpFillGreenPatch.scale(2f, 2f);

            TextureRegion blueRegion = new TextureRegion(tilesheetTex, 295, 141, 86, 6);
            hpFillBluePatch = new NinePatch(blueRegion, 2, 2, 1, 1);
            hpFillBluePatch.scale(2f, 2f);
        }

        if (keyboardTex != null) {
            keyZ = getKeyIcon(0, 25);
            keyX = getKeyIcon(0, 23);
            keyTab = getKeyIcon(8, 2);
            keyShift = getKeyIcon(8, 5);
            keySpace = getKeyIcon(8, 8);

            keyUp = getKeyIcon(12, 12);
            keyLeft = getKeyIcon(12, 13);
            keyDown = getKeyIcon(12, 14);
            keyRight = getKeyIcon(12, 15);
        }
    }

    private TextureRegion cropOpaqueRegion(Texture tex, String path) {
        if (tex == null || !Gdx.files.internal(path).exists()) {
            return null;
        }

        Pixmap pixmap = new Pixmap(Gdx.files.internal(path));
        int w = pixmap.getWidth();
        int h = pixmap.getHeight();
        int minX = w, minY = h, maxX = 0, maxY = 0;

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int alpha = pixmap.getPixel(x, y) & 0x000000ff;
                if (alpha > 20) {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }
        pixmap.dispose();

        if (minX > maxX || minY > maxY) {
            minX = 0;
            minY = 0;
            maxX = w - 1;
            maxY = h - 1;
        }

        return new TextureRegion(tex, minX, minY, maxX - minX + 1, maxY - minY + 1);
    }

    private NinePatch loadCustomButtonPatch(String path, float targetHeight) {
        if (!Gdx.files.internal(path).exists()) {
            return null;
        }

        penanceBtnTex = new Texture(Gdx.files.internal(path));
        penanceBtnTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        TextureRegion region = cropOpaqueRegion(penanceBtnTex, path);
        if (region == null) return null;

        int cropW = region.getRegionWidth();
        int cropH = region.getRegionHeight();

        int sideSplit = Math.max(8, Math.round(cropW * 0.21f));
        int verticalSplit = Math.max(4, Math.round(cropH * 0.24f));

        NinePatch patch = new NinePatch(region, sideSplit, sideSplit, verticalSplit, verticalSplit);
        float scale = targetHeight / (float) cropH;
        patch.scale(scale, scale);
        return patch;
    }

    public void drawHealthBar(SpriteBatch batch, float x, float y, float width, float height,
                              float currentHp, float maxHp) {
        float ratio = (maxHp > 0f) ? MathUtils.clamp(currentHp / maxHp, 0f, 1f) : 0f;

        if (hpBarFrameRegion != null && solidPixelRegion != null) {
            float padX = width * 0.122f;
            float slotY = y + height * 0.28f;
            float innerMaxW = width - (padX * 2f);
            float slotH = height * 0.37f;

            // Latar obsidian gelap di dalam slot bar
            batch.setColor(0.06f, 0.04f, 0.06f, 0.95f);
            batch.draw(solidPixelRegion, x + padX, slotY, innerMaxW, slotH);

            // Isi HP blood crimson + kilau merah terang di bagian atas bar
            if (ratio > 0f) {
                float fillW = Math.max(3f, innerMaxW * ratio);

                batch.setColor(0.68f, 0.08f, 0.11f, 1f);
                batch.draw(solidPixelRegion, x + padX, slotY, fillW, slotH);

                batch.setColor(0.92f, 0.20f, 0.22f, 0.90f);
                batch.draw(solidPixelRegion, x + padX, slotY + slotH * 0.44f, fillW, slotH * 0.42f);
            }

            // Frame besi gothic dirender di atas fill agar tepiannya rapi
            batch.setColor(Color.WHITE);
            batch.draw(hpBarFrameRegion, x, y, width, height);
            return;
        }

        if (hpFramePatch == null || hpFillRedPatch == null) return;

        hpFramePatch.draw(batch, x, y, width, height);
        if (ratio > 0f) {
            float padX = 24f;
            float padY = 6f;
            float innerMaxW = width - (padX * 2f);
            float innerH = height - (padY * 2f);
            float fillW = Math.max(8f, innerMaxW * ratio);

            hpFillRedPatch.draw(batch, x + padX, y + padY, fillW, innerH);
        }
    }

    private TextureRegion getKeyIcon(int col, int row) {
        return new TextureRegion(keyboardTex, col * 16, row * 16, 16, 16);
    }

    private Texture loadTextureSafe(String path) {
        if (!Gdx.files.internal(path).exists()) {
            Gdx.app.error("UIAssets", "File UI tidak ditemukan: " + path);
            return null;
        }
        Texture tex = new Texture(Gdx.files.internal(path));
        tex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return tex;
    }

    private Texture loadTextureSmooth(String path) {
        if (!Gdx.files.internal(path).exists()) {
            Gdx.app.error("UIAssets", "File UI tidak ditemukan: " + path);
            return null;
        }
        Texture tex = new Texture(Gdx.files.internal(path));
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return tex;
    }

    public void dispose() {
        if (tilesheetTex != null) tilesheetTex.dispose();
        if (keyboardTex != null) keyboardTex.dispose();
        if (penanceBtnTex != null) penanceBtnTex.dispose();
        if (penanceCardTex != null) penanceCardTex.dispose();
        if (penanceHpBarTex != null) penanceHpBarTex.dispose();
        if (penanceWeaponBadgeTex != null) penanceWeaponBadgeTex.dispose();
        if (solidPixelTex != null) solidPixelTex.dispose();
        if (mainMenuBg != null) mainMenuBg.dispose();
        if (cardSelectBg != null) cardSelectBg.dispose();
        if (gameOverBg != null) gameOverBg.dispose();
        if (victoryBg != null) victoryBg.dispose();
        if (gameLogo != null) gameLogo.dispose();
    }
}

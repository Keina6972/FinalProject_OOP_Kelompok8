package com.kelompok8.frontend.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import com.kelompok8.frontend.audio.AudioManager;
import com.kelompok8.frontend.audio.SoundType;
import com.kelompok8.frontend.cards.BuffCard;
import com.kelompok8.frontend.cards.PlayerStats;
import com.kelompok8.frontend.ui.AnimatedMenuBackground;
import com.kelompok8.frontend.ui.FontManager;
import com.kelompok8.frontend.ui.GothicUI;
import com.kelompok8.frontend.ui.ScreenTransition;
import com.kelompok8.frontend.ui.UIAssets;
import com.kelompok8.frontend.utils.WorldConfig;
import com.badlogic.gdx.graphics.Texture;

public class CardSelectState extends GameState {

    private enum Phase {
        DEALING,
        CHOOSING,
        DISCARDING
    }

    private static final int CARD_COUNT = 3;
    private static final float DEAL_INTERVAL = 0.16f;

    private final PlayerStats playerStats;
    private final int nextStage;
    private final AnimatedMenuBackground animatedBg;

    private final BuffCard[] cardOptions = new BuffCard[CARD_COUNT];
    private final GlyphLayout layout;
    private final Rectangle[] cards = new Rectangle[CARD_COUNT];

    private final float[] dealProgress = new float[CARD_COUNT];
    private final boolean[] discardStarted = new boolean[CARD_COUNT];
    private final float[] discardProgress = new float[CARD_COUNT];
    private final int[] discardOrder = new int[CARD_COUNT - 1];

    private Phase phase = Phase.DEALING;
    private float phaseTimer = 0f;
    private int revealedCount = 0;
    private int discardStep = 0;
    private boolean transitionTriggered = false;

    private int selectedCard = 1;
    private int prevHoveredIndex = -1;

    public CardSelectState(GameStateManager gsm) {
        this(gsm, new PlayerStats(), 2);
    }

    public CardSelectState(GameStateManager gsm, PlayerStats playerStats) {
        this(gsm, playerStats, 2);
    }

    public CardSelectState(GameStateManager gsm, PlayerStats playerStats, int nextStage) {
        super(gsm);

        this.playerStats = playerStats;
        this.nextStage = nextStage;
        this.layout = new GlyphLayout();
        this.animatedBg = new AnimatedMenuBackground();

        float cardWidth = 195f;
        float cardHeight = 260f;
        float gap = 36f;

        float totalWidth = (cardWidth * CARD_COUNT) + (gap * (CARD_COUNT - 1));
        float startX = (WorldConfig.WORLD_WIDTH - totalWidth) / 2f;
        float startY = (WorldConfig.WORLD_HEIGHT - cardHeight) / 2f - 10f;

        for (int i = 0; i < CARD_COUNT; i++) {
            cards[i] = new Rectangle(
                startX + i * (cardWidth + gap),
                startY,
                cardWidth,
                cardHeight
            );
            cardOptions[i] = BuffCard.generateRandom();
        }
    }

    @Override
    public void update(float dt) {
        animatedBg.update(dt, gsm.getMouseWorldPos());

        for (int i = 0; i < CARD_COUNT; i++) {
            if (i < revealedCount && dealProgress[i] < 1f) {
                dealProgress[i] = Math.min(1f, dealProgress[i] + dt / 0.14f);
            }
            if (discardStarted[i] && discardProgress[i] < 1f) {
                discardProgress[i] = Math.min(1f, discardProgress[i] + dt / 0.22f);
            }
        }

        if (phase == Phase.DEALING) {
            phaseTimer += dt;
            while (revealedCount < CARD_COUNT && phaseTimer >= revealedCount * DEAL_INTERVAL) {
                AudioManager.getInstance().play(SoundType.UI_CARD_DEAL, 0.70f, 0.04f);
                revealedCount++;
            }
            if (revealedCount == CARD_COUNT && dealProgress[CARD_COUNT - 1] >= 1f) {
                phase = Phase.CHOOSING;
            }
            return;
        }

        if (phase == Phase.DISCARDING) {
            phaseTimer += dt;

            if (discardStep == 0 && phaseTimer >= 0.10f) {
                discardStarted[discardOrder[0]] = true;
                AudioManager.getInstance().play(SoundType.UI_CARD_SLIDE, 0.65f, 0.05f);
                discardStep = 1;
            } else if (discardStep == 1 && phaseTimer >= 0.26f) {
                discardStarted[discardOrder[1]] = true;
                AudioManager.getInstance().play(SoundType.UI_CARD_SLIDE, 0.65f, 0.05f);
                discardStep = 2;
            } else if (discardStep == 2 && phaseTimer >= 0.48f && !transitionTriggered) {
                transitionTriggered = true;

                BuffCard chosen = cardOptions[selectedCard];
                playerStats.applyCard(chosen);

                GameState next;
                if (nextStage <= 2) {
                    next = new PlayState(gsm, playerStats, nextStage);
                } else if (nextStage == 3) {
                    next = new PlayState(gsm, playerStats, 3, false);
                } else if (nextStage == 4) {
                    next = new PlayState(gsm, playerStats, 3, true);
                } else {
                    next = new VictoryState(gsm, playerStats);
                }

                AudioManager.getInstance().fadeOutBgm(0.50f);
                gsm.transitionTo(next, ScreenTransition.Style.ABYSS_FADE, 0.50f, 0.45f);
            }
            return;
        }

        if (gsm.isTransitioning()) {
            return;
        }

        Vector2 mouse = gsm.getMouseWorldPos();

        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) {
            selectedCard = (selectedCard - 1 + CARD_COUNT) % CARD_COUNT;
            playCardHoverSound();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
            selectedCard = (selectedCard + 1) % CARD_COUNT;
            playCardHoverSound();
        }

        int hoveredIndex = -1;
        for (int i = 0; i < CARD_COUNT; i++) {
            if (cards[i].contains(mouse.x, mouse.y)) {
                hoveredIndex = i;
                break;
            }
        }

        if (hoveredIndex != -1 && hoveredIndex != prevHoveredIndex) {
            selectedCard = hoveredIndex;
            playCardHoverSound();
        }
        prevHoveredIndex = hoveredIndex;

        boolean clickedCard = hoveredIndex != -1 && Gdx.input.justTouched();
        boolean confirmedKey = Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
            || Gdx.input.isKeyJustPressed(Input.Keys.Z);

        if (clickedCard || confirmedKey) {
            AudioManager.getInstance().play(SoundType.UI_CARD_SELECT, 0.75f, 0.03f);

            int d = 0;
            for (int i = 0; i < CARD_COUNT; i++) {
                if (i != selectedCard) {
                    discardOrder[d++] = i;
                }
            }

            phase = Phase.DISCARDING;
            phaseTimer = 0f;
            discardStep = 0;
        }
    }

    private void playCardHoverSound() {
        AudioManager.getInstance().play(SoundType.UI_CARD_SLIDE, 0.40f, 0.06f);
    }

    private float getCardRenderY(int index) {
        float baseY = cards[index].y;
        float enterOffset = -35f * (1f - dealProgress[index]);
        float liftY = (phase != Phase.DEALING && index == selectedCard) ? 18f : 0f;
        float exitOffset = -450f * discardProgress[index];
        return baseY + enterOffset + liftY + exitOffset;
    }

    @Override
    public void render(SpriteBatch batch, ShapeRenderer shape) {
        float screenW = WorldConfig.WORLD_WIDTH;
        float screenH = WorldConfig.WORLD_HEIGHT;

        FontManager fonts = FontManager.getInstance();
        UIAssets ui = UIAssets.getInstance();

        if (ui.cardFrameRegion == null && ui.cardFramePatch == null) {
            shape.begin(ShapeRenderer.ShapeType.Filled);
            for (int i = 0; i < revealedCount; i++) {
                Rectangle c = cards[i];
                BuffCard.Rarity rarity = cardOptions[i].getRarity();
                boolean isSelected = phase != Phase.DEALING && i == selectedCard;
                float cardY = getCardRenderY(i);

                shape.setColor(isSelected ? rarity.selectedColor : rarity.baseColor);
                shape.rect(c.x, cardY, c.width, c.height);
            }
            shape.end();
        }

        batch.begin();

        Texture bgTex = (ui.cardSelectBg != null) ? ui.cardSelectBg : ui.mainMenuBg;
        if (bgTex != null) {
            batch.setColor(0.58f, 0.56f, 0.60f, 1f);
            animatedBg.render(batch, bgTex, screenW, screenH);
            batch.setColor(Color.WHITE);
        }

        BitmapFont headerFont = fonts.headerFont;
        String header = "BOSS DEFEATED — CHOOSE AN OFFERING";
        layout.setText(headerFont, header);
        headerFont.setColor(GothicUI.LANTERN_AMBER);
        headerFont.draw(batch, header, (screenW - layout.width) / 2f, screenH * 0.86f);

        BitmapFont rarityFont = fonts.bodyFont;
        BitmapFont valueFont = fonts.headerFont;
        BitmapFont statFont = fonts.smallFont;

        for (int i = 0; i < revealedCount; i++) {
            Rectangle c = cards[i];
            BuffCard card = cardOptions[i];
            BuffCard.Rarity rarity = card.getRarity();
            boolean isSelected = phase != Phase.DEALING && i == selectedCard;
            float cardY = getCardRenderY(i);

            float scale = isSelected ? 1.035f : 1.0f;
            float drawW = c.width * scale;
            float drawH = c.height * scale;
            float drawX = c.x - (drawW - c.width) / 2f;
            float drawY = cardY - (drawH - c.height) / 2f;

            drawCardFrame(batch, ui, drawX, drawY, drawW, drawH, rarity.borderColor, isSelected);

            // Rarity label di bagian atas dalam frame
            String rarityText = rarity.label;
            layout.setText(rarityFont, rarityText);
            rarityFont.setColor(rarity.borderColor);
            rarityFont.draw(
                batch,
                rarityText,
                drawX + (drawW - layout.width) / 2f,
                drawY + drawH - 36f
            );

            // Persentase bonus besar di tengah kartu
            String percentText = "+" + card.getBonusPercent() + "%";
            layout.setText(valueFont, percentText);
            valueFont.setColor(isSelected ? GothicUI.CRIMSON_ROSE : GothicUI.ASHEN_SILVER);
            valueFont.draw(
                batch,
                percentText,
                drawX + (drawW - layout.width) / 2f,
                drawY + (drawH * 0.54f)
            );

            // Nama stat di bagian bawah kartu
            String statText = card.getStatType().displayName;
            layout.setText(statFont, statText);
            statFont.setColor(isSelected ? GothicUI.ASHEN_SILVER : GothicUI.MUTED_SILVER);
            statFont.draw(
                batch,
                statText,
                drawX + (drawW - layout.width) / 2f,
                drawY + (drawH * 0.30f)
            );
        }

        if (phase == Phase.CHOOSING) {
            drawHintBar(batch, fonts.smallFont, ui, screenW, screenH * 0.12f);
        }

        batch.setColor(Color.WHITE);
        batch.end();
    }

    private void drawCardFrame(SpriteBatch batch, UIAssets ui,
                               float x, float y, float width, float height,
                               Color rarityColor, boolean isSelected) {
        if (ui.cardFrameRegion != null) {
            if (isSelected) {
                // Aura luar perpaduan warna rarity & Blood Crimson saat kartu aktif
                batch.setColor(
                    Math.max(0.75f, rarityColor.r),
                    Math.max(0.14f, rarityColor.g * 0.45f),
                    Math.max(0.16f, rarityColor.b * 0.45f),
                    0.52f
                );
                batch.draw(ui.cardFrameRegion, x - 5f, y - 5f, width + 10f, height + 10f);
                batch.setColor(Color.WHITE);
            } else {
                batch.setColor(0.76f, 0.76f, 0.82f, 1f);
            }

            batch.draw(ui.cardFrameRegion, x, y, width, height);
            batch.setColor(Color.WHITE);
            return;
        }

        if (ui.cardFramePatch != null) {
            if (isSelected) {
                batch.setColor(0.92f, 0.14f, 0.16f, 0.45f);
                ui.cardFramePatch.draw(batch, x - 4f, y - 4f, width + 8f, height + 8f);
                batch.setColor(Color.WHITE);
            } else {
                batch.setColor(0.76f, 0.76f, 0.82f, 1f);
            }
            ui.cardFramePatch.draw(batch, x, y, width, height);
            batch.setColor(Color.WHITE);
        }
    }

    private void drawHintBar(SpriteBatch batch, BitmapFont font, UIAssets ui, float screenW, float centerY) {
        if (ui.keyLeft == null || ui.keyRight == null || ui.keyZ == null) {
            String fallback = "Left / Right: Select   |   Z / Enter: Confirm";
            layout.setText(font, fallback);
            font.setColor(GothicUI.MUTED_SILVER);
            font.draw(batch, fallback, (screenW - layout.width) / 2f, centerY);
            return;
        }

        float iconSize = 22f;
        float keyGap = 3f;
        float labelGap = 7f;
        float groupGap = 24f;

        String selectLabel = "Select";
        String confirmLabel = "Confirm";

        layout.setText(font, selectLabel);
        float selectW = layout.width;
        layout.setText(font, confirmLabel);
        float confirmW = layout.width;

        float totalW = (iconSize * 2 + keyGap + labelGap + selectW)
            + groupGap
            + (iconSize + labelGap + confirmW);

        float cursorX = (screenW - totalW) / 2f;
        float iconY = centerY - iconSize / 2f;

        font.setColor(GothicUI.MUTED_SILVER);

        TextureRegion[] navKeys = {ui.keyLeft, ui.keyRight};
        for (int i = 0; i < navKeys.length; i++) {
            batch.draw(navKeys[i], cursorX, iconY, iconSize, iconSize);
            cursorX += iconSize + (i == 0 ? keyGap : labelGap);
        }
        layout.setText(font, selectLabel);
        font.draw(batch, selectLabel, cursorX, centerY + layout.height / 2f);
        cursorX += selectW + groupGap;

        batch.draw(ui.keyZ, cursorX, iconY, iconSize, iconSize);
        cursorX += iconSize + labelGap;
        layout.setText(font, confirmLabel);
        font.draw(batch, confirmLabel, cursorX, centerY + layout.height / 2f);
    }

    @Override
    public void onEnter() {
        AudioManager.getInstance().playCardSelectBgm();
    }

    @Override
    public void dispose() {
        animatedBg.dispose();
    }
}

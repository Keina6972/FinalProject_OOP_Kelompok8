package com.kelompok8.frontend.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

import com.kelompok8.frontend.Assets.GameAssetManager;
import com.kelompok8.frontend.audio.AudioManager;
import com.kelompok8.frontend.cards.PlayerStats;
import com.kelompok8.frontend.entities.Bullet;
import com.kelompok8.frontend.entities.Platform;
import com.kelompok8.frontend.entities.Player;
import com.kelompok8.frontend.entities.enemies.Boss;
import com.kelompok8.frontend.entities.enemies.Boss1Assets;
import com.kelompok8.frontend.entities.enemies.Boss2Assets;
import com.kelompok8.frontend.entities.enemies.Enemy;
import com.kelompok8.frontend.entities.enemies.MiniBossA;
import com.kelompok8.frontend.entities.enemies.MiniBossB;
import com.kelompok8.frontend.entities.enemies.finalboss.FinalBoss;
import com.kelompok8.frontend.entities.enemies.finalboss.FinalBossAssets;
import com.kelompok8.frontend.entities.enemies.projectiles.ProjectileManager;
import com.kelompok8.frontend.ui.FontManager;
import com.kelompok8.frontend.ui.GothicUI;
import com.kelompok8.frontend.ui.ScreenTransition;
import com.kelompok8.frontend.ui.UIAssets;
import com.kelompok8.frontend.utils.CollisionDetector;
import com.kelompok8.frontend.utils.WorldConfig;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

public class PlayState extends GameState {

    private enum FlowPhase {
        INTRO_BANNER,
        COMBAT,
        BOSS_OUTRO,
        DEATH_OUTRO
    }

    private static final float BOSS_CONTACT_DAMAGE = 10f;
    private static final int TOTAL_STAGES = 3;

    private static final float INTRO_DURATION = 2.4f;
    private static final float HITSTOP_DURATION = 0.12f;
    private static final float BOSS_OUTRO_DURATION = 0.95f;
    private static final float DEATH_OUTRO_DURATION = 0.88f;

    private final PlayerStats playerStats;
    private final Player player;

    private final List<Bullet> bullets;
    private final List<Enemy> enemies;

    private final Boss boss;
    private final FinalBoss finalBoss;
    private final FinalBossAssets finalBossAssets;

    private final ProjectileManager projectiles;
    private final GlyphLayout layout;

    private final int stage;
    private final boolean startPhase2;

    private FlowPhase flowPhase = FlowPhase.INTRO_BANNER;
    private float introTimer = 0f;
    private float outroTimer = 0f;
    private float slowMoAccumulator = 0f;
    private float impactFlashAlpha = 0f;

    private boolean scoreSubmitted = false;
    private boolean transitionStarted = false;

    private final List<Platform> platforms = new ArrayList<>();

    public PlayState(GameStateManager gsm) {
        this(gsm, createInitialStats(gsm), 1, false);
    }

    private static PlayerStats createInitialStats(GameStateManager gsm) {
        PlayerStats stats = new PlayerStats();
        stats.setPlayerName(gsm.getPlayerName());
        return stats;
    }

    public PlayState(GameStateManager gsm, PlayerStats playerStats) {
        this(gsm, playerStats, 1, false);
    }

    public PlayState(GameStateManager gsm, PlayerStats playerStats, int stage) {
        this(gsm, playerStats, stage, false);
    }

    public PlayState(
        GameStateManager gsm,
        PlayerStats playerStats,
        int stage,
        boolean startPhase2
    ) {
        super(gsm);

        if (stage < 1 || stage > TOTAL_STAGES) {
            throw new IllegalArgumentException("Stage tidak valid: " + stage);
        }

        if (startPhase2 && stage != 3) {
            throw new IllegalArgumentException("Phase 2 hanya dapat dimulai pada Stage 3.");
        }

        this.playerStats = playerStats;
        this.stage = stage;
        this.startPhase2 = startPhase2;

        this.player = new Player(100, WorldConfig.GROUND_Y, playerStats);
        this.bullets = new ArrayList<>();
        this.enemies = new ArrayList<>();
        this.projectiles = new ProjectileManager();
        this.layout = new GlyphLayout();

        this.boss = new Boss(
            "Boss",
            WorldConfig.WORLD_WIDTH - 150f,
            WorldConfig.GROUND_Y,
            player
        );
        this.boss.setActive(false);
        this.enemies.add(boss);

        if (stage == 1) {
            this.finalBoss = null;
            this.finalBossAssets = null;
            Boss1Assets b1Assets = GameAssetManager.getInstance().getBoss1Assets();
            float groundY = WorldConfig.GROUND_Y;

            platforms.clear();
            platforms.add(new Platform(110f, groundY + 90f, 190f, 20f, b1Assets.getPlatformVariant(5)));
            platforms.add(new Platform(900f, groundY + 90f, 160f, 20f, b1Assets.getPlatformVariant(5)));
            platforms.add(new Platform(200f, groundY + 300f, 120f, 20f, b1Assets.getPlatformVariant(5)));
            platforms.add(new Platform(1000f, groundY + 400f, 170f, 20f, b1Assets.getPlatformVariant(5)));
            platforms.add(new Platform(430f, groundY + 200f, 100f, 20f, b1Assets.getPlatformVariant(5)));
            platforms.add(new Platform(720f, groundY + 300f, 140f, 20f, b1Assets.getPlatformVariant(5)));
            platforms.add(new Platform(570f, groundY + 100f, 140f, 20f, b1Assets.getPlatformVariant(5)));

            this.enemies.add(
                new MiniBossA(
                    "Miniboss A",
                    WorldConfig.WORLD_WIDTH - 200f,
                    WorldConfig.GROUND_Y,
                    player,
                    projectiles
                )
            );

        } else if (stage == 2) {
            this.finalBoss = null;
            this.finalBossAssets = null;
            this.enemies.add(
                new MiniBossB(
                    "Miniboss B",
                    WorldConfig.WORLD_WIDTH - 200f,
                    WorldConfig.GROUND_Y,
                    player
                )
            );

        } else {
            this.finalBossAssets = GameAssetManager.getInstance().getFinalBossAssets();
            if (this.finalBossAssets == null) {
                throw new IllegalStateException("FinalBossAssets belum dimuat.");
            }

            this.finalBoss = new FinalBoss(
                WorldConfig.WORLD_WIDTH - 300f,
                WorldConfig.GROUND_Y,
                player,
                this.finalBossAssets,
                startPhase2
            );
            this.enemies.add(finalBoss);
        }
    }

    @Override
    public void onEnter() {
        AudioManager audio = AudioManager.getInstance();
        audio.stopBgm();

        if (stage == 1) {
            audio.playBoss1Bgm();
        } else if (stage == 2) {
            audio.playBoss2Bgm();
        } else if (stage == 3) {
            // Final Boss menggunakan BGM berbeda untuk setiap phase.
            if (startPhase2) {
                audio.playFinalBossPhase2Bgm();
            } else {
                audio.playFinalBossPhase1Bgm();
            }
        }
    }

    @Override
    public void update(float dt) {
        if (impactFlashAlpha > 0f) {
            impactFlashAlpha = Math.max(0f, impactFlashAlpha - dt * 2.4f);
        }

        // ==========================================
        // OUTRO SEQUENCE: BOSS VANQUISHED
        // ==========================================
        if (flowPhase == FlowPhase.BOSS_OUTRO) {
            outroTimer += dt;

            // Hitstop singkat pada 0.12 detik pertama, lalu slow-motion
            if (outroTimer > HITSTOP_DURATION) {
                slowMoAccumulator += dt * 0.34f;
                while (slowMoAccumulator >= (1f / 60f)) {
                    slowMoAccumulator -= (1f / 60f);
                    player.update(platforms);
                }

                if (finalBoss != null && finalBoss.isActive()) {
                    finalBoss.update();
                }
            }

            boolean bossAnimDone = (finalBoss == null) || finalBoss.isDeathFinished();
            if (outroTimer >= BOSS_OUTRO_DURATION && bossAnimDone && !transitionStarted) {
                transitionStarted = true;

                if (stage == 3 && startPhase2) {
                    gsm.transitionTo(
                        new VictoryState(gsm, playerStats),
                        ScreenTransition.Style.EMBER_VEIL,
                        0.60f,
                        0.50f
                    );
                } else {
                    int nextStage = (stage == 3) ? 4 : (stage + 1);
                    gsm.transitionTo(
                        new CardSelectState(gsm, playerStats, nextStage),
                        ScreenTransition.Style.ABYSS_FADE,
                        0.52f,
                        0.45f
                    );
                }
            }
            return;
        }

        // ==========================================
        // OUTRO SEQUENCE: PLAYER DEATH
        // ==========================================
        if (flowPhase == FlowPhase.DEATH_OUTRO) {
            outroTimer += dt;

            if (outroTimer > 0.14f) {
                slowMoAccumulator += dt * 0.28f;
                while (slowMoAccumulator >= (1f / 60f)) {
                    slowMoAccumulator -= (1f / 60f);
                    for (Enemy enemy : enemies) {
                        if (enemy.isActive()) {
                            enemy.update();
                        }
                    }
                    projectiles.update(player);
                }
            }

            if (outroTimer >= DEATH_OUTRO_DURATION && !transitionStarted) {
                transitionStarted = true;
                clearProjectiles();
                gsm.transitionTo(
                    new GameOverState(gsm),
                    ScreenTransition.Style.CRIMSON_FADE,
                    0.65f,
                    0.50f
                );
            }
            return;
        }

        // ==========================================
        // STAGE INTRO BANNER TIMER
        // ==========================================
        if (flowPhase == FlowPhase.INTRO_BANNER) {
            introTimer += dt;
            if (introTimer >= INTRO_DURATION) {
                flowPhase = FlowPhase.COMBAT;
            }
        }

        if (player.isDead()) {
            beginPlayerDeathOutro();
            return;
        }

        if (player.getHp() > 0f) {
            playerStats.addElapsedTime(dt);
        }

        player.update(platforms);
        player.shoot(bullets);

        Iterator<Bullet> bulletIterator = bullets.iterator();
        while (bulletIterator.hasNext()) {
            Bullet bullet = bulletIterator.next();
            bullet.update();

            if (bullet.isActive()) {
                for (Enemy enemy : enemies) {
                    if (!enemy.isActive() || !enemy.isAlive()) {
                        continue;
                    }
                    if (CollisionDetector.checkCollision(bullet, enemy)) {
                        bullet.setActive(false);
                        enemy.takeDamage(bullet.getDamage());
                        break;
                    }
                }
            }

            if (!bullet.isActive()) {
                bulletIterator.remove();
            }
        }

        boolean allEnemiesDefeated = true;
        for (Enemy enemy : enemies) {
            if (!enemy.isActive()) {
                continue;
            }

            enemy.update();

            if (enemy.isActive()) {
                allEnemiesDefeated = false;

                if (
                    enemy.isAlive() &&
                        enemy.dealsContactDamage() &&
                        CollisionDetector.checkCollision(player, enemy)
                ) {
                    player.takeDamage(BOSS_CONTACT_DAMAGE);
                }
            }
        }

        projectiles.update(player);

        if (player.isDead()) {
            beginPlayerDeathOutro();
            return;
        }

        // Cek kekalahan Final Boss (Stage 3)
        if (finalBoss != null && finalBoss.isActive() && !finalBoss.isAlive()) {
            beginBossVictoryOutro();
            return;
        }

        // Cek kekalahan MiniBoss Stage 1 & 2
        if (stage != 3 && allEnemiesDefeated) {
            beginBossVictoryOutro();
        }
    }

    private void beginBossVictoryOutro() {
        if (flowPhase == FlowPhase.BOSS_OUTRO) return;
        flowPhase = FlowPhase.BOSS_OUTRO;
        outroTimer = 0f;
        slowMoAccumulator = 0f;
        impactFlashAlpha = 0.55f;

        clearProjectiles();
        if (stage == 3 && startPhase2) {
            submitScore();
        }
        AudioManager.getInstance().fadeOutBgm(0.95f);
    }

    private void beginPlayerDeathOutro() {
        if (flowPhase == FlowPhase.DEATH_OUTRO) return;
        flowPhase = FlowPhase.DEATH_OUTRO;
        outroTimer = 0f;
        slowMoAccumulator = 0f;
        impactFlashAlpha = 0.65f;

        AudioManager.getInstance().fadeOutBgm(0.85f);
    }

    private void clearProjectiles() {
        projectiles.clear();
        if (finalBoss != null) {
            finalBoss.getProjectileManager().clear();
        }
        bullets.clear();
    }

    private void submitScore() {
        if (scoreSubmitted) {
            return;
        }
        scoreSubmitted = true;

        if (!gsm.isLoggedIn()) {
            System.out.println("[SCORE] Skipped (not logged in)");
            return;
        }

        gsm.getScoreboard().submitScore(
            playerStats.getElapsedTime(),
            Math.max(0f, player.getHp()),
            saved -> System.out.println("[SCORE] Saved"),
            err -> System.out.println("[SCORE] " + err)
        );
    }

    @Override
    public void render(SpriteBatch batch, ShapeRenderer shape) {
        UIAssets ui = GameAssetManager.getInstance().getUIAssets();

        Boss1Assets boss1Assets = (stage == 1)
            ? GameAssetManager.getInstance().getBoss1Assets()
            : null;

        Boss2Assets boss2Assets = (stage == 2)
            ? GameAssetManager.getInstance().getBoss2Assets()
            : null;

        boolean hasStageGround =
            (boss1Assets != null && boss1Assets.getGround() != null) ||
                (boss2Assets != null && boss2Assets.getGround() != null) ||
                (stage == 3 && finalBossAssets != null &&
                    finalBossAssets.getPlatformRegion() != null);

        if (!hasStageGround) {
            shape.begin(ShapeRenderer.ShapeType.Filled);
            shape.setColor(Color.GRAY);
            shape.rect(0, 0, WorldConfig.WORLD_WIDTH, WorldConfig.GROUND_Y);
            shape.end();
        }

        batch.begin();

        if (boss1Assets != null) {
            Texture bgTex = boss1Assets.getBackground();
            if (bgTex != null) {
                batch.setColor(0.45f, 0.45f, 0.45f, 1f);
                batch.draw(bgTex, 0f, 0f, WorldConfig.WORLD_WIDTH, WorldConfig.WORLD_HEIGHT);
            }
            Texture groundTex = boss1Assets.getGround();
            if (groundTex != null) {
                batch.setColor(0.70f, 0.70f, 0.70f, 1f);
                batch.draw(groundTex, 0f, 0f, WorldConfig.WORLD_WIDTH, WorldConfig.GROUND_Y);
            }
            batch.setColor(Color.WHITE);
        }

        if (boss2Assets != null) {
            Texture bgTex = boss2Assets.getBackground();
            if (bgTex != null) {
                batch.setColor(0.45f, 0.45f, 0.45f, 1f);
                batch.draw(bgTex, 0f, 0f, WorldConfig.WORLD_WIDTH, WorldConfig.WORLD_HEIGHT);
            }
            Texture groundTex = boss2Assets.getGround();
            if (groundTex != null) {
                batch.setColor(0.70f, 0.70f, 0.70f, 1f);
                batch.draw(groundTex, 0f, 0f, WorldConfig.WORLD_WIDTH, WorldConfig.GROUND_Y);
            }
            batch.setColor(Color.WHITE);
        }

        // FINAL BOSS ARENA: background mengikuti phase, platform selalu berada
        // pada GROUND_Y agar player dan boss Phase 1 berpijak pada permukaannya.
        if (stage == 3 && finalBossAssets != null) {
            Texture bgTex = startPhase2
                ? finalBossAssets.getBackgroundPhase2()
                : finalBossAssets.getBackgroundPhase1();

            if (bgTex != null) {
                batch.setColor(Color.WHITE);
                batch.draw(
                    bgTex,
                    0f, 0f,
                    WorldConfig.WORLD_WIDTH,
                    WorldConfig.WORLD_HEIGHT
                );
            }

            TextureRegion arenaPlatform = finalBossAssets.getPlatformRegion();
            if (arenaPlatform != null) {
                float platformHeight =
                    WorldConfig.WORLD_WIDTH
                        * arenaPlatform.getRegionHeight()
                        / (float) arenaPlatform.getRegionWidth();

                batch.setColor(Color.WHITE);
                batch.draw(
                    arenaPlatform,
                    0f,
                    WorldConfig.GROUND_Y - platformHeight,
                    WorldConfig.WORLD_WIDTH,
                    platformHeight
                );
            }
        }

        for (Platform platform : platforms) {
            platform.render(batch);
        }

        for (Enemy enemy : enemies) {
            if (enemy.isActive()) {
                enemy.render(batch);
            }
        }

        projectiles.render(batch);

        for (Bullet bullet : bullets) {
            bullet.render(batch);
        }

        player.render(batch);

        batch.end();

        shape.begin(ShapeRenderer.ShapeType.Filled);

        for (Bullet bullet : bullets) {
            bullet.render(shape);
        }

        for (Enemy enemy : enemies) {
            if (!enemy.isActive()) {
                continue;
            }
            enemy.render(shape);
        }

        if (ui.hpBarFrameRegion == null && ui.hpFramePatch == null) {
            float hpRatio = Math.max(0f, player.getHp() / player.getMaxHp());
            shape.setColor(Color.DARK_GRAY);
            shape.rect(14f, WorldConfig.WORLD_HEIGHT - 36f, 180f, 16f);
            shape.setColor(Color.RED);
            shape.rect(14f, WorldConfig.WORLD_HEIGHT - 36f, 180f * hpRatio, 16f);
        }

        if (boss != null && boss.isActive()) {
            shape.setColor(boss.getCurrentPhase() == 1 ? Color.WHITE : Color.ORANGE);
            shape.rect(14f, WorldConfig.WORLD_HEIGHT - 54f, 100f, 8f);
        }

        shape.end();

        // Kilatan dampak saat boss kalah atau player mati
        if (impactFlashAlpha > 0.01f) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            shape.begin(ShapeRenderer.ShapeType.Filled);
            if (flowPhase == FlowPhase.DEATH_OUTRO) {
                shape.setColor(0.85f, 0.08f, 0.10f, impactFlashAlpha);
            } else {
                shape.setColor(0.95f, 0.85f, 0.82f, impactFlashAlpha);
            }
            shape.rect(0f, 0f, WorldConfig.WORLD_WIDTH, WorldConfig.WORLD_HEIGHT);
            shape.end();
            Gdx.gl.glDisable(GL20.GL_BLEND);
        }

        batch.begin();
        drawHud(batch, ui);
        batch.end();

        // Banner sinematik saat mulai stage atau saat boss berhasil dikalahkan
        if (flowPhase == FlowPhase.INTRO_BANNER) {
            renderStageBanner(batch, shape);
        } else if (flowPhase == FlowPhase.BOSS_OUTRO) {
            renderVictoryBeatBanner(batch, shape);
        }
    }

    private void renderStageBanner(SpriteBatch batch, ShapeRenderer shape) {
        float bannerAlpha;
        if (introTimer < 0.35f) {
            bannerAlpha = introTimer / 0.35f;
        } else if (introTimer < 1.85f) {
            bannerAlpha = 1f;
        } else {
            bannerAlpha = MathUtils.clamp(1f - ((introTimer - 1.85f) / 0.55f), 0f, 1f);
        }
        if (bannerAlpha <= 0.01f) return;

        String title;
        String subtitle;
        if (stage == 1) {
            title = "STAGE I";
            subtitle = "THE PENITENT WARDEN";
        } else if (stage == 2) {
            title = "STAGE II";
            subtitle = "THE ASHEN INQUISITOR";
        } else if (!startPhase2) {
            title = "FINAL ACT";
            subtitle = "LORD OF THE ECLIPSE";
        } else {
            title = "FINAL ACT II";
            subtitle = "CRIMSON ASCENSION";
        }

        drawCinematicBanner(batch, shape, title, subtitle, GothicUI.ASHEN_SILVER, GothicUI.CRIMSON_ROSE, bannerAlpha);
    }

    private void renderVictoryBeatBanner(SpriteBatch batch, ShapeRenderer shape) {
        float bannerAlpha = MathUtils.clamp(outroTimer / 0.28f, 0f, 1f);
        String title = (stage == 3 && startPhase2) ? "PENANCE COMPLETE" : "VANQUISHED";
        String subtitle = (stage == 3 && startPhase2)
            ? "THE ECLIPSE FADES INTO ASH"
            : "CLAIM YOUR OFFERING";

        drawCinematicBanner(batch, shape, title, subtitle, GothicUI.LANTERN_AMBER, GothicUI.ASHEN_SILVER, bannerAlpha);
    }

    private void drawCinematicBanner(SpriteBatch batch, ShapeRenderer shape,
                                     String title, String subtitle,
                                     Color titleColor, Color subColor, float alpha) {
        float screenW = WorldConfig.WORLD_WIDTH;
        float centerY = WorldConfig.WORLD_HEIGHT * 0.72f;
        float bandH = 84f;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0.05f, 0.03f, 0.05f, 0.62f * alpha);
        shape.rect(0f, centerY - bandH / 2f, screenW, bandH);

        float lineW = 340f * alpha;
        float lineX = (screenW - lineW) / 2f;
        shape.setColor(GothicUI.BLOOD_CRIMSON.r, GothicUI.BLOOD_CRIMSON.g, GothicUI.BLOOD_CRIMSON.b, 0.85f * alpha);
        shape.rect(lineX, centerY + bandH / 2f - 2f, lineW, 2f);
        shape.rect(lineX, centerY - bandH / 2f, lineW, 2f);
        shape.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        FontManager fonts = FontManager.getInstance();
        batch.begin();

        layout.setText(fonts.headerFont, title);
        fonts.headerFont.setColor(titleColor.r, titleColor.g, titleColor.b, alpha);
        fonts.headerFont.draw(batch, title, (screenW - layout.width) / 2f, centerY + 22f);

        layout.setText(fonts.smallFont, subtitle);
        fonts.smallFont.setColor(subColor.r, subColor.g, subColor.b, alpha);
        fonts.smallFont.draw(batch, subtitle, (screenW - layout.width) / 2f, centerY - 12f);

        batch.setColor(Color.WHITE);
        batch.end();
    }

    private void drawHud(SpriteBatch batch, UIAssets ui) {
        BitmapFont font = GameAssetManager.getInstance().getFontManager().smallFont;

        float startX = 18f;
        float topY = WorldConfig.WORLD_HEIGHT - 14f;

        float hpW = 240f;
        float hpH = 30f;
        float hpY = topY - 18f - hpH;

        font.setColor(GothicUI.LANTERN_AMBER);
        font.draw(batch, "HP", startX + 10f, topY);

        int currentHpInt = Math.max(0, (int) Math.ceil(player.getHp()));
        int maxHpInt = (int) Math.ceil(player.getMaxHp());
        String hpText = currentHpInt + "/" + maxHpInt;

        layout.setText(font, hpText);
        font.setColor(GothicUI.ASHEN_SILVER);
        font.draw(batch, hpText, startX + hpW - layout.width - 10f, topY);

        ui.drawHealthBar(batch, startX, hpY, hpW, hpH, player.getHp(), player.getMaxHp());

        boolean isLinear = player.getCurrentWeapon() == Player.WeaponType.LINEAR;
        float badgeX = startX + hpW + 18f;
        float badgeW = 136f;
        float badgeH = 34f;
        float badgeY = hpY - 2f;

        if (ui.keyTab != null) {
            batch.draw(ui.keyTab, badgeX + 12f, topY - 13f, 16f, 16f);
        }

        font.setColor(GothicUI.MUTED_SILVER);
        font.draw(batch, "SWITCH", badgeX + 32f, topY);

        if (ui.weaponBadgeRegion != null) {
            if (!isLinear) {
                batch.setColor(0.92f, 0.14f, 0.16f, 0.45f);
                batch.draw(ui.weaponBadgeRegion, badgeX - 3f, badgeY - 2f, badgeW + 6f, badgeH + 4f);
                batch.setColor(1.0f, 0.80f, 0.80f, 1f);
            } else {
                batch.setColor(0.88f, 0.90f, 0.95f, 1f);
            }
            batch.draw(ui.weaponBadgeRegion, badgeX, badgeY, badgeW, badgeH);
            batch.setColor(Color.WHITE);
        } else {
            NinePatch badgePatch = isLinear ? ui.btnNormalPatch : ui.btnHoverPatch;
            if (badgePatch != null) {
                badgePatch.draw(batch, badgeX, badgeY, badgeW, badgeH);
            }
        }

        String weaponText = isLinear ? "LINEAR" : "SPREAD";
        layout.setText(font, weaponText);
        font.setColor(isLinear ? GothicUI.ASHEN_SILVER : GothicUI.CRIMSON_ROSE);
        font.draw(
            batch,
            weaponText,
            badgeX + (badgeW - layout.width) / 2f,
            badgeY + (badgeH + layout.height) / 2f - 1f
        );

        float timerX = badgeX + badgeW + 22f;
        font.setColor(GothicUI.MUTED_SILVER);
        font.draw(batch, "TIME", timerX, topY);

        String timeText = String.format(Locale.US, "%.1fs", playerStats.getElapsedTime());
        layout.setText(font, timeText);
        font.setColor(GothicUI.ASHEN_SILVER);
        font.draw(batch, timeText, timerX, badgeY + (badgeH + layout.height) / 2f - 1f);

        String stageText = stage == 3
            ? (startPhase2 ? "DRACULA PHASE 2" : "DRACULA PHASE 1")
            : "STAGE " + stage;

        font.setColor(GothicUI.LANTERN_AMBER);
        layout.setText(font, stageText);
        font.draw(batch, stageText, WorldConfig.WORLD_WIDTH - layout.width - 20f, WorldConfig.WORLD_HEIGHT - 20f);

        // Final Boss HP berada di baris terpisah di bawah HUD player,
        // mengikuti rasio asli asset boss_hp_bar_penance.png agar tidak gepeng.
        if (finalBoss != null && finalBoss.isActive()) {
            float bossBarW = 640f;
            float bossBarH = bossBarW / ui.getBossHpBarAspectRatio();
            float bossBarX = (WorldConfig.WORLD_WIDTH - bossBarW) / 2f;
            float bossBarY = WorldConfig.WORLD_HEIGHT - 152f;
            ui.drawFinalBossHealthBar(
                batch,
                bossBarX,
                bossBarY,
                bossBarW,
                bossBarH,
                finalBoss.getHp(),
                finalBoss.getMaxHp(),
                startPhase2
            );
        }
    }

    @Override
    public void dispose() {
        clearProjectiles();
    }
}

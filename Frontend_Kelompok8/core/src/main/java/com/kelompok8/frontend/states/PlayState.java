package com.kelompok8.frontend.states;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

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
import com.kelompok8.frontend.entities.enemies.projectiles.ProjectileManager;
import com.kelompok8.frontend.entities.enemies.finalboss.FinalBoss;
import com.kelompok8.frontend.entities.enemies.finalboss.FinalBossAssets;
import com.kelompok8.frontend.ui.UIAssets;
import com.kelompok8.frontend.utils.CollisionDetector;
import com.kelompok8.frontend.utils.WorldConfig;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

public class PlayState extends GameState {

    private static final float BOSS_CONTACT_DAMAGE = 10f;
    private static final int TOTAL_STAGES = 3;

    private final PlayerStats playerStats;
    private final Player player;

    private final List<Bullet> bullets;
    private final List<Enemy> enemies;

    private final Boss boss;
    private final FinalBoss finalBoss;

    private final ProjectileManager projectiles;
    private final GlyphLayout layout;

    private final int stage;
    private final boolean startPhase2;

    private boolean scoreSubmitted = false;
    private boolean transitionStarted = false;

    private final List<Platform> platforms = new ArrayList<>();

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public PlayState(GameStateManager gsm) {
        this(gsm, createInitialStats(gsm), 1, false);
    }

    private static PlayerStats createInitialStats(GameStateManager gsm) {

        PlayerStats stats = new PlayerStats();
        stats.setPlayerName(gsm.getPlayerName());

        return stats;
    }

    public PlayState(
        GameStateManager gsm,
        PlayerStats playerStats
    ) {
        this(gsm, playerStats, 1, false);
    }

    public PlayState(
        GameStateManager gsm,
        PlayerStats playerStats,
        int stage
    ) {
        this(gsm, playerStats, stage, false);
    }

    // Constructor utama
    public PlayState(
        GameStateManager gsm,
        PlayerStats playerStats,
        int stage,
        boolean startPhase2
    ) {
        super(gsm);

        if (stage < 1 || stage > TOTAL_STAGES) {
            throw new IllegalArgumentException(
                "Stage tidak valid: " + stage
            );
        }

        if (startPhase2 && stage != 3) {
            throw new IllegalArgumentException(
                "Phase 2 hanya dapat dimulai pada Stage 3."
            );
        }

        this.playerStats = playerStats;
        this.stage = stage;
        this.startPhase2 = startPhase2;

        this.player = new Player(
            100,
            WorldConfig.GROUND_Y,
            playerStats
        );

        this.bullets = new ArrayList<>();
        this.enemies = new ArrayList<>();

        this.projectiles = new ProjectileManager();
        this.layout = new GlyphLayout();

        // ==========================================
        // BOSS LAMA
        // ==========================================

        this.boss = new Boss(
            "Boss",
            WorldConfig.WORLD_WIDTH - 150f,
            WorldConfig.GROUND_Y,
            player
        );

        this.boss.setActive(false);
        this.enemies.add(boss);

        // ==========================================
        // STAGE 1: MINIBOSS A
        // ==========================================

        if (stage == 1) {

            this.finalBoss = null;

            Boss1Assets b1Assets = GameAssetManager.getInstance().getBoss1Assets();

            float groundY = WorldConfig.GROUND_Y;
            float worldW = WorldConfig.WORLD_WIDTH;

            platforms.clear();

            platforms.add(new Platform(110f, groundY + 90f, 190f, 20f, b1Assets.getPlatformVariant(5)));
            platforms.add(new Platform(900f, groundY + 90f, 160f, 20f, b1Assets.getPlatformVariant(4)));
            platforms.add(new Platform(200f, groundY + 300f, 120f, 20f, b1Assets.getPlatformVariant(3)));
            platforms.add(new Platform(1000f, groundY + 400f, 170f, 20f, b1Assets.getPlatformVariant(3)));
            platforms.add(new Platform(430f, groundY + 200f, 100f, 20f, b1Assets.getPlatformVariant(4)));
            platforms.add(new Platform(720f, groundY + 300f, 140f, 20f, b1Assets.getPlatformVariant(3)));
            platforms.add(new Platform(570f, groundY + 100f, 140f, 20f, b1Assets.getPlatformVariant(4)));

            this.enemies.add(
                new MiniBossA(
                    "Miniboss A",
                    WorldConfig.WORLD_WIDTH - 200f,
                    WorldConfig.GROUND_Y,
                    player,
                    projectiles
                )
            );
            AudioManager.getInstance().playBoss1Bgm();
        }

        // ==========================================
        // STAGE 2: MINIBOSS B
        // ==========================================

        else if (stage == 2) {

            this.finalBoss = null;

            this.enemies.add(
                new MiniBossB(
                    "Miniboss B",
                    WorldConfig.WORLD_WIDTH - 200f,
                    WorldConfig.GROUND_Y,
                    player
                )
            );
            AudioManager.getInstance().playBoss2Bgm();
        }

        // ==========================================
        // STAGE 3: DRACULA FINAL BOSS
        // ==========================================

        else {

            FinalBossAssets finalBossAssets =
                GameAssetManager.getInstance().getFinalBossAssets();

            if (finalBossAssets == null) {
                throw new IllegalStateException(
                    "FinalBossAssets belum dimuat."
                );
            }

            this.finalBoss = new FinalBoss(
                WorldConfig.WORLD_WIDTH - 300f,
                350f,
                player,
                finalBossAssets,
                startPhase2
            );

            this.enemies.add(finalBoss);

            System.out.println(
                startPhase2
                    ? "[FINAL BOSS] PHASE 2"
                    : "[FINAL BOSS] PHASE 1"
            );
        }

        System.out.println(
            "[STAGE] Memulai Stage " + stage
        );
    }

    // ==========================================
    // UPDATE
    // ==========================================

    @Override
    public void update(float dt) {

        if (transitionStarted) {
            return;
        }

        // ==========================================
        // PLAYER DEATH CHECK
        // ==========================================

        if (player.isDead()) {
            handlePlayerDeath();
            return;
        }

        // ==========================================
        // TIMER
        // ==========================================

        if (player.getHp() > 0f) {
            playerStats.addElapsedTime(dt);
        }

        player.update(platforms);

        // ==========================================
        // PLAYER SHOOTING
        // ==========================================

        player.shoot(bullets);

        // ==========================================
        // UPDATE PLAYER BULLETS
        // ==========================================

        Iterator<Bullet> bulletIterator = bullets.iterator();

        while (bulletIterator.hasNext()) {

            Bullet bullet = bulletIterator.next();

            bullet.update();

            if (bullet.isActive()) {

                for (Enemy enemy : enemies) {

                    if (!enemy.isActive() || !enemy.isAlive()) {
                        continue;
                    }

                    if (
                        CollisionDetector.checkCollision(
                            bullet,
                            enemy
                        )
                    ) {

                        bullet.setActive(false);

                        enemy.takeDamage(
                            bullet.getDamage()
                        );

                        break;
                    }
                }
            }

            if (!bullet.isActive()) {
                bulletIterator.remove();
            }
        }

        // ==========================================
        // UPDATE ENEMIES
        // ==========================================

        boolean allEnemiesDefeated = true;

        for (Enemy enemy : enemies) {

            if (!enemy.isActive()) {
                continue;
            }

            enemy.update();

            if (enemy.isActive()) {

                allEnemiesDefeated = false;

                // CONTACT DAMAGE
                if (
                    enemy.isAlive() &&
                        enemy.dealsContactDamage() &&
                        CollisionDetector.checkCollision(
                            player,
                            enemy
                        )
                ) {

                    player.takeDamage(
                        BOSS_CONTACT_DAMAGE
                    );
                }
            }
        }

        // ==========================================
        // UPDATE ENEMY PROJECTILES
        // ==========================================

        /*
         * Projectile milik MiniBoss menggunakan manager ini.
         *
         * Projectile Final Boss TIDAK di-update di sini,
         * karena FinalBoss sudah memanggil:
         *
         * projectileManager.update(target);
         *
         * di dalam updateBehavior()-nya.
         *
         * Jangan menambahkan:
         * finalBoss.getProjectileManager().update(player);
         *
         * karena akan menyebabkan projectile Final Boss
         * bergerak dua kali dalam satu frame.
         */

        projectiles.update(player);

        // ==========================================
        // PLAYER DEATH CHECK AFTER DAMAGE
        // ==========================================

        /*
         * Pengecekan kedua diperlukan karena player bisa mati
         * setelah terkena contact damage atau projectile.
         */

        if (player.isDead()) {
            handlePlayerDeath();
            return;
        }

        // ==========================================
        // FINAL BOSS DEATH TRANSITION
        // ==========================================

        if (
            finalBoss != null &&
                finalBoss.isActive() &&
                !finalBoss.isAlive() &&
                finalBoss.isDeathFinished() &&
                !transitionStarted
        ) {

            transitionStarted = true;

            clearProjectiles();

            // PHASE 2 DEFEATED -> VICTORY
            if (startPhase2) {

                System.out.println(
                    "[FINAL BOSS] PHASE 2 DEFEATED - VICTORY"
                );

                gsm.setState(
                    new VictoryState(gsm, playerStats)
                );
            }

            // PHASE 1 DEFEATED -> CARD SELECT
            else {

                System.out.println(
                    "[FINAL BOSS] PHASE 1 DEFEATED - CARD SELECT"
                );

                gsm.setState(
                    new CardSelectState(
                        gsm,
                        playerStats,
                        4
                    )
                );
            }

            return;
        }

        // ==========================================
        // NORMAL STAGE TRANSITION
        // ==========================================

        if (
            allEnemiesDefeated &&
                !transitionStarted
        ) {

            // Stage 3 menggunakan transisi khusus Final Boss.
            if (stage == 3) {
                return;
            }

            transitionStarted = true;

            System.out.println(
                "[STAGE] Boss Stage " + stage + " defeated!"
            );

            if (stage == 1 || stage == 2) {
                AudioManager.getInstance().stopBgm();
            }

            clearProjectiles();

            gsm.setState(
                new CardSelectState(
                    gsm,
                    playerStats,
                    stage + 1
                )
            );
        }
    }

    // ==========================================
    // HANDLE PLAYER DEATH
    // ==========================================

    private void handlePlayerDeath() {

        if (transitionStarted) {
            return;
        }

        transitionStarted = true;

        if (stage == 1 || stage == 2) {
            AudioManager.getInstance().stopBgm();
        }

        submitScoreOnGameOver();
        clearProjectiles();

        gsm.setState(
            new GameOverState(gsm)
        );
    }

    // ==========================================
    // CLEAR PROJECTILES
    // ==========================================

    private void clearProjectiles() {

        // Projectile MiniBoss / Boss lama
        projectiles.clear();

        // Projectile Final Boss
        if (finalBoss != null) {
            finalBoss.getProjectileManager().clear();
        }

        // Player bullets
        bullets.clear();
    }

    // ==========================================
    // SUBMIT SCORE
    // ==========================================

    private void submitScoreOnGameOver() {

        if (scoreSubmitted) {
            return;
        }

        scoreSubmitted = true;

        gsm.getScoreboard().submitScore(
            playerStats.getPlayerName(),
            playerStats.getElapsedTime(),
            Math.max(0f, player.getHp()),
            saved -> System.out.println("[SCORE] Saved"),
            err -> System.out.println("[SCORE] " + err)
        );
    }

    // ==========================================
    // RENDER
    // ==========================================

    @Override
    public void render(
        SpriteBatch batch,
        ShapeRenderer shape
    ) {

        UIAssets ui =
            GameAssetManager.getInstance().getUIAssets();

        Boss1Assets boss1Assets = (stage == 1)
            ? GameAssetManager.getInstance().getBoss1Assets()
            : null;

        Boss2Assets boss2Assets = (stage == 2)
            ? GameAssetManager.getInstance().getBoss2Assets()
            : null;

        boolean hasStageGround =
            (boss1Assets != null && boss1Assets.getGround() != null) ||
                (boss2Assets != null && boss2Assets.getGround() != null);

        if (!hasStageGround) {

            shape.begin(ShapeRenderer.ShapeType.Filled);

            shape.setColor(Color.GRAY);

            shape.rect(
                0,
                0,
                WorldConfig.WORLD_WIDTH,
                WorldConfig.GROUND_Y
            );

            shape.end();
        }

        batch.begin();

        if (boss1Assets != null) {

            Texture bgTex = boss1Assets.getBackground();
            if (bgTex != null) {
                batch.setColor(0.60f, 0.60f, 0.60f, 1f);
                batch.draw(bgTex, 0f, 0f, WorldConfig.WORLD_WIDTH, WorldConfig.WORLD_HEIGHT
                );
            }

            Texture groundTex = boss1Assets.getGround();
            if (groundTex != null) {
                batch.setColor(0.70f, 0.70f, 0.70f, 1f);
                batch.draw(groundTex, 0f, 0f, WorldConfig.WORLD_WIDTH, WorldConfig.GROUND_Y + 20f);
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
                batch.draw(groundTex, 0f, 0f, WorldConfig.WORLD_WIDTH, WorldConfig.GROUND_Y + 20f);
            }

            batch.setColor(Color.WHITE);
        }

        for (Enemy enemy : enemies) {

            if (enemy.isActive()) {
                enemy.render(batch);
            }
        }

        /*
         * Projectile manager umum hanya untuk projectile
         * Boss lama / MiniBoss.
         *
         * Projectile Final Boss sudah dirender melalui:
         * FinalBoss.render(batch).
         *
         * Jangan memanggil:
         * finalBoss.getProjectileManager().render(batch);
         *
         * karena akan membuat projectile tampil dua kali.
         */

        projectiles.render(batch);

        for (Bullet bullet : bullets) {
            bullet.render(batch);
        }

        for (Platform platform : platforms) {
            platform.render(batch);
        }

        player.render(batch);

        batch.end();

        // ==========================================
        // SHAPE RENDERER
        // ==========================================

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

        // ==========================================
        // PLAYER HP FALLBACK
        // ==========================================

        if (ui.hpFramePatch == null) {

            float hpRatio = Math.max(
                0f,
                player.getHp() / player.getMaxHp()
            );

            shape.setColor(Color.DARK_GRAY);

            shape.rect(
                14f,
                WorldConfig.WORLD_HEIGHT - 36f,
                180f,
                16f
            );

            shape.setColor(Color.RED);

            shape.rect(
                14f,
                WorldConfig.WORLD_HEIGHT - 36f,
                180f * hpRatio,
                16f
            );
        }

        // ==========================================
        // BOSS PHASE INDICATOR
        // ==========================================

        if (boss != null && boss.isActive()) {

            shape.setColor(
                boss.getCurrentPhase() == 1
                    ? Color.WHITE
                    : Color.ORANGE
            );

            shape.rect(
                14f,
                WorldConfig.WORLD_HEIGHT - 54f,
                100f,
                8f
            );
        }

        // ==========================================
        // FINAL BOSS HP INDICATOR
        // ==========================================

        if (finalBoss != null && finalBoss.isActive()) {

            float hpRatio = Math.max(
                0f,
                finalBoss.getHp() / finalBoss.getMaxHp()
            );

            shape.setColor(Color.DARK_GRAY);

            shape.rect(
                WorldConfig.WORLD_WIDTH / 2f - 250f,
                WorldConfig.WORLD_HEIGHT - 45f,
                500f,
                14f
            );

            shape.setColor(
                startPhase2 ? Color.ORANGE : Color.PURPLE
            );

            shape.rect(
                WorldConfig.WORLD_WIDTH / 2f - 250f,
                WorldConfig.WORLD_HEIGHT - 45f,
                500f * hpRatio,
                14f
            );
        }

        shape.end();

        // ==========================================
        // HUD
        // ==========================================

        batch.begin();

        drawHud(batch, ui);

        batch.end();
    }

    // ==========================================
    // HUD
    // ==========================================

    private void drawHud(
        SpriteBatch batch,
        UIAssets ui
    ) {

        BitmapFont font =
            GameAssetManager.getInstance()
                .getFontManager()
                .smallFont;

        float startX = 18f;
        float topY = WorldConfig.WORLD_HEIGHT - 14f;

        // ==========================================
        // PLAYER HP
        // ==========================================

        float hpW = 220f;
        float hpH = 24f;
        float hpY = topY - 18f - hpH;

        font.setColor(Color.GOLD);

        font.draw(
            batch,
            "HP",
            startX + 4f,
            topY
        );

        int currentHpInt = Math.max(
            0,
            (int) Math.ceil(player.getHp())
        );

        int maxHpInt = (int) Math.ceil(
            player.getMaxHp()
        );

        String hpText =
            currentHpInt + "/" + maxHpInt;

        layout.setText(font, hpText);

        font.setColor(Color.WHITE);

        font.draw(
            batch,
            hpText,
            startX + hpW - layout.width - 4f,
            topY
        );

        ui.drawHealthBar(
            batch,
            startX,
            hpY,
            hpW,
            hpH,
            player.getHp(),
            player.getMaxHp()
        );

        // ==========================================
        // WEAPON
        // ==========================================

        boolean isLinear =
            player.getCurrentWeapon() ==
                Player.WeaponType.LINEAR;

        float badgeX = startX + hpW + 16f;
        float badgeW = 136f;
        float badgeH = 28f;
        float badgeY = hpY - 2f;

        if (ui.keyTab != null) {

            batch.draw(
                ui.keyTab,
                badgeX + 4f,
                topY - 13f,
                16f,
                16f
            );
        }

        font.setColor(Color.LIGHT_GRAY);

        font.draw(
            batch,
            "SWITCH",
            badgeX + 24f,
            topY
        );

        NinePatch badgePatch = isLinear
            ? ui.btnNormalPatch
            : ui.btnHoverPatch;

        if (badgePatch != null) {

            badgePatch.draw(
                batch,
                badgeX,
                badgeY,
                badgeW,
                badgeH
            );
        }

        String weaponText = isLinear
            ? "LINEAR"
            : "SPREAD";

        layout.setText(font, weaponText);

        font.setColor(
            isLinear ? Color.GOLD : Color.ORANGE
        );

        font.draw(
            batch,
            weaponText,
            badgeX + (badgeW - layout.width) / 2f,
            badgeY + (badgeH + layout.height) / 2f - 1f
        );

        // ==========================================
        // TIMER
        // ==========================================

        float timerX = badgeX + badgeW + 24f;

        font.setColor(Color.LIGHT_GRAY);

        font.draw(
            batch,
            "TIME",
            timerX,
            topY
        );

        String timeText = String.format(
            Locale.US,
            "%.1fs",
            playerStats.getElapsedTime()
        );

        layout.setText(font, timeText);

        font.setColor(Color.WHITE);

        font.draw(
            batch,
            timeText,
            timerX,
            badgeY + (badgeH + layout.height) / 2f - 1f
        );

        // ==========================================
        // STAGE INDICATOR
        // ==========================================

        String stageText =
            stage == 3
                ? (startPhase2
                ? "DRACULA PHASE 2"
                : "DRACULA PHASE 1")
                : "STAGE " + stage;

        font.setColor(Color.GOLD);

        layout.setText(font, stageText);

        font.draw(
            batch,
            stageText,
            WorldConfig.WORLD_WIDTH - layout.width - 20f,
            WorldConfig.WORLD_HEIGHT - 20f
        );
    }

    // ==========================================
    // DISPOSE
    // ==========================================

    @Override
    public void dispose() {
        if (stage == 1 || stage == 2) {
            AudioManager.getInstance().stopBgm();
        }
        clearProjectiles();
    }
}

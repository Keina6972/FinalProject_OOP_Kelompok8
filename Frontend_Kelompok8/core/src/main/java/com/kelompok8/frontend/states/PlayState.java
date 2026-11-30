package com.kelompok8.frontend.states;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import com.kelompok8.frontend.Assets.GameAssetManager;
import com.kelompok8.frontend.cards.PlayerStats;

import com.kelompok8.frontend.entities.Bullet;
import com.kelompok8.frontend.entities.Player;

import com.kelompok8.frontend.entities.enemies.Boss;
import com.kelompok8.frontend.entities.enemies.Enemy;
import com.kelompok8.frontend.entities.enemies.MiniBossA;
import com.kelompok8.frontend.entities.enemies.MiniBossB;

import com.kelompok8.frontend.entities.enemies.projectiles.ProjectileManager;

import com.kelompok8.frontend.ui.UIAssets;

import com.kelompok8.frontend.utils.CollisionDetector;
import com.kelompok8.frontend.utils.WorldConfig;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;


public class PlayState extends GameState {

    private static final float BOSS_CONTACT_DAMAGE = 10f;

    // Player stats
    private final PlayerStats playerStats;

    private final Player player;

    private final List<Bullet> bullets;

    private final List<Enemy> enemies;

    private final Boss boss;

    private final ProjectileManager projectiles;

    private final GlyphLayout layout;

    private boolean scoreSubmitted = false;


    // ==================================================
    // CONSTRUCTOR
    // ==================================================

    public PlayState(GameStateManager gsm) {
        this(gsm, createInitialStats(gsm));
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

        super(gsm);

        this.playerStats = playerStats;

        this.player = new Player(
            100,
            WorldConfig.GROUND_Y,
            playerStats
        );

        this.bullets = new ArrayList<>();

        this.enemies = new ArrayList<>();

        this.projectiles = new ProjectileManager();

        this.layout = new GlyphLayout();


        this.boss = new Boss(
            "Boss",
            WorldConfig.WORLD_WIDTH - 150,
            WorldConfig.GROUND_Y,
            player
        );

        // Boss utama sementara dinonaktifkan.
        this.boss.setActive(false);


        this.enemies.add(boss);


        // MiniBoss A - Boss 1 Phase 2.
        this.enemies.add(
            new MiniBossA(
                "Miniboss A",
                WorldConfig.WORLD_WIDTH - 200,
                WorldConfig.GROUND_Y,
                player,
                projectiles
            )
        );


        // MiniBoss B - dipertahankan dari perubahan GitHub.
        this.enemies.add(
            new MiniBossB(
                "Miniboss B",
                WorldConfig.WORLD_WIDTH - 200,
                WorldConfig.GROUND_Y,
                player
            )
        );
    }


    // ==================================================
    // UPDATE
    // ==================================================

    @Override
    public void update(float dt) {

        // Cek player mati.
        if (player.isDead()) {

            submitScoreOnGameOver();

            gsm.setState(new GameOverState(gsm));

            return;
        }


        // Timer permainan.
        if (player.getHp() > 0f) {
            playerStats.addElapsedTime(dt);
        }


        player.update();


        // Player shooting.
        player.shoot(bullets);


        // ==================================================
        // UPDATE PELURU PLAYER
        // ==================================================

        Iterator<Bullet> it = bullets.iterator();

        while (it.hasNext()) {

            Bullet bullet = it.next();

            bullet.update();

            if (bullet.isActive()) {

                for (Enemy enemy : enemies) {

                    // Enemy yang tidak aktif atau sudah kalah
                    // tidak menerima damage lagi.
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
                it.remove();
            }
        }


        // ==================================================
        // UPDATE ENEMY
        // ==================================================

        boolean allEnemiesDefeated = true;

        for (Enemy enemy : enemies) {

            if (!enemy.isActive()) {
                continue;
            }

            // Enemy tetap di-update selama animasi death berlangsung.
            enemy.update();

            if (enemy.isActive()) {

                // Masih ada enemy aktif.
                allEnemiesDefeated = false;


                // Contact damage.
                // Enemy yang sudah kalah tidak memberikan damage.
                if (
                    enemy.isAlive() &&
                    enemy.dealsContactDamage() &&
                    CollisionDetector.checkCollision(player, enemy)
                ) {

                    player.takeDamage(BOSS_CONTACT_DAMAGE);
                }
            }
        }


        // ==================================================
        // UPDATE PROJECTILE MUSUH
        // ==================================================

        projectiles.update(player);


        // ==================================================
        // CEK SEMUA ENEMY KALAH
        // ==================================================

        if (allEnemiesDefeated) {

            gsm.setState(
                new CardSelectState(gsm, playerStats)
            );
        }
    }


    // ==================================================
    // SUBMIT SCORE
    // ==================================================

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


    // ==================================================
    // RENDER
    // ==================================================

    @Override
    public void render(
        SpriteBatch batch,
        ShapeRenderer shape
    ) {

        UIAssets ui = GameAssetManager.getInstance().getUIAssets();


        // ==================================================
        // 1. BACKGROUND DAN GROUND
        // ==================================================

        shape.begin(ShapeRenderer.ShapeType.Filled);

        shape.setColor(Color.GRAY);

        shape.rect(
            0,
            0,
            WorldConfig.WORLD_WIDTH,
            WorldConfig.GROUND_Y
        );

        shape.end();


        // ==================================================
        // 2. BOSS, PILLAR, PROJECTILE, PLAYER BULLET, PLAYER
        // ==================================================

        batch.begin();


        // Boss dan enemy.
        for (Enemy enemy : enemies) {

            if (enemy.isActive()) {
                enemy.render(batch);
            }
        }


        // Projectile milik boss.
        projectiles.render(batch);


        // Peluru Player.
        for (Bullet bullet : bullets) {
            bullet.render(batch);
        }


        // Player digambar paling akhir.
        player.render(batch);

        batch.end();


        // ==================================================
        // 3. SHAPERENDERER
        // ==================================================

        shape.begin(ShapeRenderer.ShapeType.Filled);


        // Fallback peluru jika sprite belum tersedia.
        for (Bullet bullet : bullets) {
            bullet.render(shape);
        }


        // HP bar dan efek enemy.
        for (Enemy enemy : enemies) {

            if (!enemy.isActive()) {
                continue;
            }

            enemy.render(shape);
        }


        // ==================================================
        // 4. FALLBACK HP BAR
        // ==================================================

        if (ui.hpFramePatch == null) {

            float hpRatio = Math.max(
                0,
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


        // ==================================================
        // 5. BOSS PHASE INDICATOR
        // ==================================================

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

        shape.end();


        // ==================================================
        // 6. HUD
        // ==================================================

        batch.begin();

        drawHud(batch, ui);

        batch.end();
    }


    // ==================================================
    // HUD
    // ==================================================

    private void drawHud(
        SpriteBatch batch,
        UIAssets ui
    ) {

        // Font melalui centralized Asset Manager.
        BitmapFont font = GameAssetManager.getInstance()
            .getFontManager()
            .smallFont;


        float startX = 18f;

        float topY = WorldConfig.WORLD_HEIGHT - 14f;


        // ==================================================
        // 1. KOLOM HP BAR PLAYER
        // ==================================================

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


        String hpText = currentHpInt + "/" + maxHpInt;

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


        // ==================================================
        // 2. KOLOM SENJATA AKTIF + IKON TAB
        // ==================================================

        boolean isLinear =
            player.getCurrentWeapon() == Player.WeaponType.LINEAR;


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


        // ==================================================
        // 3. TIMER RUN
        // ==================================================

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
    }


    // ==================================================
    // DISPOSE
    // ==================================================

    @Override
    public void dispose() {

        projectiles.clear();
    }
}
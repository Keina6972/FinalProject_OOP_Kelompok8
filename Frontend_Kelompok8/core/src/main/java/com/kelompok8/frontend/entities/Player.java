package com.kelompok8.frontend.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.kelompok8.frontend.audio.AudioManager;
import com.kelompok8.frontend.audio.SoundType;
import com.kelompok8.frontend.cards.PlayerStats;
import com.kelompok8.frontend.commands.PlayerInputHandler;
import com.kelompok8.frontend.ui.PlayerAssets;
import com.kelompok8.frontend.utils.WorldConfig;

import java.util.List;

public class Player extends Entity {
    public enum WeaponType {
        LINEAR,
        SPREAD
    }

    // =========================================================
    // MOVEMENT
    // =========================================================

    private static final float GRAVITY = -1200.0f;
    private static final float JUMP_VELOCITY = 550.0f;
    private static final float GROUND_Y = WorldConfig.GROUND_Y;
    private static final float BASE_MOVE_SPEED = 300.0f;

    // Memberi toleransi kecil agar jump terasa responsif.
    private static final float JUMP_BUFFER_DURATION = 0.12f;
    private static final float COYOTE_TIME_DURATION = 0.10f;

    // Membatasi delta time untuk mencegah lonjakan gerak setelah frame drop.
    private static final float MAX_FRAME_DELTA = 0.05f;

    private float velY = 0f;
    private float prevY = 0f;
    private boolean isGrounded;
    private float jumpBufferTimer = 0f;
    private float coyoteTimer = 0f;

    // Nilai input horizontal dikumpulkan oleh command setiap frame.
    private float movementInput = 0f;
    private boolean jumpRequested = false;
    private boolean dashRequested = false;
    private boolean shootRequested = false;
    private float requestedAimX = 0f;
    private float requestedAimY = 0f;

    private final PlayerInputHandler inputHandler = new PlayerInputHandler();

    // =========================================================
    // HP / INVULNERABILITY
    // =========================================================

    private float hp;
    private final float maxHp;
    private float invulnTimer = 0f;
    private static final float INVULN_DURATION = 1.0f;

    // =========================================================
    // DASH
    // =========================================================

    private static final float DASH_SPEED = 700.0f;
    private static final float DASH_DURATION = 0.16f;
    private static final float DASH_COOLDOWN = 0.6f;

    private boolean isDashing = false;
    private float dashTimer = 0f;
    private float dashAnimationTimer = 0f;
    private float dashCooldownTimer = 0f;
    private int dashDir = 1;
    private boolean canAirDash = true;

    // =========================================================
    // FACING / ANIMATION
    // =========================================================

    private boolean facingRight = true;
    private boolean isMovingHorizontally = false;

    // stateTimer khusus animasi locomotion (idle, walk, jump, fall).
    private float stateTimer = 0f;

    // Timer shooting terpisah agar tidak mereset animasi locomotion.
    private static final float SHOOT_ANIMATION_DURATION = 0.32f;
    private float shootAnimationTimer = 0f;
    private boolean shootAnimationActive = false;

    private float hurtAnimTimer = 0f;
    private boolean isDying = false;
    private float deathTimer = 0f;
    private boolean dead = false;

    // =========================================================
    // WEAPON
    // =========================================================

    private static final float LINEAR_COOLDOWN = 0.15f;
    private static final float LINEAR_DAMAGE = 10f;

    private static final float SPREAD_COOLDOWN = 0.22f;
    private static final float SPREAD_DAMAGE = 6f;
    private static final float SPREAD_RANGE = 260f;
    private static final float SPREAD_ANGLE = 15f;

    private final PlayerStats stats;
    private WeaponType currentWeapon = WeaponType.LINEAR;
    private float shootTimer = 0f;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public Player(float x, float y) {
        this(x, y, new PlayerStats());
    }

    public Player(float x, float y, PlayerStats stats) {
        super(x, y, 32, 48, BASE_MOVE_SPEED);

        this.stats = stats;
        this.maxHp = stats.getMaxHp();
        this.hp = stats.getCurrentHp();
        this.prevY = y;

        // Player dibuat tepat di atas ground pada PlayState.
        this.isGrounded = y <= GROUND_Y;
        this.coyoteTimer = isGrounded ? COYOTE_TIME_DURATION : 0f;

        syncStats();
    }

    public void syncStats() {
        this.speed = BASE_MOVE_SPEED * stats.getMoveSpeedMultiplier();
    }

    // =========================================================
    // COMMAND RECEIVER METHODS
    // =========================================================
    // Method-method ini dipanggil oleh command. Input keyboard tidak
    // dibaca langsung di sini sehingga Player fokus pada gameplay.

    public void beginInputFrame() {
        movementInput = 0f;
        jumpRequested = false;
        dashRequested = false;
        shootRequested = false;
    }

    public void addMovementInput(float direction) {
        movementInput = MathUtils.clamp(
            movementInput + direction,
            -1f,
            1f
        );
    }

    public void requestJump() {
        jumpRequested = true;
    }

    public void requestDash() {
        dashRequested = true;
    }

    public void requestShoot(float aimX, float aimY) {
        shootRequested = true;
        requestedAimX = aimX;
        requestedAimY = aimY;
    }

    public void switchWeapon() {
        currentWeapon = (currentWeapon == WeaponType.LINEAR)
            ? WeaponType.SPREAD
            : WeaponType.LINEAR;

        AudioManager.getInstance().play(SoundType.PLAYER_WEAPON_SWITCH);
    }

    public boolean isGrounded() {
        return isGrounded;
    }

    // =========================================================
    // DAMAGE / STATUS
    // =========================================================

    public void takeDamage(float damage) {
        if (isInvulnerable() || !active || isDying) return;

        hp -= damage;
        invulnTimer = INVULN_DURATION;
        hurtAnimTimer = 0.42f;
        stats.setCurrentHp(hp);

        System.out.println("Player HP: " + hp);

        if (hp <= 0f) {
            hp = 0f;
            active = false;
            isDying = true;
            deathTimer = 0f;
            AudioManager.getInstance().play(SoundType.PLAYER_DEATH);
        } else {
            AudioManager.getInstance().play(SoundType.PLAYER_HURT);
        }
    }

    public float getHp() {
        return hp;
    }

    public float getMaxHp() {
        return maxHp;
    }

    public boolean isInvulnerable() {
        return invulnTimer > 0f || isDashing;
    }

    public boolean isDashing() {
        return isDashing;
    }

    public boolean isDead() {
        return dead;
    }

    public WeaponType getCurrentWeapon() {
        return currentWeapon;
    }

    // =========================================================
    // UPDATE
    // =========================================================

    @Override
    public void update() {
        update(null);
    }

    public void update(List<Platform> platforms) {
        float dt = Math.min(Gdx.graphics.getDeltaTime(), MAX_FRAME_DELTA);
        stateTimer += dt;

        // Animasi death tetap berjalan sampai selesai.
        if (isDying) {
            deathTimer += dt;

            Animation<TextureRegion> deathAnim =
                PlayerAssets.getInstance().deathAnim;

            if (deathAnim == null || deathAnim.isAnimationFinished(deathTimer)) {
                dead = true;
            }
            return;
        }

        if (!active) return;

        updateTimers(dt);

        // Invoker membaca input lalu mengeksekusi command yang sesuai.
        inputHandler.handleInput(this);

        if (jumpRequested) {
            jumpBufferTimer = JUMP_BUFFER_DURATION;
        }

        if (isGrounded) {
            coyoteTimer = COYOTE_TIME_DURATION;
        } else {
            coyoteTimer = Math.max(0f, coyoteTimer - dt);
        }

        // Dash diproses sebelum locomotion agar dash punya prioritas gerak.
        if (dashRequested) {
            tryStartDash();
        }

        // Jump buffer dapat memicu lompatan selama masih grounded atau
        // masih berada dalam jendela coyote time.
        if (!isDashing && jumpBufferTimer > 0f && coyoteTimer > 0f) {
            startJump();
        } else if (jumpBufferTimer > 0f) {
            jumpBufferTimer = Math.max(0f, jumpBufferTimer - dt);
        }

        if (isDashing) {
            updateDash(dt);
        } else {
            updateHorizontalMovement(dt);
            updateVerticalMovement(dt, platforms);
        }

        // Pembatas layar.
        x = MathUtils.clamp(
            x,
            0f,
            WorldConfig.WORLD_WIDTH - width
        );
    }

    private void updateTimers(float dt) {
        if (invulnTimer > 0f) {
            invulnTimer = Math.max(0f, invulnTimer - dt);
        }

        if (hurtAnimTimer > 0f) {
            hurtAnimTimer = Math.max(0f, hurtAnimTimer - dt);
        }

        if (dashCooldownTimer > 0f) {
            dashCooldownTimer = Math.max(0f, dashCooldownTimer - dt);
        }

        if (shootTimer > 0f) {
            shootTimer = Math.max(0f, shootTimer - dt);
        }

        if (shootAnimationActive) {
            shootAnimationTimer += dt;

            if (shootAnimationTimer >= SHOOT_ANIMATION_DURATION) {
                shootAnimationActive = false;
                shootAnimationTimer = 0f;
            }
        }
    }

    private void updateHorizontalMovement(float dt) {
        isMovingHorizontally = Math.abs(movementInput) > 0.01f;

        if (!isMovingHorizontally) return;

        if (movementInput < 0f) {
            facingRight = false;
        } else if (movementInput > 0f) {
            facingRight = true;
        }

        // Input langsung mengubah kecepatan horizontal: tidak ada akselerasi
        // tambahan sehingga kontrol tetap responsif seperti run-and-gun.
        x += movementInput * speed * dt;
    }

    private void updateVerticalMovement(float dt, List<Platform> platforms) {
        boolean wasGrounded = isGrounded;
        prevY = y;

        velY += GRAVITY * dt;
        y += velY * dt;

        isGrounded = false;

        if (y <= GROUND_Y) {
            y = GROUND_Y;
            velY = 0f;
            isGrounded = true;
        } else if (platforms != null && velY <= 0f) { //oneway platform
            for (Platform platform : platforms) {
                float platformTop = platform.getTop();

                boolean overlapX = (x + width > platform.getX())
                    && (x < platform.getX() + platform.getWidth());

                boolean crossedTop = (prevY >= platformTop - 4f)
                    && (y <= platformTop);

                if (overlapX && crossedTop) {
                    y = platformTop;
                    velY = 0f;
                    isGrounded = true;
                    break;
                }
            }
        }

        if (isGrounded) {
            canAirDash = true;
            if (!wasGrounded) {
                stateTimer = 0f;
            }
        }
    }

    private void startJump() {
        velY = JUMP_VELOCITY;
        isGrounded = false;
        coyoteTimer = 0f;
        jumpBufferTimer = 0f;
        stateTimer = 0f;

        AudioManager.getInstance().play(SoundType.PLAYER_JUMP);
    }

    // =========================================================
    // DASH
    // =========================================================

    private void tryStartDash() {
        if (isDashing || dashCooldownTimer > 0f) return;
        if (!isGrounded && !canAirDash) return;

        startDash();
    }

    private void startDash() {
        // Dash mengikuti arah input horizontal saat tombol dash ditekan.
        if (movementInput < -0.01f) {
            dashDir = -1;
            facingRight = false;
        } else if (movementInput > 0.01f) {
            dashDir = 1;
            facingRight = true;
        } else {
            dashDir = facingRight ? 1 : -1;
        }

        isDashing = true;
        dashTimer = DASH_DURATION;
        dashAnimationTimer = 0f;
        dashCooldownTimer = DASH_COOLDOWN;

        // Dash udara menggunakan satu jatah air dash.
        if (!isGrounded) {
            canAirDash = false;
        }

        // Mencegah jump yang ditekan bersamaan dengan dash tertunda
        // dan terpicu secara tidak sengaja setelah dash selesai.
        jumpBufferTimer = 0f;
        velY = 0f;
        isMovingHorizontally = false;

        AudioManager.getInstance().play(SoundType.PLAYER_DASH);
    }

    private void updateDash(float dt) {
        x += dashDir * DASH_SPEED * dt;
        dashAnimationTimer += dt;
        dashTimer -= dt;

        if (dashTimer <= 0f) {
            isDashing = false;
            dashTimer = 0f;
            stateTimer = 0f;
        }
    }

    // =========================================================
    // SHOOTING
    // =========================================================

    public void shoot(List<Bullet> bullets) {
        // Tidak ada lagi pengecekan isDashing di sini. Shooting dapat
        // berlangsung bersamaan dengan dash dan jump.
        if (!active || isDying || !shootRequested || shootTimer > 0f) {
            return;
        }

        Vector2 direction = new Vector2(requestedAimX, requestedAimY);

        if (direction.isZero(0.001f)) {
            direction.set(facingRight ? 1f : -1f, 0f);
        }

        direction.nor();

        // Arah bidik kiri/kanan juga mengubah arah hadap player.
        if (Math.abs(direction.x) > 0.15f) {
            facingRight = direction.x > 0f;
        }

        // Mulai animasi shooting hanya jika animasi sebelumnya sudah selesai.
        // Rapid fire tidak terus-menerus mereset frame animasi ke frame pertama.
        if (!shootAnimationActive) {
            shootAnimationActive = true;
            shootAnimationTimer = 0f;
        }

        float muzzleOffsetX = Math.abs(direction.x) < 0.15f
            ? 0f
            : (direction.x > 0f ? 36f : -36f);

        float muzzleOffsetY =
            (Math.abs(direction.x) < 0.15f && direction.y > 0f)
                ? 56f
                : 42f;

        float bulletStartX = x + width / 2f + muzzleOffsetX - 4f;
        float bulletStartY = y + muzzleOffsetY - 4f;

        float damageMultiplier = stats.getDamageMultiplier();
        float attackSpeedMultiplier = stats.getAttackSpeedMultiplier();

        if (currentWeapon == WeaponType.LINEAR) {
            shootTimer = LINEAR_COOLDOWN / attackSpeedMultiplier;

            bullets.add(
                new Bullet(
                    bulletStartX,
                    bulletStartY,
                    direction.x,
                    direction.y,
                    LINEAR_DAMAGE * damageMultiplier,
                    Color.YELLOW,
                    -1f
                )
            );

            AudioManager.getInstance().play(SoundType.PLAYER_SHOOT_LINEAR);
        } else {
            shootTimer = SPREAD_COOLDOWN / attackSpeedMultiplier;

            float baseAngle = direction.angleDeg();
            float[] angleOffsets = {-SPREAD_ANGLE, 0f, SPREAD_ANGLE};

            for (float offset : angleOffsets) {
                float angle = baseAngle + offset;
                float spreadX = MathUtils.cosDeg(angle);
                float spreadY = MathUtils.sinDeg(angle);

                bullets.add(
                    new Bullet(
                        bulletStartX,
                        bulletStartY,
                        spreadX,
                        spreadY,
                        SPREAD_DAMAGE * damageMultiplier,
                        Color.RED,
                        SPREAD_RANGE
                    )
                );
            }

            AudioManager.getInstance().play(SoundType.PLAYER_SHOOT_SPREAD);
        }

        shootRequested = false;
    }

    // =========================================================
    // ANIMATION SELECTION
    // =========================================================

    private TextureRegion getCurrentFrame(PlayerAssets assets) {
        if (isDying && assets.deathAnim != null) {
            return assets.deathAnim.getKeyFrame(deathTimer, false);
        }

        if (hurtAnimTimer > 0f && assets.hurtAnim != null) {
            float elapsed = 0.42f - hurtAnimTimer;
            return assets.hurtAnim.getKeyFrame(elapsed, false);
        }

        // Dash punya prioritas visual tertinggi setelah hurt/death.
        // Projectile masih dapat ditembakkan selama animasi dash berjalan.
        if (isDashing && assets.dashAnim != null) {
            return assets.dashAnim.getKeyFrame(dashAnimationTimer, true);
        }

        // Locomotion airborne diprioritaskan atas pose shooting.
        // Shooting tetap berjalan dan projectile tetap dibuat di Player.shoot(),
        // tetapi sprite menampilkan jump/fall agar lompatan terlihat jelas.
        if (!isGrounded) {
            if (velY > 0f && assets.jumpAirAnim != null) {
                return assets.jumpAirAnim.getKeyFrame(stateTimer, true);
            }

            if (assets.fallAirAnim != null) {
                return assets.fallAirAnim.getKeyFrame(stateTimer, false);
            }
        }

        if (shootAnimationActive && assets.shootAnim != null) {
            return assets.shootAnim.getKeyFrame(shootAnimationTimer, false);
        }

        if (isMovingHorizontally && assets.walkAnim != null) {
            return assets.walkAnim.getKeyFrame(stateTimer, true);
        }

        return assets.idleAnim.getKeyFrame(stateTimer, true);
    }

    // =========================================================
    // RENDER
    // =========================================================

    public void render(SpriteBatch batch) {
        if (!active && !isDying) return;

        PlayerAssets assets = PlayerAssets.getInstance();
        if (!assets.isLoaded()) return;

        if (!isDying && invulnTimer > 0f && !isDashing
            && ((int) (invulnTimer * 12)) % 2 == 0) {
            return;
        }

        TextureRegion frame = getCurrentFrame(assets);
        if (frame == null) return;

        float aspect = (float) frame.getRegionWidth()
            / (float) frame.getRegionHeight();

        float drawH = 82f;
        float actualDrawW = drawH * aspect;
        float baseBodyW = drawH * 0.85f;

        float drawY = y - 2f;
        float drawX;
        float drawW;

        if (facingRight) {
            drawX = x + (width - baseBodyW) / 2f;
            drawW = actualDrawW;
        } else {
            drawX = x + (width + baseBodyW) / 2f;
            drawW = -actualDrawW;
        }

        if (isDashing) {
            batch.setColor(0.4f, 0.85f, 1f, 0.45f);
            batch.draw(
                frame,
                drawX - dashDir * 16f,
                drawY,
                drawW,
                drawH
            );
            batch.setColor(Color.WHITE);
        }

        batch.draw(frame, drawX, drawY, drawW, drawH);
    }

    @Override
    public void render(ShapeRenderer shape) {
        // Fallback kotak hanya muncul jika file sprite player belum ditemukan.
        if (PlayerAssets.getInstance().isLoaded()) return;
        if (!active) return;

        if (invulnTimer > 0f && !isDashing
            && ((int) (invulnTimer * 10)) % 2 == 0) {
            return;
        }

        if (isDashing) {
            shape.setColor(0f, 0.55f, 0.75f, 1f);
            shape.rect(x - dashDir * 12f, y, width, height);
            shape.setColor(Color.SKY);
        } else {
            shape.setColor(Color.CYAN);
        }

        shape.rect(x, y, width, height);

        shape.setColor(Color.WHITE);
        float eyeX = facingRight ? (x + width - 8) : x + 2;
        shape.rect(eyeX, y + height - 12, 6, 6);
    }
}

package com.kelompok8.frontend.entities.enemies.finalboss;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

import com.kelompok8.frontend.entities.Player;
import com.kelompok8.frontend.entities.enemies.Enemy;
import com.kelompok8.frontend.utils.WorldConfig;

public class FinalBoss extends Enemy {

    // ==================================================
    // CONFIGURATION
    // ==================================================

    private static final float PHASE1_HP = 1500f;
    private static final float PHASE2_HP = 1500f;

    private static final float BOSS_WIDTH = 150f;
    private static final float BOSS_HEIGHT = 180f;

    private static final float MOVE_SPEED = 110f;
    private static final float HOVER_DISTANCE = 18f;

    private static final float DASH_SPEED = 650f;
    private static final float DASH_DURATION = 0.28f;
    private static final int DASH_TOTAL = 2;

    private static final float DASH_DAMAGE = 45f;
    private static final float WING_DAMAGE = 35f;
    private static final float SLASH_DAMAGE = 65f;

    private static final float SHOOT_COOLDOWN = 4f;
    private static final float DASH_COOLDOWN = 5f;
    private static final float WING_COOLDOWN = 3f;

    private static final float SLASH_COOLDOWN = 3f;
    private static final float ROAR_COOLDOWN = 7f;
    private static final float METEOR_COOLDOWN = 8f;
    private static final float ULTIMATE_COOLDOWN = 12f;

    private static final float DIVE_COOLDOWN = 6f;
    private static final float CHARGE_COOLDOWN = 9f;

    private static final float DIVE_SPEED = 520f;
    private static final float TAKE_OFF_SPEED = 420f;

    private static final float MIN_HOVER_Y =
        WorldConfig.GROUND_Y + 200f;

    private static final float MAX_HOVER_Y =
        WorldConfig.WORLD_HEIGHT - BOSS_HEIGHT - 40f;

    // ==================================================
    // STATES
    // ==================================================

    private enum State {

        // PHASE 1
        IDLE,
        MOVE,
        DASH,
        SHOOT,
        WING_ATTACK,

        // PHASE 2
        AWAKENING,
        DIVE,
        TAKE_OFF,
        CHARGE_ENERGY,
        SLASH_ATTACK,
        ROAR,
        METEOR,
        ULTIMATE,

        // COMMON
        DEATH
    }

    // ==================================================
    // REFERENCES
    // ==================================================

    private final Player target;
    private final FinalBossAssets assets;
    private final FinalBossProjectileManager projectileManager;

    private final Rectangle wingHitbox = new Rectangle();
    private final Rectangle attackHitbox = new Rectangle();

    // ==================================================
    // STATE VARIABLES
    // ==================================================

    private State currentState = State.IDLE;

    private final boolean phase2;

    private float stateTimer;
    private float hoverTime;
    private float baseY;

    // Cooldowns
    private float shootCooldown;
    private float dashCooldown;
    private float wingCooldown;

    private float slashCooldown;
    private float roarCooldown;
    private float meteorCooldown;
    private float ultimateCooldown;

    private float diveCooldown;
    private float chargeCooldown;

    // Movement
    private float dashDirection;
    private float diveTargetX;
    private float diveTargetY;

    private int dashCount;

    private boolean facingRight;

    // Attack flags
    private boolean dashHitPlayer;
    private boolean wingHitPlayer;
    private boolean attackHitPlayer;

    private boolean shotSpawned;
    private boolean meteorSpawned;
    private boolean ultimateSpawned;
    private boolean shockwaveSpawned;
    private boolean energySpawned;

    private boolean deathFinished;

    // ==================================================
    // CONSTRUCTOR
    // ==================================================

    public FinalBoss(
        float x,
        float y,
        Player target,
        FinalBossAssets assets
    ) {
        this(x, y, target, assets, false);
    }

    public FinalBoss(
        float x,
        float y,
        Player target,
        FinalBossAssets assets,
        boolean startPhase2
    ) {

        super(
            "Dracula",
            x,
            y,
            BOSS_WIDTH,
            BOSS_HEIGHT,
            startPhase2 ? PHASE2_HP : PHASE1_HP,
            startPhase2 ? Color.ORANGE : Color.PURPLE
        );

        if (target == null || assets == null) {
            throw new IllegalArgumentException(
                "Player dan FinalBossAssets tidak boleh null."
            );
        }

        this.target = target;
        this.assets = assets;
        this.phase2 = startPhase2;

        // Phase 1 selalu berpijak pada permukaan arena.
        // Phase 2 juga mulai dari tanah, lalu terbang melalui animasi Awakening.
        this.y = WorldConfig.GROUND_Y;
        this.baseY = Math.min(
            MAX_HOVER_Y,
            MIN_HOVER_Y + 80f
        );

        this.projectileManager =
            new FinalBossProjectileManager(assets);

        this.facingRight =
            target.getX() > x;

        initializeCooldowns();

        if (phase2) {

            currentState = State.AWAKENING;

            stateTimer = 0f;

            System.out.println(
                "[DRACULA] PHASE 2 AWAKENING"
            );

        } else {

            currentState = State.IDLE;
        }
    }

    // ==================================================
    // INITIALIZE COOLDOWNS
    // ==================================================

    private void initializeCooldowns() {

        shootCooldown = 2f;
        dashCooldown = 3f;
        wingCooldown = 1f;

        slashCooldown = 2f;
        roarCooldown = 5f;
        meteorCooldown = 7f;
        ultimateCooldown = 10f;

        diveCooldown = 3f;
        chargeCooldown = 5f;
    }

    // ==================================================
    // UPDATE
    // ==================================================

    @Override
    protected void updateBehavior() {

        float dt = Math.min(
            Gdx.graphics.getDeltaTime(),
            0.05f
        );

        stateTimer += dt;

        // Death harus tetap berjalan sampai animasi selesai.
        if (currentState == State.DEATH) {
            updateDeath();
            return;
        }

        // Update cooldown.
        updateCooldowns(dt);

        // Update projectile satu kali setiap frame.
        projectileManager.update(target);

        // Update arah hadap.
        if (
            currentState != State.DASH &&
                currentState != State.DIVE &&
                currentState != State.TAKE_OFF &&
                currentState != State.WING_ATTACK &&
                currentState != State.SLASH_ATTACK
        ) {
            updateFacingDirection();
        }

        // Phase 1 tidak pernah hover/terbang.
        if (!phase2) {
            y = WorldConfig.GROUND_Y;
        } else if (
            currentState == State.IDLE ||
                currentState == State.MOVE
        ) {
            hoverTime += dt;
            updateHover(dt);
        }

        // Jalankan AI sesuai fase.
        if (phase2) {
            updatePhase2(dt);
        } else {
            updatePhase1(dt);
            y = WorldConfig.GROUND_Y;
        }
    }

    // ==================================================
    // COOLDOWNS
    // ==================================================

    private void updateCooldowns(float dt) {

        shootCooldown =
            Math.max(0f, shootCooldown - dt);

        dashCooldown =
            Math.max(0f, dashCooldown - dt);

        wingCooldown =
            Math.max(0f, wingCooldown - dt);

        slashCooldown =
            Math.max(0f, slashCooldown - dt);

        roarCooldown =
            Math.max(0f, roarCooldown - dt);

        meteorCooldown =
            Math.max(0f, meteorCooldown - dt);

        ultimateCooldown =
            Math.max(0f, ultimateCooldown - dt);

        diveCooldown =
            Math.max(0f, diveCooldown - dt);

        chargeCooldown =
            Math.max(0f, chargeCooldown - dt);
    }

    // ==================================================
    // FACING
    // ==================================================

    private void updateFacingDirection() {

        float playerCenter =
            target.getX() + target.getWidth() / 2f;

        float bossCenter =
            x + width / 2f;

        facingRight = playerCenter > bossCenter;
    }

    // ==================================================
    // HOVER
    // ==================================================

    private void updateHover(float dt) {

        float hoverOffset =
            (float) Math.sin(hoverTime * 2f)
                * HOVER_DISTANCE;

        float targetY = baseY + hoverOffset;

        y +=
            (targetY - y) *
                Math.min(dt * 4f, 1f);

        y = Math.max(
            WorldConfig.GROUND_Y,
            Math.min(
                y,
                WorldConfig.WORLD_HEIGHT - height
            )
        );
    }

    // ==================================================
    // PHASE 1
    // ==================================================

    private void updatePhase1(float dt) {

        switch (currentState) {

            case IDLE:
                updateIdle();
                break;

            case MOVE:
                updateMovement(dt);
                break;

            case DASH:
                updateDash(dt);
                break;

            case SHOOT:
                updateShoot();
                break;

            case WING_ATTACK:
                updateWingAttack();
                break;

            default:
                break;
        }
    }

    // ==================================================
    // PHASE 1 - IDLE
    // ==================================================

    private void updateIdle() {

        float distance = Math.abs(
            target.getX() - x
        );

        if (distance > 300f) {
            changeState(State.MOVE);
            return;
        }

        if (dashCooldown <= 0f) {
            startDash();
            return;
        }

        if (shootCooldown <= 0f) {
            startShoot();
            return;
        }

        if (
            distance < 210f &&
                wingCooldown <= 0f
        ) {
            startWingAttack();
        }
    }

    // ==================================================
    // PHASE 1 - MOVEMENT
    // ==================================================

    private void updateMovement(float dt) {

        float playerCenter =
            target.getX() + target.getWidth() / 2f;

        float bossCenter =
            x + width / 2f;

        float direction =
            playerCenter > bossCenter ? 1f : -1f;

        x += direction * MOVE_SPEED * dt;

        clampPosition();

        float newDistance = Math.abs(
            playerCenter - (x + width / 2f)
        );

        if (newDistance < 260f) {
            changeState(State.IDLE);
        }
    }

    // ==================================================
    // PHASE 1 - DASH
    // ==================================================

    private void startDash() {

        dashCount = 0;

        dashHitPlayer = false;

        dashDirection =
            facingRight ? 1f : -1f;

        dashCooldown = DASH_COOLDOWN;

        changeState(State.DASH);
    }

    private void updateDash(float dt) {

        x += dashDirection * DASH_SPEED * dt;

        boolean reachedBoundary = false;

        float maxX =
            WorldConfig.WORLD_WIDTH - width;

        if (x <= 0f) {

            x = 0f;

            reachedBoundary = true;

        } else if (x >= maxX) {

            x = maxX;

            reachedBoundary = true;
        }

        if (
            !dashHitPlayer &&
                overlapsPlayer(x, y, width, height)
        ) {

            target.takeDamage(DASH_DAMAGE);

            dashHitPlayer = true;
        }

        if (
            reachedBoundary ||
                stateTimer >= DASH_DURATION
        ) {
            finishDashPass();
        }
    }

    private void finishDashPass() {

        dashCount++;

        if (dashCount < DASH_TOTAL) {

            dashDirection *= -1f;

            dashHitPlayer = false;

            stateTimer = 0f;

        } else {

            changeState(State.IDLE);
        }
    }

    // ==================================================
    // PHASE 1 - SHOOT
    // ==================================================

    private void startShoot() {

        shotSpawned = false;

        shootCooldown = SHOOT_COOLDOWN;

        changeState(State.SHOOT);
    }

    private void updateShoot() {

        if (
            !shotSpawned &&
                stateTimer >= 0.55f
        ) {

            projectileManager.fireSpread(
                x + width / 2f,
                y + height / 2f,
                target,
                5,
                35f
            );

            shotSpawned = true;
        }

        if (
            stateTimer >= assets.getDuration("SHOOT_V1")
        ) {
            changeState(State.IDLE);
        }
    }

    // ==================================================
    // PHASE 1 - WING ATTACK
    // ==================================================

    private void startWingAttack() {

        wingHitPlayer = false;

        wingCooldown = WING_COOLDOWN;

        changeState(State.WING_ATTACK);
    }

    private void updateWingAttack() {

        float hitboxWidth = 220f;
        float hitboxHeight = 150f;

        float hitboxX = facingRight
            ? x + width - 30f
            : x - hitboxWidth + 30f;

        float hitboxY = y + 10f;

        wingHitbox.set(
            hitboxX,
            hitboxY,
            hitboxWidth,
            hitboxHeight
        );

        float attackStart = 0.25f;
        float attackEnd = 0.75f;

        if (
            !wingHitPlayer &&
                stateTimer >= attackStart &&
                stateTimer <= attackEnd &&
                wingHitbox.overlaps(getPlayerBounds())
        ) {

            target.takeDamage(WING_DAMAGE);

            wingHitPlayer = true;
        }

        if (
            stateTimer >= assets.getDuration("WINGS_ATTACK_V1")
        ) {
            changeState(State.IDLE);
        }
    }

    // ==================================================
    // PHASE 2
    // ==================================================

    private void updatePhase2(float dt) {

        switch (currentState) {

            case AWAKENING:
                updateAwakening();
                break;

            case IDLE:
                updatePhase2Idle();
                break;

            case MOVE:
                updateMovement(dt);
                break;

            case DASH:
                updatePhase2Dash(dt);
                break;

            case DIVE:
                updateDive(dt);
                break;

            case TAKE_OFF:
                updateTakeOff(dt);
                break;

            case CHARGE_ENERGY:
                updateChargeEnergy();
                break;

            case SLASH_ATTACK:
                updateSlashAttack();
                break;

            case ROAR:
                updateRoar();
                break;

            case METEOR:
                updateMeteor();
                break;

            case ULTIMATE:
                updateUltimate();
                break;

            default:
                break;
        }
    }

    // ==================================================
    // PHASE 2 - AWAKENING
    // ==================================================

    private void updateAwakening() {
        // Naik perlahan dari permukaan platform selama animasi Awakening.
        float duration = Math.max(
            0.01f,
            assets.getDuration("AWAKENING_V2")
        );
        float progress = Math.min(1f, stateTimer / duration);
        float smoothProgress = progress * progress * (3f - 2f * progress);

        y = WorldConfig.GROUND_Y
            + (baseY - WorldConfig.GROUND_Y) * smoothProgress;

        if (progress >= 1f) {
            y = baseY;
            changeState(State.IDLE);
            System.out.println("[DRACULA] PHASE 2 ACTIVE - AIRBORNE");
        }
    }

    // ==================================================
    // PHASE 2 - IDLE
    // ==================================================

    private void updatePhase2Idle() {

        float distance = Math.abs(
            target.getX() - x
        );

        // Ultimate
        if (ultimateCooldown <= 0f) {

            startUltimate();

            return;
        }

        // Meteor
        if (
            meteorCooldown <= 0f &&
                distance > 250f
        ) {

            startMeteor();

            return;
        }

        // Roar
        if (roarCooldown <= 0f) {

            startRoar();

            return;
        }

        // Charge Energy
        if (chargeCooldown <= 0f) {

            startChargeEnergy();

            return;
        }

        // Slash
        if (
            distance < 260f &&
                slashCooldown <= 0f
        ) {

            startSlashAttack();

            return;
        }

        // Dive
        if (
            distance < 330f &&
                diveCooldown <= 0f
        ) {

            startDive();

            return;
        }

        // Dash
        if (dashCooldown <= 0f) {

            startPhase2Dash();

            return;
        }

        // Movement
        if (distance > 350f) {

            changeState(State.MOVE);
        }
    }

    // ==================================================
    // PHASE 2 - DASH
    // ==================================================

    private void startPhase2Dash() {

        dashCount = 0;

        dashHitPlayer = false;

        dashDirection =
            facingRight ? 1f : -1f;

        dashCooldown = DASH_COOLDOWN;

        changeState(State.DASH);
    }

    private void updatePhase2Dash(float dt) {

        x += dashDirection * DASH_SPEED * 1.3f * dt;

        clampPosition();

        if (
            !dashHitPlayer &&
                overlapsPlayer(x, y, width, height)
        ) {

            target.takeDamage(DASH_DAMAGE * 1.5f);

            dashHitPlayer = true;
        }

        if (
            stateTimer >= assets.getDuration("DASH_V2")
        ) {

            changeState(State.IDLE);
        }
    }

    // ==================================================
    // PHASE 2 - DIVE
    // ==================================================

    private void startDive() {

        diveTargetX =
            target.getX() +
                target.getWidth() / 2f -
                width / 2f;

        diveTargetY =
            target.getY() + target.getHeight() -
                height * 0.35f;

        attackHitPlayer = false;

        diveCooldown = DIVE_COOLDOWN;

        changeState(State.DIVE);
    }

    private void updateDive(float dt) {

        float dx = diveTargetX - x;
        float dy = diveTargetY - y;

        float distance =
            (float) Math.sqrt(dx * dx + dy * dy);

        if (distance > 1f) {

            float moveX =
                dx / distance * DIVE_SPEED * dt;

            float moveY =
                dy / distance * DIVE_SPEED * dt;

            x += moveX;
            y += moveY;
        }

        clampPosition();

        if (
            !attackHitPlayer &&
                overlapsPlayer(x, y, width, height)
        ) {

            target.takeDamage(DASH_DAMAGE * 1.5f);

            attackHitPlayer = true;
        }

        if (
            distance <= 15f ||
                stateTimer >= assets.getDuration("DIVE_V2")
        ) {

            startTakeOff();
        }
    }

    // ==================================================
    // PHASE 2 - TAKE OFF
    // ==================================================

    private void startTakeOff() {

        baseY = Math.max(
            MIN_HOVER_Y,
            Math.min(
                MAX_HOVER_Y,
                MIN_HOVER_Y + 80f
            )
        );

        changeState(State.TAKE_OFF);
    }

    private void updateTakeOff(float dt) {

        float targetY = baseY;

        if (y < targetY) {

            y += TAKE_OFF_SPEED * dt;

            if (y >= targetY) {
                y = targetY;
            }

        } else if (y > targetY) {

            y -= TAKE_OFF_SPEED * dt;

            if (y <= targetY) {
                y = targetY;
            }
        }

        if (
            Math.abs(y - targetY) <= 2f ||
                stateTimer >= assets.getDuration("TAKE_OFF_V2")
        ) {

            y = targetY;

            changeState(State.IDLE);
        }
    }

    // ==================================================
    // PHASE 2 - CHARGE ENERGY
    // ==================================================

    private void startChargeEnergy() {

        energySpawned = false;

        chargeCooldown = CHARGE_COOLDOWN;

        changeState(State.CHARGE_ENERGY);

        System.out.println(
            "[DRACULA] CHARGING ENERGY"
        );
    }

    private void updateChargeEnergy() {

        /*
         * Dracula mengumpulkan energi terlebih dahulu.
         * Setelah animasi charge mencapai titik tertentu,
         * energi dilepaskan sebagai serangan spread.
         */

        if (
            !energySpawned &&
                stateTimer >= 0.8f
        ) {

            projectileManager.fireSpread(
                x + width / 2f,
                y + height / 2f,
                target,
                8,
                45f
            );

            energySpawned = true;
        }

        if (
            stateTimer >= assets.getDuration("CHARGE_ENERGY_V2")
        ) {

            changeState(State.IDLE);
        }
    }

    // ==================================================
    // PHASE 2 - SLASH
    // ==================================================

    private void startSlashAttack() {

        attackHitPlayer = false;

        slashCooldown = SLASH_COOLDOWN;

        changeState(State.SLASH_ATTACK);
    }

    private void updateSlashAttack() {

        float slashWidth = 250f;
        float slashHeight = 180f;

        float slashX = facingRight
            ? x + width - 25f
            : x - slashWidth + 25f;

        float slashY = y;

        attackHitbox.set(
            slashX,
            slashY,
            slashWidth,
            slashHeight
        );

        float attackStart = 0.25f;
        float attackEnd = 0.75f;

        if (
            !attackHitPlayer &&
                stateTimer >= attackStart &&
                stateTimer <= attackEnd &&
                attackHitbox.overlaps(getPlayerBounds())
        ) {

            target.takeDamage(SLASH_DAMAGE);

            attackHitPlayer = true;
        }

        if (
            stateTimer >= assets.getDuration("SLASH_ATTACK_V2")
        ) {

            projectileManager.fireSlash(
                x + width / 2f,
                y + height / 2f,
                target
            );

            changeState(State.IDLE);
        }
    }

    // ==================================================
    // PHASE 2 - ROAR
    // ==================================================

    private void startRoar() {

        shockwaveSpawned = false;

        roarCooldown = ROAR_COOLDOWN;

        changeState(State.ROAR);
    }

    private void updateRoar() {

        if (
            !shockwaveSpawned &&
                stateTimer >= 0.65f
        ) {

            projectileManager.fireShockwave(
                x + width / 2f,
                y + height / 2f
            );

            shockwaveSpawned = true;
        }

        if (
            stateTimer >= assets.getDuration("ROAR_V2")
        ) {

            changeState(State.IDLE);
        }
    }

    // ==================================================
    // PHASE 2 - METEOR
    // ==================================================

    private void startMeteor() {

        meteorSpawned = false;

        meteorCooldown = METEOR_COOLDOWN;

        changeState(State.METEOR);
    }

    private void updateMeteor() {

        if (
            !meteorSpawned &&
                stateTimer >= 0.7f
        ) {

            projectileManager.fireMeteorRain(
                target,
                5
            );

            meteorSpawned = true;
        }

        if (
            stateTimer >= assets.getDuration("METEOR_ANIMATION_V2")
        ) {

            changeState(State.IDLE);
        }
    }

    // ==================================================
    // PHASE 2 - ULTIMATE
    // ==================================================

    private void startUltimate() {

        ultimateSpawned = false;

        ultimateCooldown = ULTIMATE_COOLDOWN;

        changeState(State.ULTIMATE);

        System.out.println(
            "[DRACULA] ULTIMATE PREPARATION"
        );
    }

    private void updateUltimate() {

        if (
            !ultimateSpawned &&
                stateTimer >= 1.1f
        ) {

            float targetCenterX =
                target.getX() +
                    target.getWidth() / 2f;

            projectileManager.fireUltimateBeam(
                targetCenterX
            );

            ultimateSpawned = true;
        }

        if (
            stateTimer >= assets.getDuration("ULTIMATE_V2")
        ) {

            changeState(State.IDLE);
        }
    }

    // ==================================================
    // DEATH
    // ==================================================

    private void updateDeath() {

        if (deathFinished) {
            return;
        }

        String deathKey =
            phase2 ? "DEATH_V2" : "DEATH_V1";

        if (
            assets.isAnimationFinished(
                deathKey,
                stateTimer
            )
        ) {

            deathFinished = true;

            System.out.println(
                "[DRACULA] DEATH ANIMATION FINISHED"
            );
        }
    }

    public boolean isDeathFinished() {
        return deathFinished;
    }

    // ==================================================
    // COLLISION
    // ==================================================

    private Rectangle getPlayerBounds() {

        return new Rectangle(
            target.getX(),
            target.getY(),
            target.getWidth(),
            target.getHeight()
        );
    }

    private boolean overlapsPlayer(
        float attackX,
        float attackY,
        float attackWidth,
        float attackHeight
    ) {

        Rectangle attackBounds =
            new Rectangle(
                attackX,
                attackY,
                attackWidth,
                attackHeight
            );

        return attackBounds.overlaps(
            getPlayerBounds()
        );
    }

    // ==================================================
    // POSITION
    // ==================================================

    private void clampPosition() {

        float maxX =
            WorldConfig.WORLD_WIDTH - width;

        float maxY =
            WorldConfig.WORLD_HEIGHT - height;

        x = Math.max(
            0f,
            Math.min(x, maxX)
        );

        y = Math.max(
            WorldConfig.GROUND_Y,
            Math.min(y, maxY)
        );
    }

    // ==================================================
    // STATE MANAGEMENT
    // ==================================================

    private void changeState(State newState) {

        if (currentState == newState) {
            return;
        }

        currentState = newState;

        stateTimer = 0f;

        switch (newState) {

            case DASH:
                dashHitPlayer = false;
                break;

            case WING_ATTACK:
                wingHitPlayer = false;
                break;

            case DIVE:
            case SLASH_ATTACK:
                attackHitPlayer = false;
                break;

            case SHOOT:
                shotSpawned = false;
                break;

            case ROAR:
                shockwaveSpawned = false;
                break;

            case METEOR:
                meteorSpawned = false;
                break;

            case ULTIMATE:
                ultimateSpawned = false;
                break;

            case CHARGE_ENERGY:
                energySpawned = false;
                break;

            default:
                break;
        }
    }

    // ==================================================
    // ANIMATION KEY
    // ==================================================

    private String getAnimationKey() {

        if (!phase2) {

            switch (currentState) {

                case MOVE:
                    return "MOVE_V1";

                case DASH:
                    return "DASH_V1";

                case SHOOT:
                    return "SHOOT_V1";

                case WING_ATTACK:
                    return "WINGS_ATTACK_V1";

                case DEATH:
                    return "DEATH_V1";

                case IDLE:
                default:
                    return "IDLE_V1";
            }
        }

        switch (currentState) {

            case AWAKENING:
                return "AWAKENING_V2";

            case MOVE:
                return "MOVE_V2";

            case DASH:
                return "DASH_V2";

            case DIVE:
                return "DIVE_V2";

            case TAKE_OFF:
                return "TAKE_OFF_V2";

            case CHARGE_ENERGY:
                return "CHARGE_ENERGY_V2";

            case SLASH_ATTACK:
                return "SLASH_ATTACK_V2";

            case ROAR:
                return "ROAR_V2";

            case METEOR:
                return "METEOR_ANIMATION_V2";

            case ULTIMATE:
                return "ULTIMATE_V2";

            case DEATH:
                return "DEATH_V2";

            case IDLE:
            default:
                return "IDLE_V2";
        }
    }

    // ==================================================
    // RENDER
    // ==================================================

    @Override
    public void render(SpriteBatch batch) {

        if (!active) {
            return;
        }

        String animationKey = getAnimationKey();

        TextureRegion frame =
            assets.getFrame(
                animationKey,
                stateTimer
            );

        if (frame != null) {

            TextureRegion renderFrame =
                new TextureRegion(frame);

            if (!facingRight) {
                renderFrame.flip(true, false);
            }

            batch.draw(
                renderFrame,
                x,
                y,
                width,
                height
            );
        }

        /*
         * Projectile Final Boss dirender di sini.
         * Jangan render ulang manager ini dari PlayState.
         */

        if (currentState != State.DEATH) {
            projectileManager.render(batch);
        }
    }

    @Override
    public void render(ShapeRenderer shape) {
        // Dracula menggunakan SpriteBatch.
    }

    // ==================================================
    // DEFEAT
    // ==================================================

    @Override
    protected void onDefeated() {

        if (currentState == State.DEATH) {
            return;
        }

        projectileManager.clear();

        deathFinished = false;

        changeState(State.DEATH);

        System.out.println(
            phase2
                ? "[DRACULA] PHASE 2 DEFEATED"
                : "[DRACULA] PHASE 1 DEFEATED"
        );
    }

    @Override
    protected boolean deferDeactivationOnDefeat() {
        return true;
    }

    // ==================================================
    // ACCESSORS
    // ==================================================

    public FinalBossProjectileManager getProjectileManager() {
        return projectileManager;
    }

    public String getCurrentState() {
        return currentState.name();
    }

    public boolean isFacingRight() {
        return facingRight;
    }

    public boolean isPhase2() {
        return phase2;
    }

    public boolean isAwakening() {
        return currentState == State.AWAKENING;
    }

    public boolean isAttacking() {

        return currentState == State.DASH ||
            currentState == State.DIVE ||
            currentState == State.WING_ATTACK ||
            currentState == State.SLASH_ATTACK ||
            currentState == State.ROAR ||
            currentState == State.METEOR ||
            currentState == State.ULTIMATE ||
            currentState == State.CHARGE_ENERGY;
    }
}

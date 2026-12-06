package com.kelompok8.frontend.entities.enemies.movements;

import com.badlogic.gdx.math.MathUtils;
import com.kelompok8.frontend.audio.AudioManager;
import com.kelompok8.frontend.audio.SoundType;
import com.kelompok8.frontend.entities.Player;
import com.kelompok8.frontend.entities.enemies.Enemy;
import com.kelompok8.frontend.entities.enemies.ai.AttackType;
import com.kelompok8.frontend.utils.WorldConfig;

public class DashAboveMovement implements BossMovement {
    private enum Phase { WINDUP, DASH, BRAKE, DONE }

    private static final float INITIAL_SLAM_CHANCE = 0.30f;
    private static final float CHANCE_INCREMENT = 0.10f;
    private static final float AIR_HEIGHT_OFFSET = 145f;

    private final float windupTime;
    private final float dashTime;
    private final float brakeTime;

    private Enemy owner;
    private Player target;
    private Phase phase = Phase.DONE;
    private float timer;
    private float elapsed;
    private float phaseTime;

    private float slamChance;
    private float startX, startY;
    private float destX, destY;
    private AttackType followUpAttack;

    public DashAboveMovement(float windupTime, float dashTime, float brakeTime) {
        this.windupTime = windupTime;
        this.dashTime = Math.max(dashTime, 0.0001f);
        this.brakeTime = brakeTime;
    }

    @Override
    public void start(Enemy owner, Player target) {
        this.owner = owner;
        this.target = target;
        this.slamChance = INITIAL_SLAM_CHANCE;
        this.followUpAttack = null;
        beginNextDash();
    }

    private void beginNextDash() {
        startX = owner.getX();
        startY = owner.getY();

        float screenW = WorldConfig.WORLD_WIDTH;
        float screenH = WorldConfig.WORLD_HEIGHT;
        float maxX = Math.max(0f, screenW - owner.getWidth());
        float maxY = Math.max(WorldConfig.GROUND_Y + 130f, screenH - owner.getHeight() - 20f);

        destX = MathUtils.clamp(target.getCenterX() - owner.getWidth() / 2f, 0f, maxX);
        float desiredY = Math.max(WorldConfig.GROUND_Y + 170f, target.getY() + target.getHeight() + AIR_HEIGHT_OFFSET);
        destY = MathUtils.clamp(desiredY, WorldConfig.GROUND_Y + 130f, maxY);

        phase = Phase.WINDUP;
        timer = windupTime;
        elapsed = 0f;
        phaseTime = 0f;
    }

    @Override
    public void update(float dt) {
        if (phase == Phase.DONE) return;
        phaseTime += dt;

        switch (phase) {
            case WINDUP:
                timer -= dt;
                if (timer <= 0f) {
                    phase = Phase.DASH;
                    elapsed = 0f;
                    phaseTime = 0f;
                    AudioManager.getInstance().play(SoundType.BOSS_DASH);
                }
                break;

            case DASH:
                elapsed += dt;
                float u = Math.min(elapsed / dashTime, 1f);
                float eased = 1f - (1f - u) * (1f - u);
                owner.setX(startX + (destX - startX) * eased);
                owner.setY(startY + (destY - startY) * eased);

                if (u >= 1f) {
                    owner.setX(destX);
                    owner.setY(destY);
                    onDashArrived();
                }
                break;

            case BRAKE:
                timer -= dt;
                if (timer <= 0f) {
                    beginNextDash();
                }
                break;

            default:
                break;
        }
    }

    private void onDashArrived() {
        if (MathUtils.random() < slamChance) {
            followUpAttack = AttackType.SLAM;
            phase = Phase.DONE;
            phaseTime = 0f;
            return;
        }

        slamChance = Math.min(1.0f, slamChance + CHANCE_INCREMENT);
        phase = Phase.BRAKE;
        timer = brakeTime;
        phaseTime = 0f;
    }

    @Override
    public String getAnimationKey() {
        switch (phase) {
            case WINDUP: return "dash_above_windup";
            case DASH: return "dash_above";
            case BRAKE: return "dash_above_brake";
            default: return null;
        }
    }

    @Override
    public float getAnimationTime() {
        return phaseTime;
    }

    @Override
    public boolean dealsContactDamage() {
        return phase == Phase.DONE;
    }

    @Override
    public AttackType getFollowUpAttack() {
        return followUpAttack;
    }

    @Override
    public boolean isFinished() {
        return phase == Phase.DONE;
    }

    @Override
    public MovementType getType() {
        return MovementType.DASH_ABOVE;
    }
}

package com.kelompok8.frontend.entities.enemies.movements;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.kelompok8.frontend.entities.Player;
import com.kelompok8.frontend.entities.enemies.Enemy;
import com.kelompok8.frontend.entities.enemies.ai.AttackType;
import com.kelompok8.frontend.utils.WorldConfig;

public class DashAboveMovement implements BossMovement {
    private enum Phase { WINDUP, DASH, BRAKE, DONE }

    private static final float INITIAL_SLAM_CHANCE = 0.30f; // Peluang slam pada dash pertama (30%)
    private static final float CHANCE_INCREMENT = 0.10f;    // Tambahan peluang tiap gagal (+10%)
    private static final float AIR_HEIGHT_OFFSET = 145f;    // Ketinggian di atas kepala player

    private static final Color WINDUP_COLOR = new Color(0.55f, 0.08f, 0.16f, 1f);
    private static final Color TRAIL_COLOR = new Color(0.85f, 0.15f, 0.30f, 1f);

    private final float windupTime;
    private final float dashTime;
    private final float brakeTime;

    private Enemy owner;
    private Player target;
    private Phase phase = Phase.DONE;
    private float timer;
    private float elapsed;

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

        float screenW = Gdx.graphics.getWidth();
        float screenH = Gdx.graphics.getHeight();
        float maxX = Math.max(0f, screenW - owner.getWidth());
        float maxY = Math.max(WorldConfig.GROUND_Y + 130f, screenH - owner.getHeight() - 20f);

        // Target posisi tepat di atas posisi player saat ini
        destX = MathUtils.clamp(target.getCenterX() - owner.getWidth() / 2f, 0f, maxX);
        float desiredY = Math.max(WorldConfig.GROUND_Y + 170f, target.getY() + target.getHeight() + AIR_HEIGHT_OFFSET);
        destY = MathUtils.clamp(desiredY, WorldConfig.GROUND_Y + 130f, maxY);

        phase = Phase.WINDUP;
        timer = windupTime;
        elapsed = 0f;
    }

    @Override
    public void update(float dt) {
        if (phase == Phase.DONE) return;

        switch (phase) {
            case WINDUP:
                timer -= dt;
                if (timer <= 0f) {
                    phase = Phase.DASH;
                    elapsed = 0f;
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
        // Cek peluang slam (30% -> 40% -> 50% -> ... -> 100%)
        if (MathUtils.random() < slamChance) {
            followUpAttack = AttackType.SLAM;
            phase = Phase.DONE;
            return;
        }

        // Gagal trigger -> naikkan peluang +10%, jeda sebentar, lalu dash ke atas player lagi
        slamChance = Math.min(1.0f, slamChance + CHANCE_INCREMENT);
        phase = Phase.BRAKE;
        timer = brakeTime;
    }

    @Override
    public void render(ShapeRenderer shape) {
        if (phase == Phase.DONE || owner == null) return;

        if (phase == Phase.WINDUP) {
            shape.setColor(WINDUP_COLOR);
            shape.rect(owner.getX() - 4f, owner.getY() - 4f, owner.getWidth() + 8f, owner.getHeight() + 8f);
        } else if (phase == Phase.DASH) {
            shape.setColor(TRAIL_COLOR);
            shape.rectLine(
                startX + owner.getWidth() / 2f,
                startY + owner.getHeight() / 2f,
                owner.getCenterX(),
                owner.getCenterY(),
                18f
            );
        }
    }

    @Override
    public boolean dealsContactDamage() {
        return phase == Phase.DONE; // Contact damage nonaktif selama dash ke atas player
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

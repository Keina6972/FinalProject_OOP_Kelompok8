package com.kelompok8.frontend.entities.enemies.projectiles;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

// Magic circle milik boss.
// Menggunakan sistem gerak, collision, impact, dan object pooling FireOrb.
public class MagicCircle extends FireOrb {

    private static final float WIDTH = 36f;
    private static final float HEIGHT = 48f;

    private static final float DRAW_WIDTH = 64f;
    private static final float DRAW_HEIGHT = 72f;


    public MagicCircle() {
        super(WIDTH, HEIGHT);
    }


    // Rodinal Mukhtar Aulya:
    // Animasi projectile ketika terbang.
    @Override
    protected String getFlyAnimationName() {
        return "circle_fly";
    }


    // Rodinal Mukhtar Aulya:
    // Animasi ketika projectile mengenai sesuatu.
    @Override
    protected String getImpactAnimationName() {
        return "circle_impact";
    }


    // Ukuran sprite ketika dirender.
    @Override
    protected float getDrawWidth() {
        return DRAW_WIDTH;
    }


    @Override
    protected float getDrawHeight() {
        return DRAW_HEIGHT;
    }


    // Fallback jika sprite belum tersedia.
    @Override
    public void render(ShapeRenderer shape) {

        if (!isFlying()) return;

        shape.setColor(Color.ORANGE);

        shape.ellipse(
            getCenterX() - WIDTH / 2f,
            getCenterY() - HEIGHT / 2f,
            WIDTH,
            HEIGHT
        );
    }


    @Override
    public void impact() {
        super.impact();
    }
}

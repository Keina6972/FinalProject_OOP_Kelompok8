package com.kelompok8.frontend.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

public class Platform {

    private final Rectangle bounds;
    private final TextureRegion region;
    private final Texture texture;

    private final float walkableWidthRatio;
    private final float topPaddingRatio;

    public Platform(float x, float y, float width, float height) {
        this(x, y, width, height, (TextureRegion) null);
    }

    public Platform(float x, float y, float width, float height, Texture texture) {
        this.bounds = new Rectangle(x, y, width, height);
        this.texture = texture;
        this.region = null;
        this.walkableWidthRatio = 1f;
        this.topPaddingRatio = 0f;
    }

    public Platform(float x, float y, float width, float height, TextureRegion region) {
        this(x, y, width, height, region, 0.80f, 0.33f);
    }

    public Platform(
        float x,
        float y,
        float width,
        float height,
        TextureRegion region,
        float walkableWidthRatio,
        float topPaddingRatio
    ) {
        this.bounds = new Rectangle(x, y, width, height);
        this.region = region;
        this.texture = null;
        this.walkableWidthRatio = walkableWidthRatio;
        this.topPaddingRatio = topPaddingRatio;
    }

    public float getX() {
        return bounds.x;
    }

    public float getY() {
        return bounds.y;
    }

    public float getWidth() {
        return bounds.width;
    }

    public float getHeight() {
        return bounds.height;
    }

    public float getTop() {
        return bounds.y + bounds.height;
    }

    public void render(SpriteBatch batch) {
        if (region != null) {
            float aspect = (float) region.getRegionHeight() / (float) region.getRegionWidth();
            float drawW = bounds.width / walkableWidthRatio;
            float drawH = drawW * aspect;

            float drawX = bounds.x - (drawW - bounds.width) / 2f;
            float drawY = getTop() - (1f - topPaddingRatio) * drawH;

            batch.draw(region, drawX, drawY, drawW, drawH);
        } else if (texture != null) {
            batch.draw(texture, bounds.x, bounds.y, bounds.width, bounds.height);
        }
    }
}

package com.kelompok8.frontend.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

public final class GothicUI {
    // Palet warna resmi Last Penance (tanpa kuning)
    public static final Color ASHEN_SILVER = new Color(0.894f, 0.875f, 0.875f, 1f);  // #E4DFDF
    public static final Color MUTED_SILVER = new Color(0.66f, 0.64f, 0.68f, 1f);
    public static final Color CRIMSON_ROSE = new Color(1.0f, 0.48f, 0.44f, 1f);      // #FF7A70 (Hover/Active)
    public static final Color BLOOD_CRIMSON = new Color(0.85f, 0.14f, 0.16f, 1f);    // #D92429 (Accent/Glow)
    public static final Color LANTERN_AMBER = new Color(0.96f, 0.66f, 0.38f, 1f);    // #F5A962 (Header/Top Rank)
    public static final Color OBSIDIAN_BG = new Color(0.06f, 0.04f, 0.06f, 0.86f);
    public static final Color IRON_BORDER = new Color(0.52f, 0.49f, 0.54f, 0.92f);

    private GothicUI() {}

    public static void drawPanel(ShapeRenderer shape, Rectangle rect, float alpha) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shape.begin(ShapeRenderer.ShapeType.Filled);
        // Aura merah gelap tipis di luar panel
        shape.setColor(0.28f, 0.04f, 0.06f, 0.38f * alpha);
        shape.rect(rect.x - 4f, rect.y - 4f, rect.width + 8f, rect.height + 8f);

        // Latar utama Dark Obsidian semi-transparan
        shape.setColor(OBSIDIAN_BG.r, OBSIDIAN_BG.g, OBSIDIAN_BG.b, OBSIDIAN_BG.a * alpha);
        shape.rect(rect.x, rect.y, rect.width, rect.height);

        // Ornamen sudut kecil Blood Crimson
        float corner = 6f;
        shape.setColor(BLOOD_CRIMSON.r, BLOOD_CRIMSON.g, BLOOD_CRIMSON.b, 0.85f * alpha);
        shape.rect(rect.x + 3f, rect.y + 3f, corner, corner);
        shape.rect(rect.x + rect.width - 3f - corner, rect.y + 3f, corner, corner);
        shape.rect(rect.x + 3f, rect.y + rect.height - 3f - corner, corner, corner);
        shape.rect(rect.x + rect.width - 3f - corner, rect.y + rect.height - 3f - corner, corner, corner);
        shape.end();

        shape.begin(ShapeRenderer.ShapeType.Line);
        // Bingkai luar Ashen Iron
        shape.setColor(IRON_BORDER.r, IRON_BORDER.g, IRON_BORDER.b, IRON_BORDER.a * alpha);
        shape.rect(rect.x, rect.y, rect.width, rect.height);

        // Bingkai dalam Blood Crimson
        shape.setColor(BLOOD_CRIMSON.r, BLOOD_CRIMSON.g, BLOOD_CRIMSON.b, 0.72f * alpha);
        shape.rect(rect.x + 5f, rect.y + 5f, rect.width - 10f, rect.height - 10f);
        shape.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    public static void drawDivider(ShapeRenderer shape, float x, float y, float width, float alpha) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(BLOOD_CRIMSON.r, BLOOD_CRIMSON.g, BLOOD_CRIMSON.b, 0.65f * alpha);
        shape.rect(x, y, width, 2f);
        shape.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    public static void drawButton(SpriteBatch batch, BitmapFont font, GlyphLayout layout, UIAssets ui,
                                  String text, Rectangle rect, boolean isSelected, float alpha) {
        NinePatch activePatch = isSelected ? ui.btnHoverPatch : ui.btnNormalPatch;
        if (activePatch != null) {
            if (isSelected) {
                // Aura Blood Crimson menyala di sekeliling border salib saat aktif/hover
                batch.setColor(0.92f, 0.14f, 0.16f, 0.55f * alpha);
                activePatch.draw(batch, rect.x - 4f, rect.y - 3f, rect.width + 8f, rect.height + 6f);
                // Pantulan cahaya crimson tipis pada bingkai logam
                batch.setColor(1.0f, 0.78f, 0.76f, alpha);
            } else {
                // Logam besi redup saat tidak dipilih
                batch.setColor(0.76f, 0.76f, 0.82f, alpha);
            }
            activePatch.draw(batch, rect.x, rect.y, rect.width, rect.height);
        }

        layout.setText(font, text);
        Color textColor = isSelected ? CRIMSON_ROSE : ASHEN_SILVER;
        font.setColor(textColor.r, textColor.g, textColor.b, alpha);
        font.draw(
            batch,
            text,
            rect.x + (rect.width - layout.width) / 2f,
            rect.y + (rect.height + layout.height) / 2f - 2f
        );
        batch.setColor(Color.WHITE);
    }
}

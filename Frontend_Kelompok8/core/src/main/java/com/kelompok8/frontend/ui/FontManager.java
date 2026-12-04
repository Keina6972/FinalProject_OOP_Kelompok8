package com.kelompok8.frontend.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;

public class FontManager {
    private static FontManager instance;

    public BitmapFont titleFont;
    public BitmapFont headerFont;
    public BitmapFont buttonFont;
    public BitmapFont bodyFont;
    public BitmapFont smallFont;

    private FontManager() {}

    public static FontManager getInstance() {
        if (instance == null) {
            instance = new FontManager();
        }
        return instance;
    }

    public void loadAll() {
        dispose();

        String boldPath = "fonts/Cinzel-Bold.otf";
        String regularPath = "fonts/Cinzel-Regular.otf";

        if (Gdx.files.internal(boldPath).exists()) {
            FreeTypeFontGenerator boldGen = new FreeTypeFontGenerator(Gdx.files.internal(boldPath));
            FreeTypeFontGenerator regGen = Gdx.files.internal(regularPath).exists()
                ? new FreeTypeFontGenerator(Gdx.files.internal(regularPath))
                : boldGen;

            titleFont = generateFont(boldGen, 48, 2.0f);
            headerFont = generateFont(boldGen, 34, 1.8f);
            buttonFont = generateFont(boldGen, 22, 1.4f);
            bodyFont = generateFont(boldGen, 19, 1.2f);
            smallFont = generateFont(boldGen, 15, 1.2f);

            if (regGen != boldGen) {
                regGen.dispose();
            }
            boldGen.dispose();
        } else {
            titleFont = new BitmapFont();
            titleFont.getData().setScale(3.0f);
            headerFont = new BitmapFont();
            headerFont.getData().setScale(2.2f);
            buttonFont = new BitmapFont();
            buttonFont.getData().setScale(1.6f);
            bodyFont = new BitmapFont();
            bodyFont.getData().setScale(1.4f);
            smallFont = new BitmapFont();
            smallFont.getData().setScale(1.1f);
        }
    }

    private BitmapFont generateFont(FreeTypeFontGenerator generator, int size, float borderWidth) {
        FreeTypeFontParameter param = new FreeTypeFontParameter();
        param.size = size;
        param.color = Color.WHITE;
        param.borderWidth = borderWidth;
        param.borderColor = new Color(0.07f, 0.02f, 0.03f, 0.92f);
        param.shadowOffsetX = 2;
        param.shadowOffsetY = 2;
        param.shadowColor = new Color(0.04f, 0.01f, 0.02f, 0.85f);
        param.minFilter = Texture.TextureFilter.Linear;
        param.magFilter = Texture.TextureFilter.Linear;
        return generator.generateFont(param);
    }

    public void dispose() {
        if (titleFont != null) { titleFont.dispose(); titleFont = null; }
        if (headerFont != null) { headerFont.dispose(); headerFont = null; }
        if (buttonFont != null) { buttonFont.dispose(); buttonFont = null; }
        if (bodyFont != null) { bodyFont.dispose(); bodyFont = null; }
        if (smallFont != null) { smallFont.dispose(); smallFont = null; }
    }
}

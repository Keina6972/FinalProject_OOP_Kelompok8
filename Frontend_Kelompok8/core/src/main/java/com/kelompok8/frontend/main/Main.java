package com.kelompok8.frontend.main;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;

import com.kelompok8.frontend.Assets.GameAssetManager;
import com.kelompok8.frontend.states.GameStateManager;
import com.kelompok8.frontend.states.MenuState;
import com.kelompok8.frontend.utils.WorldConfig;

public class Main extends ApplicationAdapter {

    private SpriteBatch batch;
    private ShapeRenderer shape;
    private GameStateManager gsm;

    private GameAssetManager assets;

    @Override
    public void create() {

        batch = new SpriteBatch();
        shape = new ShapeRenderer();

        // Load seluruh asset sebelum membuat state.
        assets = GameAssetManager.getInstance();
        assets.loadAll();

        // Inisialisasi game state.
        gsm = new GameStateManager();
        gsm.push(new MenuState(gsm));
    }

    @Override
    public void render() {

        if (gsm == null) {
            return;
        }

        // Toggle fullscreen menggunakan F11.
        if (Gdx.input.isKeyJustPressed(Input.Keys.F11)) {

            if (Gdx.graphics.isFullscreen()) {

                Gdx.graphics.setWindowedMode(
                    (int) WorldConfig.WORLD_WIDTH,
                    (int) WorldConfig.WORLD_HEIGHT
                );

            } else {

                Gdx.graphics.setFullscreenMode(
                    Gdx.graphics.getDisplayMode()
                );
            }
        }

        ScreenUtils.clear(0.08f, 0.08f, 0.1f, 1f);

        float dt = Gdx.graphics.getDeltaTime();

        gsm.update(dt);
        gsm.render(batch, shape);
    }

    @Override
    public void resize(int width, int height) {

        if (gsm != null) {
            gsm.resize(width, height);
        }

        if (width <= 0 || height <= 0) {
            return;
        }

        if (batch != null) {
            batch.getProjectionMatrix().setToOrtho2D(
                0,
                0,
                width,
                height
            );
        }

        if (shape != null) {
            shape.getProjectionMatrix().setToOrtho2D(
                0,
                0,
                width,
                height
            );
        }
    }

    @Override
    public void dispose() {

        // Dispose state terlebih dahulu.
        if (gsm != null) {
            gsm.dispose();
            gsm = null;
        }

        // Dispose seluruh asset terpusat.
        if (assets != null) {
            assets.dispose();
            assets = null;
        }

        if (batch != null) {
            batch.dispose();
            batch = null;
        }

        if (shape != null) {
            shape.dispose();
            shape = null;
        }
    }
}

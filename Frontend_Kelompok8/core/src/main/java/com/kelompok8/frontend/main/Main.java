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

    // Rodinal Mukhtar Aulya:
    // Centralized Asset Manager.
    private GameAssetManager assets;

    @Override
    public void create() {

        batch = new SpriteBatch();
        shape = new ShapeRenderer();

        // Rodinal Mukhtar Aulya:
        // Semua asset dimuat melalui satu manager.
        assets = GameAssetManager.getInstance();
        assets.loadAll();

        gsm = new GameStateManager();
        gsm.push(new MenuState(gsm));
    }

    @Override
    public void render() {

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
        gsm.resize(width, height);
        if (width <= 0 || height <= 0) return;
        batch.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
        shape.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
    }

    @Override
    public void dispose() {

        gsm.dispose();

        // Rodinal Mukhtar Aulya:
        // Disposal seluruh asset dipusatkan di GameAssetManager.
        if (assets != null) {
            assets.dispose();
        }

        batch.dispose();
        shape.dispose();
    }
}

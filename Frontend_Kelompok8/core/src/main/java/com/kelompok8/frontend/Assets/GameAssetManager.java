package com.kelompok8.frontend.Assets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;

import com.kelompok8.frontend.audio.AudioManager;
import com.kelompok8.frontend.entities.enemies.Boss1Assets;
import com.kelompok8.frontend.entities.enemies.Boss2Assets;
import com.kelompok8.frontend.ui.FontManager;
import com.kelompok8.frontend.ui.PlayerAssets;
import com.kelompok8.frontend.ui.UIAssets;

import java.util.HashMap;
import java.util.Map;


// Rodinal Mukhtar Aulya:
// Centralized Asset Manager untuk mengelola seluruh asset game.
// Menggunakan Singleton dan Facade Pattern.

public final class GameAssetManager implements Disposable {

    private static GameAssetManager instance;

    private final PlayerAssets playerAssets;
    private final UIAssets uiAssets;
    private final FontManager fontManager;
    private final AudioManager audioManager;

    private Boss1Assets boss1Assets;
    private Boss2Assets boss2Assets;

    private final Map<String, Texture> textures = new HashMap<>();

    private boolean loaded = false;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    private GameAssetManager() {

        playerAssets = PlayerAssets.getInstance();
        uiAssets = UIAssets.getInstance();
        fontManager = FontManager.getInstance();
        audioManager = AudioManager.getInstance();
    }


    // =====================================================
    // SINGLETON
    // =====================================================

    public static GameAssetManager getInstance() {

        if (instance == null) {
            instance = new GameAssetManager();
        }

        return instance;
    }


    // =====================================================
    // LOAD ALL ASSETS
    // =====================================================

    // Rodinal Mukhtar Aulya:
    // Memuat seluruh asset melalui satu method.

    public void loadAll() {

        if (loaded) return;

        Gdx.app.log(
            "GameAssetManager",
            "Loading assets..."
        );

        playerAssets.loadAll();

        uiAssets.loadAll();

        fontManager.loadAll();

        audioManager.loadAll();


        // Rodinal Mukhtar Aulya:
        // Memuat seluruh asset Boss 1.
        // Asset langsung dimuat melalui constructor Boss1Assets.
        boss1Assets = new Boss1Assets();
        boss2Assets = new Boss2Assets();


        loaded = true;

        Gdx.app.log(
            "GameAssetManager",
            "All assets loaded successfully."
        );
    }


    // =====================================================
    // GENERIC TEXTURE LOADER
    // =====================================================

    // Rodinal Mukhtar Aulya:
    // Generic texture loader dengan caching.

    public Texture loadTexture(String path) {

        if (textures.containsKey(path)) {
            return textures.get(path);
        }

        if (!Gdx.files.internal(path).exists()) {

            Gdx.app.error(
                "GameAssetManager",
                "Asset not found: " + path
            );

            return null;
        }

        Texture texture = new Texture(
            Gdx.files.internal(path)
        );

        texture.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        textures.put(path, texture);

        return texture;
    }


    public Texture getTexture(String path) {
        return textures.get(path);
    }


    // =====================================================
    // ASSET ACCESSORS
    // =====================================================

    public PlayerAssets getPlayerAssets() {
        return playerAssets;
    }

    public UIAssets getUIAssets() {
        return uiAssets;
    }

    public FontManager getFontManager() {
        return fontManager;
    }

    public AudioManager getAudioManager() {
        return audioManager;
    }

    public Boss1Assets getBoss1Assets() {
        return boss1Assets;
    }
    public Boss2Assets getBoss2Assets() {
        return boss2Assets;
    }

    public boolean isLoaded() {
        return loaded;
    }


    // =====================================================
    // DISPOSE
    // =====================================================

    // Rodinal Mukhtar Aulya:
    // Seluruh asset dibersihkan melalui satu lifecycle.

    @Override
    public void dispose() {

        if (!loaded) return;


        // Rodinal Mukhtar Aulya:
        // Membersihkan asset Boss 1.
        if (boss1Assets != null) {

            boss1Assets.dispose();

            boss1Assets = null;
        }

        if (boss2Assets != null) {
            boss2Assets.dispose();
            boss2Assets = null;
        }


        playerAssets.dispose();

        uiAssets.dispose();

        fontManager.dispose();

        audioManager.dispose();


        // Membersihkan generic textures.
        for (Texture texture : textures.values()) {
            texture.dispose();
        }

        textures.clear();


        loaded = false;

        Gdx.app.log(
            "GameAssetManager",
            "All assets disposed."
        );
    }
}

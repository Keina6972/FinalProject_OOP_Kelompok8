package com.kelompok8.frontend.Assets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;

import com.kelompok8.frontend.audio.AudioManager;
import com.kelompok8.frontend.entities.enemies.Boss1Assets;
import com.kelompok8.frontend.entities.enemies.Boss2Assets;
import com.kelompok8.frontend.entities.enemies.finalboss.FinalBossAssets;
import com.kelompok8.frontend.ui.FontManager;
import com.kelompok8.frontend.ui.PlayerAssets;
import com.kelompok8.frontend.ui.UIAssets;

import java.util.HashMap;
import java.util.Map;

/**
 * Rodinal Mukhtar Aulya
 *
 * Centralized Asset Manager untuk mengelola seluruh asset game.
 *
 * Menggunakan:
 * - Singleton Pattern
 * - Facade Pattern
 *
 * Mengelola:
 * - Player Assets
 * - UI Assets
 * - Font Assets
 * - Audio Assets
 * - Boss 1 Assets
 * - Boss 2 Assets
 * - Final Boss Assets (Phase 1 & Phase 2)
 * - Generic Textures
 */
public final class GameAssetManager implements Disposable {

    // =========================================================
    // SINGLETON
    // =========================================================

    private static GameAssetManager instance;

    public static GameAssetManager getInstance() {

        if (instance == null) {
            instance = new GameAssetManager();
        }

        return instance;
    }

    // =========================================================
    // ASSET MANAGERS
    // =========================================================

    private final PlayerAssets playerAssets;
    private final UIAssets uiAssets;
    private final FontManager fontManager;
    private final AudioManager audioManager;

    private Boss1Assets boss1Assets;
    private Boss2Assets boss2Assets;
    private FinalBossAssets finalBossAssets;

    // =========================================================
    // TEXTURE CACHE
    // =========================================================

    private final Map<String, Texture> textures = new HashMap<>();

    // =========================================================
    // STATUS
    // =========================================================

    private boolean loaded = false;
    private boolean disposed = false;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    private GameAssetManager() {

        playerAssets = PlayerAssets.getInstance();
        uiAssets = UIAssets.getInstance();
        fontManager = FontManager.getInstance();
        audioManager = AudioManager.getInstance();
    }

    // =========================================================
    // LOAD ALL ASSETS
    // =========================================================

    public void loadAll() {

        if (loaded) {
            return;
        }

        if (disposed) {
            throw new IllegalStateException(
                "GameAssetManager sudah di-dispose."
            );
        }

        Gdx.app.log(
            "GameAssetManager",
            "Loading assets..."
        );

        try {

            // PLAYER
            playerAssets.loadAll();

            // UI
            uiAssets.loadAll();

            // FONT
            fontManager.loadAll();

            // AUDIO
            audioManager.loadAll();

            // BOSS 1
            boss1Assets = new Boss1Assets();

            // BOSS 2
            boss2Assets = new Boss2Assets();

            // FINAL BOSS
            // Memuat seluruh animasi Phase 1 dan Phase 2.
            finalBossAssets = new FinalBossAssets(this);
            finalBossAssets.loadAllAnimations();

            loaded = true;

            Gdx.app.log(
                "GameAssetManager",
                "All assets loaded successfully."
            );

        } catch (RuntimeException e) {

            Gdx.app.error(
                "GameAssetManager",
                "Failed to load assets: " + e.getMessage()
            );

            // Bersihkan asset yang sudah sempat dimuat.
            disposeAssets();

            throw e;
        }
    }

    // =========================================================
    // GENERIC TEXTURE LOADER
    // =========================================================

    /**
     * Memuat texture dari internal assets.
     *
     * Menggunakan cache agar texture yang sama
     * tidak dimuat berkali-kali.
     */
    public Texture loadTexture(String path) {

        if (path == null || path.trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Texture path tidak boleh kosong."
            );
        }

        if (disposed) {

            throw new IllegalStateException(
                "GameAssetManager sudah di-dispose."
            );
        }

        // Cek cache.
        Texture cachedTexture = textures.get(path);

        if (cachedTexture != null) {
            return cachedTexture;
        }

        // Validasi file.
        if (!Gdx.files.internal(path).exists()) {

            throw new IllegalStateException(
                "Asset tidak ditemukan: " + path
            );
        }

        // Load texture.
        Texture texture = new Texture(
            Gdx.files.internal(path)
        );

        // Pixel art filtering.
        texture.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        // Simpan ke cache.
        textures.put(path, texture);

        Gdx.app.log(
            "GameAssetManager",
            "Loaded texture: " + path
        );

        return texture;
    }

    // =========================================================
    // GET TEXTURE
    // =========================================================

    public Texture getTexture(String path) {

        return textures.get(path);
    }

    // =========================================================
    // ASSET ACCESSORS
    // =========================================================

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

    public FinalBossAssets getFinalBossAssets() {

        if (!loaded || finalBossAssets == null) {

            throw new IllegalStateException(
                "FinalBossAssets belum dimuat. " +
                    "Panggil GameAssetManager.loadAll() terlebih dahulu."
            );
        }

        return finalBossAssets;
    }

    // =========================================================
    // STATUS
    // =========================================================

    public boolean isLoaded() {

        return loaded;
    }

    // =========================================================
    // DISPOSE ASSETS
    // =========================================================

    private void disposeAssets() {

        // BOSS 1
        if (boss1Assets != null) {

            boss1Assets.dispose();
            boss1Assets = null;
        }

        // BOSS 2
        if (boss2Assets != null) {

            boss2Assets.dispose();
            boss2Assets = null;
        }

        // FINAL BOSS
        if (finalBossAssets != null) {

            finalBossAssets.clear();
            finalBossAssets = null;
        }

        // PLAYER
        playerAssets.dispose();

        // UI
        uiAssets.dispose();

        // FONT
        fontManager.dispose();

        // AUDIO
        audioManager.dispose();

        // GENERIC TEXTURES
        for (Texture texture : textures.values()) {

            if (texture != null) {
                texture.dispose();
            }
        }

        textures.clear();

        loaded = false;
    }

    // =========================================================
    // DISPOSE
    // =========================================================

    @Override
    public void dispose() {

        if (disposed) {
            return;
        }

        Gdx.app.log(
            "GameAssetManager",
            "Disposing all assets..."
        );

        disposeAssets();

        disposed = true;

        // Reset Singleton.
        if (instance == this) {
            instance = null;
        }

        Gdx.app.log(
            "GameAssetManager",
            "All assets disposed successfully."
        );
    }
}

package com.kelompok8.frontend.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.math.MathUtils;

import java.util.EnumMap;
import java.util.Map;

public class AudioManager {
    private static AudioManager instance;

    private final Map<SoundType, Sound> sounds;
    private Music currentBgm;
    private String currentBgmPath;

    private float volume = 1.0f;
    private float bgmVolume = 0.5f;
    private boolean muted = false;

    private boolean fadingOutBgm = false;
    private float bgmFadeTimer = 0f;
    private float bgmFadeDuration = 0f;
    private float bgmFadeStartVolume = 0f;

    private AudioManager() {
        this.sounds = new EnumMap<>(SoundType.class);
    }

    public static AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }

    public void loadAll() {
        for (SoundType type : SoundType.values()) {
            if (sounds.containsKey(type)) continue;

            FileHandle file = Gdx.files.internal(type.getPath());
            if (file.exists()) {
                sounds.put(type, Gdx.audio.newSound(file));
            } else {
                Gdx.app.log("AudioManager", "File audio belum ditemukan: " + type.getPath());
            }
        }
    }

    public void play(SoundType type) {
        play(type, 1.0f, 0f);
    }

    public void play(SoundType type, float volumeScale) {
        play(type, volumeScale, 0f);
    }

    public void play(SoundType type, float volumeScale, float pitchJitter) {
        if (muted || type == null) return;
        Sound sound = sounds.get(type);
        if (sound != null) {
            float finalVolume = MathUtils.clamp(volume * volumeScale, 0f, 1f);
            float pitch = pitchJitter > 0f
                ? MathUtils.clamp(1.0f + MathUtils.random(-pitchJitter, pitchJitter), 0.5f, 2.0f)
                : 1.0f;
            sound.play(finalVolume, pitch, 0f);
        }
    }

    public void playMenuBgm() {
        playBgm("audio/main_menu_bgm.mp3", true);
    }

    public void playCardSelectBgm() {
        playBgm("audio/card_select.mp3", true);
    }

    public void playGameOverBgm() {
        playBgm("audio/game_over.mp3", true);
    }

    public void playVictoryBgm() {
        playBgm("audio/victory.mp3", true);
    }

    public void playBoss1Bgm() {
        playBgm("audio/boss1bgm.mp3", true);
    }

    public void playBoss2Bgm() {
        playBgm("audio/boss2bgm.mp3", true);
    }

    /** Memutar musik Final Boss ketika Dracula berada di Phase 1. */
    public void playFinalBossPhase1Bgm() {
        playFirstAvailableBgm(
            true,
            "audio/FinalBoss_Phase1.mp3",
            "FinalBoss_Phase1.mp3"
        );
    }

    /** Memutar musik Final Boss ketika Dracula berada di Phase 2. */
    public void playFinalBossPhase2Bgm() {
        playFirstAvailableBgm(
            true,
            "audio/FinalBoss_Phase2.mp3",
            "FinalBoss_Phase2.mp3"
        );
    }

    private void playFirstAvailableBgm(boolean looping, String... paths) {
        for (String path : paths) {
            if (Gdx.files.internal(path).exists()) {
                playBgm(path, looping);
                return;
            }
        }
        Gdx.app.log("AudioManager", "File BGM belum ditemukan: " + paths[0]);
    }

    public void playBgm(String path, boolean looping) {
        if (currentBgm != null && path.equals(currentBgmPath) && currentBgm.isPlaying()) {
            return;
        }
        stopBgm();
        FileHandle file = Gdx.files.internal(path);
        if (!file.exists()) {
            Gdx.app.log("AudioManager", "File BGM belum ditemukan: " + path);
            return;
        }
        currentBgmPath = path;
        currentBgm = Gdx.audio.newMusic(file);
        currentBgm.setLooping(looping);
        currentBgm.setVolume(muted ? 0f : bgmVolume);
        currentBgm.play();
    }

    public void stopBgm() {
        fadingOutBgm = false;
        if (currentBgm != null) {
            currentBgm.stop();
            currentBgm.dispose();
            currentBgm = null;
        }
        currentBgmPath = null;
    }

    public void setVolume(float volume) {
        this.volume = MathUtils.clamp(volume, 0f, 1f);
    }

    public float getVolume() {
        return volume;
    }

    public void setBgmVolume(float volume) {
        this.bgmVolume = MathUtils.clamp(volume, 0f, 1f);
        if (currentBgm != null && !muted) {
            currentBgm.setVolume(this.bgmVolume);
        }
    }

    public float getBgmVolume() {
        return bgmVolume;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
        if (currentBgm != null) {
            currentBgm.setVolume(muted ? 0f : bgmVolume);
        }
    }

    public void fadeOutBgm(float duration) {
        if (currentBgm == null || !currentBgm.isPlaying()) {
            stopBgm();
            return;
        }
        if (duration <= 0f) {
            stopBgm();
            return;
        }
        fadingOutBgm = true;
        bgmFadeTimer = 0f;
        bgmFadeDuration = duration;
        bgmFadeStartVolume = muted ? 0f : bgmVolume;
    }

    public void update(float dt) {
        if (!fadingOutBgm || currentBgm == null) {
            return;
        }
        bgmFadeTimer += dt;
        float progress = MathUtils.clamp(bgmFadeTimer / bgmFadeDuration, 0f, 1f);
        float currentVol = muted ? 0f : bgmFadeStartVolume * (1f - progress);
        currentBgm.setVolume(currentVol);

        if (progress >= 1f) {
            stopBgm();
        }
    }

    public boolean isMuted() {
        return muted;
    }

    public void dispose() {
        for (Sound sound : sounds.values()) {
            sound.dispose();
        }
        sounds.clear();
        stopBgm();
    }
}

package com.kelompok8.frontend.audio;

public enum SoundType {
    // Player Audio
    PLAYER_JUMP("audio/sfx/player_jump.wav"),
    PLAYER_DASH("audio/sfx/player_dash.wav"),
    PLAYER_SHOOT_LINEAR("audio/sfx/player_shoot_linear.wav"),
    PLAYER_SHOOT_SPREAD("audio/sfx/player_shoot_spread.wav"),
    PLAYER_WEAPON_SWITCH("audio/sfx/player_weapon_switch.wav"),
    PLAYER_HURT("audio/sfx/player_hurt.wav"),
    PLAYER_DEATH("audio/sfx/player_death.wav"),

    // UI & Menu Audio
    UI_HOVER("audio/sfx/ui_hover.wav"),
    UI_CLICK("audio/sfx/ui_click.mp3"),
    UI_PLAY_START("audio/sfx/ui_play_bell.mp3"),
    UI_TYPE("audio/sfx/ui_type.mp3"),
    UI_CONFIRM("audio/sfx/ui_confirm.wav"),

    // Card Audio
    UI_CARD_DEAL("audio/sfx/ui_card_deal.mp3"),
    UI_CARD_SELECT("audio/sfx/ui_card_select.mp3"),
    UI_CARD_SLIDE("audio/sfx/ui_card_slide.mp3"),

    BOSS_SLASH("audio/sfx/boss_slash.wav"),
    BOSS_SLAM("audio/sfx/boss_slam.wav"),
    BOSS_DASH("audio/sfx/boss_dash.wav"),
    BOSS_PILLAR("audio/sfx/boss_pillar.wav"),
    BOSS_FIRE_ORB("audio/sfx/boss_fire_orb.wav"),
    BOSS_BEAM("audio/sfx/boss_beam.wav");

    private final String path;

    SoundType(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}

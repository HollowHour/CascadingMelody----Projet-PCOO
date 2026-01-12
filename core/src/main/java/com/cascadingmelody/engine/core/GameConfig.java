package com.cascadingmelody.engine.core;

public final class GameConfig {
    public final String startingScreenId;
    public final boolean debug;
    public final int targetFps;

    public GameConfig(String startingScreenId, boolean debug, int targetFps) {
        this.startingScreenId = startingScreenId;
        this.debug = debug;
        this.targetFps = targetFps;
    }

    public static GameConfig defaultConfig() {
        return new GameConfig("cascadingMelody", false, 60);
    }
}

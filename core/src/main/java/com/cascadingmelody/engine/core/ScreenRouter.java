package com.cascadingmelody.engine.core;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;

import java.util.HashMap;
import java.util.Map;

public final class ScreenRouter {
    private final Game game;
    private final Map<String, Screen> screens = new HashMap<>();

    public ScreenRouter(Game game) {
        this.game = game;
    }

    public void set(String id, Screen screen) {
        screens.put(id, screen);
    }

    public void goTo(String id) {
        Screen screen = screens.get(id);
        if (screen == null) {
            throw new IllegalStateException("No screen registered with id=" + id);
        }
        game.setScreen(screen);
    }

    public void disposeAll() {
        for (Screen s : screens.values()) {
            if (s != null) s.dispose();
        }
        screens.clear();
    }
}

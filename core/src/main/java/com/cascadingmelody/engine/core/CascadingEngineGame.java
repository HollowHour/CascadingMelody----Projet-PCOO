package com.cascadingmelody.engine.core;

import com.badlogic.gdx.Game;
import com.cascadingmelody.game.cascadingmelody.CascadingMelodyScreen;

public final class CascadingEngineGame extends Game {

    private final GameConfig config;
    private ServiceLocator services;
    private ScreenRouter router;

    public CascadingEngineGame(GameConfig config) {
        this.config = config;
    }

    @Override
    public void create() {
        services = new ServiceLocator();
        router = new ScreenRouter(this);

        router.set("cascadingMelody", new CascadingMelodyScreen());
        router.goTo(config.startingScreenId);
    }

    @Override
    public void dispose() {
        if (router != null) router.disposeAll();
        super.dispose();
    }
}


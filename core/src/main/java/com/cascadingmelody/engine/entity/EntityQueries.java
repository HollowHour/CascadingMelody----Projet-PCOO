package com.cascadingmelody.engine.entity;

public final class EntityQueries {
    private EntityQueries() {}

    public static Entity findPlayer(EntityStore store) {
        for (Entity e : store.all()) {
            if (e.get(PlayerComponent.class) != null) return e;
        }
        return null;
    }
}


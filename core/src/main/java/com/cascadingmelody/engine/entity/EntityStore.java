package com.cascadingmelody.engine.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class EntityStore {
    private final List<Entity> all = new ArrayList<>();

    public void add(Entity e) {
        all.add(e);
    }

    public List<Entity> all() {
        return Collections.unmodifiableList(all);
    }
}

package com.cascadingmelody.engine.entity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class Entity {
    public final String id;
    private final Map<Class<?>, Component> components = new HashMap<>();

    public Entity() {
        this.id = UUID.randomUUID().toString();
    }

    public void add(Component c) {
        components.put(c.getClass(), c);
    }

    @SuppressWarnings("unchecked")
    public <T extends Component> T get(Class<T> clazz) {
        return (T) components.get(clazz);
    }
}

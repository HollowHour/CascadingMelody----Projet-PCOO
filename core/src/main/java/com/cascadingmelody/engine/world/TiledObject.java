package com.cascadingmelody.engine.world;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class TiledObject {
    public final String name;
    public final String type;
    public final float x;
    public final float y;
    public final float w;
    public final float h;
    public final Map<String, String> properties;

    public TiledObject(String name, String type, float x, float y, float w, float h, Map<String, String> properties) {
        this.name = name;
        this.type = type;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.properties = Collections.unmodifiableMap(new HashMap<>(properties));
    }

    public String prop(String key, String defaultValue) {
        String v = properties.get(key);
        return v == null ? defaultValue : v;
    }
}

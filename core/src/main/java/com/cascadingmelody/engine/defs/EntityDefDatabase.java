package com.cascadingmelody.engine.defs;

import java.util.HashMap;
import java.util.Map;

public final class EntityDefDatabase {
    private final Map<String, EntityDef> byId = new HashMap<>();

    public void put(EntityDef def) {
        byId.put(def.id, def);
    }

    public EntityDef get(String id) {
        EntityDef def = byId.get(id);
        if (def == null) throw new IllegalArgumentException("Unknown EntityDef id=" + id);
        return def;
    }

    public boolean has(String id) {
        return byId.containsKey(id);
    }
}

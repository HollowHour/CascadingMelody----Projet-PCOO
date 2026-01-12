package com.cascadingmelody.engine.defs;

import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonValue;
import com.cascadingmelody.engine.io.JsonIO;

public final class EntityDefsLoader {

    private final JsonIO io = new JsonIO();

    public EntityDefDatabase load(String path) {
        String text = io.readInternalText(path);

        Json json = new Json();
        JsonValue root = new JsonReaderCompat().parse(text);

        EntityDefDatabase db = new EntityDefDatabase();
        JsonValue arr = root.get("entities");
        if (arr == null) {
            throw new IllegalStateException("entities.json missing 'entities' array");
        }

        for (JsonValue e = arr.child; e != null; e = e.next) {
            EntityDef def = json.readValue(EntityDef.class, e);
            if (def.id == null || def.id.isEmpty()) {
                throw new IllegalStateException("EntityDef missing id");
            }
            if (def.kind == null) def.kind = "unknown";
            db.put(def);
        }

        return db;
    }

    private static final class JsonReaderCompat extends com.badlogic.gdx.utils.JsonReader {}
}

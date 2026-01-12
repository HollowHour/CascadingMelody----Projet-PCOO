package com.cascadingmelody.engine.entity;

import com.cascadingmelody.engine.defs.EntityDef;
import com.cascadingmelody.engine.defs.EntityDefDatabase;
import com.cascadingmelody.engine.world.TiledObject;

public final class EntityFactory {

    private final EntityDefDatabase defs;

    public EntityFactory(EntityDefDatabase defs) {
        this.defs = defs;
    }

    public Entity fromTiled(TiledObject obj) {
        String defId = obj.prop("defId", "");
        if (defId.isEmpty()) {
            throw new IllegalStateException(
                "Missing defId on entity object (set custom property defId in Tiled). Object name=" + obj.name
            );
        }

        EntityDef def = defs.get(defId);

        Entity e = new Entity();
        e.add(new DefRefComponent(defId));

        TransformComponent t = new TransformComponent(obj.x, obj.y);
        e.add(t);

        PhysicsComponent ph = new PhysicsComponent(obj.w, obj.h);
        e.add(ph);

        // Stats JSON
        e.add(new StatsComponent(def.moveSpeed, def.jumpSpeed, def.damage));

        // Player
        if ("player".equalsIgnoreCase(def.kind)) {
            String name = obj.prop("id", "melody");
            e.add(new PlayerComponent(name));
        }

       // Patrol
        String minStr = obj.prop("patrolMinX", "");
        String maxStr = obj.prop("patrolMaxX", "");
        if (!minStr.isEmpty() && !maxStr.isEmpty()) {
            try {
                ph.patrolMinX = Float.parseFloat(minStr);
                ph.patrolMaxX = Float.parseFloat(maxStr);
                ph.hasPatrol = (ph.patrolMaxX > ph.patrolMinX);
            } catch (NumberFormatException ex) {
                throw new IllegalStateException("Invalid patrolMinX/patrolMaxX on object name=" + obj.name);
            }
        }

        return e;
    }
}


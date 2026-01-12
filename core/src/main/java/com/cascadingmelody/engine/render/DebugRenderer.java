package com.cascadingmelody.engine.render;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Disposable;
import com.cascadingmelody.engine.entity.Entity;
import com.cascadingmelody.engine.entity.EntityStore;
import com.cascadingmelody.engine.entity.PhysicsComponent;
import com.cascadingmelody.engine.entity.TransformComponent;

public final class DebugRenderer implements Disposable {

    private final ShapeRenderer shapes = new ShapeRenderer();
    public boolean enabled = true;

    public void render(OrthographicCamera camera, EntityStore entities) {
        if (!enabled) return;

        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Line);

        for (Entity e : entities.all()) {
            TransformComponent t = e.get(TransformComponent.class);
            PhysicsComponent p = e.get(PhysicsComponent.class);
            if (t == null || p == null) continue;

            shapes.rect(t.x, t.y, p.w, p.h);
        }

        shapes.end();
    }

    @Override
    public void dispose() {
        shapes.dispose();
    }
}

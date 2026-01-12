package com.cascadingmelody.game.cascadingmelody;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.cascadingmelody.engine.defs.EntityDefDatabase;
import com.cascadingmelody.engine.defs.EntityDefsLoader;
import com.cascadingmelody.engine.entity.DefRefComponent;
import com.cascadingmelody.engine.entity.Entity;
import com.cascadingmelody.engine.entity.EntityFactory;
import com.cascadingmelody.engine.entity.EntityQueries;
import com.cascadingmelody.engine.entity.EntityStore;
import com.cascadingmelody.engine.entity.PhysicsComponent;
import com.cascadingmelody.engine.entity.PlayerComponent;
import com.cascadingmelody.engine.entity.StatsComponent;
import com.cascadingmelody.engine.entity.TransformComponent;
import com.cascadingmelody.engine.render.DebugRenderer;
import com.cascadingmelody.engine.systems.PlatformerCollision;
import com.cascadingmelody.engine.world.TiledMapAdapter;
import com.cascadingmelody.engine.world.TiledObject;

import java.util.ArrayList;
import java.util.List;

public final class CascadingMelodyScreen implements Screen {

    private OrthographicCamera camera;

    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;

    private final EntityStore entities = new EntityStore();
    private EntityFactory entityFactory;

    private final DebugRenderer debugRenderer = new DebugRenderer();

    private Entity player;


    private final List<Rectangle> solids = new ArrayList<>();


    private final float gravity = -1400f; //


    private float mapPixelWidth;
    private float mapPixelHeight;


    private int playerHp = 100;
    private float invincibleTimer = 0f;
    private final float invincibleDuration = 0.6f;


    private float spawnX = 0f;
    private float spawnY = 0f;

    @Override
    public void show() {
        map = new TmxMapLoader().load("maps/test.tmx");
        mapRenderer = new OrthogonalTiledMapRenderer(map);

        // Load entity defs from JSON
        EntityDefDatabase db = new EntityDefsLoader().load("defs/entities.json");
        entityFactory = new EntityFactory(db);

        // Map size in pixels
        MapProperties p = map.getProperties();
        int wTiles = p.get("width", Integer.class);
        int hTiles = p.get("height", Integer.class);
        int tileW = p.get("tilewidth", Integer.class);
        int tileH = p.get("tileheight", Integer.class);
        mapPixelWidth = wTiles * (float) tileW;
        mapPixelHeight = hTiles * (float) tileH;

        // Camera init
        camera = new OrthographicCamera(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.position.set(mapPixelWidth / 2f, mapPixelHeight / 2f, 0f);
        camera.update();

        // Parse objects from Tiled
        TiledMapAdapter adapter = new TiledMapAdapter();

        // Entities
        List<TiledObject> entityObjects = adapter.parseRectObjects(map, "Entities");
        Gdx.app.log("Entities", "Found rectangles: " + entityObjects.size());
        for (TiledObject obj : entityObjects) {
            entities.add(entityFactory.fromTiled(obj));
        }

        // Solids
        List<TiledObject> solidObjects = adapter.parseRectObjects(map, "Solids");
        Gdx.app.log("Solids", "Found rectangles: " + solidObjects.size());
        solids.clear();
        for (TiledObject s : solidObjects) {
            solids.add(new Rectangle(s.x, s.y, s.w, s.h));
        }

        // Find player
        player = EntityQueries.findPlayer(entities);
        if (player == null) {
            Gdx.app.log("Player", "No player found. Add an entity with defId=player in Entities layer.");
        } else {
            PlayerComponent pc = player.get(PlayerComponent.class);
            Gdx.app.log("Player", "Spawned player id=" + pc.name);

            TransformComponent t = player.get(TransformComponent.class);
            PhysicsComponent ph = player.get(PhysicsComponent.class);

            // Save spawn point
            spawnX = t.x;
            spawnY = t.y;

            camera.position.set(t.x + ph.w / 2f, t.y + ph.h / 2f, 0f);
            clampCameraToMap();
            camera.update();

            // Reset HP
            playerHp = 100;
            invincibleTimer = 0f;
            Gdx.app.log("HP", "Player HP=" + playerHp);
        }
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (player != null) {

            if (invincibleTimer > 0f) {
                invincibleTimer -= delta;
                if (invincibleTimer < 0f) invincibleTimer = 0f;
            }

            updatePlayer(delta);
            updateSlimes(delta);
            checkHazardDamage();

        }

        camera.update();

        mapRenderer.setView(camera);
        mapRenderer.render();

        debugRenderer.render(camera, entities);
    }

    private void updateSlimes(float delta) {
        for (Entity e : entities.all()) {
            if (e == player) continue;

            DefRefComponent def = e.get(DefRefComponent.class);
            if (def == null) continue;
            if (!"slime".equalsIgnoreCase(def.defId)) continue;


            TransformComponent t = e.get(TransformComponent.class);
            PhysicsComponent ph = e.get(PhysicsComponent.class);
            StatsComponent st = e.get(StatsComponent.class);


            if (!ph.hasPatrol) continue;

            float speed = (st.moveSpeed > 0f) ? st.moveSpeed : 90f;


            if (t.vx == 0f) t.vx = +speed;


            float leftBound = ph.patrolMinX;
            float rightBound = ph.patrolMaxX - ph.w; // keep body inside bounds

            if (t.x <= leftBound) t.vx = +Math.abs(speed);
            if (t.x >= rightBound) t.vx = -Math.abs(speed);


            t.vy += gravity * delta;

            Rectangle body = new Rectangle(t.x, t.y, ph.w, ph.h);


            body.x += t.vx * delta;
            float oldX = body.x;
            PlatformerCollision.resolveX(body, solids);

            // If X collision happened , reverse direction
            if (body.x != oldX) {
                t.vx = -t.vx;
            }


            body.y += t.vy * delta;
            boolean[] groundedOut = new boolean[1];
            t.vy = PlatformerCollision.resolveY(body, t.vy, solids, groundedOut);
            t.grounded = groundedOut[0];


            t.x = body.x;
            t.y = body.y;


            if (t.x < leftBound) t.x = leftBound;
            if (t.x > rightBound) t.x = rightBound;
        }
    }


    private void updatePlayer(float delta) {
        TransformComponent t = player.get(TransformComponent.class);
        PhysicsComponent ph = player.get(PhysicsComponent.class);
        StatsComponent stats = player.get(StatsComponent.class);

        // Defaults if JSON forgot fields
        float moveSpeed = (stats != null && stats.moveSpeed > 0f) ? stats.moveSpeed : 260f;
        float jumpSpeed = (stats != null && stats.jumpSpeed > 0f) ? stats.jumpSpeed : 520f;

        // Horizontal input
        float desiredVx = 0f;
        boolean left = Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A);
        boolean right = Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D);
        if (left) desiredVx -= moveSpeed;
        if (right) desiredVx += moveSpeed;

        // Jump (only if grounded)
        boolean jumpPressed =
            Gdx.input.isKeyJustPressed(Input.Keys.SPACE) ||
                Gdx.input.isKeyJustPressed(Input.Keys.UP) ||
                Gdx.input.isKeyJustPressed(Input.Keys.W);

        if (jumpPressed && t.grounded) {
            t.vy = jumpSpeed;
            t.grounded = false;
        }

        // Apply physics
        t.vx = desiredVx;
        t.vy += gravity * delta;

        Rectangle body = new Rectangle(t.x, t.y, ph.w, ph.h);

        // Move X then resolve
        body.x += t.vx * delta;
        PlatformerCollision.resolveX(body, solids);

        // Move Y then resolve
        body.y += t.vy * delta;
        boolean[] groundedOut = new boolean[1];
        t.vy = PlatformerCollision.resolveY(body, t.vy, solids, groundedOut);
        t.grounded = groundedOut[0];

        // Commit
        t.x = body.x;
        t.y = body.y;

        clampPlayerToMap(t, ph);

        // Camera follow + clamp
        camera.position.set(t.x + ph.w / 2f, t.y + ph.h / 2f, 0f);
        clampCameraToMap();

        // Optional debug key: respawn manually
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            respawnPlayer();
        }
    }


    private void checkHazardDamage() {
        if (invincibleTimer > 0f) return;

        TransformComponent pt = player.get(TransformComponent.class);
        PhysicsComponent pph = player.get(PhysicsComponent.class);
        Rectangle playerRect = new Rectangle(pt.x, pt.y, pph.w, pph.h);

        for (Entity e : entities.all()) {
            if (e == player) continue;

            StatsComponent st = e.get(StatsComponent.class);
            if (st == null || st.damage <= 0) continue;

            TransformComponent et = e.get(TransformComponent.class);
            PhysicsComponent eph = e.get(PhysicsComponent.class);
            if (et == null || eph == null) continue;

            Rectangle otherRect = new Rectangle(et.x, et.y, eph.w, eph.h);

            if (playerRect.overlaps(otherRect)) {
                applyDamage(st.damage);
                return;
            }
        }
    }


    private void applyDamage(int amount) {
        playerHp -= amount;
        if (playerHp < 0) playerHp = 0;

        invincibleTimer = invincibleDuration;

        Gdx.app.log("HP", "Player took " + amount + " damage. HP=" + playerHp);

        if (playerHp <= 0) {
            Gdx.app.log("HP", "Player died -> respawn");
            respawnPlayer();
            playerHp = 100;
            Gdx.app.log("HP", "Player HP reset to " + playerHp);
        }
    }

    private void respawnPlayer() {
        TransformComponent t = player.get(TransformComponent.class);
        t.x = spawnX;
        t.y = spawnY;
        t.vx = 0f;
        t.vy = 0f;
        t.grounded = false;


        invincibleTimer = 1.0f;

        PhysicsComponent ph = player.get(PhysicsComponent.class);
        camera.position.set(t.x + ph.w / 2f, t.y + ph.h / 2f, 0f);
        clampCameraToMap();
    }

    private void clampPlayerToMap(TransformComponent t, PhysicsComponent ph) {
        float maxX = mapPixelWidth - ph.w;
        float maxY = mapPixelHeight - ph.h;

        if (t.x < 0f) t.x = 0f;
        if (t.y < 0f) t.y = 0f;
        if (t.x > maxX) t.x = maxX;
        if (t.y > maxY) t.y = maxY;

        if (t.y == 0f && t.vy < 0f) {
            t.vy = 0f;
            t.grounded = true;
        }
    }

    private void clampCameraToMap() {
        float halfW = camera.viewportWidth / 2f;
        float halfH = camera.viewportHeight / 2f;

        float targetX = camera.position.x;
        float targetY = camera.position.y;

        if (mapPixelWidth <= camera.viewportWidth) {
            targetX = mapPixelWidth / 2f;
        } else {
            float minX = halfW;
            float maxX = mapPixelWidth - halfW;
            if (targetX < minX) targetX = minX;
            if (targetX > maxX) targetX = maxX;
        }

        if (mapPixelHeight <= camera.viewportHeight) {
            targetY = mapPixelHeight / 2f;
        } else {
            float minY = halfH;
            float maxY = mapPixelHeight - halfH;
            if (targetY < minY) targetY = minY;
            if (targetY > maxY) targetY = maxY;
        }

        camera.position.set(targetX, targetY, 0f);
    }

    @Override
    public void resize(int width, int height) {
        if (camera == null) return;
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        clampCameraToMap();
        camera.update();
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        debugRenderer.dispose();
        mapRenderer.dispose();
        map.dispose();
    }
}

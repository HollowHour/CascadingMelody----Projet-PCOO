package com.cascadingmelody.engine.world;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class TiledMapAdapter {

    public List<TiledObject> parseRectObjects(TiledMap map, String layerName) {
        List<TiledObject> out = new ArrayList<>();

        MapLayer layer = map.getLayers().get(layerName);
        if (layer == null) {
            return out;
        }

        for (MapObject obj : layer.getObjects()) {
            if (!(obj instanceof RectangleMapObject)) continue;

            RectangleMapObject r = (RectangleMapObject) obj;

            String name = obj.getName() == null ? "" : obj.getName();
            String type = obj.getProperties().get("type", String.class);

            if (type == null) type = "";


            float x = r.getRectangle().x;
            float y = r.getRectangle().y;
            float w = r.getRectangle().width;
            float h = r.getRectangle().height;

            Map<String, String> props = new HashMap<>();
            MapProperties mp = obj.getProperties();
            java.util.Iterator<String> it = mp.getKeys();
            while (it.hasNext()) {
                String key = it.next();
                Object value = mp.get(key);
                if (value != null) {
                    props.put(key, String.valueOf(value));
                }
            }


            out.add(new TiledObject(name, type, x, y, w, h, props));
        }

        return out;
    }
}

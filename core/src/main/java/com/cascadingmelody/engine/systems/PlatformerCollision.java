package com.cascadingmelody.engine.systems;

import com.badlogic.gdx.math.Rectangle;

import java.util.List;

public final class PlatformerCollision {
    private PlatformerCollision() {}


    public static float resolveX(Rectangle body, List<Rectangle> solids) {
        for (Rectangle s : solids) {
            if (!body.overlaps(s)) continue;


            float overlapLeft = (s.x + s.width) - body.x;
            float overlapRight = (body.x + body.width) - s.x;

            if (overlapLeft < overlapRight) {
                body.x += overlapLeft;
                return 0f;
            } else {
                body.x -= overlapRight;
                return 0f;
            }
        }
        return body.x;
    }


    public static float resolveY(Rectangle body, float vy, List<Rectangle> solids, boolean[] groundedOut) {
        groundedOut[0] = false;

        for (Rectangle s : solids) {
            if (!body.overlaps(s)) continue;

            // Coming down onto solid
            if (vy < 0f) {
                float pushUp = (s.y + s.height) - body.y;
                body.y += pushUp;
                groundedOut[0] = true;
                return 0f;
            }

            // Moving up into solid
            if (vy > 0f) {
                float pushDown = (body.y + body.height) - s.y;
                body.y -= pushDown;
                return 0f;
            }

            // push out upward
            float pushUp = (s.y + s.height) - body.y;
            body.y += pushUp;
            groundedOut[0] = true;
            return 0f;
        }

        return vy;
    }
}

package com.cascadingmelody.engine.entity;

public final class TransformComponent implements Component {
    public float x;
    public float y;
    public float vx;
    public float vy;

    public boolean grounded;

    public TransformComponent(float x, float y) {
        this.x = x;
        this.y = y;
        this.vx = 0f;
        this.vy = 0f;
        this.grounded = false;
    }
}

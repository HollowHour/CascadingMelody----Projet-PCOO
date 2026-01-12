package com.cascadingmelody.engine.entity;

public final class PhysicsComponent implements Component {
    public float w;
    public float h;


    public boolean hasPatrol = false;
    public float patrolMinX = 0f;
    public float patrolMaxX = 0f;

    public PhysicsComponent(float w, float h) {
        this.w = w;
        this.h = h;
    }
}

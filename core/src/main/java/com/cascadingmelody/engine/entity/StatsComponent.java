package com.cascadingmelody.engine.entity;

public final class StatsComponent implements Component {
    public float moveSpeed;
    public float jumpSpeed;
    public int damage;

    public StatsComponent(float moveSpeed, float jumpSpeed, int damage) {
        this.moveSpeed = moveSpeed;
        this.jumpSpeed = jumpSpeed;
        this.damage = damage;
    }
}

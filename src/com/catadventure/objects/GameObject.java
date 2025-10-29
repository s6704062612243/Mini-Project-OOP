package com.catadventure.objects;

import java.awt.Graphics;
import java.awt.Rectangle;

public abstract class GameObject {
    protected float x, y;
    
    public GameObject(float x, float y) {
        this.x = x;
        this.y = y;
    }
    
    public abstract void update();
    public abstract void draw(Graphics g);
    public abstract Rectangle getHitbox();
    
    public float getX() { return x; }
    public float getY() { return y; }
    public void setX(float x) { this.x = x; }
    public void setY(float y) { this.y = y; }
}

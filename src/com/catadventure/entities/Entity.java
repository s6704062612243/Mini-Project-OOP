package com.catadventure.entities;

/**
 * Entity.java
 * - คลาสแม่สำหรับ Player และ Enemies
 * - เก็บข้อมูลพื้นฐาน เช่น ตำแหน่ง
 */
public abstract class Entity {
    
    protected float x, y; // ใช้ float เพื่อการเคลื่อนที่ที่นุ่มนวล
    protected int width, height; // (ยังไม่ได้ใช้ แต่มีไว้ก่อน)

    public Entity(float x, float y) {
        this.x = x;
        this.y = y;
    }
}
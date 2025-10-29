package com.catadventure.objects; // อยู่ใน package objects

import com.catadventure.entities.Entity; // สืบทอดจาก Entity
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class Fish extends Entity {

    private BufferedImage image;
    private int width = 32;  // ขนาดของปลา (ปรับตามรูป)
    private int height = 32; // ขนาดของปลา (ปรับตามรูป)

    // ตัวแปรสำหรับแอนิเมชันลอย (ถ้าต้องการ)
    private float floatStartY;
    private float floatAmplitude = 3; // ระยะลอยขึ้นลง (พิกเซล)
    private float floatSpeed = 0.05f; // ความเร็วในการลอย
    private float floatAngle = 0;   // มุมปัจจุบัน (สำหรับ sine wave)


    public Fish(float x, float y) {
        super(x, y); // เรียก Constructor ของ Entity
        this.floatStartY = y; // เก็บตำแหน่ง Y เริ่มต้น
        loadImage("fish.png"); // โหลดปลาปกติ
    }
    
    public Fish(float x, float y, boolean isNightLevel) {
        super(x, y);
        this.floatStartY = y;
        // เลือกรูปตามด่าน
        if (isNightLevel) {
            loadImage("fish_glow.png"); // ปลาเรืองแสงสำหรับด่านกลางคืน
        } else {
            loadImage("fish.png"); // ปลาปกติ
        }
    }

    private void loadImage(String fileName) {
        try {
            image = ImageIO.read(new File("../res/images/objects/" + fileName));
            System.out.println("Fish image loaded: " + fileName);
        } catch (Exception e) {
            System.err.println("ERROR: Could not load fish image: " + fileName);
            e.printStackTrace();
        }
    }

    // เมธอดอัปเดต (สำหรับแอนิเมชันลอย)
    public void update() {
        // คำนวณตำแหน่ง Y ใหม่โดยใช้ฟังก์ชัน sine
        floatAngle += floatSpeed;
        y = floatStartY + (float) (Math.sin(floatAngle) * floatAmplitude);
    }

    // เมธอดวาด
    public void draw(Graphics g) {
        if (image != null) {
            // วาดรูปปลาที่ตำแหน่ง x, y
            g.drawImage(image, (int) x, (int) y, width, height, null);

            // (Optional: วาด Hitbox สำหรับ Debug)
            // java.awt.Color oldColor = g.getColor(); g.setColor(java.awt.Color.GREEN);
            // Rectangle r = getHitbox(); g.drawRect(r.x, r.y, r.width, r.height); g.setColor(oldColor);
        }
    }

    // เมธอดคืนค่า Hitbox (ใช้ขนาดเดียวกับที่วาด)
    public Rectangle getHitbox() {
        return new Rectangle((int) x, (int) y, width, height);
    }
}
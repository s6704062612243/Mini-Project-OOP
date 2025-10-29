package com.catadventure.objects; // อยู่ใน package objects

import com.catadventure.entities.Entity; // สืบทอดจาก Entity
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.awt.Rectangle;

public class SpikeTrap extends Entity {

    private BufferedImage image;
    private int width = 32;  // ขนาดหนาม (ปรับตามรูป)
    private int height = 16; // ขนาดหนาม (อาจจะเตี้ยกว่าช่อง)

    public SpikeTrap(float x, float y) {
        super(x, y); // เรียก Constructor ของ Entity
        loadImage();
    }

    private void loadImage() {
        try {
            image = ImageIO.read(new File("../res/images/objects/spikes.png"));
            System.out.println("Spike trap image loaded!");
        } catch (Exception e) {
            System.err.println("ERROR: Could not load spike trap image!");
            e.printStackTrace();
        }
    }

    // วาดหนาม
    public void draw(Graphics g) {
        if (image != null) {
            g.drawImage(image, (int) this.x, (int) this.y, width, height, null);
        }
    }

    // คืนค่า Hitbox (อาจจะเล็กกว่าที่วาดเล็กน้อย)
    public Rectangle getHitbox() {
        int hitboxWidth = width - 4; // เล็กกว่านิดหน่อย
        int hitboxHeight = height - 4;
        int hitboxX = (int) this.x + 2;
        int hitboxY = (int) this.y + 2;
        return new Rectangle(hitboxX, hitboxY, hitboxWidth, hitboxHeight);
    }
}
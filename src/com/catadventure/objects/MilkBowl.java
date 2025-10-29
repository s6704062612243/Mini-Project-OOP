package com.catadventure.objects; // <<< 1. แก้ไข Package ให้ถูกต้อง

// <<< 2. ตรวจสอบ Import (Entity ควรจะอยู่ใน entities)
import com.catadventure.entities.Entity;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class MilkBowl extends Entity {
    private BufferedImage image;
    private static final int MILK_BOWL_WIDTH = 32; // ปรับขนาดตามรูป  
    private static final int MILK_BOWL_HEIGHT = 24; // ปรับขนาดตามรูป

    public MilkBowl(float x, float y) {
        super(x, y); // เรียก Constructor ของ Entity เพื่อกำหนดค่า x, y
        loadImage();
    }

    private void loadImage() {
        try {
            image = ImageIO.read(new File("../res/images/objects/milk_bowl.png"));
            System.out.println("Milk bowl image loaded!");
        } catch (Exception e) {
            System.err.println("ERROR: Could not load milk bowl image: " + e.getMessage());
        }
    }

    public void update() {
        // ขณะนี้ยังไม่มีการอัปเดต แต่มีไว้เพื่อความสอดคล้อง
    }

    public void draw(Graphics g) {
        if (image != null) {
            g.drawImage(image, (int) x, (int) y, MILK_BOWL_WIDTH, MILK_BOWL_HEIGHT, null);
        }
    }

    public Rectangle getHitbox() {
        return new Rectangle((int) x, (int) y, MILK_BOWL_WIDTH, MILK_BOWL_HEIGHT);
    }

    // (MilkBowl ไม่ต้องมีเมธอด update())
}
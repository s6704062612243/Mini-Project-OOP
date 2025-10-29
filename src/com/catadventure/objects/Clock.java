package com.catadventure.objects;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class Clock extends GameObject {
    
    private static final int CLOCK_WIDTH = 32;
    private static final int CLOCK_HEIGHT = 32;
    private BufferedImage clockImage;
    private int timeBonus = 10; // เพิ่มเวลา 10 วินาที
    
    public Clock(float x, float y) {
        super(x, y);
        loadImage();
    }
    
    public Clock(float x, float y, int timeBonus) {
        super(x, y);
        this.timeBonus = timeBonus;
        loadImage();
    }
    
    private void loadImage() {
        try {
            clockImage = ImageIO.read(new File("../res/images/objects/clock.png"));
            System.out.println("Clock image loaded!");
        } catch (Exception e) {
            System.err.println("ERROR: Could not load clock image!");
            clockImage = null;
        }
    }
    
    public void update() {
        // อาจจะใส่ animation หมุนได้ในอนาคต
    }
    
    public void draw(Graphics g) {
        if (clockImage != null) {
            g.drawImage(clockImage, (int)x, (int)y, CLOCK_WIDTH, CLOCK_HEIGHT, null);
        } else {
            // Fallback: วาดสี่เหลี่ยมสีฟ้า
            g.setColor(java.awt.Color.CYAN);
            g.fillRect((int)x, (int)y, CLOCK_WIDTH, CLOCK_HEIGHT);
            g.setColor(java.awt.Color.WHITE);
            g.drawString("+T", (int)x + 5, (int)y + 20);
        }
    }
    
    public Rectangle getHitbox() {
        return new Rectangle((int)x, (int)y, CLOCK_WIDTH, CLOCK_HEIGHT);
    }
    
    public int getTimeBonus() {
        return timeBonus;
    }
}

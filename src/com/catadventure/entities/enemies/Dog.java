package com.catadventure.entities.enemies;

import com.catadventure.entities.Entity;
import com.catadventure.levels.LevelManager;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class Dog extends Entity {

    // --- (Animation, AI, Speed เหมือนเดิม) ---
    private BufferedImage[] walkAnim;
    private int animTick = 0, animIndex = 0;
    private final int ANIM_SPEED = 10;
    private float walkSpeed = 1.5f; 
    private boolean facingRight = true;
    private float patrolMinX, patrolMaxX;
    
    // --- ตัวแปรสำหรับแรงโน้มถ่วง ---
    private float velocityY = 0;
    private final float GRAVITY = 0.5f;
    private final float MAX_FALL_SPEED = 10f;
    private boolean onGround = false;
    private LevelManager levelManager; 

    // <<< (แก้ไข) ขนาดใหม่ที่สมดุลกับแมว 64x64 >>>
    
    // ขนาดที่วาด (Draw Size) - (อัตราส่วน 270x190)
    private final int DRAW_WIDTH = 70; // <<< เปลี่ยนจาก 136
    private final int DRAW_HEIGHT = 50; // <<< เปลี่ยนจาก 96
    
    // ขนาดฮิตบ็อกซ์ (Hitbox Size) - เล็กกว่าขนาดที่วาด
    private final int HITBOX_WIDTH = 30; // <<< เปลี่ยนจาก 100
    private final int HITBOX_HEIGHT = 20; // <<< เปลี่ยนจาก 80
    
    // ตำแหน่งชดเชย (Offset)
    private final int HITBOX_OFFSET_X = (DRAW_WIDTH - HITBOX_WIDTH) / 2; // (114-90)/2 = 12
    private final int HITBOX_OFFSET_Y = (DRAW_HEIGHT - HITBOX_HEIGHT) / 2; // (80-70)/2 = 5


    public Dog(float x, float y, float patrolMinX, float patrolMaxX, LevelManager levelManager) {
        super(x, y);
        this.patrolMinX = patrolMinX;
        this.patrolMaxX = patrolMaxX;
        this.levelManager = levelManager;
        loadAnimations();
    }

    private void loadAnimations() {
        // ... (โค้ด loadAnimations ของคุณเหมือนเดิม) ...
        try {
            walkAnim = new BufferedImage[4];
            walkAnim[0] = ImageIO.read(new File("../res/images/enemies/dog/walk/walk_1.png"));
            walkAnim[1] = ImageIO.read(new File("../res/images/enemies/dog/walk/walk_2.png"));
            walkAnim[2] = ImageIO.read(new File("../res/images/enemies/dog/walk/walk_3.png"));
            walkAnim[3] = ImageIO.read(new File("../res/images/enemies/dog/walk/walk_4.png"));
            System.out.println("Dog sprites loaded!");
        } catch (Exception e) {
            System.err.println("ERROR: Could not load dog sprites!");
            e.printStackTrace();
        }
    }

    private void updateAnimation() {
        // ... (โค้ด updateAnimation ของคุณเหมือนเดิม) ...
        animTick++;
        if (animTick >= ANIM_SPEED) {
            animTick = 0;
            if (walkAnim != null) {
                animIndex = (animIndex + 1) % walkAnim.length;
            }
        }
    }

    public void update() {
        updateAnimation();
        
        // ใช้แรงโน้มถ่วง
        velocityY += GRAVITY;
        if (velocityY > MAX_FALL_SPEED) {
            velocityY = MAX_FALL_SPEED;
        }
        
        // เคลื่อนที่ตามแนวนอน
        float nextX = x;
        if (facingRight) {
            nextX += walkSpeed;
        } else {
            nextX -= walkSpeed;
        }
        
        // เช็คว่าตำแหน่งใหม่มีพื้นรองรับหรือไม่
        if (levelManager != null) {
            // เช็คว่ามีพื้นข้างหน้าหรือไม่ (เช็คที่มุมล่างของหมา)
            float checkX = facingRight ? (nextX + DRAW_WIDTH) : nextX;
            float checkY = y + DRAW_HEIGHT + 2; // เช็คด้านล่างนิดหน่อย
            
            boolean hasGroundAhead = levelManager.isTileSolid(checkX, checkY, 800, 600);
            
            // ถ้าไม่มีพื้นข้างหน้า ให้เปลี่ยนทิศทาง (ไม่ให้ตกจากแพลตฟอร์ม)
            if (!hasGroundAhead && onGround) {
                facingRight = !facingRight;
            } else {
                // มีพื้นรองรับ เช็คว่าชนขอบหรือไม่
                if (facingRight && nextX >= patrolMaxX) {
                    facingRight = false;
                } else if (!facingRight && nextX <= patrolMinX) {
                    facingRight = true;
                } else {
                    x = nextX; // อัปเดตตำแหน่ง X
                }
            }
        } else {
            // ถ้าไม่มี levelManager ใช้วิธีเดิม
            if (facingRight) {
                x += walkSpeed;
                if (x >= patrolMaxX) {
                    facingRight = false;
                }
            } else {
                x -= walkSpeed;
                if (x <= patrolMinX) {
                    facingRight = true;
                }
            }
        }
        
        // อัปเดตตำแหน่ง Y ด้วยแรงโน้มถ่วง
        updateVerticalPosition();
    }
    
    private void updateVerticalPosition() {
        if (levelManager == null) return;
        
        float newY = y + velocityY;
        
        // เช็คการชนพื้น (เช็คที่มุมล่างซ้ายและขวา)
        float bottomY = newY + DRAW_HEIGHT;
        float leftX = x + HITBOX_OFFSET_X;
        float rightX = x + HITBOX_OFFSET_X + HITBOX_WIDTH;
        
        boolean hitGround = levelManager.isTileSolid(leftX, bottomY, 800, 600) ||
                           levelManager.isTileSolid(rightX, bottomY, 800, 600);
        
        if (hitGround && velocityY > 0) {
            // วางตัวบนพื้น
            int tileRow = (int)(bottomY / LevelManager.TILE_SIZE);
            y = tileRow * LevelManager.TILE_SIZE - DRAW_HEIGHT;
            velocityY = 0;
            onGround = true;
        } else {
            y = newY;
            if (velocityY != 0) {
                onGround = false;
            }
        }
    }

    // <<< (แก้ไข) เมธอดวาด (ใช้ตัวเลขใหม่) >>>
    public void draw(Graphics g) {
        BufferedImage currentFrame = null;
        if (walkAnim != null && walkAnim.length > 0) {
            currentFrame = walkAnim[animIndex];
        }

        if (currentFrame != null) {
            int dx1, dy1, dx2, dy2;
            // อ่านขนาดจริง (270x190)
            int sx1 = 0, sy1 = 0, sx2 = currentFrame.getWidth(), sy2 = currentFrame.getHeight();
            
            // ใช้ขนาดวาดใหม่ (80)
            dy1 = (int) y;
            dy2 = (int) y + DRAW_HEIGHT; 

            // ใช้ขนาดวาดใหม่ (114)
            if (facingRight) {
                dx1 = (int) x;
                dx2 = (int) x + DRAW_WIDTH;
            } else {
                dx1 = (int) x + DRAW_WIDTH;
                dx2 = (int) x;
            }
            // ย่อรูป 270x190 $\rightarrow$ 114x80
            g.drawImage(currentFrame, dx1, dy1, dx2, dy2, sx1, sy1, sx2, sy2, null);
            
            // (เอา // ออก ถ้าอยากเห็นกล่องสีแดง)
            // g.setColor(Color.RED);
            // Rectangle r = getHitbox();
            // g.drawRect(r.x, r.y, r.width, r.height);
        }
    }

    // <<< (แก้ไข) เมธอด GetHitbox (ใช้ตัวเลขใหม่) >>>
    public Rectangle getHitbox() {
        return new Rectangle(
            (int) x + HITBOX_OFFSET_X, 
            (int) y + HITBOX_OFFSET_Y, 
            HITBOX_WIDTH, 
            HITBOX_HEIGHT
        );
    }
}
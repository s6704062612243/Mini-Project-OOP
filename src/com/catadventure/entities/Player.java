package com.catadventure.entities;

import com.catadventure.levels.LevelManager; // สำหรับเช็กการชนกับด่าน
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO; // สำหรับ Hitbox (กล่องชน)

public class Player extends Entity {

    // --- ส่วนของแอนิเมชัน ---
    private BufferedImage[] idleAnim, walkAnim, jumpAnim, hitAnim; // เก็บรูปแต่ละท่า
    private int animTick = 0, animIndex = 0; // ตัวนับสำหรับเปลี่ยนเฟรมแอนิเมชัน
    private final int ANIM_SPEED = 20; // ความเร็วแอนิเมชัน (เลขมาก = ช้าลง)

    // --- ส่วนของสถานะ (State) ---
    private int playerState; // สถานะปัจจุบันของแมว
    public static final int IDLE = 0;    // ยืนนิ่ง
    public static final int WALKING = 1; // กำลังเดิน
    public static final int JUMPING = 2; // กำลังกระโดด/ลอย
    public static final int HIT = 3;     // กำลังโดนโจมตี (สตั้น)

    // --- ส่วนของการเคลื่อนไหว ---
    private boolean isMovingLeft = false, isMovingRight = false; // เก็บว่ากดปุ่มซ้าย/ขวาค้างไว้ไหม
    private float walkSpeed = 2.0f; // ความเร็วในการเดิน (พิกเซลต่อเฟรม)
    private float gravity = 0.5f;   // แรงโน้มถ่วง (ดึงลงต่อเฟรม)
    private float ySpeed = 0;       // ความเร็วแนวดิ่งปัจจุบัน (บวก = ลง, ลบ = ขึ้น)
    private boolean onGround = false; // สถานะว่ายืนอยู่บนพื้นหรือไม่

    // --- ส่วนของทิศทางและขนาด ---
    private boolean facingRight = true; // ทิศทางที่หันหน้า (true = ขวา, false = ซ้าย)
    private int playerWidth = 40;       // ความกว้างตอนวาด (แก้กลับเป็น 64)
    private int playerHeight = 40;      // ความสูงตอนวาด (แก้กลับเป็น 64)

    // --- ส่วนของพลังชีวิตและอมตะ ---
    private int maxHealth = 3;          // พลังชีวิตสูงสุด
    private int health;                 // พลังชีวิตปัจจุบัน
    private boolean invincible = false; // สถานะอมตะ (กระพริบ)
    private int invincibleTick = 0;     // ตัวนับเวลาอมตะ
    private final int INVINCIBLE_DURATION = 90; // ระยะเวลาอมตะ/สตั้น (เฟรม)

    // --- ส่วนของการชนกับด่าน ---
    private LevelManager levelManager; // อ้างอิงไปยังข้อมูลแผนที่ด่าน

    // --- Constructor (ตัวสร้าง Player) ---
    public Player(float x, float y, LevelManager levelManager) {
        super(x, y); // เรียก Constructor ของ Entity (คลาสแม่)
        this.levelManager = levelManager; // เก็บ LevelManager ที่ส่งเข้ามา
        this.health = maxHealth;          // เริ่มต้นเลือดเต็ม
        this.playerState = IDLE;          // เริ่มต้นที่ท่ายืนนิ่ง
        loadAnimations();                 // โหลดรูปภาพแอนิเมชัน
    }

    // --- เมธอดโหลดรูปภาพแอนิเมชัน ---
    private void loadAnimations() {
        try {
            idleAnim = new BufferedImage[1];
            idleAnim[0] = ImageIO.read(new File("../res/images/player/idle/idle_1.png"));
            // idleAnim[1] = ImageIO.read(new File("../res/images/player/idle/idle_2.png"));
            walkAnim = new BufferedImage[4];
            walkAnim[0] = ImageIO.read(new File("../res/images/player/walk/walk_1.png"));
            walkAnim[1] = ImageIO.read(new File("../res/images/player/walk/walk_2.png"));
            walkAnim[2] = ImageIO.read(new File("../res/images/player/walk/walk_3.png"));
            walkAnim[3] = ImageIO.read(new File("../res/images/player/walk/walk_4.png"));
            jumpAnim = new BufferedImage[2];
            jumpAnim[0] = ImageIO.read(new File("../res/images/player/jump/jump_1.png"));
            jumpAnim[1] = ImageIO.read(new File("../res/images/player/jump/jump_2.png"));
            hitAnim = new BufferedImage[4];
            hitAnim[0] = ImageIO.read(new File("../res/images/player/hit/hit_1.png"));
            hitAnim[1] = ImageIO.read(new File("../res/images/player/hit/hit_2.png"));
            hitAnim[2] = ImageIO.read(new File("../res/images/player/hit/hit_3.png"));
            hitAnim[3] = ImageIO.read(new File("../res/images/player/hit/hit_4.png"));
            System.out.println("Player sprites loaded successfully!"); // โหลดรูปแมวสำเร็จ!
        } catch (Exception e) {
            System.err.println("FATAL ERROR: Could not load player sprites!"); // โหลดรูปแมวไม่สำเร็จ!
            System.err.println("Check folder structure and file names in res/images/player/..."); // ตรวจสอบ Path และชื่อไฟล์
            e.printStackTrace(); // แสดง Error อย่างละเอียด
        }
    }

    // --- (1) เมธอดอัปเดตตำแหน่งและการเคลื่อนไหว (ถูกเรียก "ก่อน" เช็กชน) ---
    public void updatePositionAndMovement(int screenWidth, int screenHeight) {

        float dx = 0; // การเปลี่ยนแปลง X
        // --- A. คำนวณการเคลื่อนไหวแนวนอน (ถ้าไม่เจ็บ/สตั้น) ---
        if (playerState != HIT) {
            if (isMovingLeft && !isMovingRight) {
                dx = -walkSpeed;
                facingRight = false;
            } else if (isMovingRight && !isMovingLeft) {
                dx = +walkSpeed;
                facingRight = true;
            }
        }

        // --- B. คำนวณแรงโน้มถ่วง ---
        if (!onGround) {
            ySpeed += gravity;
            float maxFallSpeed = 10.0f;
            if (ySpeed > maxFallSpeed) {
                ySpeed = maxFallSpeed;
            }
        }

        // --- C. ตรวจสอบการชน (Collision Detection) ---
        // --- C.1 เช็กชนแนวนอน ---
        float nextX = x + dx;
        if (dx != 0) {
            if (canMoveTo(nextX, y, playerWidth, playerHeight, screenWidth, screenHeight)) {
                x = nextX;
            } else {
                if (dx > 0) { // ชนขวา
                    x = (int) ((nextX + playerWidth) / LevelManager.TILE_SIZE) * LevelManager.TILE_SIZE - playerWidth;
                } else { // ชนซ้าย
                    x = (int) (nextX / LevelManager.TILE_SIZE + 1) * LevelManager.TILE_SIZE;
                }
            }
        }

        // --- C.2 เช็กชนแนวดิ่ง ---
        float nextY = y + ySpeed;
        boolean checkGroundBelow = !canMoveTo(x, y + 1, playerWidth, playerHeight, screenWidth, screenHeight); // เช็กก่อนขยับ

        if (ySpeed > 0) { // ตก
            if (!canMoveTo(x, nextY, playerWidth, playerHeight, screenWidth, screenHeight)) { // ชนพื้น
                onGround = true;
                y = (int) ((nextY + playerHeight) / LevelManager.TILE_SIZE) * LevelManager.TILE_SIZE - playerHeight;
                ySpeed = 0;
            } else { // ยังไม่ชน
                y = nextY;
                onGround = false;
            }
        } else if (ySpeed < 0) { // ขึ้น
            onGround = false;
            if (!canMoveTo(x, nextY, playerWidth, playerHeight, screenWidth, screenHeight)) { // ชนเพดาน
                y = (int) (nextY / LevelManager.TILE_SIZE + 1) * LevelManager.TILE_SIZE;
                ySpeed = 0;
            } else { // ยังไม่ชน
                y = nextY;
            }
        } else { // ySpeed == 0
            if (onGround && !checkGroundBelow) { // เพิ่งตกขอบ
                onGround = false;
            } else if (checkGroundBelow) { // ยืนนิ่งๆ
                onGround = true;
            }
        }
    }

    // --- เมธอดตัวช่วย: เช็กชน ---
    private boolean canMoveTo(float nextX, float nextY, int width, int height, int screenWidth, int screenHeight) {
        if (levelManager == null) {
            return true; // ถ้าไม่มี LevelManager ก็ไม่ชน

        }
        if (levelManager.isTileSolid(nextX, nextY, screenWidth, screenHeight)) {
            return false; // บนซ้าย

        }
        if (levelManager.isTileSolid(nextX + width - 1, nextY, screenWidth, screenHeight)) {
            return false; // บนขวา

        }
        if (levelManager.isTileSolid(nextX, nextY + height - 1, screenWidth, screenHeight)) {
            return false; // ล่างซ้าย

        }
        if (levelManager.isTileSolid(nextX + width - 1, nextY + height - 1, screenWidth, screenHeight)) {
            return false; // ล่างขวา

        }
        return true;
    }

    // --- (2) เมธอดอัปเดตแอนิเมชันและสถานะ (ถูกเรียก "หลัง" เช็กชน) ---
    public void updateAnimationAndState() {
        // --- A. อัปเดตแอนิเมชัน ---
        animTick++;
        if (animTick >= ANIM_SPEED) {
            animTick = 0;
            int maxFrames = 0;
            switch (playerState) {
                case IDLE:
                    maxFrames = (idleAnim != null) ? idleAnim.length : 0;
                    break;
                case WALKING:
                    maxFrames = (walkAnim != null) ? walkAnim.length : 0;
                    break;
                case JUMPING:
                    maxFrames = (jumpAnim != null) ? jumpAnim.length : 0;
                    break;
                case HIT:
                    maxFrames = (hitAnim != null) ? hitAnim.length : 0;
                    break;
            }
            if (maxFrames > 0) {
                animIndex = (animIndex + 1) % maxFrames;
            }
        }

        // --- B. อัปเดตเวลาอมตะ ---
        if (invincible) {
            invincibleTick++;
            if (invincibleTick >= INVINCIBLE_DURATION) {
                invincible = false;
                invincibleTick = 0;
            }
        }

        // --- C. ตัดสินใจสถานะ ---
        if (playerState == HIT) {
            if (!invincible) { // จบสตั้น
                setPlayerState(IDLE);
            }
        } else { // ถ้าไม่เจ็บ
            if (!onGround) { // ลอยอยู่
                setPlayerState(JUMPING);
            } else { // อยู่บนพื้น
                if (isMovingLeft || isMovingRight) { // กดเดิน
                    setPlayerState(WALKING);
                } else { // ปล่อยปุ่ม
                    setPlayerState(IDLE);
                }
            }
        }
    }

    // --- เมธอดวาดตัวละคร ---
    public void draw(Graphics g) {
        if (invincible && invincibleTick % 20 < 10) {
            return; // กระพริบ
        }
        BufferedImage currentFrame = null;
        switch (playerState) {
            case IDLE:
                currentFrame = (idleAnim != null && idleAnim.length > 0) ? idleAnim[animIndex % idleAnim.length] : null;
                break;
            case WALKING:
                currentFrame = (walkAnim != null && walkAnim.length > 0) ? walkAnim[animIndex % walkAnim.length] : null;
                break;
            case JUMPING:
                currentFrame = (jumpAnim != null && jumpAnim.length > 0) ? jumpAnim[animIndex % jumpAnim.length] : null;
                break;
            case HIT:
                currentFrame = (hitAnim != null && hitAnim.length > 0) ? hitAnim[animIndex % hitAnim.length] : null;
                break;
        }

        if (currentFrame != null) {
            int drawX = (int) x;
            int drawY = (int) y;
            int width = playerWidth;
            int height = playerHeight;
            int sourceX1 = 0, sourceY1 = 0, sourceX2 = currentFrame.getWidth(), sourceY2 = currentFrame.getHeight();
            int destX1 = drawX, destY1 = drawY, destX2 = drawX + width, destY2 = drawY + height;

            if (!facingRight) { // พลิกรูป
                destX1 = drawX + width;
                destX2 = drawX;
            }

            g.drawImage(currentFrame, destX1, destY1, destX2, destY2, sourceX1, sourceY1, sourceX2, sourceY2, null);

        } else {
            // ถ้าโหลดรูปท่าปัจจุบันไม่ได้ ให้วาดกล่อง Error
            g.setColor(java.awt.Color.MAGENTA);
            g.fillRect((int) x, (int) y, playerWidth, playerHeight);
            g.setColor(java.awt.Color.WHITE);
            g.drawString("IMG?", (int) x + 10, (int) y + 30);
        }
    }

    // --- เมธอดเมื่อโดนโจมตี ---
    public void loseHealth() {
        if (!invincible) {
            health--;
            invincible = true;
            invincibleTick = 0;
            setPlayerState(HIT);
            isMovingLeft = false; // สตั้น
            isMovingRight = false;
            System.out.println("Player health: " + health);
        }
    }

    // --- เมธอดกระโดด ---
    public void jump() {
        if (onGround && playerState != HIT) { // เช็ก onGround และไม่เจ็บ
            ySpeed = -12.0f; // พลังกระโดด
            onGround = false; // เริ่มลอย
        }
    }

    // ... (ใน Player.java) ...
    public void addHealth(int amount) {
        health += amount;
        if (health > maxHealth) { // กันเลือดเกิน
            health = maxHealth;
        }
        System.out.println("Player health increased to: " + health);
    }

    // ... (ใน Player.java) ...
    public int getMaxHealth() {
        return maxHealth;
    }
// ...
// ...

    // --- Getters and Setters ---
    public int getPlayerState() {
        return playerState;
    }

    // <<< 10. เพิ่มเมธอดเช็กสถานะอมตะ >>>
    public boolean isInvincible() {
        return invincible;
    }

    // <<< 11. เพิ่มเมธอดสำหรับ "บังคับ" ให้อมตะ (ใช้กับกับดัก) >>>
    // durationFrames = ระยะเวลาอมตะ (หน่วยเป็นเฟรม)
    public void triggerInvincibility(int durationFrames) {
        if (!invincible) { // เริ่มอมตะได้ก็ต่อเมื่อยังไม่อมตะอยู่
            invincible = true;
            invincibleTick = INVINCIBLE_DURATION - durationFrames; // ตั้งเวลาให้นับถอยหลังจากช่วงสั้นๆ
            // (เรา Reuse ตัวแปร invincibleTick โดยเริ่มนับจากค่าที่ใกล้จะหมดเวลา)
            // (เช่น ถ้า INVINCIBLE_DURATION=90 แล้ว durationFrames=30, invincibleTick จะเริ่มที่ 60)
            System.out.println("Player triggered short invincibility!");
        }
    }

    public void setPlayerState(int newState) {
        if (this.playerState != newState) {
            this.playerState = newState;
            this.animTick = 0;
            this.animIndex = 0;
        }
    }

    public void setMovingLeft(boolean movingLeft) {
        this.isMovingLeft = movingLeft;
    }

    public void setMovingRight(boolean movingRight) {
        this.isMovingRight = movingRight;
    }

    public boolean isMovingLeft() {
        return isMovingLeft;
    }

    public boolean isMovingRight() {
        return isMovingRight;
    }

    public Rectangle getHitbox() {
        return new Rectangle((int) x, (int) y, playerWidth, playerHeight);
    }

    public int getHealth() {
        return health;
    }
}

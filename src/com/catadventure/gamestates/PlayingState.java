package com.catadventure.gamestates;

// --- Import คลาสที่จำเป็น ---
import com.catadventure.core.Game;                  // คลาสหลักของเกม
import com.catadventure.entities.Player;              // คลาสผู้เล่น
import com.catadventure.entities.enemies.Dog;       // คลาสศัตรู (หมา)
import com.catadventure.levels.LevelManager;        // คลาสจัดการด่าน
import com.catadventure.objects.Clock;                 // คลาสปลา (ของเก็บ)
import com.catadventure.objects.Fish;            // คลาสชามนม (ไอเทม)
import com.catadventure.objects.MilkBowl;               // คลาสนาฬิกา (ไอเทมเพิ่มเวลา)
import com.catadventure.objects.SpikeTrap;           // คลาสหนาม (กับดัก)
import java.awt.Color;         // สำหรับสร้าง List
import java.awt.Font;          // สำหรับวนลูปและลบใน List
import java.awt.Graphics;           // สำหรับวาดภาพ
import java.awt.event.KeyEvent;     // สำหรับรับ Input ปุ่มกด
import java.awt.image.BufferedImage;// สำหรับเก็บรูปภาพ
import java.io.File;       // สำหรับโหลดรูปภาพ
import java.io.IOException;                // สำหรับอ้างอิงไฟล์
import java.util.ArrayList;         // สำหรับดักจับ Error ตอนโหลดไฟล์
import java.util.Iterator;              // สำหรับกำหนดสี
import javax.imageio.ImageIO;               // สำหรับกำหนด Font
// --- สิ้นสุด Import ---

// คลาส PlayingState: จัดการทุกอย่างที่เกิดขึ้น "ขณะกำลังเล่นเกม"
public class PlayingState {

    // --- ตัวแปรเก็บ Object หลักๆ ในเกม ---
    private Player player;              // ตัวละครผู้เล่น (แมว)
    private ArrayList<Dog> dogs;        // List เก็บหมาศัตรู
    private LevelManager levelManager;  // ตัวจัดการด่าน (แพลตฟอร์ม, การชน)
    private BufferedImage levelBackground = null; // รูปฉากหลัง (เริ่มต้นเป็น null)
    private BufferedImage heartIcon;          // รูปไอคอนหัวใจ (UI)

    // --- ตัวแปรเก็บ Object ที่เก็บได้/กับดัก ---
    private ArrayList<Fish> fishes;     // List เก็บปลา
    private ArrayList<MilkBowl> milkBowls; // List เก็บชามนม
    private ArrayList<Clock> clocks;    // List เก็บนาฬิกา (เพิ่มเวลา)
    private ArrayList<SpikeTrap> spikeTraps; // List เก็บกับดักหนาม

    // --- ตัวแปรเกี่ยวกับคะแนนและเป้าหมาย ---
    private int score = 0;              // คะแนนปัจจุบัน
    private int maxFish;                // จำนวนปลาที่ต้องเก็บ (ขึ้นกับด่าน)

    // --- ตัวแปรเกี่ยวกับ Timer ---
    private int timeLeft = 60;          // เวลาเริ่มต้น (วินาที)
    private long lastSecondTime;        // เวลาล่าสุดที่นับวินาที
    private boolean timerActive = true; // Timer กำลังทำงานหรือไม่

    // --- ตัวแปร Game (สำหรับเรียกเปลี่ยน State) ---
    private Game game;                  // เก็บ reference ไปยัง Game object หลัก
    
    // --- ตัวแปรระบุด่าน ---
    private String levelFileName;       // ชื่อไฟล์ด่านปัจจุบัน

    // --- ค่าคงที่ขนาดหน้าจอ ---
    private final int SCREEN_WIDTH = 800;
    private final int SCREEN_HEIGHT = 600;

    // --- Constructor (เมธอดที่ทำงานตอนสร้าง PlayingState) ---
    public PlayingState(Game game, String levelFileName) { // รับ Game object และชื่อไฟล์ด่าน
        this.game = game; // เก็บ Game object ไว้
        this.levelFileName = levelFileName; // เก็บชื่อด่าน
        levelManager = new LevelManager(levelFileName); // สร้างตัวจัดการด่านพร้อมโหลดแผนที่
        player = new Player(100, 100, levelManager); // สร้าง Player พร้อม LevelManager

        initializeLevelObjects(levelFileName);  // สร้าง Objects ตามด่าน

        lastSecondTime = System.currentTimeMillis(); // ตั้งค่า Timer

        loadLevelAssets(levelFileName); // โหลด Assets ตามด่าน
    }
    
    // --- เมธอดสร้าง Objects ตามด่าน ---
    private void initializeLevelObjects(String levelFileName) {
        if (levelFileName.equals("level_1.txt")) {
            initializeLevel1();
        } else if (levelFileName.equals("level_2.txt")) {
            initializeLevel2();
        } else {
            // Default Level
            initializeLevel1();
        }
    }
    
    // --- Level 1 Setup (แมพเดิม แต่ปรับระยะให้โดดถึง) ---
    private void initializeLevel1() {
        maxFish = 6; // ต้องเก็บ 6 ตัวเพื่อผ่านด่าน
        
        // หมา (3 ตัว)
        dogs = new ArrayList<>();
        int dogHeight = 45;
        int groundRowY = 15 * LevelManager.TILE_SIZE;
        float groundDogY = groundRowY - dogHeight;
        
        // หมาบนพื้น 2 ตัว
        dogs.add(new Dog(200, groundDogY, 100, 400, levelManager));
        dogs.add(new Dog(600, groundDogY, 500, 750, levelManager));
        
        // หมาบนแพลตฟอร์ม 1 ตัว (แถว 5)
        dogs.add(new Dog(10 * LevelManager.TILE_SIZE, 5 * LevelManager.TILE_SIZE - dogHeight, 
                        9 * LevelManager.TILE_SIZE, 15 * LevelManager.TILE_SIZE, levelManager));
        
        // ปลา (6 ตัว - วางตามแพลตฟอร์ม)
        fishes = new ArrayList<>();
        int fishHeight = 24;
        fishes.add(new Fish(21 * LevelManager.TILE_SIZE, 3 * LevelManager.TILE_SIZE - fishHeight - 5, false)); // แถว 3
        fishes.add(new Fish(11 * LevelManager.TILE_SIZE, 5 * LevelManager.TILE_SIZE - fishHeight - 5, false)); // แถว 5
        fishes.add(new Fish(5 * LevelManager.TILE_SIZE, 7 * LevelManager.TILE_SIZE - fishHeight - 5, false));  // แถว 7
        fishes.add(new Fish(14 * LevelManager.TILE_SIZE, 9 * LevelManager.TILE_SIZE - fishHeight - 5, false)); // แถว 9
        fishes.add(new Fish(6 * LevelManager.TILE_SIZE, 11 * LevelManager.TILE_SIZE - fishHeight - 5, false)); // แถว 11
        fishes.add(new Fish(20 * LevelManager.TILE_SIZE, 13 * LevelManager.TILE_SIZE - fishHeight - 5, false)); // แถว 13
        
        // ชามนม (4 ชาม)
        milkBowls = new ArrayList<>();
        int milkHeight = 24;
        milkBowls.add(new MilkBowl(12 * LevelManager.TILE_SIZE, 5 * LevelManager.TILE_SIZE - milkHeight)); // แถว 5
        milkBowls.add(new MilkBowl(3 * LevelManager.TILE_SIZE, 7 * LevelManager.TILE_SIZE - milkHeight));  // แถว 7
        milkBowls.add(new MilkBowl(15 * LevelManager.TILE_SIZE, 9 * LevelManager.TILE_SIZE - milkHeight)); // แถว 9
        milkBowls.add(new MilkBowl(2 * LevelManager.TILE_SIZE, 13 * LevelManager.TILE_SIZE - milkHeight)); // แถว 13
        
        // นาฬิกา (3 อัน)
        clocks = new ArrayList<>();
        int clockHeight = 32;
        clocks.add(new Clock(23 * LevelManager.TILE_SIZE, 3 * LevelManager.TILE_SIZE - clockHeight, 10));  // แถว 3
        clocks.add(new Clock(13 * LevelManager.TILE_SIZE, 9 * LevelManager.TILE_SIZE - clockHeight, 10));  // แถว 9
        clocks.add(new Clock(4 * LevelManager.TILE_SIZE, 11 * LevelManager.TILE_SIZE - clockHeight, 10));  // แถว 11
        
        // หนาม (5 อัน)
        spikeTraps = new ArrayList<>();
        int spikeHeight = 16;
        
        // หนามบนพื้น
        spikeTraps.add(new SpikeTrap(10 * LevelManager.TILE_SIZE, 15 * LevelManager.TILE_SIZE - spikeHeight));
        spikeTraps.add(new SpikeTrap(11 * LevelManager.TILE_SIZE, 15 * LevelManager.TILE_SIZE - spikeHeight));
        spikeTraps.add(new SpikeTrap(12 * LevelManager.TILE_SIZE, 15 * LevelManager.TILE_SIZE - spikeHeight));
        
        // หนามบนแพลตฟอร์ม
        spikeTraps.add(new SpikeTrap(4 * LevelManager.TILE_SIZE, 7 * LevelManager.TILE_SIZE - spikeHeight));  // แถว 7
        spikeTraps.add(new SpikeTrap(16 * LevelManager.TILE_SIZE, 9 * LevelManager.TILE_SIZE - spikeHeight)); // แถว 9
    }
    
    // --- Level 2 Setup (ด่านกลางคืน - แบบซิกแซกบันได) ---
    private void initializeLevel2() {
        maxFish = 7; // ต้องเก็บ 7 ตัวเพื่อผ่านด่าน
        
        // หมา (4 ตัว - กระจายตามแพลตฟอร์ม)
        dogs = new ArrayList<>();
        int dogHeight = 45;
        int groundRowY = 15 * LevelManager.TILE_SIZE;
        float groundDogY = groundRowY - dogHeight;
        
        // หมาบนพื้น 2 ตัว
        dogs.add(new Dog(200, groundDogY, 100, 500, levelManager));
        dogs.add(new Dog(600, groundDogY, 400, 750, levelManager));
        
        // หมาบนแพลตฟอร์ม 2 ตัว
        dogs.add(new Dog(11 * LevelManager.TILE_SIZE, 5 * LevelManager.TILE_SIZE - dogHeight, 
                        10 * LevelManager.TILE_SIZE, 16 * LevelManager.TILE_SIZE, levelManager)); // แถว 5
        dogs.add(new Dog(5 * LevelManager.TILE_SIZE, 7 * LevelManager.TILE_SIZE - dogHeight, 
                        4 * LevelManager.TILE_SIZE, 11 * LevelManager.TILE_SIZE, levelManager)); // แถว 7
        
        // ปลา (7 ตัว - วางตามแพลตฟอร์มซิกแซก - ใช้ปลาเรืองแสง)
        fishes = new ArrayList<>();
        int fishHeight = 24;
        fishes.add(new Fish(18 * LevelManager.TILE_SIZE, 3 * LevelManager.TILE_SIZE - fishHeight - 5, true));  // แถว 3 ขวาบน
        fishes.add(new Fish(12 * LevelManager.TILE_SIZE, 5 * LevelManager.TILE_SIZE - fishHeight - 5, true));  // แถว 5 กลาง
        fishes.add(new Fish(6 * LevelManager.TILE_SIZE, 7 * LevelManager.TILE_SIZE - fishHeight - 5, true));   // แถว 7 ซ้าย
        fishes.add(new Fish(16 * LevelManager.TILE_SIZE, 9 * LevelManager.TILE_SIZE - fishHeight - 5, true));  // แถว 9 ขวา
        fishes.add(new Fish(4 * LevelManager.TILE_SIZE, 11 * LevelManager.TILE_SIZE - fishHeight - 5, true));  // แถว 11 ซ้าย
        fishes.add(new Fish(15 * LevelManager.TILE_SIZE, 13 * LevelManager.TILE_SIZE - fishHeight - 5, true)); // แถว 13 ขวา
        fishes.add(new Fish(650, 15 * LevelManager.TILE_SIZE - fishHeight - 5, true));                         // พื้น ขวา
        
        // ชามนม (5 ชาม - กระจายตามบันได)
        milkBowls = new ArrayList<>();
        int milkHeight = 24;
        milkBowls.add(new MilkBowl(20 * LevelManager.TILE_SIZE, 3 * LevelManager.TILE_SIZE - milkHeight));   // แถว 3
        milkBowls.add(new MilkBowl(14 * LevelManager.TILE_SIZE, 5 * LevelManager.TILE_SIZE - milkHeight));   // แถว 5
        milkBowls.add(new MilkBowl(8 * LevelManager.TILE_SIZE, 7 * LevelManager.TILE_SIZE - milkHeight));    // แถว 7
        milkBowls.add(new MilkBowl(18 * LevelManager.TILE_SIZE, 9 * LevelManager.TILE_SIZE - milkHeight));   // แถว 9
        milkBowls.add(new MilkBowl(2 * LevelManager.TILE_SIZE, 11 * LevelManager.TILE_SIZE - milkHeight));   // แถว 11
        
        // นาฬิกา (3 อัน - เพิ่มเวลา 15 วินาที - วางในจุดท้าทาย)
        clocks = new ArrayList<>();
        int clockHeight = 32;
        clocks.add(new Clock(22 * LevelManager.TILE_SIZE, 3 * LevelManager.TILE_SIZE - clockHeight, 15));   // แถว 3 ขวาสุด
        clocks.add(new Clock(10 * LevelManager.TILE_SIZE, 7 * LevelManager.TILE_SIZE - clockHeight, 15));   // แถว 7 กลาง
        clocks.add(new Clock(6 * LevelManager.TILE_SIZE, 11 * LevelManager.TILE_SIZE - clockHeight, 15));   // แถว 11 ซ้าย
        
        // หนาม (6 อัน - วางในจุดอันตราย)
        spikeTraps = new ArrayList<>();
        int spikeHeight = 16;
        
        // หนามบนพื้น (3 อัน)
        spikeTraps.add(new SpikeTrap(8 * LevelManager.TILE_SIZE, 15 * LevelManager.TILE_SIZE - spikeHeight));
        spikeTraps.add(new SpikeTrap(12 * LevelManager.TILE_SIZE, 15 * LevelManager.TILE_SIZE - spikeHeight));
        spikeTraps.add(new SpikeTrap(16 * LevelManager.TILE_SIZE, 15 * LevelManager.TILE_SIZE - spikeHeight));
        
        // หนามบนแพลตฟอร์ม (3 อัน - ใต้ปลาบางตัว)
        spikeTraps.add(new SpikeTrap(19 * LevelManager.TILE_SIZE, 3 * LevelManager.TILE_SIZE - spikeHeight));  // แถว 3
        spikeTraps.add(new SpikeTrap(7 * LevelManager.TILE_SIZE, 7 * LevelManager.TILE_SIZE - spikeHeight));   // แถว 7
        spikeTraps.add(new SpikeTrap(17 * LevelManager.TILE_SIZE, 9 * LevelManager.TILE_SIZE - spikeHeight));  // แถว 9
    }
    
    // --- เมธอดโหลด Assets ตามด่าน ---
    private void loadLevelAssets(String levelFileName) {
        // เลือกพื้นหลังตามด่าน
        String bgFileName = "level_1_bg.png"; // Default
        if (levelFileName.equals("level_2.txt")) {
            bgFileName = "level_2_bg.png"; // ถ้ามีไฟล์ level_2_bg.png
        }
        
        loadLevelBackground(bgFileName);
        loadUI();
    }
    
    // --- เมธอดโหลดพื้นหลัง ---
    private void loadLevelBackground(String bgFileName) {
        String filePath = "../res/images/backgrounds/" + bgFileName;
        File bgFile = new File(filePath);

        System.out.println("Attempting to load background from: " + bgFile.getAbsolutePath());

        // ตรวจสอบไฟล์ก่อนโหลด
        if (!bgFile.exists()) {
            System.err.println("ERROR: Background file does NOT exist!");
            levelBackground = null;
            return;
        }
        if (!bgFile.canRead()) {
            System.err.println("ERROR: Cannot read background file!");
            levelBackground = null;
            return;
        }

        try {
            levelBackground = ImageIO.read(bgFile);
            if (levelBackground != null) {
                System.out.println("Background loaded successfully!");
            } else {
                System.err.println("ERROR: ImageIO.read returned NULL for background!");
            }
        } catch (IOException e) {
            System.err.println("ERROR: IOException reading background: " + e.getMessage());
            levelBackground = null;
        }
    }

    // --- เมธอดโหลดรูป UI (หัวใจ) ---
    private void loadUI() {
        try {
            heartIcon = ImageIO.read(new File("../res/images/ui/heart.png"));
            System.out.println("UI assets loaded!");
        } catch (IOException e) {
            System.err.println("ERROR: Could not load UI images! (heart.png): " + e.getMessage());
            heartIcon = null;
        }
    }

    // --- เมธอดอัปเดต (ทำงานทุกๆ เฟรม) ---
    public void update() {
        // 1. อัปเดตตำแหน่ง Player, Dog, Fish, Clock
        if (player != null) player.updatePositionAndMovement(SCREEN_WIDTH, SCREEN_HEIGHT);
        if (dogs != null) for (Dog dog : dogs) if (dog != null) dog.update();
        if (fishes != null) for (Fish fish : fishes) if (fish != null) fish.update();
        if (clocks != null) for (Clock clock : clocks) if (clock != null) clock.update();
        // (อัปเดต MilkBowl/SpikeTrap ถ้ามี animation)

        // 2. อัปเดต Timer
        if (timerActive) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastSecondTime >= 1000) {
                timeLeft--;
                lastSecondTime = currentTime;
                if (timeLeft <= 0) {
                    timerActive = false;
                    System.out.println("--- TIME'S UP - GAME OVER ---");
                    if (game != null) game.goToGameOver(); // เปลี่ยนไปหน้า Game Over
                }
            }
        }

        // 3. เช็กการชน
        checkCollisions();

        // 4. อัปเดตแอนิเมชัน Player (หลังเช็กชน)ฟ
        if (player != null) player.updateAnimationAndState();
    }

    // --- เมธอดตรวจสอบการชน ---
    private void checkCollisions() {
        if (player == null) return; // ถ้าไม่มี Player ไม่ต้องเช็ก

        // เช็กชนหมา
        if (dogs != null) {
            for (Dog dog : dogs) {
                if (dog != null && player.getHitbox().intersects(dog.getHitbox())) {
                    player.loseHealth();
                    break;
                }
            }
        }

        // เช็กชนปลา
        if (fishes != null) {
            Iterator<Fish> fishIterator = fishes.iterator();
            while (fishIterator.hasNext()) {
                Fish fish = fishIterator.next();
                if (fish != null && player.getHitbox().intersects(fish.getHitbox())) {
                    fishIterator.remove(); 
                    score++;
                    System.out.println("Fish collected! Score: " + score);
                    if (score >= maxFish) { 
                        timerActive = false; 
                        System.out.println("--- LEVEL COMPLETE! ---");
                        if (game != null) {
                            game.goToNextLevel(); // ไปด่านต่อไป
                        }
                    }
                }
            }
        }

        // เช็กชนชามนม
        if (milkBowls != null) {
            Iterator<MilkBowl> milkIterator = milkBowls.iterator();
            while (milkIterator.hasNext()) {
                MilkBowl milk = milkIterator.next();
                if (milk != null && player.getHitbox().intersects(milk.getHitbox())) {
                    if (player.getHealth() < player.getMaxHealth()) {
                        player.addHealth(1); milkIterator.remove();
                        System.out.println("Collected milk! Health restored.");
                    } else { System.out.println("DEBUG: Tried to collect milk, but health is full."); }
                }
            }
        }

        // เช็กชนนาฬิกา (เพิ่มเวลา)
        if (clocks != null) {
            Iterator<Clock> clockIterator = clocks.iterator();
            while (clockIterator.hasNext()) {
                Clock clock = clockIterator.next();
                if (clock != null && player.getHitbox().intersects(clock.getHitbox())) {
                    timeLeft += clock.getTimeBonus();
                    clockIterator.remove();
                    System.out.println("Collected clock! Time +" + clock.getTimeBonus() + " seconds!");
                }
            }
        }

        // เช็กชนหนาม
        if (spikeTraps != null) {
            for (SpikeTrap spike : spikeTraps) {
                if (spike != null && player.getHitbox().intersects(spike.getHitbox())) {
                    if (!player.isInvincible()) {
                        reduceTime(5); player.triggerInvincibility(30);
                        System.out.println("Hit spikes! Time reduced."); break;
                    }
                }
            }
        }

        // เช็ก Game Over (เลือดหมด หรือ เวลาหมด)
        if (player.getHealth() <= 0 || (!timerActive && timeLeft <= 0) ) {
             timerActive = false;
             System.out.println("--- GAME OVER ---");
             if (game != null) game.goToGameOver(); // เปลี่ยนไปหน้า Game Over
        }
    }

    // --- เมธอดลดเวลา ---
     public void reduceTime(int seconds) {
         timeLeft -= seconds; if (timeLeft < 0) timeLeft = 0;
         System.out.println("Time reduced by " + seconds + ". Time Left: " + timeLeft);
    }


    // --- เมธอดวาด (ทำงานทุกๆ เฟรม, วาดตามลำดับชั้น) ---
    public void draw(Graphics g) {
        // --- 1. วาดพื้นหลัง ---
        if (levelBackground != null) {
            g.drawImage(levelBackground, 0, 0, SCREEN_WIDTH, SCREEN_HEIGHT, null);
        } else { // ถ้าโหลดพื้นหลังไม่สำเร็จ
            g.setColor(Color.BLACK); g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
            g.setColor(Color.RED); g.setFont(new Font("Arial", Font.BOLD, 20)); // ใช้ Font ที่เห็นชัด
            g.drawString("BACKGROUND IMAGE FAILED TO LOAD!", 100, 100);
        }

        // --- 2. วาด Level (แพลตฟอร์ม) ---
        if (levelManager != null) {
            levelManager.draw(g);
        }

        // --- 3. วาดปลา ---
        if (fishes != null) {
            for (Fish fish : fishes) {
                if (fish != null) fish.draw(g);
            }
        }

        // --- 4. วาดชามนม ---
        if (milkBowls != null) {
            for (MilkBowl milk : milkBowls) {
                if (milk != null) milk.draw(g);
            }
        }

        // --- 4.5 วาดนาฬิกา ---
        if (clocks != null) {
            for (Clock clock : clocks) {
                if (clock != null) clock.draw(g);
            }
        }

        // --- 5. วาดหนาม ---
        if (spikeTraps != null) {
            for (SpikeTrap spike : spikeTraps) {
                if (spike != null) spike.draw(g);
            }
        }

        // --- 6. วาด Player ---
        if (player != null) {
            player.draw(g);
        } else { // ถ้าโหลด Player ไม่สำเร็จ
            g.setColor(Color.MAGENTA); g.fillRect(100, 100, 64, 64);
            g.setColor(Color.WHITE); g.setFont(new Font("Arial", Font.BOLD, 12));
            g.drawString("PLAYER FAILED!", 105, 130);
        }

        // --- 7. วาดหมา ---
        if (dogs != null) {
            for (Dog dog : dogs) {
                if (dog != null) dog.draw(g);
            }
        }

        // --- 8. วาด UI (ทับเป็นชั้นสุดท้าย) ---
        drawUI(g);
    }

    // --- เมธอดวาด UI ---
    private void drawUI(Graphics g) {
        // --- วาด Text คำสั่ง ---
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.drawString("PRESS 'A' = WALK LEFT", 20, 30);
        g.drawString("PRESS 'D' = WALK RIGHT", 20, 60);
        g.drawString("PRESS 'SPACE' = JUMP", 20, 90);
        
        // คำสั่งลัด (ตัวเล็กกว่า)
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        g.setColor(Color.YELLOW);
        g.drawString("Press 'N' = Next Level (Skip)", 20, 115);

        // --- วาดหัวใจ ---
        // เช็ก null ก่อนวาด เพื่อป้องกัน Error ถ้า Player หรือ heartIcon โหลดไม่สำเร็จ
        if (player != null && heartIcon != null) {
            // วาดหัวใจตามจำนวนเลือดปัจจุบัน
            for (int i = 0; i < player.getHealth(); i++) {
                g.drawImage(heartIcon, 20 + (i * 40), 110, 32, 32, null);
            }
        } else if (player == null) { // ถ้า Player เป็น null (โหลดไม่สำเร็จ)
             g.setColor(Color.RED);
             g.drawString("HP ERR", 20, 130);
        } else if (heartIcon == null) { // ถ้า heartIcon เป็น null
             g.setColor(Color.RED);
             // วาดเลขเลือดแทนรูปหัวใจ
              if (player != null) g.drawString("HP: " + player.getHealth(), 20, 130);
        }


        // --- วาดคะแนน ---
        g.setFont(new Font("Arial", Font.BOLD, 24));
        g.setColor(Color.YELLOW);
        String scoreText = "Fish: " + score + " / " + maxFish;
        int textWidth = g.getFontMetrics().stringWidth(scoreText);
        g.drawString(scoreText, SCREEN_WIDTH - textWidth - 20, 40);

        // --- วาด Timer ---
        g.setFont(new Font("Arial", Font.BOLD, 28));
        g.setColor(Color.ORANGE);
        String timerText = "Time: " + timeLeft;
        int timerTextWidth = g.getFontMetrics().stringWidth(timerText);
        g.drawString(timerText, (SCREEN_WIDTH - timerTextWidth) / 2, 40);
    }

    // --- เมธอดจัดการกดปุ่ม ---
    public void keyPressed(KeyEvent e) {
        if (player == null || player.getPlayerState() == Player.HIT) return; // เช็ก Player และสถานะ HIT

        int code = e.getKeyCode();
        switch (code) {
            case KeyEvent.VK_A: player.setMovingLeft(true); break;
            case KeyEvent.VK_D: player.setMovingRight(true); break;
            case KeyEvent.VK_SPACE: player.jump(); break;
            case KeyEvent.VK_N: // กด N เพื่อข้ามไปด่านถัดไป (สำหรับทดสอบ)
                System.out.println("Skipping to next level...");
                if (game != null) {
                    game.goToNextLevel();
                }
                break;
        }
    }

    // --- เมธอดจัดการปล่อยปุ่ม ---
    public void keyReleased(KeyEvent e) {
        if (player == null) return; // เช็ก Player

        int code = e.getKeyCode();
        switch (code) {
            case KeyEvent.VK_A: player.setMovingLeft(false); break;
            case KeyEvent.VK_D: player.setMovingRight(false); break;
        }
    }
} // ปิดคลาส PlayingState
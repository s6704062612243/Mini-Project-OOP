package com.catadventure.gamestates; // อยู่ใน package gamestates

import com.catadventure.core.Game; // Import Game
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

// คลาส GameOverState: จัดการหน้าจอ Game Over
public class GameOverState {

    private Game game; // เก็บ reference ไปยัง Game object หลัก
    private BufferedImage background; // รูปพื้นหลัง (กลางคืน)
    private BufferedImage gameOverTextImg; // รูป Text "GAME OVER"
    private BufferedImage replayButtonImg; // รูปปุ่ม "REPLAY"

    // ค่าคงที่ขนาดหน้าจอ
    private final int SCREEN_WIDTH = 800;
    private final int SCREEN_HEIGHT = 600;

    // ขนาดปุ่ม REPLAY (กำหนดขนาดที่นี่)
    private final int REPLAY_BUTTON_WIDTH = 160;
    private final int REPLAY_BUTTON_HEIGHT = 60;

    // Constructor
    public GameOverState(Game game) {
        this.game = game;
        loadAssets(); // โหลดรูปภาพ
    }

    // โหลดรูปภาพสำหรับ Game Over
    private void loadAssets() {
        // --- โหลดพื้นหลัง ---
        try {
            File bgFile = new File("../res/images/backgrounds/game_over_bg.png");
            if (bgFile.exists()) {
                background = ImageIO.read(bgFile);
                System.out.println("Game Over background loaded!");
            } else { background = null; System.err.println("WARN: Game Over BG not found. Using default color."); }
        } catch (IOException e) { background = null; e.printStackTrace(); }

        // --- โหลด Text "GAME OVER" ---
        try {
            File textFile = new File("../res/images/ui/game_over_text.png");
            if (textFile.exists()) {
                gameOverTextImg = ImageIO.read(textFile);
                System.out.println("Game Over text image loaded!");
            } else { gameOverTextImg = null; System.err.println("ERROR: Game Over text image not found!"); }
        } catch (IOException e) { gameOverTextImg = null; e.printStackTrace(); }

        // --- โหลดปุ่ม "REPLAY" ---
        try {
            File buttonFile = new File("../res/images/ui/replay_button.png");
            if (buttonFile.exists()) {
                replayButtonImg = ImageIO.read(buttonFile);
                System.out.println("Replay button loaded!");
            } else { replayButtonImg = null; System.err.println("ERROR: Replay button image not found!"); }
        } catch (IOException e) { replayButtonImg = null; e.printStackTrace(); }
    }

    // Update (ยังไม่ต้องทำอะไร)
    public void update() { }

    // <<< (แก้ไข) เมธอดวาดหน้าจอ Game Over (ปรับตำแหน่ง Y ใหม่) >>>
    public void draw(Graphics g) {
        // --- 1. วาดพื้นหลัง (หรือสีดำ) ---
        if (background != null) {
            g.drawImage(background, 0, 0, SCREEN_WIDTH, SCREEN_HEIGHT, null);
        } else {
            g.setColor(Color.BLACK); // ใช้สีดำถ้าไม่มีพื้นหลัง
            g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
        }

        // --- 2. วาด Text "GAME OVER" (หรือ Text สำรอง) ---
        int gameOverY = 120; // <<< ตำแหน่ง Y ของ GAME OVER (เลื่อนขึ้น)
        if (gameOverTextImg != null) {
            int textX = (SCREEN_WIDTH - gameOverTextImg.getWidth()) / 2; // X กึ่งกลาง
            g.drawImage(gameOverTextImg, textX, gameOverY, null);
        } else { // วาด Text สำรองถ้าโหลดรูปไม่ได้
            g.setColor(Color.RED);
            g.setFont(new Font("Impact", Font.BOLD, 96));
            String goText = "GAME OVER";
            int textWidth = g.getFontMetrics().stringWidth(goText);
            g.drawString(goText, (SCREEN_WIDTH - textWidth) / 2, gameOverY + 80); // Y สำรอง
        }

        // --- 3. วาดปุ่ม "REPLAY" (หรือ Text สำรอง) ---
        int buttonY = SCREEN_HEIGHT / 2 + 30; // <<< ตำแหน่ง Y ของปุ่ม REPLAY (เลื่อนลงมาหน่อย)
        if (replayButtonImg != null) {
            int buttonX = (SCREEN_WIDTH - REPLAY_BUTTON_WIDTH) / 2; // X กึ่งกลาง (ใช้ขนาดใหม่)
            // วาดปุ่มโดยกำหนดขนาดใหม่ (Scale)
            g.drawImage(replayButtonImg,
                        buttonX, buttonY, buttonX + REPLAY_BUTTON_WIDTH, buttonY + REPLAY_BUTTON_HEIGHT,
                        0, 0, replayButtonImg.getWidth(), replayButtonImg.getHeight(),
                        null);

            // --- 4. วาดข้อความ Hint ใต้ปุ่ม ---
             g.setColor(Color.WHITE);
             g.setFont(new Font("Arial", Font.PLAIN, 18));
             String hintText = "Press ENTER to Replay";
             int hintWidth = g.getFontMetrics().stringWidth(hintText);
             // วาดใต้ปุ่ม เว้นระยะห่าง (ใช้ REPLAY_BUTTON_HEIGHT)
             int hintY = buttonY + REPLAY_BUTTON_HEIGHT + 50; // <<< ปรับระยะห่าง Y
             g.drawString(hintText, (SCREEN_WIDTH - hintWidth) / 2, hintY);

             String exitText = "(ESC to Exit)";
             int exitWidth = g.getFontMetrics().stringWidth(exitText);
             // วาดใต้ข้อความ hint
             g.drawString(exitText, (SCREEN_WIDTH - exitWidth) / 2, hintY + 30); // <<< ปรับระยะห่าง Y

        } else { // วาด Text สำรองถ้าโหลดปุ่มไม่ได้
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Arial", Font.BOLD, 36));
            String replayText = "Press ENTER to Replay";
            int replayWidth = g.getFontMetrics().stringWidth(replayText);
            g.drawString(replayText, (SCREEN_WIDTH - replayWidth) / 2, buttonY + 30); // Y สำรอง
            // (ข้อความ ESC สำรอง)
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.PLAIN, 20));
            String exitText = "(ESC to Exit)";
            int exitWidth = g.getFontMetrics().stringWidth(exitText);
            g.drawString(exitText, (SCREEN_WIDTH - exitWidth) / 2, buttonY + 80); // Y สำรอง
        }
    }

    // จัดการกดปุ่ม
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ENTER) { // กด Enter
            System.out.println("ENTER pressed - Replaying game!");
            game.restartGame(); // สั่งให้ Game เริ่มเกมใหม่
        }
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) { // กด ESC
             System.out.println("ESC pressed - Exiting game.");
             System.exit(0); // ออกจากโปรแกรม
        }
    }

    // จัดการปล่อยปุ่ม (ไม่ได้ใช้)
    public void keyReleased(KeyEvent e) { }
} // ปิดคลาส GameOverState
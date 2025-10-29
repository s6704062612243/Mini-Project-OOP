package com.catadventure.gamestates;

import com.catadventure.core.Game;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class WinState {

    private Game game;
    private BufferedImage backgroundImage;
    private BufferedImage youWinText;
    private BufferedImage replayButton;

    public WinState(Game game) {
        this.game = game;
        loadAssets();
    }

    private void loadAssets() {
        try {
            // พื้นหลัง Win
            File bgFile = new File("../res/images/backgrounds/win_bg.png");
            if (bgFile.exists()) {
                backgroundImage = ImageIO.read(bgFile);
                System.out.println("Win background loaded!");
            } else {
                System.err.println("Win background not found, will use fallback");
            }

            // ข้อความ "YOU WIN"
            File textFile = new File("../res/images/ui/you_win_text.png");
            if (textFile.exists()) {
                youWinText = ImageIO.read(textFile);
                System.out.println("You Win text loaded!");
            }

            // ปุ่ม Replay
            File buttonFile = new File("../res/images/ui/replay_button.png");
            if (buttonFile.exists()) {
                replayButton = ImageIO.read(buttonFile);
                System.out.println("Replay button loaded!");
            }

        } catch (Exception e) {
            System.err.println("Error loading Win State assets: " + e.getMessage());
        }
    }

    public void update() {
        // Win State ไม่มี animation ตอนนี้
    }

    public void draw(Graphics g) {
        // 1. วาดพื้นหลัง (รูปมี YOU WIN และ REPLAY อยู่แล้ว)
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, 800, 600, null);
        } else {
            // Fallback: พื้นหลังสีทอง
            g.setColor(new Color(255, 215, 0)); // สีทอง
            g.fillRect(0, 0, 800, 600);
            
            // เพิ่มลาย
            g.setColor(new Color(255, 255, 200, 100));
            for (int i = 0; i < 20; i++) {
                int x = (i * 50) % 800;
                int y = (i * 80) % 600;
                g.fillOval(x, y, 100, 100);
            }
            
            // Fallback text (ถ้าไม่มีรูป)
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 72));
            g.drawString("YOU WIN!", 220, 220);
            
            g.setColor(new Color(255, 215, 0));
            g.setFont(new Font("Arial", Font.BOLD, 72));
            g.drawString("YOU WIN!", 218, 218);
            
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            g.drawString("Congratulations!", 280, 300);
            g.setFont(new Font("Arial", Font.PLAIN, 18));
            g.drawString("You've completed all levels!", 250, 330);
            
            // Fallback button
            g.setColor(new Color(100, 200, 100));
            g.fillRoundRect(300, 400, 200, 60, 20, 20);
            g.setColor(Color.WHITE);
            g.drawRoundRect(300, 400, 200, 60, 20, 20);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            g.drawString("PLAY AGAIN", 325, 438);
        }

        // คำแนะนำควบคุม (แสดงเสมอ)
        g.setColor(Color.YELLOW);
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        g.drawString("Press ENTER to play again", 290, 520);
        g.drawString("Press ESC to return to menu", 280, 545);
    }

    public void keyPressed(int code) {
        if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
            // เล่นใหม่
            game.restartGame();
        } else if (code == KeyEvent.VK_ESCAPE) {
            // กลับเมนู
            Game.currentState = game.getMenuState();
        }
    }

    public void keyReleased(int code) {
        // ไม่ใช้ในหน้าจอนี้
    }
}

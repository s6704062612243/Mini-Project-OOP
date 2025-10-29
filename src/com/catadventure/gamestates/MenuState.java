package com.catadventure.gamestates;

import com.catadventure.core.Game;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class MenuState {

    private Game game;
    private BufferedImage backgroundAndTitle; // รูปพื้นหลัง + Title
    private BufferedImage startButton; // รูปปุ่ม "START"

    private final int SCREEN_WIDTH = 800;
    private final int SCREEN_HEIGHT = 600;

    public MenuState(Game game) {
        this.game = game;
        loadAssets();
    }

    private void loadAssets() {
        // --- โหลดพื้นหลัง + Title ---
        try {
            File bgFile = new File("../res/images/backgrounds/menu_bg_title.png"); // <<< ตรวจสอบชื่อไฟล์นี้
            if (bgFile.exists()) {
                backgroundAndTitle = ImageIO.read(bgFile);
                System.out.println("Menu background & title loaded!");
            } else {
                System.err.println("WARN: Menu background/title file not found. Using default color.");
                backgroundAndTitle = null;
            }
        } catch (IOException e) {
            System.err.println("ERROR: Could not read menu background/title image!");
            e.printStackTrace();
            backgroundAndTitle = null;
        }

        // --- โหลดปุ่ม Start ---
        try {
            File buttonFile = new File("../res/images/ui/start_button.png"); // <<< ตรวจสอบชื่อไฟล์นี้
            if (buttonFile.exists()) {
                startButton = ImageIO.read(buttonFile);
                System.out.println("Start button loaded!");
            } else {
                System.err.println("ERROR: Start button file not found.");
                startButton = null;
            }
        } catch (IOException e) {
            System.err.println("ERROR: Could not read start button image!");
            e.printStackTrace();
            startButton = null;
        }
    }

    public void update() {
        // (ยังไม่ต้องทำอะไร)
    }

    // <<< ตรวจสอบเมธอด draw นี้ให้ดี >>>
    public void draw(Graphics g) {
        // --- 1. วาดพื้นหลัง (หรือสีพื้น) ---
        if (backgroundAndTitle != null) {
            g.drawImage(backgroundAndTitle, 0, 0, SCREEN_WIDTH, SCREEN_HEIGHT, null);
            // System.out.println("DEBUG MENU: Drawing background image."); // (เอา // ออกเพื่อ Debug)
        } else {
            g.setColor(Color.DARK_GRAY); // วาดสีเทาเข้มถ้าไม่มีรูป
            g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
            g.setColor(Color.YELLOW);
            g.drawString("Menu BG Load Failed!", 50, 50);
            // System.out.println("DEBUG MENU: Drawing fallback background color."); // (เอา // ออกเพื่อ Debug)
        }

        // --- 2. วาดปุ่ม Start (หรือ Text สำรอง) ---
        if (startButton != null) {
            int buttonX = (SCREEN_WIDTH - startButton.getWidth()) / 2;
            int buttonY = SCREEN_HEIGHT / 2 + 80;
            g.drawImage(startButton, buttonX, buttonY, null);
            // System.out.println("DEBUG MENU: Drawing start button image."); // (เอา // ออกเพื่อ Debug)

            // (ข้อความ Hint ใต้ปุ่ม)
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.PLAIN, 18));
            String hintText = "Press ENTER"; int hintWidth = g.getFontMetrics().stringWidth(hintText);
            g.drawString(hintText, (SCREEN_WIDTH - hintWidth) / 2, buttonY + startButton.getHeight() + 30);
            String exitText = "(ESC to Exit)"; int exitWidth = g.getFontMetrics().stringWidth(exitText);
            g.drawString(exitText, (SCREEN_WIDTH - exitWidth) / 2, buttonY + startButton.getHeight() + 60);

        } else {
            // ถ้าโหลดปุ่มไม่ได้ วาด Text สำรอง
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 36));
            String startText = "Press ENTER to Start";
            int startTextWidth = g.getFontMetrics().stringWidth(startText);
            g.drawString(startText, (SCREEN_WIDTH - startTextWidth) / 2, SCREEN_HEIGHT / 2 + 80);
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.PLAIN, 16));
            g.drawString("Start Button Load Failed!", (SCREEN_WIDTH - 150) / 2, SCREEN_HEIGHT / 2 + 120);
            // System.out.println("DEBUG MENU: Drawing fallback start text."); // (เอา // ออกเพื่อ Debug)
        }
    }

    // (keyPressed, keyReleased เหมือนเดิม)
    public void keyPressed(KeyEvent e) { if (e.getKeyCode() == KeyEvent.VK_ENTER) game.startGame(); if (e.getKeyCode() == KeyEvent.VK_ESCAPE) System.exit(0); }
    public void keyReleased(KeyEvent e) { }
}
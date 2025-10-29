package com.catadventure.core;

import com.catadventure.gamestates.GameOverState;
import com.catadventure.gamestates.MenuState;
import com.catadventure.gamestates.PlayingState;
import com.catadventure.gamestates.WinState;
import java.awt.Color;
import java.awt.Graphics;
import javax.swing.JFrame;

public class Game implements Runnable {

    private GamePanel gamePanel;
    private Thread gameThread;
    private final int FPS = 60;

    private PlayingState playingState;
    private MenuState menuState;
    private GameOverState gameOverState;
    private WinState winState;

    public static Object currentState; // State ปัจจุบัน
    
    // ระบบจัดการด่าน
    private int currentLevelIndex = 0;
    private final String[] levelFiles = {"level_1.txt", "level_2.txt"};

    public Game() {
        // 1. สร้าง State ทั้งหมด
        menuState = new MenuState(this);
        // playingState จะถูกสร้างใน startGame()
        gameOverState = new GameOverState(this);
        winState = new WinState(this);

        // 2. ตั้งค่า State เริ่มต้น (Menu)
        currentState = menuState; // <<< ตรวจสอบว่าเริ่มที่ MenuState จริงๆ
        System.out.println("Game Initialized. Current state: MenuState"); // <<< Debug Log

        // 3. สร้าง UI และเริ่ม Loop
        gamePanel = new GamePanel(this);
        gamePanel.addKeyListener(new KeyHandler(this));
        JFrame frame = new JFrame("Cat Adventure");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); frame.add(gamePanel); frame.pack(); frame.setLocationRelativeTo(null); frame.setVisible(true);
        startGameLoop();
    }

    private void startGameLoop() {
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {
        double drawInterval = 1000000000.0 / FPS; double delta = 0;
        long lastTime = System.nanoTime(); long currentTime;
        while (true) {
            currentTime = System.nanoTime(); delta += (currentTime - lastTime) / drawInterval; lastTime = currentTime;
            if (delta >= 1) {
                update();
                gamePanel.repaint(); // <<< สั่งให้ GamePanel วาดใหม่
                delta--;
            }
        }
    }

    // <<< ตรวจสอบเมธอด update >>>
    public void update() {
        // เรียก update ของ State ปัจจุบัน
        if (currentState == menuState && menuState != null) {
            menuState.update();
        } else if (currentState == playingState && playingState != null) {
            playingState.update();
        } else if (currentState == gameOverState && gameOverState != null) {
            gameOverState.update();
        } else if (currentState == winState && winState != null) {
            winState.update();
        } else if (currentState == null) {
             System.err.println("ERROR: currentState is NULL in update()!"); // <<< Debug Log
        }
    }

    // <<< ตรวจสอบเมธอด draw >>>
    public void draw(Graphics g) {
         // เรียก draw ของ State ปัจจุบัน
        if (currentState == menuState && menuState != null) {
            // System.out.println("DEBUG GAME: Calling menuState.draw()"); // (เอา // ออกเพื่อ Debug)
            menuState.draw(g);
        } else if (currentState == playingState && playingState != null) {
            // System.out.println("DEBUG GAME: Calling playingState.draw()"); // (เอา // ออกเพื่อ Debug)
            playingState.draw(g);
        } else if (currentState == gameOverState && gameOverState != null) {
            // System.out.println("DEBUG GAME: Calling gameOverState.draw()"); // (เอา // ออกเพื่อ Debug)
            gameOverState.draw(g);
        } else if (currentState == winState && winState != null) {
            // System.out.println("DEBUG GAME: Calling winState.draw()"); // (เอา // ออกเพื่อ Debug)
            winState.draw(g);
        } else if (currentState == null) {
             System.err.println("ERROR: currentState is NULL in draw()!"); // <<< Debug Log
             // วาด Error บนจอ
             g.setColor(Color.RED);
             g.fillRect(0,0,800,600);
             g.setColor(Color.WHITE);
             g.drawString("ERROR: CurrentState is NULL!", 100, 300);
        }
    }

    // --- เมธอดเปลี่ยน State ---
    public void startGame() {
        currentLevelIndex = 0; // เริ่มจากด่าน 1
        playingState = new PlayingState(this, levelFiles[currentLevelIndex]);
        System.out.println("Game: Starting Level " + (currentLevelIndex + 1));
        currentState = playingState;
    }
    
    public void goToNextLevel() {
        currentLevelIndex++;
        if (currentLevelIndex < levelFiles.length) {
            playingState = new PlayingState(this, levelFiles[currentLevelIndex]);
            System.out.println("Game: Loading Level " + (currentLevelIndex + 1));
            currentState = playingState;
        } else {
            // ชนะเกมแล้ว!
            System.out.println("Game: All levels completed! YOU WIN!");
            goToWin();
        }
    }

    public void goToGameOver() {
        System.out.println("Game: Switching to Game Over State");
        currentState = gameOverState;
    }
    
    public void goToWin() {
        System.out.println("Game: Switching to Win State - Congratulations!");
        currentState = winState;
    }

    public void restartGame() {
        System.out.println("Game: Restarting game...");
        startGame(); // เริ่มจากด่าน 1 ใหม่
    }

    // --- Getters ---
    public MenuState getMenuState() { return menuState; }
    public PlayingState getPlayingState() { return playingState; }
    public GameOverState getGameOverState() { return gameOverState; }
    public WinState getWinState() { return winState; }

}
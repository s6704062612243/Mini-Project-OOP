package com.catadventure.levels;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import javax.imageio.ImageIO;

public class LevelManager {

    public static final int TILE_SIZE = 32; // ขนาด Grid

    private int[][] levelData; // โหลดจากไฟล์
    private BufferedImage grassDirtTile;
    private final int groundStartRow = 15;
    private boolean isNightLevel = false; // ระบุว่าเป็นด่านกลางคืนหรือไม่

    // Constructor รับชื่อไฟล์
    public LevelManager(String levelFileName) {
        // ตรวจสอบว่าเป็นด่านกลางคืนหรือไม่
        this.isNightLevel = levelFileName.equals("level_2.txt");
        loadTileImage();
        loadLevelData(levelFileName);
    }

    // โหลดข้อมูลแผนที่จากไฟล์
    private void loadLevelData(String levelFileName) {
        ArrayList<int[]> tempData = new ArrayList<>();
        String filePath = "levels/" + levelFileName;
        File levelFile = new File(filePath);

        System.out.println("Loading level from: " + levelFile.getAbsolutePath());

        if (!levelFile.exists()) {
            System.err.println("ERROR: Level file not found: " + filePath);
            createDefaultLevel();
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(levelFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue; // ข้ามบรรทัดว่างหรือคอมเมนต์
                }

                // แปลง string เป็น array ของ int
                int[] row = new int[line.length()];
                for (int i = 0; i < line.length(); i++) {
                    row[i] = Character.getNumericValue(line.charAt(i));
                }
                tempData.add(row);
            }

            // แปลง ArrayList เป็น 2D array
            if (!tempData.isEmpty()) {
                levelData = new int[tempData.size()][];
                for (int i = 0; i < tempData.size(); i++) {
                    levelData[i] = tempData.get(i);
                }
                System.out.println("Level loaded: " + levelData.length + " rows, " + levelData[0].length + " cols");
            } else {
                System.err.println("ERROR: Level file is empty!");
                createDefaultLevel();
            }

        } catch (IOException e) {
            System.err.println("ERROR: Could not read level file: " + e.getMessage());
            createDefaultLevel();
        }
    }

    // สร้างด่านเริ่มต้นถ้าโหลดไม่ได้
    private void createDefaultLevel() {
        levelData = new int[][] {
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,1,1,1,1,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,1,1,1,1,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,1,1,1,1,1,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,1,1,1,1,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
            {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
            {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
            {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1}
        };
    }

    private void loadTileImage() {
        String tileFileName;
        if (isNightLevel) {
            tileFileName = "grass_night.png"; // Tile สำหรับด่านกลางคืน
        } else {
            tileFileName = "grass_dirt.png"; // Tile ปกติ
        }
        
        try {
            grassDirtTile = ImageIO.read(new File("../res/images/tiles/" + tileFileName));
            System.out.println("Tile image loaded: " + tileFileName);
        } catch (Exception e) {
            System.err.println("ERROR: Could not load tile image: " + tileFileName + " - " + e.getMessage());
        }
    }

    public void draw(Graphics g) {
        if (grassDirtTile == null || levelData == null) {
            return;
        }
        int sourceCutWidth = Math.min(TILE_SIZE, grassDirtTile.getWidth());
        int sourceCutHeight = Math.min(TILE_SIZE, grassDirtTile.getHeight());

        // วนลูปวาดทีละช่อง
        for (int row = 0; row < levelData.length; row++) {
            for (int col = 0; col < levelData[row].length; col++) {
                // ถ้าช่องนี้เป็น "1" (บล็อกแข็ง)
                if (levelData[row][col] == 1) {

                    // --- เพิ่มเงื่อนไข: วาดก็ต่อเมื่ออยู่ "เหนือ" พื้น ---
                    if (row < groundStartRow) { // groundStartRow คือ 15
                        int drawX = col * TILE_SIZE;
                        int drawY = row * TILE_SIZE;
                        g.drawImage(grassDirtTile,
                                    drawX, drawY, drawX + TILE_SIZE, drawY + TILE_SIZE,
                                    0, 0, sourceCutWidth, sourceCutHeight,
                                    null);
                    }
                    // ถ้า row >= groundStartRow (คือส่วนพื้น) -> ไม่ต้องวาดอะไรเลย
                }
            } // จบ Loop คอลัมน์
        } // จบ Loop แถว
    }


    // <<< 3. (แก้ไข) เมธอด isTileSolid (กลับไปใช้แบบเดิมที่เช็กขอบล่างจอ) >>>
    public boolean isTileSolid(float x, float y, int screenWidth, int screenHeight) {
        // เช็กขอบซ้าย/ขวา/บน
        if (x < 0 || x >= screenWidth) return true;
        if (y < 0) return true;

        // --- คืนชีพการเช็กขอบล่างสุดของจอ ---
        // (เพื่อให้แน่ใจว่าตัวละครไม่ตกลงไป ถ้า levelData สั้นไป)
        if (y >= screenHeight - TILE_SIZE) return true; // <<< เพิ่มบรรทัดนี้กลับมา

        // คำนวณแถวและคอลัมน์
        int col = (int) (x / TILE_SIZE);
        int row = (int) (y / TILE_SIZE);

        // เช็กขอบเขต Array
        int maxRow = levelData.length;
        if (maxRow == 0) return true;
        int maxCol = levelData[0].length;
        if (row < 0 || row >= maxRow) return true;
        if (col < 0 || col >= maxCol) return true;

        // คืนค่าจากแผนที่ข้อมูล: 1 = แข็ง, 0 = อากาศ
        return (levelData[row][col] == 1);
    }
}
package com.catadventure.core;

import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JPanel;

public class GamePanel extends JPanel {

    private Game game;

    public GamePanel(Game game) {
        this.game = game;
        setPreferredSize(new Dimension(800, 600));
        // setBackground ไม่จำเป็นต้องใช้ เพราะ State จะวาดทับอยู่แล้ว
        setDoubleBuffered(true); // สำคัญ!
        setFocusable(true);      // สำคัญ!
    }

    // <<< ตรวจสอบเมธอด paintComponent >>>
    @Override
    public void paintComponent(Graphics g) {
        // 1. เรียก super.paintComponent(g) เสมอ! เพื่อล้างหน้าจอเก่า
        super.paintComponent(g);

        // 2. เรียกให้ Game object วาด State ปัจจุบัน
        if (game != null) {
            game.draw(g); // <<< ตรวจสอบว่าเรียกบรรทัดนี้ >>>
        } else {
             // วาด Error ถ้า Game object เป็น null (ไม่ควรเกิด)
             g.setColor(java.awt.Color.BLUE);
             g.fillRect(0,0,800,600);
             g.setColor(java.awt.Color.WHITE);
             g.drawString("ERROR: Game object is NULL in GamePanel!", 100, 300);
        }

        // 3. dispose() Graphics object (เป็น good practice)
        g.dispose();
    }
}
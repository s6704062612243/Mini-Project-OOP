package com.catadventure.core;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler implements KeyListener {

    private Game game;

    public KeyHandler(Game game) {
        this.game = game;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        // --- ส่ง Event ไปให้ State ปัจจุบัน ---
        if (Game.currentState == game.getMenuState()) {
            game.getMenuState().keyPressed(e);
        } else if (Game.currentState == game.getPlayingState()) {
            game.getPlayingState().keyPressed(e);
        } else if (Game.currentState == game.getGameOverState()) {
             game.getGameOverState().keyPressed(e);
        } else if (Game.currentState == game.getWinState()) {
             game.getWinState().keyPressed(e.getKeyCode());
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        // --- ส่ง Event ไปให้ State ปัจจุบัน ---
         if (Game.currentState == game.getMenuState()) {
            game.getMenuState().keyReleased(e);
        } else if (Game.currentState == game.getPlayingState()) {
            game.getPlayingState().keyReleased(e);
        } else if (Game.currentState == game.getGameOverState()) {
             game.getGameOverState().keyReleased(e);
        } else if (Game.currentState == game.getWinState()) {
             game.getWinState().keyReleased(e.getKeyCode());
        }
    }

    @Override
    public void keyTyped(KeyEvent e) { /* ไม่ได้ใช้ */ }
}
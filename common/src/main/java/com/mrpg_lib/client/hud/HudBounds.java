package com.mrpg_lib.client.hud;

record HudBounds(int x, int y, int width, int height) {
    boolean contains(double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}

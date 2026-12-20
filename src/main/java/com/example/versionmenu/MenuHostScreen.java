package com.example.versionmenu;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Пустой экран-«хозяин» для меню, когда игрок в мире (там ПКМ занят игрой). */
public class MenuHostScreen extends Screen {
    public MenuHostScreen() {
        super(Text.empty());
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

package com.example.versionmenu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class VersionMenuClient implements ClientModInitializer {
    private static boolean showVersion = false;
    private static final ContextMenu MENU = new ContextMenu();
    private static KeyBinding openKey;

    @Override
    public void onInitializeClient() {
        // Пункт меню: переключатель показа версии
        MENU.addItem(
            () -> Text.literal(showVersion ? "Скрыть версию Minecraft" : "Показать версию Minecraft"),
            () -> showVersion = !showVersion
        );

        // В мире ПКМ занят игрой, поэтому меню открывается клавишей (по умолчанию R)
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.versionmenu.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.versionmenu"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new MenuHostScreen());
                    MENU.open(client.getWindow().getScaledWidth() / 2,
                              client.getWindow().getScaledHeight() / 2);
                }
            }
            // Закрыли меню — закрываем и экран-хозяин
            if (client.currentScreen instanceof MenuHostScreen && !MENU.isOpen()) {
                client.setScreen(null);
            }
        });

        // Оверлей в игре (когда нет открытых экранов)
        HudRenderCallback.EVENT.register((ctx, tickDelta) -> {
            if (MinecraftClient.getInstance().currentScreen == null) drawVersion(ctx);
        });

        // Обработка любых экранов: ПКМ -> меню, плюс оверлей и меню поверх экрана
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof MenuHostScreen)) MENU.close();

            ScreenMouseEvents.allowMouseClick(screen).register((s, mx, my, button) -> {
                if (MENU.isOpen()) {
                    return !MENU.click(mx, my); // клик по меню не пропускаем дальше
                }
                if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT && canOpenOn(s)) {
                    MENU.open((int) mx, (int) my);
                    return false; // отменяем обычное действие ПКМ
                }
                return true;
            });

            ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> {
                drawVersion(ctx);
                MENU.render(ctx, mx, my);
            });
        });
    }

    /** В инвентарях ПКМ нужен для игры (разделить стак), поэтому там меню открывается через Alt + ПКМ. */
    private static boolean canOpenOn(Screen screen) {
        return !(screen instanceof HandledScreen) || Screen.hasAltDown();
    }

    private static void drawVersion(DrawContext ctx) {
        if (!showVersion) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        String text = "Minecraft " + SharedConstants.getGameVersion().getName();
        int tw = mc.textRenderer.getWidth(text);
        int x = (mc.getWindow().getScaledWidth() - tw) / 2;
        int y = 4;

        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, 0, 300);
        ctx.fill(x - 3, y - 2, x + tw + 3, y + 10, 0x90000000);
        ctx.drawTextWithShadow(mc.textRenderer, text, x, y, 0xFFFFFF);
        ctx.getMatrices().pop();
    }
}

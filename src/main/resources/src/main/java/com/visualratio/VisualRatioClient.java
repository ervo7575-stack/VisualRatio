
package com.visualratio;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class VisualRatioClient implements ClientModInitializer {

    private static KeyBinding openMenu;
    private static int originalWidth;
    private static int originalHeight;

    @Override
    public void onInitializeClient() {
        openMenu = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                "key.visualratio.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.visualratio"
            )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) {
                    originalWidth = client.getWindow().getWidth();
                    originalHeight = client.getWindow().getHeight();
                    client.setScreen(new RatioScreen());
                }
            }
        });
    }

    public static class RatioScreen extends Screen {

        protected RatioScreen() {
            super(Text.literal("Visual Ratio"));
        }

        @Override
        protected void init() {
            int x = width / 2 - 100;
            int y = height / 2 - 60;

            addDrawableChild(new ButtonWidget(
                x, y, 200, 20,
                Text.literal("4:3"),
                button -> setRatio(4, 3)
            ));

            addDrawableChild(new ButtonWidget(
                x, y + 25, 200, 20,
                Text.literal("5:4"),
                button -> setRatio(5, 4)
            ));

            addDrawableChild(new ButtonWidget(
                x, y + 50, 200, 20,
                Text.literal("16:9"),
                button -> setRatio(16, 9)
            ));

            addDrawableChild(new ButtonWidget(
                x, y + 75, 200, 20,
                Text.literal("Reset"),
                button -> resetRatio()
            ));

            addDrawableChild(new ButtonWidget(
                x, y + 100, 200, 20,
                Text.literal("Close"),
                button -> close()
            ));
        }

        private void setRatio(int ratioWidth, int ratioHeight) {
            MinecraftClient client = MinecraftClient.getInstance();

            int height = client.getWindow().getHeight();
            int width = height * ratioWidth / ratioHeight;

            client.getWindow().setWindowedSize(width, height);
        }

        private void resetRatio() {
            MinecraftClient client = MinecraftClient.getInstance();

            if (originalWidth > 0 && originalHeight > 0) {
                client.getWindow().setWindowedSize(
                    originalWidth,
                    originalHeight
                );
            }
        }

        @Override
        public void close() {
            MinecraftClient.getInstance().setScreen(null);
        }
    }
}


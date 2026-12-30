package fiolet;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class Fiolet implements ClientModInitializer {
    static final String[] NAMES = {"Koordy i FPS", "Trwałość zbroi", "Licznik itemów", "Cooldown trójzębu", "Zoom (C)", "Klawisze WASD", "Auto sprint"};
    public static final boolean[] ON = {true, true, true, true, true, true, false};
    public static KeyBinding zoom;
    private boolean wasCooling;
    private boolean sprinting;

    @Override
    public void onInitializeClient() {
        KeyBinding menu = key("Menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        zoom = key("Zoom", GLFW.GLFW_KEY_C);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new Menu());
            if (mc.player == null) return;
            boolean run = ON[6] && mc.options.forwardKey.isPressed();
            if (run) mc.options.sprintKey.setPressed(true);
            else if (sprinting) mc.options.sprintKey.setPressed(false);
            sprinting = run;
            boolean cooling = mc.player.getItemCooldownManager().isCoolingDown(new ItemStack(Items.TRIDENT));
            if (ON[3] && wasCooling && !cooling) mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
            wasCooling = cooling;
        });
        HudRenderCallback.EVENT.register((ctx, tick) -> hud(ctx, tick.getTickDelta(false)));
    }

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(name, code, "Smerfik Client"));
    }

    private void hud(DrawContext ctx, float delta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        int color = 0xC080FF;
        if (ON[0]) {
            ctx.drawTextWithShadow(mc.textRenderer, "XYZ: " + mc.player.getBlockPos().toShortString(), 4, 4, color);
            ctx.drawTextWithShadow(mc.textRenderer, "FPS: " + mc.getCurrentFps(), 4, 16, color);
        }
        int y = 32;
        if (ON[1]) {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack s = mc.player.getEquippedStack(slot);
                if (s.isEmpty() || !s.isDamageable()) continue;
                ctx.drawItem(s, 4, y);
                ctx.drawTextWithShadow(mc.textRenderer, String.valueOf(s.getMaxDamage() - s.getDamage()), 24, y + 4, color);
                y += 18;
            }
        }
        if (ON[2]) {
            for (Item item : new Item[]{Items.ENDER_PEARL, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE, Items.TOTEM_OF_UNDYING}) {
                int count = 0;
                for (int i = 0; i < mc.player.getInventory().size(); i++) {
                    ItemStack s = mc.player.getInventory().getStack(i);
                    if (s.isOf(item)) count += s.getCount();
                }
                if (count == 0) continue;
                ctx.drawItem(new ItemStack(item), 4, y);
                ctx.drawTextWithShadow(mc.textRenderer, "x" + count, 24, y + 4, color);
                y += 18;
            }
        }
        if (ON[5]) {
            KeyBinding[] keys = {mc.options.forwardKey, mc.options.leftKey, mc.options.backKey, mc.options.rightKey};
            String[] letters = {"W", "A", "S", "D"};
            int[][] pos = {{22, 0}, {4, 18}, {22, 18}, {40, 18}};
            int top = ctx.getScaledWindowHeight() - 44;
            for (int i = 0; i < 4; i++) {
                int x = pos[i][0], ky = top + pos[i][1];
                ctx.fill(x, ky, x + 16, ky + 16, keys[i].isPressed() ? 0xCC8040D0 : 0x90000000);
                ctx.drawTextWithShadow(mc.textRenderer, letters[i], x + 5, ky + 4, 0xFFFFFF);
            }
        }
        if (ON[3]) {
            float left = mc.player.getItemCooldownManager().getCooldownProgress(new ItemStack(Items.TRIDENT), delta);
            if (left > 0) {
                String text = "Trójząb: " + Math.round(left * 100) + "%";
                ctx.drawCenteredTextWithShadow(mc.textRenderer, text, ctx.getScaledWindowWidth() / 2, ctx.getScaledWindowHeight() / 2 + 14, color);
            }
        }
    }

    static class Menu extends Screen {
        Menu() { super(Text.literal("Smerfik Client")); }

        @Override
        protected void init() {
            for (int i = 0; i < NAMES.length; i++) {
                final int n = i;
                addDrawableChild(ButtonWidget.builder(label(n), b -> {
                    ON[n] = !ON[n];
                    b.setMessage(label(n));
                }).dimensions(width / 2 - 154 + (i % 2) * 158, 50 + (i / 2) * 24, 150, 20).build());
            }
        }

        @Override
        public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
            int bottom = 56 + ((NAMES.length + 1) / 2) * 24;
            ctx.fill(width / 2 - 164, 24, width / 2 + 164, bottom, 0xD0180828);
            ctx.drawBorder(width / 2 - 164, 24, 328, bottom - 24, 0xFF9040E0);
            ctx.drawCenteredTextWithShadow(textRenderer, "Smerfik Client", width / 2, 34, 0xC080FF);
        }

        private static Text label(int i) { return Text.literal(NAMES[i] + ": " + (ON[i] ? "ON" : "OFF")); }

        @Override
        public boolean shouldPause() { return false; }
    }
}

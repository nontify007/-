package com.autototem;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

/**
 * AutoTotem: whenever the player opens their inventory (default "E" key),
 * if there is no Totem of Undying in the offhand slot already, this mod
 * automatically swaps the first totem it finds in the player's inventory
 * into the offhand - exactly as if you had hovered over that totem and
 * pressed the vanilla "swap item with offhand" key (F by default).
 *
 * Toggle the whole feature on/off in-game with Right Shift (configurable
 * in Options > Controls > AutoTotem, since it's a normal key binding).
 */
public class AutoTotemClient implements ClientModInitializer {

    /** Whether the auto-swap behaviour is currently active. */
    public static boolean enabled = true;

    private static KeyMapping toggleKey;

    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(AutoTotemMod.MOD_ID, "main"));

    @Override
    public void onInitializeClient() {
        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.autototem.toggle",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                CATEGORY
        ));

        // Handle the toggle key every tick.
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.sendSystemMessage(
                            Component.literal("[AutoTotem] " + (enabled ? "ON" : "OFF"))
                    );
                }
            }
        });

        // Whenever the player's own inventory screen opens (the "E" key), try to
        // auto-equip a totem into the offhand.
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!enabled) {
                return;
            }
            if (!(screen instanceof InventoryScreen)) {
                return;
            }
            if (client.player == null) {
                return;
            }

            AbstractContainerScreen<?> containerScreen = (AbstractContainerScreen<?>) screen;
            tryAutoTotem(client, client.player, containerScreen.getMenu());
        });
    }

    private static void tryAutoTotem(Minecraft client, Player player, AbstractContainerMenu menu) {
        // Already got one equipped? Nothing to do.
        ItemStack offhand = player.getItemBySlot(EquipmentSlot.OFFHAND);
        if (offhand.getItem() == Items.TOTEM_OF_UNDYING) {
            return;
        }

        // Look through every slot currently shown in the inventory screen
        // (main inventory, hotbar, armor, etc.) for a totem.
        for (int i = 0; i < menu.slots.size(); i++) {
            Slot slot = menu.slots.get(i);
            ItemStack stack = slot.getItem();

            if (stack.getItem() == Items.TOTEM_OF_UNDYING) {
                // Button "40" is the special value the game itself uses for the
                // vanilla "swap with offhand" hotkey (F) - it works no matter which
                // slot you're hovering over, so we just reuse it here.
                client.gameMode.handleInventoryMouseClick(
                        menu.containerId, i, 40, ClickType.SWAP, player
                );
                break;
            }
        }
    }
}

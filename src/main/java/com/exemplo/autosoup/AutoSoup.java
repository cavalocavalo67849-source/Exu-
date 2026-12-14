package com.exemplo.autosoup;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = "autosoup", name = "AutoSoup", version = "1.0", clientSideOnly = true)
public class AutoSoup {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final KeyBinding key = new KeyBinding("Tomar sopa", Keyboard.KEY_G, "AutoSoup");

    private final KeyBinding teclaDrop = new KeyBinding("Ligar/desligar drop", Keyboard.KEY_Z, "AutoSoup");
    private boolean dropar = true;

    // 0 = parado, 1 = beber, 2 = dropar (Q), 3 = voltar ao slot anterior
    private int etapa = 0;
    private int slotAnterior;
    private final java.util.Random random = new java.util.Random();

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ClientRegistry.registerKeyBinding(key);
        ClientRegistry.registerKeyBinding(teclaDrop);
        MinecraftForge.EVENT_BUS.register(this);
    }

    // Cada tick dura 50ms, e cada etapa acontece em um tick
    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;

        if (mc.thePlayer == null || mc.currentScreen != null) {
            etapa = 0;
            return;
        }

        boolean apertou = key.isPressed();

        if (teclaDrop.isPressed()) {
            dropar = !dropar;
        }

        if (etapa == 0) {
            // Com a vida cheia não faz nada, para não jogar fora uma sopa sem usar
            if (!apertou || mc.thePlayer.getHealth() >= mc.thePlayer.getMaxHealth()) return;
            int slot = procurarSopa();
            if (slot == -1) return;
            slotAnterior = mc.thePlayer.inventory.currentItem;
            mc.thePlayer.inventory.currentItem = slot;
            etapa = 1;
        } else if (etapa == 1) {
            ItemStack item = mc.thePlayer.getHeldItem();
            if (item != null && item.getItem() == Items.mushroom_stew) {
                mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, item);
            }
            etapa = dropar ? 2 : 3; // sem drop, vai direto para a volta
        } else if (etapa == 2) {
            mc.thePlayer.dropOneItem(false); // mesmo efeito da tecla Q
            etapa = 3;
        } else {
            mc.thePlayer.inventory.currentItem = slotAnterior;
            etapa = 0;
        }
    }

    // Sorteia um dos slots da hotbar que têm sopa
    private int procurarSopa() {
        int[] slots = new int[9];
        int total = 0;
        for (int i = 0; i < 9; i++) {
            ItemStack item = mc.thePlayer.inventory.getStackInSlot(i);
            if (item != null && item.getItem() == Items.mushroom_stew) {
                slots[total++] = i;
            }
        }
        return total == 0 ? -1 : slots[random.nextInt(total)];
    }
}

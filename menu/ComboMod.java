package de.combo;

import java.util.function.Predicate;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;

public class ComboMod implements ClientModInitializer {
    private static final int WAFFE = 1;
    private static final int WINDCHARGE = 3;

    public static boolean an = true;
    public static boolean stunSlam = true;
    public static boolean windchargeWechsel = true;
    public static boolean zurueckWechseln = false;
    public static int verzoegerung = 2;

    private Entity ziel;
    private int phase = 0;
    private int warten = 0;
    private KeyMapping menuTaste;

    @Override
    public void onInitializeClient() {
        menuTaste = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "Combo Menü", InputConstants.KEY_K, KeyMapping.Category.MISC));

        ClientPreAttackCallback.EVENT.register((client, player, clicks) -> {
            if (!an) return false;
            if (ziel != null) return true;
            if (clicks == 0) return false;

            int slot = player.getInventory().getSelectedSlot();

            if (slot == WINDCHARGE && windchargeWechsel) {
                player.getInventory().setSelectedSlot(WAFFE);
                return false;
            }

            if (slot == WAFFE && stunSlam
                    && client.hitResult instanceof EntityHitResult hit
                    && hit.getEntity() instanceof LivingEntity target) {
                int axt = suche(player.getInventory()::getItem, s -> s.is(ItemTags.AXES));
                int mace = suche(player.getInventory()::getItem, s -> s.is(Items.MACE));
                if (axt < 0 || mace < 0) return false;

                player.getInventory().setSelectedSlot(axt);
                ziel = target;
                phase = 1;
                warten = verzoegerung;
                return true;
            }
            return false;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuTaste.consumeClick()) {
                client.setScreen(new ComboScreen());
            }
            if (ziel == null) return;
            var player = client.player;
            if (player == null || !ziel.isAlive() || client.gameMode == null) {
                ende();
                return;
            }
            if (--warten > 0) return;

            if (phase == 1) {
                client.gameMode.attack(player, ziel);
                player.swing(InteractionHand.MAIN_HAND);
                phase = 2;
                warten = verzoegerung;
            } else if (phase == 2) {
                int mace = suche(player.getInventory()::getItem, s -> s.is(Items.MACE));
                if (mace < 0) {
                    ende();
                    return;
                }
                player.getInventory().setSelectedSlot(mace);
                phase = 3;
                warten = verzoegerung;
            } else if (phase == 3) {
                client.gameMode.attack(player, ziel);
                player.swing(InteractionHand.MAIN_HAND);
                if (zurueckWechseln) {
                    player.getInventory().setSelectedSlot(WAFFE);
                }
                ende();
            }
        });
    }

    private void ende() {
        ziel = null;
        phase = 0;
        warten = 0;
    }

    private static int suche(java.util.function.IntFunction<ItemStack> inv, Predicate<ItemStack> passt) {
        for (int i = 0; i < 9; i++) {
            if (passt.test(inv.apply(i))) return i;
        }
        return -1;
    }
}

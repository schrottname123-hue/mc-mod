package de.combo;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ComboScreen extends Screen {
    public ComboScreen() {
        super(Component.literal("Combo Menü"));
    }

    private static Component text(String name, boolean wert) {
        return Component.literal(name + ": " + (wert ? "AN" : "AUS"));
    }

    private static class PauseRegler extends AbstractSliderButton {
        PauseRegler(int x, int y, int breite, int hoehe) {
            super(x, y, breite, hoehe, Component.empty(), (ComboMod.verzoegerung - 1) / 9.0);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal("Pause zwischen Wechseln: " + ComboMod.verzoegerung + " Ticks"));
        }

        @Override
        protected void applyValue() {
            ComboMod.verzoegerung = 1 + (int) Math.round(this.value * 9);
        }
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 100;
        int y = this.height / 2 - 70;

        addRenderableWidget(Button.builder(text("Mod", ComboMod.an), b -> {
            ComboMod.an = !ComboMod.an;
            b.setMessage(text("Mod", ComboMod.an));
        }).bounds(x, y, 200, 20).build());

        addRenderableWidget(Button.builder(text("Stun Slam (Axt, dann Mace)", ComboMod.stunSlam), b -> {
            ComboMod.stunSlam = !ComboMod.stunSlam;
            b.setMessage(text("Stun Slam (Axt, dann Mace)", ComboMod.stunSlam));
        }).bounds(x, y + 25, 200, 20).build());

        addRenderableWidget(Button.builder(text("Windcharge wechselt auf Slot 2", ComboMod.windchargeWechsel), b -> {
            ComboMod.windchargeWechsel = !ComboMod.windchargeWechsel;
            b.setMessage(text("Windcharge wechselt auf Slot 2", ComboMod.windchargeWechsel));
        }).bounds(x, y + 50, 200, 20).build());

        addRenderableWidget(Button.builder(text("Danach zurück auf Slot 2", ComboMod.zurueckWechseln), b -> {
            ComboMod.zurueckWechseln = !ComboMod.zurueckWechseln;
            b.setMessage(text("Danach zurück auf Slot 2", ComboMod.zurueckWechseln));
        }).bounds(x, y + 75, 200, 20).build());

        addRenderableWidget(new PauseRegler(x, y + 100, 200, 20));

        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
                .bounds(x, y + 130, 200, 20).build());
    }
}

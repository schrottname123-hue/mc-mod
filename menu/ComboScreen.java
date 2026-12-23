package de.combo;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ComboScreen extends Screen {
    private Button b1, b2, b3;

    public ComboScreen() {
        super(Component.literal("Combo Menü"));
    }

    private static Component text(String name, boolean wert) {
        return Component.literal(name + ": " + (wert ? "AN" : "AUS"));
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 100;
        int y = this.height / 2 - 40;

        b1 = Button.builder(text("Mod", ComboMod.an), b -> {
            ComboMod.an = !ComboMod.an;
            b.setMessage(text("Mod", ComboMod.an));
        }).bounds(x, y, 200, 20).build();

        b2 = Button.builder(text("Windcharge wechselt auf Slot 2", ComboMod.windchargeWechsel), b -> {
            ComboMod.windchargeWechsel = !ComboMod.windchargeWechsel;
            b.setMessage(text("Windcharge wechselt auf Slot 2", ComboMod.windchargeWechsel));
        }).bounds(x, y + 25, 200, 20).build();

        b3 = Button.builder(text("Danach zurück auf Slot 2", ComboMod.zurueckWechseln), b -> {
            ComboMod.zurueckWechseln = !ComboMod.zurueckWechseln;
            b.setMessage(text("Danach zurück auf Slot 2", ComboMod.zurueckWechseln));
        }).bounds(x, y + 50, 200, 20).build();

        addRenderableWidget(b1);
        addRenderableWidget(b2);
        addRenderableWidget(b3);
    }
}

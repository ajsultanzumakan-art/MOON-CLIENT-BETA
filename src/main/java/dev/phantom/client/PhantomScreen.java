package dev.phantom.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.*;

public final class PhantomScreen extends Screen {
    private String tab = "Визуал";
    private static final Map<String,List<String>> TABS = Map.of(
        "Визуал", List.of("Fullbright","ESP","HUD","Custom Crosshair","Hit Color","FPS Counter","Armor HUD","Coordinates","Target HUD"),
        "Движение", List.of("Toggle Sprint","Zoom","Keystrokes","CPS Counter"),
        "Тренировка", List.of("Silent Aim")
    );
    public PhantomScreen() { super(Component.literal("PHANTOM CLIENT")); }

    @Override protected void init() { rebuild(); }
    private void rebuild() {
        clearWidgets();
        int left = width / 2 - 190, top = height / 2 - 125;
        int ty = top + 48;
        for (String t : TABS.keySet()) {
            final String selected = t;
            addRenderableWidget(Button.builder(Component.literal(t), b -> { tab = selected; rebuild(); })
                .bounds(left + 12, ty, 105, 24).build());
            ty += 31;
        }
        int x = left + 132, y = top + 48;
        for (String module : TABS.getOrDefault(tab, List.of())) {
            boolean on = Modules.enabled(module);
            addRenderableWidget(Button.builder(Component.literal(module + "  " + (on ? "ВКЛ" : "ВЫКЛ")),
                b -> { boolean value = Modules.toggle(module); b.setMessage(Component.literal(module + "  " + (value ? "ВКЛ" : "ВЫКЛ"))); })
                .bounds(x, y, 220, 24).build());
            y += 29;
        }
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> onClose())
            .bounds(left + 132, top + 206, 220, 22).build());
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0,0,width,height,0xB8000000);
        int l=width/2-190,t=height/2-125;
        g.fill(l,t,l+380,t+250,0xFF111019);
        g.fill(l,t,l+380,t+34,0xFF25163A);
        g.fill(l,t+34,l+5,t+250,0xFFB66CFF);
        g.drawString(font,"PHANTOM CLIENT",l+14,t+12,0xFFE7D6FF);
        g.drawString(font,"1.21.4  |  FABRIC",l+270,t+12,0xFFBDA4D6);
        g.drawString(font,"Выбрано: "+tab,l+132,t+35,0xFFD7B8FF);
        super.render(g,mouseX,mouseY,delta);
    }
}

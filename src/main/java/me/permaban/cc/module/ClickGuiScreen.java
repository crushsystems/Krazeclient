package me.permaban.cc.module;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ClickGuiScreen extends Screen {

    private static final String[] TITLES = {"Combat", "Movement", "Render", "Player", "Misc"};

    private int panelW;
    private int panelH;
    private final int gap = 12;
    private int startX;
    private int startY;
    private final int headerH = 28;

    public ClickGuiScreen() {
        super(Text.literal("ClickGUI"));
    }

    @Override
    public boolean shouldPause() { return false; }

    private void layout() {
        panelW = (this.width - 40 - gap * 4) / 5;
        if (panelW > 190) panelW = 190;
        int totalW = panelW * 5 + gap * 4;
        startX = (this.width - totalW) / 2;

        panelH = 220;

        startY = (this.height - panelH) / 2 - 10;
        if (startY < 20) startY = 20;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        layout();

        // затемнение
        ctx.fill(0, 0, this.width, this.height, 0x80000000);

        int x = startX;
        for (String title : TITLES) {
            // тело панели
            ctx.fill(x, startY, x + panelW, startY + panelH, 0xFF12121C);
            // шапка
            ctx.fill(x, startY, x + panelW, startY + headerH, 0xFF1C1C2E);
            // разделитель под шапкой
            ctx.fill(x, startY + headerH, x + panelW, startY + headerH + 1, 0xFF3A3A5A);
            // заголовок (белый, с тенью)
            ctx.drawTextWithShadow(textRenderer, Text.literal(title), x + 10, startY + 10, 0xFFFFFFFF);

            x += panelW + gap;
        }

        // строка поиска внизу
        int searchW = 260;
        int searchH = 20;
        int searchX = (this.width - searchW) / 2;
        int searchY = this.height - 40;
        ctx.fill(searchX, searchY, searchX + searchW, searchY + searchH, 0xFF12121C);
        ctx.fill(searchX, searchY, searchX + searchW, searchY + 1, 0xFF3A3A5A);
        ctx.fill(searchX, searchY + searchH - 1, searchX + searchW, searchY + searchH, 0xFF3A3A5A);
        ctx.drawTextWithShadow(textRenderer, Text.literal("Поиск по модулям"), searchX + 10, searchY + 6, 0xFF8888AA);
    }
}
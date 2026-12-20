package ru.cmdpanel.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import ru.cmdpanel.Lang;

import java.util.List;

/** Подтверждение потенциально массового действия. */
public class ConfirmScreen extends PanelScreen {
    private final String command;

    public ConfirmScreen(Screen parent, String command) {
        super(parent);
        this.command = command;
    }

    @Override protected String titleText() { return Lang.get("title.confirm"); }
    @Override protected int prefW() { return 330; }
    @Override protected int prefH() { return 130; }
    @Override protected String backLabel() { return Lang.get("ui.cancel"); }
    @Override protected List<Nav> leadingNav() { return List.of(new Nav(Lang.get("ui.yes"), () -> run(command))); }
    @Override protected void build() {}

    @Override
    protected void renderContent(DrawContext ctx, int mx, int my) {
        ctx.drawCenteredTextWithShadow(textRenderer, Lang.get("kill.confirm"), width / 2, py + 34, 0xFFAA55);
        ctx.drawCenteredTextWithShadow(textRenderer, "/" + command, width / 2, py + 52, 0xFFFF55);
    }
}

package de.donutfinance;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Die kleine Leiste oben links, solange das Menue zu ist. */
public final class HudBar {
	public static final int X = 4;
	public static final int Y = 4;
	public static final int HEIGHT = 14;

	private HudBar() {}

	public static String label() {
		return "Heute: " + Money.signed(Ledger.balance());
	}

	public static void extract(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.options.hideGui) return;
		if (mc.screen instanceof FinanceScreen) return;

		String text = label();
		int w = mc.font.width(text) + 8;
		graphics.fill(X, Y, X + w, Y + HEIGHT, 0x90000000);
		graphics.text(mc.font, text, X + 4, Y + 3, Money.color(Ledger.balance()), false);
	}
}

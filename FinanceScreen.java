package de.donutfinance;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Das aufgeklappte Menue (klein, oben links). Oben auf die Leiste klicken = zu.
 * Jeder Bereich (Gekauft / Verkauft / Bezahlt / Erhalten) ist ein eigener Abschnitt,
 * der erst beim Anklicken seine Eintraege zeigt.
 */
public class FinanceScreen extends Screen {
	private static final int W = 170;
	private static final int ROW = 16;
	private static final int LINE = 10;
	private static final int MAX_LINES = 10;

	private Entry.Type open = null;

	private record Text(String s, int x, int y, int color) {}

	private final List<Text> texts = new ArrayList<>();

	public FinanceScreen() {
		super(Component.literal("Finanzen"));
	}

	@Override
	protected void init() {
		texts.clear();
		int x = HudBar.X;
		int y = HudBar.Y;

		// Kopf: Klick schliesst. Der Text wird farbig selbst gezeichnet.
		double bal = Ledger.balance();
		addRenderableWidget(Button.builder(Component.empty(), b -> onClose())
			.bounds(x, y, W, HudBar.HEIGHT + 2).build());
		texts.add(new Text(HudBar.label(), x + 6, y + 5, Money.color(bal)));
		y += HudBar.HEIGHT + 4;

		for (Entry.Type type : Entry.Type.values()) {
			final Entry.Type t = type;
			addRenderableWidget(Button.builder(Component.empty(), b -> {
				open = (open == t) ? null : t;
				rebuildWidgets();
			}).bounds(x, y, W, ROW - 2).build());

			double sum = Ledger.total(type);
			int color = type.sign > 0 ? 0xFF55FF55 : 0xFFFF5555;
			String arrow = (open == type) ? "v " : "> ";
			texts.add(new Text(arrow + type.label, x + 6, y + 3, 0xFFFFFFFF));
			String amt = (type.sign > 0 ? "+" : "-") + Money.compact(sum);
			texts.add(new Text(amt, x + W - 6 - font.width(amt), y + 3, sum == 0 ? 0xFFAAAAAA : color));
			y += ROW;

			if (open == type) {
				List<Entry> list = Ledger.list(type);
				if (list.isEmpty()) {
					texts.add(new Text("Noch nichts heute", x + 10, y + 1, 0xFFAAAAAA));
					y += LINE + 2;
				}
				int n = Math.min(list.size(), MAX_LINES);
				for (int i = 0; i < n; i++) {
					String line = font.plainSubstrByWidth(list.get(i).describe(), W - 14);
					texts.add(new Text(line, x + 10, y + 1, 0xFFDDDDDD));
					y += LINE;
				}
				if (list.size() > MAX_LINES) {
					texts.add(new Text("... +" + (list.size() - MAX_LINES) + " aeltere", x + 10, y + 1, 0xFF888888));
					y += LINE;
				}
				y += 3;
			}
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		for (Text t : texts) {
			graphics.text(font, t.s(), t.x(), t.y(), t.color(), false);
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}

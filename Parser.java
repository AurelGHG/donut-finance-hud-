package de.donutfinance;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Erkennt Chat-Nachrichten und bucht sie sofort.
 * Die Muster stehen in config/donut-finance-hud-patterns.json und koennen dort
 * an die echten DonutSMP-Texte angepasst werden (Befehl /fin reload).
 * Benannte Gruppen: who (Spieler), item, amount (Pflicht).
 */
public final class Parser {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("donut-finance-hud-patterns.json");
	private static final String AMT = "\\$\\s?(?<amount>[\\d.,]+\\s?[KkMmBbTt]?)";

	public static class Rule {
		public String type;
		public String regex;
		transient Pattern compiled;
		transient Entry.Type entryType;
	}

	private static List<Rule> rules = new ArrayList<>();
	public static boolean debug = false;

	private Parser() {}

	private static List<Rule> defaults() {
		List<Rule> d = new ArrayList<>();
		d.add(rule("RECEIVED", "(?<who>\\w+) (?:paid|sent) you " + AMT));
		d.add(rule("PAID", "You (?:paid|sent) (?<who>\\w+) " + AMT));
		d.add(rule("SOLD", "(?<who>\\w+) (?:bought|purchased) your (?<item>.+?) for " + AMT));
		d.add(rule("SOLD", "You sold (?<item>.+?) for " + AMT));
		d.add(rule("BOUGHT", "You (?:bought|purchased) (?<item>.+?) for " + AMT));
		return d;
	}

	private static Rule rule(String type, String regex) {
		Rule r = new Rule();
		r.type = type;
		r.regex = regex;
		return r;
	}

	public static void load() {
		List<Rule> read = null;
		try {
			if (Files.exists(FILE)) {
				read = GSON.fromJson(Files.readString(FILE), new TypeToken<List<Rule>>() {}.getType());
			} else {
				Files.writeString(FILE, GSON.toJson(defaults()));
			}
		} catch (Exception e) {
			FinanceHudMod.LOGGER.warn("Muster-Datei kaputt, nutze Standard", e);
		}
		if (read == null || read.isEmpty()) read = defaults();

		List<Rule> ok = new ArrayList<>();
		for (Rule r : read) {
			try {
				r.entryType = Entry.Type.valueOf(r.type.toUpperCase());
				r.compiled = Pattern.compile(r.regex, Pattern.CASE_INSENSITIVE);
				ok.add(r);
			} catch (Exception e) {
				FinanceHudMod.LOGGER.warn("Ungueltiges Muster uebersprungen: {}", r.regex);
			}
		}
		rules = ok;
	}

	private static String group(Matcher m, String name) {
		try {
			String g = m.group(name);
			return g == null ? "" : g.trim();
		} catch (IllegalArgumentException e) {
			return "";
		}
	}

	/** Gibt true zurueck, wenn die Nachricht gebucht wurde. */
	public static boolean handle(String text) {
		if (text == null || text.isEmpty()) return false;
		for (Rule r : rules) {
			Matcher m = r.compiled.matcher(text);
			if (!m.find()) continue;
			double amount = Money.parse(group(m, "amount"));
			if (Double.isNaN(amount) || amount <= 0) continue;
			Ledger.add(r.entryType, group(m, "who"), group(m, "item"), amount);
			return true;
		}
		if (debug && text.contains("$")) {
			FinanceHudMod.LOGGER.info("[debug] nicht erkannt: {}", text);
		}
		return false;
	}
}

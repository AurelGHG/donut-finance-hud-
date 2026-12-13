package de.donutfinance;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Speichert die Eintraege des heutigen Tages und rechnet sofort alles zusammen. */
public final class Ledger {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("donut-finance-hud");
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

	private static LocalDate day = LocalDate.now();
	private static List<Entry> entries = new ArrayList<>();
	private static boolean loaded = false;

	private Ledger() {}

	private static Path file(LocalDate d) {
		return DIR.resolve(d + ".json");
	}

	/** Wechselt automatisch auf den neuen Tag, wenn Mitternacht vorbei ist. */
	private static synchronized void ensureToday() {
		LocalDate now = LocalDate.now();
		if (loaded && now.equals(day)) return;
		day = now;
		entries = new ArrayList<>();
		try {
			Path f = file(day);
			if (Files.exists(f)) {
				List<Entry> read = GSON.fromJson(Files.readString(f), new TypeToken<List<Entry>>() {}.getType());
				if (read != null) entries = new ArrayList<>(read);
			}
		} catch (Exception e) {
			FinanceHudMod.LOGGER.warn("Konnte Tagesdatei nicht lesen", e);
		}
		loaded = true;
	}

	private static void save() {
		try {
			Files.createDirectories(DIR);
			Files.writeString(file(day), GSON.toJson(entries));
		} catch (IOException e) {
			FinanceHudMod.LOGGER.warn("Konnte Tagesdatei nicht speichern", e);
		}
	}

	public static synchronized void add(Entry.Type type, String who, String item, double amount) {
		ensureToday();
		entries.add(new Entry(type, who, item, amount, LocalTime.now().format(TIME)));
		save();
	}

	public static synchronized void clearToday() {
		ensureToday();
		entries.clear();
		save();
	}

	/** Heutige Bilanz: Einnahmen minus Ausgaben. */
	public static synchronized double balance() {
		ensureToday();
		double sum = 0;
		for (Entry e : entries) sum += e.signed();
		return sum;
	}

	/** Summe eines Bereichs (immer positiv). */
	public static synchronized double total(Entry.Type type) {
		ensureToday();
		double sum = 0;
		for (Entry e : entries) if (e.type == type) sum += e.amount;
		return sum;
	}

	/** Eintraege eines Bereichs, neueste zuerst. */
	public static synchronized List<Entry> list(Entry.Type type) {
		ensureToday();
		List<Entry> out = new ArrayList<>();
		for (int i = entries.size() - 1; i >= 0; i--) {
			if (entries.get(i).type == type) out.add(entries.get(i));
		}
		return out;
	}
}

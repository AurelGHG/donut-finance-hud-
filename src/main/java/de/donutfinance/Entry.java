package de.donutfinance;

public class Entry {
	public enum Type {
		BOUGHT("Gekauft", -1),
		SOLD("Verkauft", +1),
		PAID("Bezahlt", -1),
		RECEIVED("Erhalten", +1);

		public final String label;
		/** +1 = Einnahme, -1 = Ausgabe */
		public final int sign;

		Type(String label, int sign) {
			this.label = label;
			this.sign = sign;
		}
	}

	public Type type;
	/** Spieler (bei Zahlung, Kauf, Verkauf) oder leer */
	public String who = "";
	/** Item oder leer */
	public String item = "";
	public double amount;
	/** Uhrzeit, Format HH:mm:ss */
	public String time = "";

	public Entry() {}

	public Entry(Type type, String who, String item, double amount, String time) {
		this.type = type;
		this.who = who == null ? "" : who;
		this.item = item == null ? "" : item;
		this.amount = amount;
		this.time = time;
	}

	public double signed() {
		return type.sign * amount;
	}

	public String describe() {
		StringBuilder sb = new StringBuilder(time.length() >= 5 ? time.substring(0, 5) : time).append(' ');
		if (!item.isEmpty()) sb.append(item).append(' ');
		if (!who.isEmpty()) sb.append(type == Type.RECEIVED || type == Type.SOLD ? "von " : "an ").append(who).append(' ');
		sb.append(Money.compact(amount));
		return sb.toString();
	}
}

package de.donutfinance;

import java.util.Locale;

/** Zahlen wie "1.5M", "200k", "1,250" lesen und kompakt anzeigen. */
public final class Money {
	private Money() {}

	public static double parse(String raw) {
		String s = raw.trim().replace(",", "").replace(" ", "");
		if (s.isEmpty()) return Double.NaN;
		double mult = 1;
		char last = Character.toUpperCase(s.charAt(s.length() - 1));
		switch (last) {
			case 'K' -> mult = 1e3;
			case 'M' -> mult = 1e6;
			case 'B' -> mult = 1e9;
			case 'T' -> mult = 1e12;
			default -> { }
		}
		if (mult != 1) s = s.substring(0, s.length() - 1);
		try {
			return Double.parseDouble(s) * mult;
		} catch (NumberFormatException e) {
			return Double.NaN;
		}
	}

	/** 1234567 -> "1.23M" */
	public static String compact(double v) {
		double a = Math.abs(v);
		String suffix = "";
		double x = a;
		if (a >= 1e12) { x = a / 1e12; suffix = "T"; }
		else if (a >= 1e9) { x = a / 1e9; suffix = "B"; }
		else if (a >= 1e6) { x = a / 1e6; suffix = "M"; }
		else if (a >= 1e3) { x = a / 1e3; suffix = "K"; }
		String num = suffix.isEmpty()
			? String.format(Locale.ROOT, "%.0f", x)
			: String.format(Locale.ROOT, "%.2f", x).replaceAll("0+$", "").replaceAll("\\.$", "");
		return num + suffix;
	}

	/** Mit Vorzeichen: "+1.2M" / "-300K" / "0" */
	public static String signed(double v) {
		if (Math.abs(v) < 0.5) return "0";
		return (v > 0 ? "+" : "-") + compact(v);
	}

	/** ARGB-Farbe: gruen bei plus, rot bei minus, weiss bei null. */
	public static int color(double v) {
		if (Math.abs(v) < 0.5) return 0xFFFFFFFF;
		return v > 0 ? 0xFF55FF55 : 0xFFFF5555;
	}
}

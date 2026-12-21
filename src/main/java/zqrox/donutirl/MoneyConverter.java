package zqrox.donutirl;

import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MoneyConverter {
    // a line that is only: optional icon (up to 3 non-digit chars) + number + optional K/M/B/T
    private static final Pattern LINE = Pattern.compile("^[^0-9]{0,3}\\s*(\\d[\\d,]*(?:\\.\\d+)?)\\s*([kKmMbBtT])?\\s*$");

    public static Text convert(Text in) {
        if (in == null) return null;
        String plain = in.getString();
        boolean any = false;
        for (String l : plain.split("\n", -1)) {
            if (LINE.matcher(l).matches()) { any = true; break; }
        }
        if (!any) return in;

        MutableText out = Text.empty();
        StringBuilder line = new StringBuilder();
        in.visit((style, str) -> {
            int start = 0;
            for (int i = 0; i < str.length(); i++) {
                if (str.charAt(i) == '\n') {
                    String piece = str.substring(start, i);
                    out.append(Text.literal(piece).setStyle(style));
                    line.append(piece);
                    flush(out, line);
                    out.append(Text.literal("\n").setStyle(style));
                    start = i + 1;
                }
            }
            String rest = str.substring(start);
            out.append(Text.literal(rest).setStyle(style));
            line.append(rest);
            return Optional.empty();
        }, Style.EMPTY);
        flush(out, line);
        return out;
    }

    private static void flush(MutableText out, StringBuilder line) {
        Matcher m = LINE.matcher(line.toString());
        if (m.matches()) {
            try {
                double n = Double.parseDouble(m.group(1).replace(",", ""));
                String s = m.group(2) == null ? "" : m.group(2).toUpperCase();
                double mult = switch (s) {
                    case "K" -> 1e3; case "M" -> 1e6; case "B" -> 1e9; case "T" -> 1e12; default -> 1;
                };
                double usd = n * mult / 1e9 * Rate.usdPerBillion;
                out.append(Text.literal("  irl " + fmt(usd) + "$").formatted(Formatting.RED));
            } catch (NumberFormatException ignored) { }
        }
        line.setLength(0);
    }

    private static String fmt(double usd) {
        if (usd >= 100) return String.format("%,.0f", usd);
        if (usd >= 1) return String.format("%.2f", usd).replaceAll("\\.?0+$", "");
        return String.format("%.3f", usd);
    }
}

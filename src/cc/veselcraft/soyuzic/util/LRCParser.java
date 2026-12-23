package cc.veselcraft.soyuzic.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import cc.veselcraft.soyuzic.domain.SyncLyrics;

public class LRCParser {
    public static String generate(SyncLyrics[] lyrics) {
        String out = "";
        for (SyncLyrics line : lyrics) {
            long ms = Math.max(0, line.Interval);
            out += String.format(Locale.US, "[%02d:%02d.%02d] %s\n",
                    ms / 60000, ms / 1000 % 60, ms / 10 % 100, line.Line);
        }
        return out;
    }

    public static SyncLyrics[] read(Reader reader) throws IOException {
        final Pattern LINE = Pattern.compile("\\[(\\d+):(\\d\\d)\\.(\\d\\d)\\](.*)");
        List<SyncLyrics> lines = new ArrayList<SyncLyrics>();
        BufferedReader in = new BufferedReader(reader);
        String s;

        while((s = in.readLine()) != null) {
            Matcher m = LINE.matcher(s);
            if (!m.matches()) continue;

            long ms = Long.parseLong(m.group(1)) * 60000
                    + Long.parseLong(m.group(2)) * 1000
                    + Long.parseLong(m.group(3)) * 10;
            lines.add(new SyncLyrics(ms, m.group(4)));
        }
        return lines.toArray(new SyncLyrics[0]);
    }
}

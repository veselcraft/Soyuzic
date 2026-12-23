package cc.veselcraft.soyuzic.service.parser;

import android.content.Context;
import cc.veselcraft.soyuzic.domain.SyncLyrics;
import cc.veselcraft.soyuzic.R;
import cc.veselcraft.soyuzic.domain.Lyrics;
import cc.veselcraft.soyuzic.util.ProgressListener;
import org.xmlpull.v1.XmlPullParser;

import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.XMLFormatter;

public class SyncLyricsParser extends AbstractParser {
    public SyncLyricsParser(Context context) {
        super(context);
    }

    public SyncLyrics[] parse(Reader reader, ProgressListener progressListener) throws Exception {
        updateProgress(progressListener, R.string.parser_reading);
        init(reader);

        List<SyncLyrics> lyrics = new ArrayList<SyncLyrics>();
        int eventType;
        do {
            eventType = nextParseEvent();
            if (eventType == XmlPullParser.START_TAG) {
                String name = getElementName();
                if ("lyricsList".equals(name)) {
                    nextParseEvent();
                    name = getElementName();
                    if ("structuredLyrics".equals(name) && getBoolean("synced")) {
                        boolean staph = false;
                        do {
                            nextParseEvent();
                            name = getElementName();
                            if ("line".equals(name)) {
                                long Interval = getLong("start");
                                String text = "";
                                if (nextParseEvent() == XmlPullParser.TEXT) { //проигрыш или конец
                                    text = getText();
                                    nextParseEvent();
                                }
                                lyrics.add(new SyncLyrics(Interval, text));
                            } else {
                                staph = true;
                            }
                        } while (staph == false);
                    }
                } else if ("error".equals(name)) {
                    handleError();
                }
            }
        } while (eventType != XmlPullParser.END_DOCUMENT);

        validate();
        return lyrics.toArray(new SyncLyrics[lyrics.size()]);
    }

}

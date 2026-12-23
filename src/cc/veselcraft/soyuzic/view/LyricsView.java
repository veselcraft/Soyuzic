package cc.veselcraft.soyuzic.view;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;

import cc.veselcraft.soyuzic.R;
import cc.veselcraft.soyuzic.domain.SyncLyrics;

public class LyricsView extends ListView {
    private SyncLyrics[] lyrics = new SyncLyrics[0];
    private final LyricsRows rows = new LyricsRows();
    private int activeIndex = -1;
    // see dispatchTouchEvent
    private long touchedAt;

    public LyricsView(Context c, AttributeSet a) {
        super(c, a);
        setAdapter(rows);
        setDivider(null);
    }

    public void setLyrics(SyncLyrics[] l) {
        if (l == null) {
            lyrics = new SyncLyrics[0];
        } else {
            lyrics = l;
        }
        activeIndex = -1;
        rows.notifyDataSetChanged();
        setSelection(0);
    }

    public boolean isLyricsLoaded() {
        return lyrics.length == 0 ? false : true;
    }

    public void setActive(long ms) {
        int line = -1;
        while (line + 1 < lyrics.length && lyrics[line + 1].Interval <= ms) line++;
        if (line == activeIndex || getHeight() == 0) return;

        activeIndex = line;
        for (int i = 0; i < getChildCount(); i++) {
            paint(getChildAt(i), getFirstVisiblePosition() + i);
        }
        if (line < 0 || SystemClock.uptimeMillis() - touchedAt < 3000) return;

        int pos = line;
        View child = getChildAt(pos - getFirstVisiblePosition());
        if (child != null) {
            smoothScrollBy((child.getTop() + child.getBottom() - getHeight()) / 2, 300);
        } else {
            setSelectionFromTop(pos, getHeight() / 3);
        }
    }

    private void paint(View v, int pos) {
        if (v instanceof TextView) {
            TypedArray ta = getContext().obtainStyledAttributes(new int[]{android.R.attr.textColorPrimary});
            int activeColor = ta.getColor(0, Color.GRAY);
            ta.recycle();
            int dimColor = (activeColor & 0x00FFFFFF) | 0x66000000;
            ((TextView) v).setTextColor(pos == activeIndex ? activeColor : dimColor);
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent e) {
        // in case if user want to read the lyrics,
        // scroll them, so this view won't refuse
        touchedAt = SystemClock.uptimeMillis();
        return super.dispatchTouchEvent(e);
    }

    private class LyricsRows extends BaseAdapter {
        public int getCount() {
            return lyrics.length;
        }

        public Object getItem(int p) {
            return p < lyrics.length ? lyrics[p] : null;
        }

        public long getItemId(int p) {
            return p;
        }

        public View getView(int p, View v, ViewGroup parent) {
            TextView t = (TextView) v;
            if (t == null) {
                t = new TextView(getContext());
                t.setTextSize(20);
            }
            t.setText(lyrics[p].Line);
            t.setPadding(10, 0, 0, 10);
            paint(v, p);
            return t;
        }
    }
}

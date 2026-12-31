package io.github.neomatrixcode.segclock;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.view.View;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/** Dibuja la hora con digitos de siete segmentos. */
public class ClockView extends View {

    // Segmentos encendidos por digito, en orden a b c d e f g.
    private static final boolean[][] DIGITS = {
            {true, true, true, true, true, true, false},     // 0
            {false, true, true, false, false, false, false}, // 1
            {true, true, false, true, true, false, true},    // 2
            {true, true, true, true, false, false, true},    // 3
            {false, true, true, false, false, true, true},   // 4
            {true, false, true, true, false, true, true},    // 5
            {true, false, true, true, true, true, true},     // 6
            {true, true, true, false, false, false, false},  // 7
            {true, true, true, true, true, true, true},      // 8
            {true, true, true, true, false, true, true},     // 9
    };
    private static final boolean[] BLANK = new boolean[7];

    private static final float DIGIT_RATIO = 1.75f; // alto / ancho
    private static final float GAP = 0.22f;         // separacion entre digitos (en anchos)
    private static final float COLON_W = 0.42f;     // ancho del separador

    boolean use24h = true;
    boolean showSeconds = false;
    boolean showDate = true;
    boolean nightDim = false;
    int color = Color.WHITE;

    private final Paint lit = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ghost = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final Calendar cal = Calendar.getInstance();

    public ClockView(Context c) {
        super(c);
        setBackgroundColor(Color.BLACK);
        text.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        text.setTextAlign(Paint.Align.CENTER);
        text.setLetterSpacing(0.25f);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        long now = System.currentTimeMillis();
        cal.setTimeInMillis(now);
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);
        int second = cal.get(Calendar.SECOND);
        boolean pm = hour >= 12;
        if (!use24h) {
            hour = hour % 12;
            if (hour == 0) hour = 12;
        }

        int alpha = nightDim ? 150 : 255;
        lit.setColor(color);
        lit.setAlpha(alpha);
        ghost.setColor(color);
        ghost.setAlpha(nightDim ? 10 : 20);
        text.setColor(color);
        text.setAlpha(nightDim ? 110 : 190);

        float vw = getWidth();
        float vh = getHeight();
        boolean bottomLine = showDate || !use24h;

        // Unidades de ancho: digitos, separaciones y dos puntos.
        int groups = showSeconds ? 3 : 2;
        float units = groups * (2 + GAP) + (groups - 1) * (COLON_W + 2 * GAP);

        float amp = Math.min(vw, vh) * 0.015f; // desplazamiento contra quemado
        float availW = vw * 0.94f - 2 * amp;
        float availH = vh * 0.90f - 2 * amp;
        float lineFrac = bottomLine ? 0.20f : 0f; // alto de la linea de fecha relativo al digito
        float w = Math.min(availW / units, availH / (DIGIT_RATIO * (1 + lineFrac)));
        float h = w * DIGIT_RATIO;
        float totalW = units * w;
        float totalH = h * (1 + lineFrac);

        // Se mueve unos pixeles cada minuto para no marcar la pantalla.
        long k = now / 60000L;
        float dx = (float) (amp * Math.sin(k * 0.9));
        float dy = (float) (amp * Math.cos(k * 0.7));

        float x = (vw - totalW) / 2f + dx;
        float y = (vh - totalH) / 2f + dy;

        boolean colonOn = (second % 2) == 0;
        int[] parts = showSeconds ? new int[]{hour, minute, second} : new int[]{hour, minute};
        for (int i = 0; i < parts.length; i++) {
            int tens = parts[i] / 10;
            int ones = parts[i] % 10;
            boolean blankTens = i == 0 && !use24h && tens == 0;
            drawDigit(canvas, x, y, w, h, blankTens ? BLANK : DIGITS[tens]);
            x += w + GAP * w;
            drawDigit(canvas, x, y, w, h, DIGITS[ones]);
            x += w;
            if (i < parts.length - 1) {
                x += GAP * w;
                drawColon(canvas, x, y, w, h, colonOn);
                x += COLON_W * w + GAP * w;
            }
        }

        if (bottomLine) {
            StringBuilder sb = new StringBuilder();
            if (showDate) {
                String d = new SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(cal.getTime());
                sb.append(d.replace(".", "").toUpperCase(Locale.getDefault()));
            }
            if (!use24h) {
                if (sb.length() > 0) sb.append("  ");
                sb.append(pm ? "PM" : "AM");
            }
            text.setTextSize(h * lineFrac * 0.62f);
            canvas.drawText(sb.toString(), vw / 2f + dx, y + h + h * lineFrac * 0.92f, text);
        }
    }

    private void drawColon(Canvas c, float x, float y, float w, float h, boolean on) {
        float s = w * 0.17f;
        float cx = x + COLON_W * w / 2f;
        Paint p = on ? lit : ghost;
        c.drawRect(cx - s / 2, y + h * 0.33f - s / 2, cx + s / 2, y + h * 0.33f + s / 2, p);
        c.drawRect(cx - s / 2, y + h * 0.67f - s / 2, cx + s / 2, y + h * 0.67f + s / 2, p);
    }

    private void drawDigit(Canvas c, float x, float y, float w, float h, boolean[] seg) {
        float t = w * 0.17f;   // grosor del segmento
        float g = t * 0.14f;   // hueco entre segmentos
        float l = x + t / 2, r = x + w - t / 2;
        float top = y + t / 2, mid = y + h / 2, bot = y + h - t / 2;

        horizontal(c, l + g, r - g, top, t, seg[0]);        // a
        vertical(c, r, top + g, mid - g, t, seg[1]);        // b
        vertical(c, r, mid + g, bot - g, t, seg[2]);        // c
        horizontal(c, l + g, r - g, bot, t, seg[3]);        // d
        vertical(c, l, mid + g, bot - g, t, seg[4]);        // e
        vertical(c, l, top + g, mid - g, t, seg[5]);        // f
        horizontal(c, l + g, r - g, mid, t, seg[6]);        // g
    }

    private void horizontal(Canvas c, float x1, float x2, float y, float t, boolean on) {
        float half = t / 2;
        path.rewind();
        path.moveTo(x1, y);
        path.lineTo(x1 + half, y - half);
        path.lineTo(x2 - half, y - half);
        path.lineTo(x2, y);
        path.lineTo(x2 - half, y + half);
        path.lineTo(x1 + half, y + half);
        path.close();
        c.drawPath(path, on ? lit : ghost);
    }

    private void vertical(Canvas c, float x, float y1, float y2, float t, boolean on) {
        float half = t / 2;
        path.rewind();
        path.moveTo(x, y1);
        path.lineTo(x + half, y1 + half);
        path.lineTo(x + half, y2 - half);
        path.lineTo(x, y2);
        path.lineTo(x - half, y2 - half);
        path.lineTo(x - half, y1 + half);
        path.close();
        c.drawPath(path, on ? lit : ghost);
    }
}

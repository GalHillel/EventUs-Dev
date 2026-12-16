package com.example.eventus.ui.common;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.Random;

/**
 * The cover of an event: the folded ribbon of the logo, with other folds and colors for each event.
 * It is drawn from the event id, so an event looks the same on every phone and needs no picture.
 */
public class RibbonView extends View {
    /** Background, top of the ribbon, bottom of the ribbon, back of the ribbon. */
    private static final int[][] PALETTES = {
            {0xFFDDF2FD, 0xFF6CC5F2, 0xFFE03A93, 0xFF3A3FA8},
            {0xFFFFEFD3, 0xFFFFC95C, 0xFFEC5F3A, 0xFF7E2A4A},
            {0xFFD9F3EE, 0xFF78D6C6, 0xFF0B7A8F, 0xFF0C3F5B},
            {0xFFFCE5EF, 0xFFF6A9C8, 0xFFBF2271, 0xFF52246B},
            {0xFFE8F3DA, 0xFFB7D971, 0xFF2E8B5C, 0xFF174A40},
    };

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path fronts = new Path();
    private final Path backs = new Path();
    private int[] palette = PALETTES[0];
    private Shader gradient;
    private long seed = 7;

    public RibbonView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public void setEvent(String eventId) {
        seed = eventId.hashCode();
        palette = PALETTES[Math.floorMod(eventId.hashCode() * 31 + eventId.charAt(eventId.length() - 1), PALETTES.length)];
        fold(getWidth(), getHeight());
        invalidate();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        fold(width, height);
    }

    /** Each strip rises from a fold at the bottom to a fold at the top. The back of the ribbon joins two strips. */
    private void fold(int width, int height) {
        fronts.reset();
        backs.reset();
        gradient = new LinearGradient(0, height * 0.1f, 0, height, palette[1], palette[2], Shader.TileMode.CLAMP);
        if (width == 0 || height == 0) {
            return;
        }
        Random random = new Random(seed);
        float strip = Math.min(Math.max(height * 0.30f, width * 0.11f), width * 0.22f);
        float base = height * (0.92f + random.nextFloat() * 0.2f);
        float bottomX = -strip * (0.2f + random.nextFloat());
        float topX = 0;
        float topY = 0;
        for (int i = 0; bottomX < width; i++) {
            if (i > 0) {
                float fall = (base - topY) * 0.45f;
                float lean = strip * 0.22f;
                backs.moveTo(topX, topY);
                backs.lineTo(bottomX + lean, base - fall);
                backs.lineTo(bottomX, base);
                backs.lineTo(topX - lean, topY + fall);
                backs.close();
            }
            topX = bottomX + strip * (1.25f + random.nextFloat() * 0.25f);
            topY = height * (0.08f + random.nextFloat() * 0.5f);
            float curve = Math.min(strip, (base - topY) * 0.45f);
            fronts.moveTo(bottomX, base);
            edge(bottomX, base, topX - strip, topY + curve, topX, topY, curve);
            edge(topX, topY, bottomX + strip, base - curve, bottomX, base, curve);
            fronts.close();
            bottomX = topX + strip * (0.45f + random.nextFloat() * 0.35f);
        }
    }

    /** A straight edge from one fold to (x, y), which then bends into the next fold without a corner. */
    private void edge(float fromX, float fromY, float x, float y, float foldX, float foldY, float curve) {
        float length = (float) Math.hypot(x - fromX, y - fromY);
        float bend = curve * 0.6f / length;
        fronts.lineTo(x, y);
        fronts.cubicTo(x + (x - fromX) * bend, y + (y - fromY) * bend, (x + foldX) / 2, foldY, foldX, foldY);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawColor(palette[0]);
        paint.setShader(null);
        paint.setColor(palette[3]);
        canvas.drawPath(backs, paint);
        paint.setShader(gradient);
        canvas.drawPath(fronts, paint);
    }
}

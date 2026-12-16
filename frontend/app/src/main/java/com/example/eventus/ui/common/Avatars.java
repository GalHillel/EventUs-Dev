package com.example.eventus.ui.common;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;

import com.bumptech.glide.Glide;
import com.example.eventus.R;
import com.example.eventus.data.Database;

import java.util.Locale;

/** Shows the picture of a user, or the initials on a color that belongs to the name. */
public final class Avatars {
    private static final int[][] COLORS = {
            {0xFFCDEBFA, 0xFF0A4F73}, {0xFFFADCE9, 0xFF8A1450}, {0xFFD2F0E9, 0xFF0B5A5C},
            {0xFFFFE7BF, 0xFF7A3B12}, {0xFFE1DFF8, 0xFF34358C}, {0xFFE0EFCB, 0xFF23573C},
    };

    private Avatars() {
    }

    public static void show(ImageView view, String name, String pictureId) {
        view.setClipToOutline(true);
        Drawable initials = new Initials(view, name);
        if (pictureId.isEmpty()) {
            Glide.with(view).clear(view);
            view.setImageDrawable(initials);
        } else {
            Glide.with(view).load(Database.profilePic(pictureId)).placeholder(initials).error(initials).centerCrop().into(view);
        }
    }

    static String initials(String name) {
        String[] words = name.trim().split("\\s+");
        String first = words[0].isEmpty() ? "?" : words[0].substring(0, words[0].offsetByCodePoints(0, 1));
        if (words.length == 1) {
            return first.toUpperCase(Locale.ROOT);
        }
        String last = words[words.length - 1];
        return (first + last.substring(0, last.offsetByCodePoints(0, 1))).toUpperCase(Locale.ROOT);
    }

    private static final class Initials extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int[] colors;
        private final String text;

        Initials(ImageView view, String name) {
            text = initials(name);
            colors = COLORS[Math.floorMod(name.hashCode(), COLORS.length)];
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTypeface(ResourcesCompat.getFont(view.getContext(), R.font.figtree_bold));
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect bounds = getBounds();
            canvas.drawColor(colors[0]);
            paint.setColor(colors[1]);
            paint.setTextSize(bounds.height() * 0.38f);
            canvas.drawText(text, bounds.exactCenterX(), bounds.exactCenterY() - (paint.ascent() + paint.descent()) / 2, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.OPAQUE;
        }
    }
}

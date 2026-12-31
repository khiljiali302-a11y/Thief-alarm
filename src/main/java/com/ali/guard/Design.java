package com.ali.guard;

import android.graphics.*;
import android.graphics.drawable.Drawable;

public class Design {
    static int shade(int color, float f) {
        return Color.rgb(Math.min(255, (int) (Color.red(color) * f)),
                Math.min(255, (int) (Color.green(color) * f)),
                Math.min(255, (int) (Color.blue(color) * f)));
    }

    abstract static class Art extends Drawable {
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        @Override public void setAlpha(int a) { }
        @Override public void setColorFilter(ColorFilter f) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    static Drawable background(int color) {
        return new Art() {
            @Override public void draw(Canvas c) {
                float w = getBounds().width(), h = getBounds().height();
                p.setStyle(Paint.Style.FILL);
                p.setShader(new RadialGradient(w / 2, h / 2, h * 0.65f,
                        shade(color, 1.15f), shade(color, 0.4f), Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h, p);
                p.setShader(null);
                wave(c, w, h, 0.28f, -0.20f);
                wave(c, w, h, 0.20f, 0.22f);
                wave(c, w, h, 0.78f, -0.14f);
                wave(c, w, h, 0.86f, -0.24f);
            }

            private void wave(Canvas c, float w, float h, float y, float bend) {
                Path path = new Path();
                path.moveTo(0, h * y);
                path.cubicTo(w * 0.35f, h * (y - bend),
                        w * 0.65f, h * (y + bend), w, h * y);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(3);
                p.setColor(Color.argb(55, 255, 255, 255));
                c.drawPath(path, p);
                path.lineTo(w, y < 0.5f ? 0 : h);
                path.lineTo(0, y < 0.5f ? 0 : h);
                path.close();
                p.setStyle(Paint.Style.FILL);
                p.setColor(Color.argb(10, 255, 255, 255));
                c.drawPath(path, p);
            }
        };
    }

    static Drawable button(int light, int dark, int glow) {
        return new Art() {
            @Override public void draw(Canvas c) {
                float x = getBounds().exactCenterX(), y = getBounds().exactCenterY();
                float r = getBounds().width() / 2f;
                p.setShader(null);
                p.setStyle(Paint.Style.FILL);
                p.setColor(Color.argb(55, 255, 255, 255));
                c.drawCircle(x, y, r * 0.99f, p);
                p.setColor(dark);
                c.drawCircle(x, y, r * 0.90f, p);
                p.setStyle(Paint.Style.STROKE);
                float[] widths = {0.14f, 0.08f, 0.03f};
                int[] alphas = {45, 90, 255};
                for (int i = 0; i < 3; i++) {
                    p.setStrokeWidth(r * widths[i]);
                    p.setColor((glow & 0x00FFFFFF) | (alphas[i] << 24));
                    c.drawCircle(x, y, r * 0.86f, p);
                }
                p.setStyle(Paint.Style.FILL);
                p.setColor(Color.BLACK);
                p.setShader(new LinearGradient(x - r / 2, y - r, x + r / 2, y + r,
                        light, dark, Shader.TileMode.CLAMP));
                c.drawCircle(x, y, r * 0.74f, p);
                p.setShader(new LinearGradient(x, y - r * 0.7f, x, y,
                        Color.argb(110, 255, 255, 255), Color.TRANSPARENT,
                        Shader.TileMode.CLAMP));
                c.drawOval(x - r * 0.56f, y - r * 0.68f, x + r * 0.56f, y + r * 0.05f, p);
            }
        };
    }
}

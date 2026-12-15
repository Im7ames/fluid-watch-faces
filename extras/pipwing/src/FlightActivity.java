package com.fluid.pipwing;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import java.util.Random;

public final class FlightActivity extends Activity {
    private Board board;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        board = new Board(this);
        setContentView(board);
    }

    @Override protected void onPause() {
        board.freeze();
        super.onPause();
    }

    private static final class Board extends View {
        private static final int MINT = 0xFF96E6CD, CREAM = 0xFFFFF1D4;
        private final Flight game = new Flight(new Random());
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path beak = new Path();
        private final SharedPreferences prefs;
        private final Runnable frame = this::invalidate;
        private long last, retryAfter;
        private int best, displayed;
        private String bestText, points = "0";

        Board(Context context) {
            super(context);
            prefs = context.getSharedPreferences("score", MODE_PRIVATE);
            best = prefs.getInt("best", 0);
            bestText = "Best  " + best;
            paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            paint.setTextAlign(Paint.Align.CENTER);
            beak.moveTo(10, -4);
            beak.lineTo(19, 0);
            beak.lineTo(10, 4);
            beak.close();
            setClickable(true);
            setContentDescription("Pipwing. Tap to fly through the gaps.");
        }

        void freeze() {
            removeCallbacks(frame);
            game.pause();
            invalidate();
        }

        @Override public void onWindowFocusChanged(boolean focus) {
            super.onWindowFocusChanged(focus);
            if (!focus) freeze();
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN) performClick();
            return true;
        }

        @Override public boolean performClick() {
            super.performClick();
            long now = SystemClock.uptimeMillis();
            if (now < retryAfter || !hasWindowFocus()) return true;
            boolean starting = game.state != Flight.PLAYING;
            game.tap();
            if (starting) {
                last = now;
                invalidate();
            }
            return true;
        }

        @Override protected void onDraw(Canvas c) {
            long now = SystemClock.uptimeMillis();
            if (game.state == Flight.PLAYING) {
                game.advance((now - last) * .001f);
                last = now;
                if (game.state == Flight.OVER) {
                    retryAfter = now + 400;
                    if (game.score > best) {
                        best = game.score;
                        bestText = "Best  " + best;
                        prefs.edit().putInt("best", best).apply();
                    }
                } else {
                    removeCallbacks(frame);
                    postDelayed(frame, 33);
                }
            }
            if (displayed != game.score) {
                displayed = game.score;
                points = Integer.toString(displayed);
            }
            c.drawColor(0xFF000000);
            float scale = Math.min(getWidth(), getHeight()) / 400f;
            c.save();
            c.translate(getWidth()/2f, getHeight()/2f);
            c.scale(scale, scale);
            c.translate(-200, -200);
            if (game.state == Flight.PLAYING || game.state == Flight.READY) {
                for (int i = 0; i < 2; i++) {
                    if (game.x[i] > 414) continue;
                    chime(c, game.x[i], game.y[i] - Flight.GAP, -1);
                    chime(c, game.x[i], game.y[i] + Flight.GAP, 1);
                }
                bird(c, Flight.X, game.height);
                if (game.state == Flight.PLAYING) {
                    paint.setColor(0xFF000000);
                    c.drawCircle(200, 57, 32, paint);
                    label(c, points, 70, 37, CREAM);
                } else {
                    label(c, "Pipwing", 126, 48, CREAM);
                    for (int i = 0; i < 6; i++) {
                        paint.setColor(0xFF47776B);
                        c.drawCircle(181 + 23*i, 200 - 21*(float)Math.sin(i*.73), 3, paint);
                    }
                    label(c, "Tap to fly", 288, 26, MINT);
                    label(c, bestText, 327, 20, CREAM);
                }
            } else {
                boolean paused = game.state == Flight.PAUSED;
                label(c, paused ? "Paused" : "Score", 108, 26, MINT);
                label(c, points, 210, 94, CREAM);
                label(c, bestText, 255, 23, CREAM);
                label(c, paused ? "Tap to resume" : "Tap to retry", 320, 24, MINT);
            }
            c.restore();
        }

        private void chime(Canvas c, float x, float y, int direction) {
            paint.setColor(0xFF397B70);
            paint.setStrokeWidth(4);
            c.drawLine(x, y, x, direction < 0 ? 0 : 400, paint);
            paint.setColor(MINT);
            float top = direction < 0 ? y - 37 : y;
            c.drawRoundRect(x-13, top, x+13, top+37, 13, 13, paint);
            paint.setColor(0xFF123B32);
            c.drawCircle(x, y + direction*13, 4, paint);
        }

        private void bird(Canvas c, float x, float y) {
            c.save();
            c.translate(x, y);
            c.rotate(Math.max(-25, Math.min(46, game.velocity*.12f)));
            paint.setColor(0xFFFFB28E);
            c.drawOval(-15,-12,14,12,paint);
            c.drawPath(beak,paint);
            paint.setColor(0xFF151C1B);
            c.drawCircle(7,-3,2.6f,paint);
            paint.setColor(CREAM);
            c.rotate(game.velocity < 0 ? 35 : -18);
            c.drawOval(-21,-6,1,6,paint);
            c.restore();
        }

        private void label(Canvas c, String text, float y, float size, int color) {
            paint.setColor(color);
            paint.setTextSize(size);
            c.drawText(text, 200, y, paint);
        }
    }
}

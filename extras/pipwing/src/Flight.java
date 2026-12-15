package com.fluid.pipwing;

import java.util.Random;

/** Coordinates are in a 400-unit square inscribed around the round screen. */
final class Flight {
    static final int READY = 0, PLAYING = 1, PAUSED = 2, OVER = 3;
    static final float X = 144, R = 12, HALF_WIDTH = 13, SPACING = 224;
    final float[] x = new float[2], y = new float[2];
    private final Random random;
    int state = READY, score;
    static final float GAP = 64;
    float height, velocity;

    Flight(Random random) {
        this.random = random;
        reset();
    }

    private void reset() {
        height = 200;
        velocity = 0;
        score = 0;
        x[0] = 344;
        x[1] = x[0] + SPACING;
        y[0] = 182;
        y[1] = nextHeight(y[0]);
    }

    private float nextHeight(float last) {
        return Math.max(117, Math.min(283, last + random.nextInt(161) - 80));
    }

    void tap() {
        if (state == OVER) reset();
        if (state != PAUSED) velocity = -218;
        state = PLAYING;
    }

    void pause() {
        if (state == PLAYING) state = PAUSED;
    }

    void advance(float seconds) {
        // Small steps prevent skipping a collision after a delayed draw.
        for (float left = Math.min(seconds, .1f); state == PLAYING && left > 0;) {
            float dt = Math.min(left, 1f / 120);
            left -= dt;
            velocity += 740 * dt;
            height += velocity * dt;
            float dx = X - 200, dy = height - 200;
            if (dx * dx + dy * dy >= (200 - R) * (200 - R)) {
                state = OVER;
                return;
            }
            float travel = (113 + Math.min(40, score * 2)) * dt;
            for (int i = 0; i < 2; i++) {
                float before = x[i];
                x[i] -= travel;
                // Distance to the centre segment of the rounded chime.
                float side = Math.abs(x[i] - X);
                float vertical = Math.abs(height - y[i]) - GAP;
                float end = Math.max(0, Math.max(13 - vertical, vertical - 24));
                if (side * side + end * end <= (R + HALF_WIDTH) * (R + HALF_WIDTH)
                        || (vertical >= 24 && side <= R + 2)) {
                    state = OVER;
                    return;
                }
                float passed = X - HALF_WIDTH - R;
                if (before >= passed && x[i] < passed) score++;
                if (x[i] < -HALF_WIDTH) {
                    x[i] = x[1-i] + SPACING;
                    y[i] = nextHeight(y[1-i]);
                }
            }
        }
    }
}

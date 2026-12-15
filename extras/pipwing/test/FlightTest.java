package com.fluid.pipwing;

import java.util.Random;

public final class FlightTest {
    public static void main(String[] args) {
        Flight f = new Flight(new Random(2));
        f.advance(.1f);
        assert f.state == Flight.READY && f.height == 200;
        f.tap();
        f.advance(.03f);
        assert f.height < 200;
        f.pause();
        float height = f.height;
        f.advance(.1f);
        assert f.height == height;
        f.tap();
        for (int i = 0; i < 40; i++) f.advance(.033f);
        assert f.state == Flight.OVER;
        f.tap();
        f.x[0] = Flight.X;
        f.height = f.y[0] - Flight.GAP;
        f.advance(.02f);
        assert f.state == Flight.OVER;
        f.tap();
        assert f.score == 0 && f.height == 200;
        for (int frame = 0; frame < 5000 && f.score < 50; frame++) {
            int next = f.x[0] < f.x[1] ? 0 : 1;
            if (f.x[next] < Flight.X - 25) next = 1-next;
            if (f.height > f.y[next] + 16 && f.velocity >= 0) f.tap();
            f.advance(1f/30);
            assert f.state == Flight.PLAYING : "Lost at " + f.score;
        }
        assert f.score == 50;
        System.out.println("Flight, pause, collision, restart and 50 passes OK");
    }
}

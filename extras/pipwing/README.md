# Pipwing

A one-tap game for round Wear OS watches running Android 9 or later. Tap to lift the little peach bird, then coast between the mint chimes. Each pair you clear earns a point. The pace increases as you play.

[Download Pipwing 1.0](Pipwing-1.0.apk) and install it on the watch with `adb install -r Pipwing-1.0.apk`. Open Pipwing from the app launcher. Tap to start or retry. Switching away pauses the game. Tap to resume when you return.

The game draws simple shapes on black and reuses two pairs of chimes. Only active play schedules frames, at about 30 fps or less. It uses no network, sensors, sound, wake locks or background services. Only the best score is saved.

The APK is development-signed. The standalone physics tests run with a JDK from this folder.

```sh
javac -d out src/Flight.java test/FlightTest.java
java -ea -cp out com.fluid.pipwing.FlightTest
```

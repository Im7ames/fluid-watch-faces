# Meridian

A round hybrid face for Wear OS 5 and newer. Fine minute marks frame two circular complications, a two-line complication at twelve o’clock and a digital clock that follows the watch’s 12/24-hour setting.

Choose **Dial rim → None** to hide the rim while keeping minute markers. Circle remains the default.

Enable **Small screen** to reduce the active and always-on layouts to 92% of normal size, including the readouts. Lime, Pear and Aqua join the existing colours.

![Meridian watch face](res/drawable-nodpi/preview.png)

If you have [version 1.1](Meridian-1.1.apk) or earlier, record your settings and uninstall it first. The signing key changed. Install [Meridian 2.1](Meridian-2.1.apk) on the watch with `adb install -r Meridian-2.1.apk`, then select Meridian in the watch face picker. Touch and hold the face and tap the edit button to change its colours or choose a data source for each slot.

| Slot | Default source | Supported displays |
| --- | --- | --- |
| Top | Day and date | Short text, monochrome icon, small image |
| Left dial | Watch battery | Range, goal progress, short text, monochrome icon, small image |
| Right dial | Steps | Range, goal progress, short text, monochrome icon, small image |

The Hand style picker offers Baton, Needle, Pencil, Sword, Dauphine, Syringe, Leaf, Lance, Skeleton, Arrow, Spade and Obelisk. The Seconds hand switch hides the seconds hand independently. Choose Circle, Scalloped or None under Dial rim. Circle is the default.

Each slot can also be cleared. The provider supplies its own values and tap action. The rings fill clockwise when a provider supplies progress.

Meridian opens in Canyon and shares Petal’s 69 palettes. The digital clock and minute marks dim in ambient mode, and the seconds hand disappears.

Meridian uses Watch Face Format 2. [Google Sans](https://github.com/googlefonts/googlesans) is bundled as a subset under the [SIL Open Font License](assets/google-sans-OFL.txt).

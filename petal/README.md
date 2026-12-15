# Petal

A scalloped hybrid face for Wear OS 5 and newer. The stacked time follows the watch’s 12/24-hour setting. The preview shows Seafoam with a steps provider.

![Petal watch face](res/drawable-nodpi/preview.png)

Install [Petal 1.3](releases/Petal-1.3.apk) on the watch with `adb install -r Petal-1.3.apk`. Select Petal, then touch and hold the dial and tap Edit.

[All Petal releases](releases/)

Version 1.3 enlarges the active time, extends the hands and moves the markers and side readouts closer to the edge. Both modes use pure black. A thin outline traces the selected dial shape. The hands meet at a small black centre dot. The update keeps the existing palette and style settings.

| Setting | Options |
| --- | --- |
| Colour | Seafoam plus all 65 Meridian palettes. A fifth tone keeps the minute hand, numerals and markers visible against black. |
| Time font | Google Sans, Serif, Mono or Sans |
| Dial shape | Petal, Bloom or Circle |
| Hour markers | Dots, lines, numbers, cardinal numbers, full minute dial or none |
| Hands | Baton, fine or digital only. Seconds can be switched off separately. |
| Left readout | Watch battery by default. Select a short-text provider or clear the slot. The upper line shows its title or icon when supplied. |
| Right readout | Toggle the month and day on the active face. |
| Always-on display | Hybrid, stacked time, stacked time and date, hands, hands and dots, Petal outline with hands, or hybrid and date |

Always-on layouts use a black background and hide seconds and the left complication. The always-on layout controls its own date and hands independently.

Petal uses Watch Face Format 2 and includes a subset of [Google Sans](https://github.com/googlefonts/googlesans) under the [SIL Open Font License](assets/google-sans-OFL.txt). The other fonts use system families. This APK is signed with a local development key.

# Fluid Glance

A standalone Wear OS tile for time, date, watch battery, and current weather.

## Install

Download [Fluid Glance 1.2](Fluid-Glance-1.2.apk). Install directly over 1.1. If you still use 1.0, record your settings and uninstall it first because its signing key differs.

Use Android Platform Tools to connect to your watch through wireless debugging,
then run `adb install -r Fluid-Glance-1.2.apk`. Swipe to the tile carousel on the watch,
press and hold a tile, tap Add tile, and choose Fluid Glance. Open Fluid Glance from the watch’s app list to change settings. The tile only displays readings.

## Customize

Choose Clock first, Weather first, or Compact. Pick a text size and accent and
toggle each reading individually. Set the time mode, date format, battery
format, and temperature unit. Compact uses a shorter reading when weather and
battery share a row.

Enter and save a city to enable weather. The city name is sent to Open-Meteo
for lookup, and the matching coordinates are used to fetch conditions. No
location permission is required. A watch internet connection is required for
new readings. A star marks weather older than two hours.

Weather data by [Open-Meteo](https://open-meteo.com/).

If the tile only shows the logo, open Fluid Glance from the app list and switch
off Live clock. This uses the time at the last system refresh and requests
minute updates, as on older renderers. Wear OS decides when to refresh.

With a live clock the system draws the time directly. Glance requests updates
every 15 minutes with battery enabled or every 30 minutes for time, weather
or date alone. Successful weather readings are cached for 30 minutes. After a
failure Glance waits at least 15 minutes before retrying the same city.

## Build

Use JDK 17, Android SDK platform 36, build-tools 35.0.0, and Gradle 8.13.
Run `gradle :app:assembleDebug` from this directory. The APK is generated at
`app/build/outputs/apk/debug/app-debug.apk`.


Run `gradle :app:testDebugUnitTest` to test tile requests with Robolectric.
For a smaller package run `gradle :app:assembleRelease` and sign the unsigned
release APK with your own key.

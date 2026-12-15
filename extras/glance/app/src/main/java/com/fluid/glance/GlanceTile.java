package com.fluid.glance;

import android.content.SharedPreferences;
import androidx.concurrent.futures.ResolvableFuture;
import androidx.wear.protolayout.DeviceParametersBuilders.DeviceParameters;
import androidx.wear.protolayout.LayoutElementBuilders.*;
import androidx.wear.protolayout.ModifiersBuilders.*;
import androidx.wear.protolayout.ResourceBuilders.Resources;
import androidx.wear.protolayout.TimelineBuilders.Timeline;
import androidx.wear.protolayout.TimelineBuilders.TimelineEntry;
import androidx.wear.protolayout.TypeBuilders.StringProp;
import androidx.wear.protolayout.TypeBuilders.StringLayoutConstraint;
import androidx.wear.protolayout.expression.DynamicBuilders.DynamicInstant;
import androidx.wear.protolayout.expression.util.DynamicDateFormat;
import androidx.wear.tiles.RequestBuilders.*;
import androidx.wear.tiles.TileBuilders.Tile;
import androidx.wear.tiles.TileService;
import com.google.common.util.concurrent.ListenableFuture;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import static androidx.wear.protolayout.ColorBuilders.argb;
import static androidx.wear.protolayout.DimensionBuilders.*;
import static androidx.wear.protolayout.LayoutElementBuilders.*;

public final class GlanceTile extends TileService {
    private static final String VERSION = "glance-3";
    private static final float[] SCALES = {1f, .87f, 1.11f};
    private static final int INK = 0xfff3f3ed;

    @Override protected ListenableFuture<Tile> onTileRequest(TileRequest request) {
        var app = getApplicationContext();
        SharedPreferences p = Glance.prefs(app);
        DeviceParameters device = request.getDeviceConfiguration();
        var version = device == null ? null : device.getRendererSchemaVersion();
        boolean dynamic = version != null && (version.getMajor() > 1
                || (version.getMajor() == 1 && version.getMinor() >= 300));
        Text clock = null;
        ZonedDateTime now = ZonedDateTime.now();
        if (p.getBoolean("time", true)) {
            String pattern = Glance.clockPattern(this);
            String current = now.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()));
            float available = device == null || device.getScreenWidthDp() < 100
                    ? 162 : Math.min(device.getScreenWidthDp() - 30, 176);
            float size = Math.min(available / (pattern.contains("a") ? 4.65f : 3.25f),
                    (p.getInt("layout", 0) == 0 ? 41 : 34) * SCALES[p.getInt("size", 0)]);
            int color = Glance.ACCENTS[p.getInt("accent", 0)];
            if (dynamic && p.getBoolean("liveClock", true)) {
                try {
                    StringProp live = new StringProp.Builder(current).setDynamicValue(
                            new DynamicDateFormat(pattern, now.getZone()).format(
                                    DynamicInstant.platformTimeWithSecondsPrecision())).build();
                    clock = styled(live, size, color, true)
                            .setLayoutConstraintsForDynamicText(new StringLayoutConstraint.Builder(
                                    pattern.contains("a") ? "12:58 PM" : "23:58").build()).build();
                } catch (IllegalArgumentException | IllegalStateException unsupported) {
                    android.util.Log.w("GlanceTile", "Using static clock", unsupported);
                }
            }
            if (clock == null) {
                dynamic = false;
                clock = text(new StringProp.Builder(current).build(), size, color, true);
            }
        }
        Layout layout = new Layout.Builder().setRoot(render(device, p, now, clock)).build();
        Timeline timeline = new Timeline.Builder().addTimelineEntry(
                new TimelineEntry.Builder().setLayout(layout).build()).build();
        Tile.Builder tile = new Tile.Builder().setResourcesVersion(VERSION).setTileTimeline(timeline);
        boolean weather = p.getBoolean("weather", true) && !p.getString("city", "").trim().isEmpty();
        if (clock != null && !dynamic) tile.setFreshnessIntervalMillis(60_000L);
        else if (p.getBoolean("battery", true)) tile.setFreshnessIntervalMillis(15 * 60_000L);
        else if (weather || p.getBoolean("date", true) || clock != null)
            tile.setFreshnessIntervalMillis(30 * 60_000L);
        if (weather) Weather.refresh(app, () -> getUpdater(app).requestUpdate(GlanceTile.class));
        return completed(tile.build());
    }

    @Override protected ListenableFuture<Resources> onTileResourcesRequest(ResourcesRequest request) {
        return completed(new Resources.Builder().setVersion(VERSION).build());
    }

    private LayoutElement render(DeviceParameters device, SharedPreferences p, ZonedDateTime now, Text clock) {
        int accent = Glance.ACCENTS[p.getInt("accent", 0)];
        float scale = SCALES[p.getInt("size", 0)];
        float width = device == null || device.getScreenWidthDp() < 100
                ? 162 : Math.min(device.getScreenWidthDp() - 30, 176);
        // A dark tint from the selected palette keeps most of the tile black.
        int tint = 0xff000000 | ((accent & 0x00f8f8f8) >>> 3);
        int layout = p.getInt("layout", 0);
        Column.Builder stack = new Column.Builder().setWidth(dp(width)).setHorizontalAlignment(HORIZONTAL_ALIGN_CENTER);
        boolean showDate = p.getBoolean("date", true);
        boolean showBattery = p.getBoolean("battery", true);
        boolean showWeather = p.getBoolean("weather", true);

        if (layout == 1 && showWeather) {
            stack.addContent(pill(Weather.value(p), width * .86f, 28, 12 * scale, accent, tint));
            gap(stack, 5);
        }
        if (clock != null) stack.addContent(clock);
        if (showDate) stack.addContent(text(new StringProp.Builder(Glance.date(this, now)).build(), 12 * scale, INK, false));
        if (showBattery || (showWeather && layout != 1)) gap(stack, 5);
        if (showBattery && showWeather && layout == 2) {
            String weather = Weather.value(p);
            int separator = weather.indexOf(" · ");
            if (separator >= 0) weather = weather.substring(0, separator);
            String battery = Glance.battery(this).replace(" · Charging", " ⚡");
            stack.addContent(new Row.Builder()
                    .addContent(pill(battery, (width - 4) / 2, 31, 12 * scale, INK, 0xff171817))
                    .addContent(new Spacer.Builder().setWidth(dp(4)).build())
                    .addContent(pill(weather, (width - 4) / 2, 31, 12 * scale, accent, tint)).build());
        } else {
            if (showBattery) stack.addContent(pill("Battery  " + Glance.battery(this), width * .90f, 24, 12 * scale, INK, 0xff171817));
            if (showWeather && layout != 1) {
                if (showBattery) gap(stack, 4);
                stack.addContent(pill(Weather.value(p), width * .83f, 24, 11 * scale, accent, tint));
            }
        }
        if (clock == null && !showDate && !showBattery && !showWeather) {
            stack.addContent(text(new StringProp.Builder("Open Fluid Glance").build(), 13, accent, true));
            stack.addContent(text(new StringProp.Builder("to choose readings").build(), 12, INK, false));
        }
        return new Box.Builder().setWidth(expand()).setHeight(expand())
                .setModifiers(new Modifiers.Builder().setBackground(background(0xff000000, 0)).build())
                .addContent(stack.build()).build();
    }

    private static void gap(Column.Builder stack, int height) {
        stack.addContent(new Spacer.Builder().setHeight(dp(height)).build());
    }

    private static Box pill(String value, float width, int height, float size, int color, int fill) {
        return new Box.Builder().setWidth(dp(width)).setHeight(dp(height))
                .setModifiers(new Modifiers.Builder().setBackground(background(fill, height / 2f)).build())
                .addContent(text(new StringProp.Builder(value).build(), size, color, true)).build();
    }

    private static Text text(StringProp value, float size, int color, boolean bold) {
        return styled(value, size, color, bold).build();
    }

    private static Text.Builder styled(StringProp value, float size, int color, boolean bold) {
        return new Text.Builder().setText(value).setMaxLines(1)
                .setOverflow(TEXT_OVERFLOW_ELLIPSIZE_END)
                .setFontStyle(new FontStyle.Builder().setSize(sp(size)).setColor(argb(color))
                        .setWeight(bold ? FONT_WEIGHT_BOLD : FONT_WEIGHT_NORMAL).build());
    }

    private static Background background(int color, float radius) {
        return new Background.Builder().setColor(argb(color))
                .setCorner(new Corner.Builder().setRadius(dp(radius)).build()).build();
    }

    private static <T> ListenableFuture<T> completed(T value) {
        ResolvableFuture<T> future = ResolvableFuture.create();
        future.set(value);
        return future;
    }
}

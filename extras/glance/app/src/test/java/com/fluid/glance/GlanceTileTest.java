package com.fluid.glance;

import androidx.wear.protolayout.DeviceParametersBuilders.DeviceParameters;
import androidx.wear.protolayout.expression.VersionBuilders.VersionInfo;
import androidx.wear.tiles.RequestBuilders.TileRequest;
import androidx.wear.tiles.RequestBuilders.ResourcesRequest;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class GlanceTileTest {
    @Test public void compatibilityAndIdleRefresh() throws Exception {
        GlanceTile service = Robolectric.buildService(GlanceTile.class).create().get();
        var device = new DeviceParameters.Builder().setScreenWidthDp(192).setScreenHeightDp(192)
                .setRendererSchemaVersion(new VersionInfo.Builder().setMajor(1).setMinor(500).build()).build();
        var request = new TileRequest.Builder().setDeviceConfiguration(device).build();
        var p = Glance.prefs(service);
        p.edit().clear().putBoolean("liveClock", false).commit();
        assertEquals(60000L, service.onTileRequest(request).get().getFreshnessIntervalMillis());
        p.edit().putBoolean("time", false).putBoolean("battery", false).commit();
        assertEquals(1800000L, service.onTileRequest(request).get().getFreshnessIntervalMillis());
        p.edit().putBoolean("date", false).putBoolean("weather", false).commit();
        assertEquals(0L, service.onTileRequest(request).get().getFreshnessIntervalMillis());
    }

    @Test public void tileAndResourcesLoad() throws Exception {
        GlanceTile service = Robolectric.buildService(GlanceTile.class).create().get();
        for (int schema : new int[]{100, 300, 500}) {
            var device = new DeviceParameters.Builder().setScreenWidthDp(192).setScreenHeightDp(192)
                    .setRendererSchemaVersion(new VersionInfo.Builder().setMajor(1).setMinor(schema).build()).build();
            var request = new TileRequest.Builder().setDeviceConfiguration(device).build();
            for (int layout = 0; layout < 3; layout++) {
                for (int clock = 1; clock <= 2; clock++) {
                    Glance.prefs(service).edit().clear().putInt("layout", layout).putInt("clock", clock).commit();
                    var tile = service.onTileRequest(request).get();
                    var resources = service.onTileResourcesRequest(new ResourcesRequest.Builder().build()).get();
                    assertEquals(tile.getResourcesVersion(), resources.getVersion());
                    assertNotNull(tile.getTileTimeline().getTimelineEntries().get(0).getLayout().getRoot());
                    String layoutDump = tile.getTileTimeline().getTimelineEntries().get(0).getLayout().getRoot().toString();
                    assertFalse(layoutDump.contains("Customize"));
                    assertFalse(layoutDump.contains("SettingsActivity"));
                    assertEquals(schema < 300 ? 60000L : 900000L, tile.getFreshnessIntervalMillis());
                }
            }
        }
    }
}

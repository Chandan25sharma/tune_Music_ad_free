package com.tunes.player;

import android.content.ContentUris;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import com.getcapacitor.BridgeActivity;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends BridgeActivity {
    private static final String AUDIO_PERM = Build.VERSION.SDK_INT >= 33
        ? "android.permission.READ_MEDIA_AUDIO" : "android.permission.READ_EXTERNAL_STORAGE";

    static MainActivity instance;

    /** Forward a media action (notification / lock screen / headset) to the web player. */
    static void js(String action, double arg) {
        MainActivity a = instance;
        if (a == null || a.bridge == null) return;
        android.webkit.WebView w = a.bridge.getWebView();
        w.post(() -> w.evaluateJavascript("window.onMediaAction && onMediaAction('" + action + "'," + arg + ")", null));
    }

    @Override
    public void onDestroy() {
        stopService(new Intent(this, PlaybackService.class));
        instance = null;
        super.onDestroy();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        instance = this;
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[] { AUDIO_PERM, "android.permission.POST_NOTIFICATIONS" }, 1);
        } else if (Build.VERSION.SDK_INT >= 23) {
            requestPermissions(new String[] { AUDIO_PERM }, 1);
        }
        bridge.getWebView().addJavascriptInterface(new Object() {
            // Called from JS on play/pause/track change: drives the media notification + lock screen.
            @JavascriptInterface
            public void update(String json) {
                PlaybackService s = PlaybackService.instance;
                if (s != null) { s.update(json); return; }
                Intent i = new Intent(MainActivity.this, PlaybackService.class).putExtra("json", json);
                if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
            }

            // Returns every music file on the device as JSON, or "null" if permission not granted yet.
            @JavascriptInterface
            public String scan() {
                if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission(AUDIO_PERM) != PackageManager.PERMISSION_GRANTED) return "null";
                JSONArray out = new JSONArray();
                Uri base = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
                String[] cols = { MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST,
                                  MediaStore.Audio.Media.DURATION, MediaStore.Audio.Media.ALBUM_ID };
                try (Cursor c = getContentResolver().query(base, cols, MediaStore.Audio.Media.IS_MUSIC + " != 0", null,
                                                           MediaStore.Audio.Media.TITLE + " COLLATE NOCASE")) {
                    while (c != null && c.moveToNext()) {
                        long id = c.getLong(0);
                        out.put(new JSONObject()
                            .put("id", id)
                            .put("title", c.getString(1))
                            .put("artist", c.getString(2))
                            .put("duration", c.getLong(3) / 1000)
                            .put("uri", ContentUris.withAppendedId(base, id).toString())
                            .put("art", "content://media/external/audio/albumart/" + c.getLong(4)));
                    }
                } catch (Exception e) { /* return what we have */ }
                return out.toString();
            }
        }, "TunesNative");
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        bridge.getWebView().post(() -> bridge.getWebView().evaluateJavascript("window.scanDevice && scanDevice()", null));
    }
}

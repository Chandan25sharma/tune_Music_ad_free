package com.tunes.player;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import java.io.InputStream;
import java.net.URL;
import org.json.JSONObject;

/** Foreground media service: notification with controls, lock-screen controls, keeps playback alive in background. */
public class PlaybackService extends Service {
    private static final String CHANNEL = "playback";
    static PlaybackService instance;

    private MediaSession session;
    private PowerManager.WakeLock wakeLock;
    private boolean playing;
    private String title = "", artist = "", artUrl = "";
    private long position, duration;
    private Bitmap art;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(CHANNEL, "Playback", NotificationManager.IMPORTANCE_LOW);
            ch.setShowBadge(false);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }
        session = new MediaSession(this, "Tunes");
        session.setCallback(new MediaSession.Callback() {
            @Override public void onPlay() { MainActivity.js("play", 0); }
            @Override public void onPause() { MainActivity.js("pause", 0); }
            @Override public void onSkipToNext() { MainActivity.js("next", 0); }
            @Override public void onSkipToPrevious() { MainActivity.js("prev", 0); }
            @Override public void onSeekTo(long pos) { MainActivity.js("seek", pos / 1000.0); }
        });
        session.setActive(true);
        wakeLock = getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "tunes:play");
        wakeLock.setReferenceCounted(false);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent != null ? intent.getAction() : null;
        if (action != null) { MainActivity.js(action, 0); refresh(); }  // notification button
        else if (intent != null && intent.hasExtra("json")) update(intent.getStringExtra("json"));
        else refresh();
        return START_NOT_STICKY;
    }

    synchronized void update(String json) {
        try {
            JSONObject o = new JSONObject(json);
            playing = o.optBoolean("playing");
            title = o.optString("title");
            artist = o.optString("artist");
            position = o.optLong("position");
            duration = o.optLong("duration");
            String url = o.optString("art");
            if (!url.equals(artUrl)) { artUrl = url; art = null; loadArt(url); }
        } catch (Exception ignored) { }
        refresh();
    }

    private void loadArt(String url) {
        if (url.isEmpty()) return;
        new Thread(() -> {
            try (InputStream in = url.startsWith("content://")
                    ? getContentResolver().openInputStream(Uri.parse(url))
                    : new URL(url).openStream()) {
                Bitmap b = BitmapFactory.decodeStream(in);
                if (b == null) return;
                if (b.getWidth() > 512) b = Bitmap.createScaledBitmap(b, 512, 512 * b.getHeight() / b.getWidth(), true);
                synchronized (this) { if (url.equals(artUrl)) { art = b; refresh(); } }
            } catch (Exception ignored) { /* no artwork for this track */ }
        }).start();
    }

    private PendingIntent action(String a) {
        return PendingIntent.getService(this, a.hashCode(), new Intent(this, PlaybackService.class).setAction(a), PendingIntent.FLAG_IMMUTABLE);
    }

    @SuppressWarnings("deprecation")
    private synchronized void refresh() {
        MediaMetadata.Builder md = new MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, title)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, artist)
            .putLong(MediaMetadata.METADATA_KEY_DURATION, duration);
        if (art != null) md.putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, art);
        session.setMetadata(md.build());
        session.setPlaybackState(new PlaybackState.Builder()
            .setActions(PlaybackState.ACTION_PLAY | PlaybackState.ACTION_PAUSE | PlaybackState.ACTION_PLAY_PAUSE
                | PlaybackState.ACTION_SKIP_TO_NEXT | PlaybackState.ACTION_SKIP_TO_PREVIOUS | PlaybackState.ACTION_SEEK_TO)
            .setState(playing ? PlaybackState.STATE_PLAYING : PlaybackState.STATE_PAUSED, position, playing ? 1f : 0f)
            .build());

        PendingIntent open = PendingIntent.getActivity(this, 0,
            new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CHANNEL) : new Notification.Builder(this);
        b.setSmallIcon(R.drawable.ic_stat_music)
            .setContentTitle(title)
            .setContentText(artist)
            .setLargeIcon(art)
            .setContentIntent(open)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOngoing(playing)
            .setShowWhen(false)
            .addAction(R.drawable.ic_prev, "Previous", action("prev"))
            .addAction(playing ? R.drawable.ic_pause : R.drawable.ic_play, playing ? "Pause" : "Play", action("toggle"))
            .addAction(R.drawable.ic_next, "Next", action("next"))
            .setStyle(new Notification.MediaStyle().setMediaSession(session.getSessionToken()).setShowActionsInCompactView(0, 1, 2));
        Notification n = b.build();
        if (Build.VERSION.SDK_INT >= 29) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        else startForeground(1, n);

        if (playing) wakeLock.acquire(); else if (wakeLock.isHeld()) wakeLock.release();
    }

    @Override
    public void onDestroy() {
        instance = null;
        if (wakeLock.isHeld()) wakeLock.release();
        session.release();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}

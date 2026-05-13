package com.example.foregroundmusicplayer;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import android.widget.Toast;
import androidx.core.app.NotificationCompat;
import java.util.Timer;
import java.util.TimerTask;
public class MusicService extends Service {
    private static final String TAG = "MusicService";
    private static final String CHANNEL_ID = "music_channel";
    private static final int NOTIF_ID = 1001;
    private Timer timer;
    private boolean isPlaying = false;
    private int beepCount = 0;
    private ToneGenerator toneGenerator;
    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "onCreate: Service dibuat");
        // Buat notification channel
        createNotificationChannel();
        // Inisialisasi ToneGenerator
        try {
            toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, 100);
            Log.d(TAG, "ToneGenerator berhasil diinisialisasi");
        } catch (Exception e) {
            Log.e(TAG, "ToneGenerator error: " + e.getMessage());
        }
    }
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "onStartCommand: Service dimulai");
        // Tampilkan notifikasi dan mulai foreground service
        Notification notification = createNotification();
        startForeground(NOTIF_ID, notification);
        // Mulai beep
        startBeep();
        // Tampilkan toast (tapi hati-hati, service bisa di background)
        new android.os.Handler(android.os.Looper.getMainLooper()).post(() ->
                Toast.makeText(MusicService.this, "Music Service Started!",
                        Toast.LENGTH_SHORT).show()
        );
        return START_STICKY; // Service akan restart jika di-kill sistem
    }
    private void startBeep() {
        if (isPlaying) return;
        isPlaying = true;
        beepCount = 0;
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (isPlaying) {
                    playBeep();
                }
            }
        }, 1000, 5000);
        Log.d(TAG, "startBeep: Timer dimulai, beep setiap 5 detik");
    }
    private void playBeep() {
        beepCount++;
        // Mainkan suara beep
        if (toneGenerator != null) {
            try {
                toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 300);
                Log.d(TAG, " BEEP! #" + beepCount);
            } catch (Exception e) {
                Log.e(TAG, "Gagal memutar beep: " + e.getMessage());
            }
        } else {
            Log.e(TAG, "ToneGenerator null, tidak bisa memutar suara");
        }
        // Update notifikasi
        updateNotification();
    }
    private void updateNotification() {
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(" Music Player")
                .setContentText(" Beep #" + beepCount + " - Berjalan di background")
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setOngoing(true)
                .build();
        startForeground(NOTIF_ID, notification);
    }
    private Notification createNotification() {
        // Intent untuk membuka app ketika notifikasi diklik
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(" Music Player")
                .setContentText(" Suara beep setiap 5 detik")
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Music Player",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Notifikasi untuk music player background");
            channel.setSound(null, null);
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
                Log.d(TAG, "Notification channel dibuat");
            }
        }
    }
    private void stopBeep() {
        isPlaying = false;
        if (timer != null) {
            timer.cancel();
            timer = null;
            Log.d(TAG, "stopBeep: Timer dihentikan");
        }
    }
    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: Service dihancurkan");
        stopBeep();
        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
        }
    }
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}

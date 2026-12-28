package com.kotost.glass;
import android.app.*;
import android.content.*;
import android.os.IBinder;
public class LockService extends Service {
  final BroadcastReceiver off = new BroadcastReceiver() {
    public void onReceive(Context c, Intent i) {
      c.startActivity(new Intent(c, MainActivity.class).putExtra("lock", true).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }
  };
  public void onCreate() {
    NotificationManager n = getSystemService(NotificationManager.class);
    n.createNotificationChannel(new NotificationChannel("l", "Экран блокировки", NotificationManager.IMPORTANCE_MIN));
    startForeground(1, new Notification.Builder(this, "l").setSmallIcon(android.R.drawable.ic_lock_lock).setContentTitle("Liquid IKotostGlass").build());
    registerReceiver(off, new IntentFilter(Intent.ACTION_SCREEN_OFF));
  }
  public int onStartCommand(Intent i, int f, int id) { return START_STICKY; }
  public void onDestroy() { unregisterReceiver(off); }
  public IBinder onBind(Intent i) { return null; }
}

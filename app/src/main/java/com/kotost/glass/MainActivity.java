package com.kotost.glass;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.WindowManager;
public class MainActivity extends Activity {
  GlassView view;
  protected void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED);
    view = new GlassView(this);
    setContentView(view);
    if (!Settings.canDrawOverlays(this))
      new AlertDialog.Builder(this).setMessage("Чтобы экран блокировки появлялся сам, разрешите показ поверх других приложений.")
        .setPositiveButton("Разрешить", (d, w) -> startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()))))
        .setNegativeButton("Позже", null).show();
    startForegroundService(new Intent(this, LockService.class));
  }
  protected void onNewIntent(Intent i) {
    super.onNewIntent(i);
    view.locked = i.getBooleanExtra("lock", false);
    view.center = false;
    view.invalidate();
  }
  void pick(String key) {
    view.prefs.edit().putString("pick", key).apply();
    startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"), 1);
  }
  protected void onActivityResult(int req, int res, Intent data) {
    view.locked = false;
    if (res == RESULT_OK && data != null) view.setImage(view.prefs.getString("pick", "w_0"), data.getData());
  }
  void unlock() {
    getSystemService(KeyguardManager.class).requestDismissKeyguard(this, null);
  }
  public void onBackPressed() { view.center = false; view.invalidate(); }
}

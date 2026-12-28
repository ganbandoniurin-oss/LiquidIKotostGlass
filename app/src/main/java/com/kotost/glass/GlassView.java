package com.kotost.glass;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.*;
import android.widget.Toast;
import android.net.Uri;
import java.text.SimpleDateFormat;
import java.util.*;

class GlassView extends View {
  final MainActivity a;
  final SharedPreferences prefs;
  boolean locked=true, center=false;
  private final Paint p=new Paint(3);
  private final Drawable wall,front;
  private float downX,downY;
  GlassView(MainActivity c) {
    super(c); a=c; prefs=c.getSharedPreferences("s",0);
    wall=c.getDrawable(R.drawable.wall); front=c.getDrawable(R.drawable.front);
  }
  protected void onDraw(Canvas c) {
    super.onDraw(c);
    int w=getWidth(),h=getHeight();
    wall.setBounds(0,0,w,h); wall.draw(c);
    p.setColor(0x55ffffff); c.drawRect(0,0,w,h,p);
    p.setColor(-1); p.setTextAlign(Paint.Align.CENTER);
    p.setTypeface(Typeface.create("sans-serif-thin",Typeface.NORMAL));
    if(locked) {
      p.setTextSize(w*.075f);
      c.drawText(new SimpleDateFormat("EEEE, d MMMM",new Locale("ru")).format(new Date()),w/2,h*.11f,p);
      p.setTextSize(w*.25f);
      c.drawText(new SimpleDateFormat("HH:mm").format(new Date()),w/2,h*.43f,p);
      front.setBounds(0,(int)(h*.47f),w,(int)(h*.86f)); front.draw(c);
      p.setTextSize(w*.04f); c.drawText("Смахните вверх",w/2,h*.94f,p);
    } else {
      p.setTextSize(w*.09f); c.drawText("Liquid IKotostGlass",w/2,h*.12f,p);
      p.setTextSize(w*.045f); c.drawText("Рабочий стол",w/2,h*.2f,p);
      p.setTextSize(w*.04f); c.drawText("Проведите вниз для управления",w/2,h*.92f,p);
    }
    if(center) {
      p.setColor(0xbb101820); c.drawRoundRect(w*.06f,h*.18f,w*.94f,h*.82f,w*.06f,w*.06f,p);
      p.setColor(-1); p.setTextSize(w*.06f); c.drawText("Управление",w/2,h*.28f,p);
      p.setTextSize(w*.045f); c.drawText("Wi-Fi  •  Bluetooth  •  Фонарик",w/2,h*.42f,p);
      c.drawText("Музыка  •  Яркость  •  Звук",w/2,h*.53f,p);
      c.drawText("Смахните вверх, чтобы закрыть",w/2,h*.72f,p);
    }
    postInvalidateDelayed(1000);
  }
  void setImage(String key, Uri uri) { Toast.makeText(a,"Изображение выбрано",Toast.LENGTH_SHORT).show(); }
  public boolean onTouchEvent(android.view.MotionEvent e) {
    if(e.getAction()==MotionEvent.ACTION_DOWN){downX=e.getX();downY=e.getY();return true;}
    if(e.getAction()==MotionEvent.ACTION_UP){
      float dy=e.getY()-downY;
      if(center){center=false;}
      else if(locked && dy < -getHeight()*.08f){locked=false;a.unlock();}
      else if(dy > getHeight()*.08f){center=true;}
      else if(locked){new android.app.AlertDialog.Builder(a).setTitle("Оформление").setItems(new String[]{"Шрифт часов","Цвет стекла часов"},(d,i)->{prefs.edit().putInt(i==0?"font":"tint",prefs.getInt(i==0?"font":"tint",0)+1).apply();invalidate();}).show();}
      invalidate();return true;
    }
    return true;
  }
}
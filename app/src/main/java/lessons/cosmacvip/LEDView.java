package lessons.cosmacvip;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.graphics.Canvas;
import android.view.View;
import android.graphics.drawable.Drawable;
import androidx.core.content.res.ResourcesCompat;


public class LEDView extends View {

  public static int OFF=0;
  public static int ON=1;

  public int status=OFF;

  private Drawable drawableOff, drawableOn, drawableOnB;


  public LEDView(Context context, AttributeSet attrs) {
    super(context, attrs);

    Resources res = getResources();
    drawableOff = ResourcesCompat.getDrawable(res, R.drawable.led_off, null);
    drawableOn = ResourcesCompat.getDrawable(res, R.drawable.led_on, null);
    drawableOnB = ResourcesCompat.getDrawable(res, R.drawable.led_on_b, null);
  }


  @Override
  protected void onLayout (boolean changed, int left, int top, int right, int bottom) {
    super.onLayout (changed, left, top, right, bottom);

    int width = getWidth();
    int x1 = width/2 - width/7;
    int y1 = getHeight()/2 - width/7;
    int x2 = width/2 + width/7;
    int y2 = getHeight()/2 + width/7;

    drawableOff.setBounds(x1, y1, x2, y2);
    drawableOnB.setBounds(x1-10, y1-10, x2+10, y2+10);
    drawableOn.setBounds(x1, y1, x2, y2);
  }


  @Override
  protected void onDraw(Canvas canvas) {
    super.onDraw(canvas);

    if (status == ON) {
      drawableOnB.draw(canvas);
      drawableOn.draw(canvas);
    }
    else {
      drawableOff.draw(canvas);
    }
  }

}

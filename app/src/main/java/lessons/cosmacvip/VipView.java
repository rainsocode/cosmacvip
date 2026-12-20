package lessons.cosmacvip;

import android.content.Context;
import android.util.AttributeSet;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;
import android.view.SurfaceView;
import android.view.SurfaceHolder;
import android.util.Log;
import android.graphics.Bitmap;
import android.graphics.Rect;
import java.util.Arrays;
import android.os.Handler;
import android.os.Looper;

public class VipView extends SurfaceView implements SurfaceHolder.Callback {

    static {
        System.loadLibrary("renderer");
    }

    private int width, height, offsetX, offsetY, scaleX, scaleY;
    private byte[] pixels = new byte[8*128];

    public boolean isAlive=false;
    public boolean pixelsComplete=false;
    public boolean surfacePrepared=false;

    public VipView(Context context, AttributeSet attrs) {
        super(context, attrs);
        SurfaceHolder sh = getHolder();
        sh.addCallback(this);
    }

    public VipView(Context context) {
        super(context);
        SurfaceHolder sh = getHolder();
        sh.addCallback(this);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);

        height = getMeasuredHeight();
        width = getMeasuredWidth();

        if (height > (width*0.7)) {
            height = (int)(width*0.7);
            setMeasuredDimension(width, height);
        }
    }

    @Override
    protected void onLayout (boolean changed, int left, int top, int right, int bottom) {
        super.onLayout (changed, left, top, right, bottom);
        width = getWidth();
        height = getHeight();
        scaleY = getHeight()/128;
        offsetY = (getHeight()-128*scaleY)/2;
        scaleX = scaleY*2*4/3;
        offsetX = (getWidth()-64*scaleX)/2;
    }

    public void putPixels(int x, int y, byte datum) {
        pixels[x+(y<<3)]=datum;  // y*8 +x
    }

    public void clearPixels() {
        Arrays.fill(pixels, (byte)0);
        pixelsComplete = true;
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int _width, int _height) {
        startthread();
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        surfacePrepared=true;
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        stopthread();
    }

    public void startthread() {
        if (!surfacePrepared) return;
        if (isAlive) return;
        isAlive = true;
        new Thread(new Runnable() {
            @Override
            public void run() {
                rendererinitialize(getHolder().getSurface());
                while (isAlive) {
                    if (pixelsComplete) {
                        pixelsComplete = false;
                        render(pixels);
                    }
                }
                rendererfinalize();
            }
        }).start();
    }

    public void stopthread() {
        isAlive = false;
    }


    private native void rendererinitialize(Object surface);
    private native void render(byte[] pixels);
    private native void rendererfinalize();
}

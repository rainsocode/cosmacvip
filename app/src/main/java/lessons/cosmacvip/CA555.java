package lessons.cosmacvip;

import android.media.AudioTrack;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.os.Handler;
import android.os.Looper;

public class CA555 {

    static {
        System.loadLibrary("beeper");
    }

    private CosmacVip cosmacVip;

    public CA555(CosmacVip cv) {
        cosmacVip=cv;

        new Thread(new Runnable() {
            @Override
            public void run() {
                boolean playing = false;
                createStream();
                while (true) {
                    if (cosmacVip.cdp1802.q == 1 && !playing) {
                        playing = true;
                        playSound(playing);
                    }
                    if (cosmacVip.cdp1802.q == 0 && playing) {
                        playing = false;
                        playSound(playing);
                    }
                    Thread.yield();
                }
            }
        }).start();
    }

    private native int createStream();
    private native void destroyStream();
    private native int playSound(boolean enable);
}

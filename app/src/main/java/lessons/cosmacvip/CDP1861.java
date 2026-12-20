package lessons.cosmacvip;

import android.os.Handler;
import android.os.Looper;

public class CDP1861 {

    public static int OFF=0;
    public static int ON=1;

    private CosmacVip cosmacVip;
    public int display;
    private int hcnt, vcnt;

    private Handler handler;

    public CDP1861(CosmacVip cv) {
        cosmacVip=cv;
        reset();
        handler = new Handler(Looper.getMainLooper());
    }

    public void reset() {
        cosmacVip.cdp1802.dmaReq=0;
        cosmacVip.cdp1802.intReq=0;
        display=OFF;
        hcnt=0;
        vcnt=0;
    }

    public void displayOn() {
        display=ON;
    }

    public void machineCycle() {

        if (vcnt==16+60 && hcnt==0)  cosmacVip.cdp1802.ef1=1;
        if (vcnt==16+60+4 && hcnt==0)  cosmacVip.cdp1802.ef1=0;

        if (vcnt==16+60+128 && hcnt==0)  cosmacVip.cdp1802.ef1=1;
        if (vcnt==16+60+4+128 && hcnt==0)  cosmacVip.cdp1802.ef1=0;

        if (display == ON) {
            if (vcnt==16+60+2 && hcnt==0)  cosmacVip.cdp1802.intReq=1;
            if (vcnt==16+60+4 && hcnt==0)  cosmacVip.cdp1802.intReq=0;

            if (16+60+4<=vcnt && vcnt<16+60+4+128 && hcnt==2)
                cosmacVip.cdp1802.dmaReq=1;
            if (16+60+4<=vcnt && vcnt<16+60+4+128 && hcnt==10)
                cosmacVip.cdp1802.dmaReq=0;

            if (vcnt==16+60+4+128 && hcnt==0) {
                cosmacVip.vipView.pixelsComplete = true;
            }
        }

        hcnt++;
        if (hcnt >= 14) {
            hcnt=0;
            vcnt++;
            if (vcnt >= 262)
                vcnt=0;
        }
    }

    public void dma(byte datum) {
        // if (hcnt-3 < 0)  return;
        // if (hcnt-3 > 8)  return;
        cosmacVip.vipView.putPixels(hcnt - 3, vcnt - (16 + 60 + 4), datum);
    }
}

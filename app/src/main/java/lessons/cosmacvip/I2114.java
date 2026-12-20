package lessons.cosmacvip;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

public class I2114 {

    private CosmacVip cosmacVip;
    private byte[] cells = new byte[4096];

    public I2114(CosmacVip cv) {
        cosmacVip=cv;
    }

    public byte read(int addr) {
        // if (addr < 0) {
        //     Log.d("I2114", "addr:"+String.valueOf(addr));
        //     return 0;
        // }
        return cells[addr];
    }

    public void write(int addr, byte datum) {
        // if (addr < 0) {
        //     Log.d("I2114", "addr:"+String.valueOf(addr));
        //     return;
        // }
        cells[addr]=datum;
    }
}

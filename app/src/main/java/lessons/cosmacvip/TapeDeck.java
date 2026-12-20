package lessons.cosmacvip;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.lang.Exception;
import java.nio.ByteBuffer;
import android.os.Handler;
import android.os.Looper;

public class TapeDeck {

    public static int MAXRAWDATACOUNT = 44100*60;

    public CosmacVip cosmacVip;

    private static int STOP=0;
    private static int PLAY=1;
    private static int REC=2;

    private int mode = STOP;
    private String pathString = "";

    private Handler handler;

    int rawDataSize;
    int[] rawDataRight;
    // int[] rawDataLeft;
    int wavTh;  // 信号が0か1か判定するためのthreshold、sampling bit数によって異なる
    private int howManyCount = 5;  // 1sampleあたりのmachine cycle数
    private int count5 = 0;
    private int rawDataCount = 0;

    public TapeDeck(CosmacVip cv) {
        cosmacVip=cv;
        handler = new Handler(Looper.getMainLooper());
    }

    public void play(String aString) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                pathString = aString;
                if (load()) {
                    count5 = 0;
                    rawDataCount = 0;
                    mode = PLAY;
                }
            }
        }).start();
    }


    public void rec(String aString) {
        pathString = aString;
        rawDataRight = new int[MAXRAWDATACOUNT];
        rawDataSize = 0;
        howManyCount = 5;  // for 44100Hz
        mode = REC;
    }


    public void stop(String aString) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                pathString = aString;
                if (mode == REC) {
                    mode = STOP;
                    save();
                } else {
                    mode = STOP;
                }
            }
        }).start();
    }


    public boolean load() {
        // https://qiita.com/goodclues/items/67a20140fd7c205872d6

        byte[] wavData;
        FileInputStream fis = null;
        try {
            fis = new FileInputStream(pathString);
            wavData = new byte[fis.available()];
            fis.read(wavData);
            fis.close();
        } catch (Exception e){
            e.printStackTrace();
            return false;
        }

        // 'fmt ' chunk
        int fmtIdx = 0;
        for (int i = 0; i < wavData.length - 4; i ++) {
            if (wavData[i] == 0x66 && wavData[i + 1] == 0x6d
                    && wavData[i + 2] == 0x74 && wavData[i + 3] == 0x20) {
                fmtIdx = i;
                break;
            }
        }
        if (fmtIdx == 0) {
            return false;
        }

        // 'data' chunk
        int dataIdx = 0;
        for (int i = 0; i < wavData.length - 4; i ++) {
            if (wavData[i] == 0x64 && wavData[i + 1] == 0x61
                    && wavData[i + 2] == 0x74 && wavData[i + 3] == 0x61) {
                dataIdx = i;
                break;
            }
        }
        if (dataIdx == 0) {
            return false;
        }

        int wavChannel = (int)(wavData[fmtIdx + 10]);

        //int wavSamplingRate = ((int)(wavData[fmtIdx + 15]) << 24) + ((int)(wavData[fmtIdx + 14]) << 16)
        //        + ((int)(wavData[fmtIdx + 13]) << 8) + (int)(wavData[fmtIdx + 12]);
        // ↑の書き方はよくなさそうなので修正
        byte[] bytes1 = {wavData[fmtIdx + 15], wavData[fmtIdx + 14], wavData[fmtIdx + 13], wavData[fmtIdx + 12]};
        int wavSamplingRate = ByteBuffer.wrap(bytes1).getInt();

        int skip = 1;  // to reduce sampling rate
        if (wavSamplingRate > 80000)  skip = 4;
        else if (wavSamplingRate > 40000)  skip = 2;
        wavSamplingRate /= skip;

        int wavByte = (int)(wavData[fmtIdx + 22]) / 8;

        //int wavDataSize = ((int)(wavData[dataIdx + 7]) << 24) + ((int)(wavData[dataIdx + 6]) << 16)
        //        + ((int)(wavData[dataIdx + 5]) << 8) + (int)(wavData[dataIdx + 4]);
        byte[] bytes2 = {wavData[dataIdx + 7], wavData[dataIdx + 6], wavData[dataIdx + 5], wavData[dataIdx + 4]};
        int wavDataSize = ByteBuffer.wrap(bytes2).getInt();

        int wavHeaderSize = dataIdx + 8;

        rawDataSize = wavDataSize / wavByte / wavChannel / skip;
        rawDataRight = new int[rawDataSize];
        // rawDataLeft = new int[rawDataSize];

        byte[] bytes_temp = {0, 0, 0, 0}; // 4byteないとBufferUnderflowExceptionになる 
        if(wavByte == 1 && wavChannel == 1){  // 1byte:8bit x 1ch:mono
            for(int i = 0, j = wavHeaderSize; i < rawDataRight.length; i ++, j += skip){
                rawDataRight[i] = wavData[j] &0xFF;
                // rawDataLeft[i]  = wavData[j] &0xFF;
            }
            wavTh = 0xff/2;  // 信号が0か1か判定するためのthreshold
        } else if(wavByte == 1 && wavChannel == 2){  // 1byte:8bit x 2ch:stereo
            for(int i = 0, j = wavHeaderSize; i < rawDataRight.length; i ++, j += 2*skip){
                rawDataRight[i] = wavData[j] &0xFF;
                // rawDataLeft[i]  = wavData[j + 1] &0xFF;
            }
            wavTh = 0xff/2;  // 信号が0か1か判定するためのthreshold
        } else if(wavByte == 2 && wavChannel == 1){  // 2byte:16bit x 1ch:mono
            for(int i = 0, j = wavHeaderSize; i < rawDataRight.length; i ++, j += 2*skip){
                bytes_temp[2] = wavData[j + 1];
                bytes_temp[3] = wavData[j];
                rawDataRight[i] = ByteBuffer.wrap(bytes_temp).getInt();
                // rawDataLeft[i] = ByteBuffer.wrap(bytes_temp).getInt();
            }
            wavTh = 0xffff/2;  // 信号が0か1か判定するためのthreshold
        } else if(wavByte == 2 && wavChannel == 2){  // 2byte:16bit x 2ch:stereo
            for(int i = 0, j = wavHeaderSize; i < rawDataRight.length; i ++, j += 4*skip){
                bytes_temp[2] = wavData[j + 1];
                bytes_temp[3] = wavData[j];
                rawDataRight[i] = ByteBuffer.wrap(bytes_temp).getInt();
                bytes_temp[2] = wavData[j + 3];
                bytes_temp[3] = wavData[j + 2];
                // rawDataLeft[i] = ByteBuffer.wrap(bytes_temp).getInt();

            }
            wavTh = 0xffff/2;  // 信号が0か1か判定するためのthreshold
        } else if(wavByte == 3 && wavChannel == 1){  // 3byte:24bit x 1ch:mono
            for(int i = 0, j = wavHeaderSize; i < rawDataRight.length; i ++, j += 3*skip){
                bytes_temp[1] = wavData[j + 2];
                bytes_temp[2] = wavData[j + 1];
                bytes_temp[3] = wavData[j];
                rawDataRight[i] = ByteBuffer.wrap(bytes_temp).getInt();
                // rawDataLeft[i] = ByteBuffer.wrap(bytes_temp).getInt();
            }
            wavTh = 0xffffff/2;  // 信号が0か1か判定するためのthreshold
        } else if(wavByte == 3 && wavChannel == 2){  // 3byte:24bit x 2ch:stereo
            for(int i = 0, j = wavHeaderSize; i < rawDataRight.length; i ++, j += 6*skip){
                bytes_temp[1] = wavData[j + 2];
                bytes_temp[2] = wavData[j + 1];
                bytes_temp[3] = wavData[j];
                rawDataRight[i] = ByteBuffer.wrap(bytes_temp).getInt();
                bytes_temp[1] = wavData[j + 5];
                bytes_temp[2] = wavData[j + 4];
                bytes_temp[3] = wavData[j + 3];
                // rawDataLeft[i] = ByteBuffer.wrap(bytes_temp).getInt();
            }
            wavTh = 0xffffff/2;  // 信号が0か1か判定するためのthreshold
        } else {
            return false;
        }
        howManyCount = 224000/wavSamplingRate;  // 1sampleあたりのmachine cycle数  3.521280MHz /2 /8 = 220080

        return true;
    }


    public void save() {
        byte[] wavData;

        byte[] riff = {(byte)0x52, (byte)0x49, (byte)0x46, (byte)0x46};
        byte[] wave = {(byte)0x57, (byte)0x41, (byte)0x56, (byte)0x45};
        byte[] fmt = {(byte)0x66, (byte)0x6d, (byte)0x74, (byte)0x20};
        byte[] isPcm = {(byte)0x10, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x01, (byte)0x00};
        byte[] channels = {(byte)0x01, (byte)0x00};
        byte[] sampleRate = {(byte)0x44, (byte)0xac, (byte)0x00, (byte)0x00};  // 44.1kHz
        byte[] bytesPerSec = {(byte)0x88, (byte)0x58, (byte)0x01, (byte)0x00};
        byte[] bytesPerDatum = {(byte)0x02, (byte)0x00};
        byte[] bitsPerChannel = {(byte)0x10, (byte)0x00};
        byte[] subChank = {(byte)0x64, (byte)0x61, (byte)0x74, (byte)0x61};  // data

        int totalSize = rawDataSize*2 +44;
        int subChankSize = totalSize -44;
        int chankSize = totalSize -8;
        
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(pathString);

            fos.write(riff);

            fos.write((byte)((chankSize)&0xff));
            fos.write((byte)((chankSize>>8)&0xff));
            fos.write((byte)((chankSize>>16)&0xff));
            fos.write((byte)((chankSize>>24)&0xff));

            fos.write(wave);
            fos.write(fmt);
            fos.write(isPcm);
            fos.write(channels);
            fos.write(sampleRate);
            fos.write(bytesPerSec);
            fos.write(bytesPerDatum);
            fos.write(bitsPerChannel);
            fos.write(subChank);

            fos.write((byte)((subChankSize)&0xff));
            fos.write((byte)((subChankSize>>8)&0xff));
            fos.write((byte)((subChankSize>>16)&0xff));
            fos.write((byte)((subChankSize>>24)&0xff));

            wavData = new byte[rawDataSize*2];
            int wavDataCount = 0;
            for (int i=0; i<rawDataSize; i++) {
                wavData[wavDataCount++] = (byte)(rawDataRight[i]&0xff);
                wavData[wavDataCount++] = (byte)((rawDataRight[i]>>8)&0xff);
            }
            fos.write(wavData);

            // for (int i=0; i<rawDataSize; i++) {
            //     fos.write((byte)(rawDataRight[i]&0xff));
            //     fos.write((byte)((rawDataRight[i]>>8)&0xff));
            // }

            fos.close();
        } catch (Exception e){
            e.printStackTrace();
            return;
        }
    }


    public void machineCycle() {
        if (count5 == 0) {
            if (mode == PLAY) {
                if (rawDataCount < rawDataSize) {
                    if (rawDataRight[rawDataCount++] > wavTh ) {
                        if (cosmacVip.cdp1802.ef2 == 0) {
                            cosmacVip.cdp1802.ef2 = 1;
                            cosmacVip.tapeView.status = LEDView.ON;
                        }
                    }
                    else {
                        if (cosmacVip.cdp1802.ef2 == 1) {
                            cosmacVip.cdp1802.ef2 = 0;
                            cosmacVip.tapeView.status = LEDView.ON;
                        }
                    }
                }
                else {
                    mode = STOP;
                }
            }
            else if (mode == REC) {
                if (rawDataSize < MAXRAWDATACOUNT) {
                    if (cosmacVip.cdp1802.q == 1) {
                        rawDataRight[rawDataSize++] = 0x4111;
                    }
                    else {
                        rawDataRight[rawDataSize++] = 0xbfff;
                    }
                }
                else {
                    //  1 machine cycleに収まらない処理をUIスレッドに任せる
                    handler.post(new Runnable() {
                        public void run() {
                            save();
                        }
                    });
                    mode = STOP;
                }
            }
        }
        count5++;
        if (count5 >= howManyCount)  count5 = 0;
    }

}

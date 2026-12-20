package lessons.cosmacvip;

import static android.view.View.*;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.widget.CompoundButton;
import androidx.appcompat.widget.SwitchCompat;
import android.widget.Button;
import android.os.SystemClock;

import android.Manifest;
import android.content.pm.PackageManager;
import android.util.Log;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

import android.os.Environment;
import java.util.ArrayList;
import java.util.List;


public class MainActivity extends AppCompatActivity {

    private static int RESET=0;
    private static int RUN=1;

    private Button tapedeckButton;
    private VipView vipView;
    private Button button0, button1, button2, button3,
                   button4, button5, button6, button7,
                   button8, button9, buttonA, buttonB,
                   buttonC, buttonD, buttonE, buttonF;
    private SwitchCompat runswitch;
    private int sw;  // To keep switch is RESET or RUN
    private CosmacVip cosmacVip;

    private ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    Log.d(TAG, "READ_MEDIA_AUDIO permission granted.");
                } else {
                    Log.w(TAG, "READ_MEDIA_AUDIO permission denied.");
                }
            });

    private static final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        // 操作パネル領域をシステムジェスチャーから除外する
        setupGestureExclusion();

        tapedeckButton = (Button) findViewById(R.id.tapedeckButton);
        tapedeckButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkAndRequestStoragePermission();
            }
        });

        cosmacVip = new CosmacVip();
        cosmacVip.vipView = (VipView) findViewById(R.id.vipView);
        cosmacVip.pwrView = (LEDView)findViewById(R.id.pwr);
        cosmacVip.pwrView.status = LEDView.ON;
        cosmacVip.qView = (LEDView)findViewById(R.id.q);
        cosmacVip.tapeView = (LEDView)findViewById(R.id.tape);

        setButtonListener((Button)findViewById(R.id.button0), 0);
        setButtonListener((Button)findViewById(R.id.button1), 1);
        setButtonListener((Button)findViewById(R.id.button2), 2);
        setButtonListener((Button)findViewById(R.id.button3), 3);
        setButtonListener((Button)findViewById(R.id.button4), 4);
        setButtonListener((Button)findViewById(R.id.button5), 5);
        setButtonListener((Button)findViewById(R.id.button6), 6);
        setButtonListener((Button)findViewById(R.id.button7), 7);
        setButtonListener((Button)findViewById(R.id.button8), 8);
        setButtonListener((Button)findViewById(R.id.button9), 9);
        setButtonListener((Button)findViewById(R.id.buttonA), 0xA);
        setButtonListener((Button)findViewById(R.id.buttonB), 0xB);
        setButtonListener((Button)findViewById(R.id.buttonC), 0xC);
        setButtonListener((Button)findViewById(R.id.buttonD), 0xD);
        setButtonListener((Button)findViewById(R.id.buttonE), 0xE);
        setButtonListener((Button)findViewById(R.id.buttonF), 0xF);

        // Set a checked change listener for switch button
        runswitch = (SwitchCompat) findViewById(R.id.runswitch);
        runswitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    sw=RUN;
                }
                else {
                    sw=RESET;
                }
            }
        });

        new Thread(new Runnable() {
            @Override
            public void run() {
                long duration = 4543;
                duration -= 1000;
                long duration10 = 4543 * 10;
                int count10 = 0;
                long startTime10 = 0;

                while (true) {
                    cosmacVip.reset();
                    count10 = 0;
                    startTime10 = SystemClock.elapsedRealtimeNanos();
                    while (sw==RESET) {
                        long startTime = SystemClock.elapsedRealtimeNanos();
                        cosmacVip.tapeDeck.machineCycle();
                        Thread.yield();
                        while (SystemClock.elapsedRealtimeNanos() - startTime < duration) {};
                        if (++count10 > 10) {
                            count10 = 0;
                            while (SystemClock.elapsedRealtimeNanos() - startTime10 < duration10) {};
                            startTime10 = SystemClock.elapsedRealtimeNanos();
                        }
                    }
                    cosmacVip.run();
                    count10 = 0;
                    startTime10 = SystemClock.elapsedRealtimeNanos();
                    while (sw==RUN) {
                        long startTime = SystemClock.elapsedRealtimeNanos();
                        cosmacVip.machineCycle();
                        Thread.yield();
                        while (SystemClock.elapsedRealtimeNanos() - startTime < duration) {};
                        if (++count10 > 10) {
                            count10 = 0;
                            while (SystemClock.elapsedRealtimeNanos() - startTime10 < duration10) {};
                            startTime10 = SystemClock.elapsedRealtimeNanos();
                        }
                    }
                }
            }
        }).start();


        Handler handler = new Handler(Looper.getMainLooper());
        new Thread(new Runnable() {
            @Override
            public void run() {
                while (true) {
                    try {
                        Thread.sleep(15);
                    }
                    catch(Exception e) {}
                    handler.post(new Runnable() {
                        public void run() {
                            cosmacVip.invalidateLEDViews();
                        }
                    });
                }
            }
        }).start();
        
    }

    private void setupGestureExclusion() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            final View console = findViewById(R.id.console);
            final View keylabels = findViewById(R.id.keylabels);

            if (console != null) {
                console.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                    int kh = 0;
                    if (keylabels != null)  kh = keylabels.getHeight();
                    int w = v.getWidth();
                    int h = v.getHeight() - kh;

                    DisplayMetrics metrics = this.getResources().getDisplayMetrics();
                    int px100 = (int)(100 * metrics.density);

                    // id/consoleを上下2つの領域に分けてRectを作成。
                    // 合計が制限値(200dp)を超えた場合でも、
                    // 個別設定よりは遊び（マージン）のある除外領域を確保できます。
                    Rect topHalf = new Rect(0, 0, w, (px100< h/2 ? px100 : h/2));
                    Rect bottomHalf = new Rect(0, (px100< h/2 ? h-px100 : h/2), w, h);
                    
                    List<Rect> rects = new ArrayList<>();
                    rects.add(topHalf);
                    rects.add(bottomHalf);
                    
                    v.setSystemGestureExclusionRects(rects);
                });
            }
        }
    }

    private void checkAndRequestStoragePermission() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_MEDIA_AUDIO
        ) == PackageManager.PERMISSION_GRANTED) {
            Log.d(TAG, "READ_MEDIA_AUDIO permission already granted.");
            showTapeDeckFragment();
        } else if (shouldShowRequestPermissionRationale(Manifest.permission.READ_MEDIA_AUDIO)) {
            Log.d(TAG, "Showing rationale for READ_MEDIA_AUDIO permission.");
            new AlertDialog.Builder(this, R.style.Theme_AppCompat_Light_Dialog_Alert)
                    .setTitle("Permission is required.")
                    .setMessage("To use the tape deck function, permission to read music and audio is required.")
                    .setPositiveButton("permit", (dialog, which) -> {
                        requestPermissionLauncher.launch(Manifest.permission.READ_MEDIA_AUDIO);
                    })
                    .setNegativeButton("deny", (dialog, which) -> {
                        Log.w(TAG, "User declined permission after rationale.");
                    })
                    .show();
        } else {
            Log.d(TAG, "Requesting READ_MEDIA_AUDIO permission or rationale not needed.");
            requestPermissionLauncher.launch(Manifest.permission.READ_MEDIA_AUDIO);
        }
    }

    private void showTapeDeckFragment() {
        TapeDeckFragment dialog = new TapeDeckFragment();
        dialog.setList(
                (Environment
                        .getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
                        .getAbsolutePath())
                        + "/cosmacvip"
        );
        dialog.cosmacVip = cosmacVip;
        dialog.show(getSupportFragmentManager(), "TapeDeckFragment");
    }

    private void showSettingsRedirectDialog() {
        new AlertDialog.Builder(this)
                .setTitle("権限が拒否されています")
                .setMessage("テープデッキ機能を利用するには、音楽と音声の読み取り権限が必要です。アプリ設定画面から権限を許可してください。")
                .setPositiveButton("設定を開く", (dialog, which) -> {
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", getPackageName(), null);
                    intent.setData(uri);
                    startActivity(intent);
                })
                .setNegativeButton("キャンセル", (dialog, which) -> {
                    Log.w(TAG, "User declined to open settings.");
                })
                .show();
    }

    private void setButtonListener(Button b, int i) {
        b.setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:  // button down
                        if (cosmacVip.cd4515.datum == i)  cosmacVip.cdp1802.ef3 = 1;
                        cosmacVip.buttonstatus[i] = 1;
                        break;
                    case MotionEvent.ACTION_UP:  // button up
                        if (cosmacVip.cd4515.datum == i)  cosmacVip.cdp1802.ef3 = 0;
                        cosmacVip.buttonstatus[i] = 0;
                        break;
                    default:
                }
                return false;
            }
        });
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onResume() {
        super.onResume();
    }
}

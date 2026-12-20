package lessons.cosmacvip;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import androidx.fragment.app.DialogFragment;

import android.text.Editable;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.view.WindowManager;
import java.util.ArrayList;
import java.util.List;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.AdapterView;
import android.widget.EditText;
import java.io.File;
import java.util.Arrays;


public class TapeDeckFragment extends DialogFragment {

    public static String preservedFileName = "";

    public CosmacVip cosmacVip;
    public String sdPath;
    private List<String> fileList = new ArrayList<String>();
    private ListView lv;
    private EditText et;
    private File[] files;
    private Dialog dialog;
    
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        
        dialog = new Dialog(getActivity());
        // タイトル非表示
        dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        // フルスクリーン
        dialog.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN);
        dialog.setContentView(R.layout.fragment_tapedeck);
        // 背景を透明にする
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        
        // Play ボタンのリスナ
        dialog.findViewById(R.id.playbutton).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                TapeDeckFragment.preservedFileName = et.getText().toString();
                dismiss();
                cosmacVip.tapeDeck.play(sdPath + "/" + et.getText());
            }
        });

        // Rec ボタンのリスナ
        dialog.findViewById(R.id.recbutton).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                TapeDeckFragment.preservedFileName = et.getText().toString();
                cosmacVip.tapeDeck.rec(recFilePath());
                dismiss();
            }
        });

        // Stop ボタンのリスナ
        dialog.findViewById(R.id.stopbutton).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                TapeDeckFragment.preservedFileName = et.getText().toString();
                if (cosmacVip != null && cosmacVip.tapeDeck != null) {
                    cosmacVip.tapeDeck.stop(sdPath + "/" + et.getText());
                }
                dismiss();
            }
        });

        setListView();

        return dialog;
    }

    private String recFilePath() {
        // if file already exists, add _ to the file name
        String testString = sdPath + "/" + et.getText();
        File file = new File(testString);
        if (file.isDirectory()) {
            testString = testString + "/_.wav";
            file = new File(testString);
        }
        while (file.exists()) {
            int i = testString.lastIndexOf('.');
            testString = testString.substring(0, i) + "_" + testString.substring(i);
            file = new File(testString);
        }
        TapeDeckFragment.preservedFileName = file.getName();
        return testString;
    }

    public void setList(String aString) {
        sdPath = aString;
        File dir = new File(sdPath);
        if (!dir.exists()) dir.mkdirs();
        files = dir.listFiles();
        Arrays.sort(files);
        if (files != null) {
            for (int i = 0; i < files.length; i++) {
                if (files[i].isFile() && files[i].getName().endsWith(".wav"))
                    fileList.add(files[i].getName());
            }
        }
    }

    private void setListView() {
        lv = (ListView)dialog.findViewById(R.id.listview);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                requireContext(), R.layout.simple_list_item_1, fileList);
        lv.setAdapter(adapter);

        et = (EditText)dialog.findViewById(R.id.edittext);
        et.setText(TapeDeckFragment.preservedFileName);

        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                ListView listView = (ListView) parent;
                et.setText((String) listView.getItemAtPosition(position));
            }
        });
    }
}

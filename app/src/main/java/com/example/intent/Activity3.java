package com.example.intent;

import android.app.SearchManager;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Activity3 extends AppCompatActivity {

    private ActivityResultLauncher<Intent> result1;
   public MediaPlayer media;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_3);
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//
//        });

        TextView view = findViewById(R.id.view01);
        int key = getIntent().getIntExtra("key", 0);
        String str;

        str = key != 0 ? "Before View :" + String.valueOf(key) : "";
        view.setText(str);

        result1 = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Intent data = result.getData();
                        int keyReturn = data.getIntExtra("return_key", 0);
                        view.setText(keyReturn != 0 ? str + "\nAfter View :" + String.valueOf(keyReturn) : "");
                    }
                }
        );

        Button btn01 = findViewById(R.id.btn01);
        btn01.setOnClickListener((v) ->{
            Intent returnIntent = new Intent();
            returnIntent.putExtra("return_key", 3);
            setResult(RESULT_OK, returnIntent);
            finish();
        });

        Button btn02 = findViewById(R.id.btn02);
        btn02.setOnClickListener((v) ->{
            // 明確intent轉換
            //Intent intent = new Intent(Activity3.this, Activity2.class);
            // 隱含intent轉換打開瀏覽器
//            Intent intent = new Intent();
//            intent.setAction("android.intent.action.VIEW");
//            intent.setData(Uri.parse("http://www.google.com.tw"));
            //隱含intent 撥打號碼
//            Intent intent = new Intent();
//            intent.setAction(Intent.ACTION_DIAL);
//            intent.setData(Uri.parse("tel:0912345678"));
            // intent 瀏覽器搜尋特定字串
            Intent intent = new Intent();
            intent.setAction(Intent.ACTION_WEB_SEARCH);
            intent.putExtra(SearchManager.QUERY, "Android");



            Bundle bundle = new Bundle();
            bundle.putInt("key", 3);
            intent.putExtras(bundle);
            result1.launch(intent);

        });
        Button btn03 = findViewById(R.id.btn03);

        media = MediaPlayer.create(Activity3.this,R.raw.piano01);

        btn03.setOnClickListener((v) ->{
            if(media == null) {
                Log.d("media_Activity","load media fail");
                return;
            }

            try{
                if(media.isPlaying()){
                    media.pause();
                    btn03.setText("Play");
                }else{
                    media.start();
                    btn03.setText("Pause");
                }
            }catch (Exception e){
                Log.d("media_Activity","play media fail");
            }

        });

    }

    @Override
    protected void onDestroy(){
        super.onDestroy();

        if(media.isPlaying()){media.stop();}

        media.release();
        media = null;
        Log.d("media_Activity","clear media");

    }
}
package com.example.intent;

import static android.content.Intent.getIntent;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import android.util.Log;
import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Activity2 extends AppCompatActivity {

    private ActivityResultLauncher<Intent> result1;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_2);
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//              return insets;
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
        btn01.setOnClickListener((v) -> {
            Intent returnIntent = new Intent();
            returnIntent.putExtra("return_key", 2);
            setResult(RESULT_OK, returnIntent);
            finish();
        });

        Button btn02 = findViewById(R.id.btn02);
        btn02.setOnClickListener(v -> {
            Intent intent = new Intent(Activity2.this, Activity3.class);
            intent.putExtra("key", 2);
            result1.launch(intent);
        });

    }
    private static final String Tag = "Activity2";

    @Override
    protected void onPause() {

        super.onPause();
        Log.d(Tag, "onPause Trigger");

    }
    @Override
    protected void onResume() {
        super.onResume();
        Log.d(Tag, "onResume Trigger");
    }
    @Override
    protected void onStart() {
        super.onStart();
        Log.d(Tag, "onStart Trigger");
    }
    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(Tag, "onRestart Trigger");
    }

}
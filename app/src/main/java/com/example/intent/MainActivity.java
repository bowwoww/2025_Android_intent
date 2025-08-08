package com.example.intent;

import android.view.View;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContract;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    Button btn01,btn02;
    TextView view;

    private ActivityResultLauncher<Intent> result1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });

        btn01 = findViewById(R.id.btn01);
        btn02 = findViewById(R.id.btn02);
        view = findViewById(R.id.view01);

        result1 = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Intent data = result.getData();
                        int key = data.getIntExtra("return_key", 0);
                        view.setText(key != 0 ? "After View :" + String.valueOf(key) : "");
                    }
                }
        );

        btn01.setOnClickListener((v) ->{
            Intent intent = new Intent(MainActivity.this, Activity2.class);
            intent.putExtra("key", 1);
            result1.launch(intent);

        });

        btn02.setOnClickListener((v) -> {
            btn01.setVisibility(View.INVISIBLE);
            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    btn01.setVisibility(View.VISIBLE);
                }
                }, 3000);
        });
    }
}
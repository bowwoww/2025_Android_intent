package com.example.intent;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;

public class HomeworkAPI extends AppCompatActivity {

    private static final String TAG = "HomeworkAPI";
    // 連結網址
    String strAPI_URL = "https://api.kcg.gov.tw/api/service/Get/4278fc6a-c3ea-4192-8ce0-40f00cdb40dd";

    Button button_load, button_clear;
    ListView listview01;
    TextView title;

    ArrayList<String> arrayListOfStrings;
    ArrayList<JSONObject> stationJsonObjectsList;
    ArrayAdapter<String> arrayAdapter;
    RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.homework_api);

        // 設定畫面元件
        button_load = findViewById(R.id.button_load);
        button_clear = findViewById(R.id.button_clear);
        listview01 = findViewById(R.id.listview01);
        title = findViewById(R.id.title01);

        requestQueue = Volley.newRequestQueue(this);

        arrayListOfStrings = new ArrayList<>();
        stationJsonObjectsList = new ArrayList<>();
        arrayAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, arrayListOfStrings);
        listview01.setAdapter(arrayAdapter);

        button_load.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                title.setText("正在載入資料...");
                fetchDataFromAPI();
            }
        });

        button_clear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearListViewAndTitle();
            }
        });

        listview01.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position < stationJsonObjectsList.size()) {
                    JSONObject selectedStationJson = stationJsonObjectsList.get(position);
                    try {
                        String name = selectedStationJson.optString("車站中文名稱", "未知地點");
                        String latitude = selectedStationJson.optString("車站緯度");
                        String longitude = selectedStationJson.optString("車站經度");

                        if (latitude.isEmpty() || longitude.isEmpty()) {
                            Toast.makeText(HomeworkAPI.this, "經緯度資訊不完整", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String locPosition = latitude + "," + longitude;
                        String mapLabel = URLEncoder.encode(name, "UTF-8");
                        String mapQuery = locPosition + "(" + mapLabel + ")";

                        Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:" + locPosition + "?q=" + mapQuery + "z = 32"));

                        startActivity(mapIntent);

                    } catch (UnsupportedEncodingException e) {
                        Log.e(TAG, "Error encoding URL parameter: " + e.getMessage());
                    }
                }
            }
        });
    }

    private void fetchDataFromAPI() {
        arrayListOfStrings.clear();
        arrayAdapter.notifyDataSetChanged();

        // API 回傳的是 JSON 物件，所以使用 JsonObjectRequest
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.GET,
                strAPI_URL,
                null, // GET 請求沒有請求主體
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {

                        try {
                            // 從 response 物件中獲取名為 "data" 的 JSON 陣列
                            if (response.has("data") && response.get("data") instanceof JSONArray) {
                                JSONArray stationsArray = response.getJSONArray("data");

                                title.setText("資料載入成功！共 " + stationsArray.length() + " 筆");

                                for (int i = 0; i < stationsArray.length(); i++) {
                                    JSONObject stationObject = stationsArray.getJSONObject(i);
                                    stationJsonObjectsList.add(stationObject);
                                    // 從每個 stationObject 中提取欄位
                                    int seq = stationObject.optInt("seq", -1);
                                    String stationId = stationObject.optString("車站編號", "N/A");
                                    String stationNameZh = stationObject.optString("車站中文名稱", "N/A");
                                    String stationNameEn = stationObject.optString("車站英文名稱", "N/A");
                                    String latitude = stationObject.optString("車站緯度", "N/A");
                                    String longitude = stationObject.optString("車站經度", "N/A");

                                    String displayString = "順序: " + seq +
                                            "\n車站編號: " + stationId +
                                            "\n中文名稱: " + stationNameZh +
                                            "\n英文名稱: " + stationNameEn +
                                            "\n緯度: " + latitude +
                                            "\n經度: " + longitude;
                                    arrayListOfStrings.add(displayString);
                                }
                                arrayAdapter.notifyDataSetChanged(); // 更新 ListView
                            } else {
                                title.setText("資料格式錯誤：未找到 'data' 陣列或格式不符");
                            }

                        } catch (JSONException e) {
                            title.setText("資料解析錯誤：" + e.getMessage());
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e(TAG, "Volley error: " + error.toString());
                        String errorMessage = "找不到網路：";
                        if (error.networkResponse != null) {
                            errorMessage += "錯誤代碼: " + error.networkResponse.statusCode;
                        } else if (error.getMessage() != null) {
                            errorMessage += error.getMessage();
                        } else if (error.getCause() instanceof JSONException){
                            errorMessage += "JSON錯誤。";
                        } else {
                            errorMessage += "未知錯誤";
                        }
                        title.setText(errorMessage);
                        Toast.makeText(HomeworkAPI.this, errorMessage, Toast.LENGTH_LONG).show();
                    }
                });

        requestQueue.add(jsonObjectRequest);
    }


    private void clearListViewAndTitle() {
        arrayListOfStrings.clear();
        arrayAdapter.notifyDataSetChanged();
        title.setText("資料已清除");
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (requestQueue != null) {
            requestQueue.cancelAll(TAG);
        }
    }
}

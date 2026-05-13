package com.example.oldphoneclock;

import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextClock;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import com.nlf.calendar.Lunar;

public class MainActivity extends AppCompatActivity {

    private TextView tvDate, tvLunar, tvWeather;
    private final Handler handler = new Handler(Looper.getMainLooper());

    // 定時更新任務
    private final Runnable updateTask = new Runnable() {
        @Override
        public void run() {
            updateDateTimeInfo();
            // 每 10 分鐘更新一次日期資訊 (跨日準確性)
            handler.postDelayed(this, 10 * 60 * 1000);
        }
    };

    private final Runnable weatherUpdateTask = new Runnable() {
        @Override
        public void run() {
            fetchWeatherData();
            // 每 30 分鐘更新一次天氣
            handler.postDelayed(this, 30 * 60 * 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // 隱藏系統狀態列 (Fullscreen)
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        // 隱藏導覽列 (如果有的話)
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                View.SYSTEM_UI_FLAG_FULLSCREEN);

        setContentView(R.layout.activity_main);

        tvDate = findViewById(R.id.tvDate);
        tvLunar = findViewById(R.id.tvLunar);
        tvWeather = findViewById(R.id.tvWeather);

        // 強制為時間元件設定字體
        Typeface typeface = ResourcesCompat.getFont(this, R.font.iansui);
        TextClock clockHours = findViewById(R.id.clockHours);
        TextClock clockMinutes = findViewById(R.id.clockMinutes);
        if (typeface != null) {
            clockHours.setTypeface(typeface);
            clockMinutes.setTypeface(typeface);
        }

        // 啟動定時更新
        handler.post(updateTask);
        handler.post(weatherUpdateTask);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 停止定時更新，防止記憶體洩漏
        handler.removeCallbacks(updateTask);
        handler.removeCallbacks(weatherUpdateTask);
    }

    private void updateDateTimeInfo() {
        Date now = new Date();
        // 格式化為 M月d日
        SimpleDateFormat dateSdf = new SimpleDateFormat("M月d日", Locale.CHINESE);
        String dateStr = dateSdf.format(now);

        // 取得星期縮寫 (如：一, 二...)
        SimpleDateFormat weekSdf = new SimpleDateFormat("E", Locale.CHINESE);
        String weekStr = weekSdf.format(now);
        // 處理 "星期一" -> "一" 或 "週一" -> "一"
        if (weekStr.length() > 1) {
            weekStr = weekStr.substring(weekStr.length() - 1);
        }

        Lunar lunar = Lunar.fromDate(now);
        // 格式改為 (農)
        String lunarDate = "農曆" + lunar.getMonthInChinese() + "月" + lunar.getDayInChinese();

        tvDate.setText(dateStr + "星期" + weekStr);
        tvLunar.setText(lunarDate);
    }

    private void fetchWeatherData() {
        // 使用您提供的新網址 (F-D0047-071 新北市逐12小時預報)
        String url = "https://opendata.cwa.gov.tw/fileapi/v1/opendataapi/F-D0047-071?Authorization=CWA-4857F65D-200F-42F5-B6AD-D4B1E7281A15&downloadType=WEB&format=JSON";

        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(url).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> tvWeather.setText("天氣讀取失敗"));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String jsonData = response.body().string();
                        JSONObject root = new JSONObject(jsonData);
                        JSONObject dataset = root.getJSONObject("cwaopendata").getJSONObject("Dataset");
                        JSONArray locationArray = dataset.getJSONObject("Locations").getJSONArray("Location");

                        String temp = "";
                        String weatherDesc = "";
                        String targetLocation = "永和區"; // 目標地區

                        for (int i = 0; i < locationArray.length(); i++) {
                            JSONObject locObj = locationArray.getJSONObject(i);
                            if (locObj.has("LocationName") && locObj.getString("LocationName").equals(targetLocation)) {
                                JSONArray weatherElements = locObj.getJSONArray("WeatherElement");
                                for (int j = 0; j < weatherElements.length(); j++) {
                                    JSONObject element = weatherElements.getJSONObject(j);
                                    String elementName = element.getString("ElementName");
                                    JSONArray timeArray = element.getJSONArray("Time");
                                    if (timeArray.length() > 0) {
                                        JSONObject firstTimeValue = timeArray.getJSONObject(0).getJSONObject("ElementValue");

                                        if (elementName.equals("平均溫度")) {
                                            temp = firstTimeValue.getString("Temperature");
                                        } else if (elementName.equals("天氣現象")) {
                                            weatherDesc = firstTimeValue.getString("Weather");
                                        }
                                    }
                                }
                                break;
                            }
                        }

                        final String finalTemp = temp;
                        final String finalDesc = weatherDesc;
                        if (!finalTemp.isEmpty()) {
                            runOnUiThread(() -> tvWeather.setText(finalTemp + "°C " + finalDesc));
                        } else {
                            runOnUiThread(() -> tvWeather.setText("找不到該區資料"));
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        runOnUiThread(() -> tvWeather.setText("解析失敗"));
                    }
                }
            }
        });
    }

    // 移除不再需要的 interpretWeatherCode 函式
}
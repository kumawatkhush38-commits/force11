package com.sp.force11.StaticPages;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;

public class AboutUsActivity extends AppCompatActivity {

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about_us);

        findViewById(R.id.back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        TextView title = findViewById(R.id.title);
        title.setText("About Force11");

        TextView link1 = findViewById(R.id.link1);
        AppUtils.AddUnderline(link1);

        link1.setOnClickListener(v ->  {
            startActivity(new Intent(Intent.ACTION_VIEW).setData(Uri.parse("https://force11.in")));
        });
    }
}
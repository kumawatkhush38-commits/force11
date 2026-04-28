package com.sp.force11.StaticPages;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.yasenenko.flashbar.Flashbar;
import com.sp.force11.API.ApiClient;
import com.sp.force11.API.ApiInterface;
import com.sp.force11.Activity.LoginActivity;
import com.sp.force11.Adapter.FAQAdapter;
import com.sp.force11.Pojo.FAQGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.UserSessionManager;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HelpSupportActivity extends AppCompatActivity {

    UserSessionManager session;
    ConnectionDetector cd;
    ProgressDialog progressDialog;
    String TAG = HelpSupportActivity.class.getSimpleName();

    RecyclerView faq;
    LinearLayout btnMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help_support);

        findViewById(R.id.back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        TextView title = findViewById(R.id.title);
        title.setText("Help & Support");

        session = new UserSessionManager(this);
        cd = new ConnectionDetector(this);
        progressDialog = AppUtils.getProgressDialog(this);

        faq = findViewById(R.id.faq);
        faq.setLayoutManager(new LinearLayoutManager(this));

        TextView phoneNoTextView = findViewById(R.id.phone_no);

        phoneNoTextView.setOnClickListener(v -> {
            String phoneNumber = "+919549581582"; // The phone number to dial
            Intent dialIntent = new Intent(Intent.ACTION_DIAL);
            dialIntent.setData(Uri.parse("tel:" + phoneNumber));
            startActivity(dialIntent);
        });

        btnMessage = findViewById(R.id.btnMessage);
        btnMessage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an intent with the action set to send an email
                Intent intent = new Intent(Intent.ACTION_SENDTO);

                // Set the data (email address) for the intent
                intent.setData(Uri.parse("mailto:support@force11.in"));

                // Set the subject of the email (optional)
                intent.putExtra(Intent.EXTRA_SUBJECT, "Subject of the email");

                // Set the body of the email (optional)
                intent.putExtra(Intent.EXTRA_TEXT, "Body of the email");

                // Verify if there is an activity to handle the intent
                if (intent.resolveActivity(getPackageManager()) != null) {
                    // Start the activity
                    startActivity(intent);
                }
            }
        });

        if(cd.isConnectingToInternet())
            FAQ();
        else
            AppUtils.showError_withAction(HelpSupportActivity.this, "No Internet...", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    FAQ();
                }
            });
    }

    void FAQ(){
        progressDialog.show();
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<FAQGetSet> call = apiInterface.getFAQ();
        call.enqueue(new Callback<FAQGetSet>() {
            @Override
            public void onResponse(Call<FAQGetSet> call, Response<FAQGetSet> response) {
                try{
                    if(response.code() == 200){
                        progressDialog.dismiss();
                        ArrayList<FAQGetSet> list = response.body().getData();
                        faq.setAdapter(new FAQAdapter(HelpSupportActivity.this,list));
                    } else if(response.code() == 401){
                        progressDialog.dismiss();
                        AppUtils.customToast(HelpSupportActivity.this,"Session Timeout");
                        session.LogOut();
                        startActivity(new Intent(HelpSupportActivity.this, LoginActivity.class));
                        finishAffinity();
                    } else {
                        progressDialog.dismiss();
                        AppUtils.showRetryOption(HelpSupportActivity.this, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                FAQ();
                            }
                        });
                    }
                } catch (Exception e){
                    progressDialog.dismiss();
                    AppUtils.showLog(TAG,e.getMessage());
                    AppUtils.showRetryOption(HelpSupportActivity.this, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            FAQ();
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<FAQGetSet> call, Throwable t) {
                progressDialog.dismiss();
                AppUtils.showLog(TAG,t.getMessage());
                AppUtils.showRetryOption(HelpSupportActivity.this, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        FAQ();
                    }
                });
            }
        });
    }
}
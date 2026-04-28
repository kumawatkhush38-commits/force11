package com.sp.force11.Activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.yasenenko.flashbar.Flashbar;
import com.sp.force11.API.ApiClient;
import com.sp.force11.API.ApiInterface;
import com.sp.force11.Adapter.NotificationAdapter;
import com.sp.force11.Pojo.NotificationGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NotificationActivity extends AppCompatActivity {

    RecyclerView notificationRV;

    UserSessionManager session;
    ProgressDialog progressDialog;
    GlobalVariables gv;
    ConnectionDetector cd;
    String TAG = NotificationActivity.class.getSimpleName();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        session = new UserSessionManager(this);
        progressDialog = AppUtils.getProgressDialog(this);
        gv = (GlobalVariables) getApplicationContext();
        cd = new ConnectionDetector(this);

        findViewById(R.id.back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        TextView title = findViewById(R.id.title);
        title.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        notificationRV = findViewById(R.id.notificationRV);
        notificationRV.setLayoutManager(new LinearLayoutManager(this));

        if(cd.isConnectingToInternet())
            getNotifications();
        else
            AppUtils.showError_withAction(this, "No Internet Connection..", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    getNotifications();
                }
            });
    }

    /**
     *
     * get all notification for the user.
     *
     * */
    void getNotifications(){
        progressDialog.show();
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<NotificationGetSet> call = apiInterface.getNotification(session.getUserAuth());
        call.enqueue(new Callback<NotificationGetSet>() {
            @Override
            public void onResponse(Call<NotificationGetSet> call, Response<NotificationGetSet> response) {
                try{
                    if(response.code() == 200){
                        progressDialog.dismiss();
                        ArrayList<NotificationGetSet> list = response.body().getData();
                        notificationRV.setAdapter(new NotificationAdapter(NotificationActivity.this,list));
                    } else if(response.code() == 401){
                        progressDialog.dismiss();
                        AppUtils.customToast(NotificationActivity.this, "Session timeout...");
                        session.LogOut();
                        startActivity(new Intent(NotificationActivity.this, LoginActivity.class));
                        finishAffinity();
                    } else {
                        progressDialog.dismiss();
                        AppUtils.showRetryOption(NotificationActivity.this, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                getNotifications();
                            }
                        });
                    }
                } catch (Exception e){
                    progressDialog.dismiss();
                    AppUtils.showLog(TAG, e.getMessage());
                    AppUtils.showRetryOption(NotificationActivity.this, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            getNotifications();
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<NotificationGetSet> call, Throwable e) {
                progressDialog.dismiss();
                AppUtils.showLog(TAG, e.getMessage());
                AppUtils.showRetryOption(NotificationActivity.this, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        getNotifications();
                    }
                });
            }
        });
    }

}
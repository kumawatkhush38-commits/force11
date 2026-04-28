package com.sp.force11.Activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.yasenenko.flashbar.Flashbar;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.sp.force11.API.ApiClient;
import com.sp.force11.API.ApiInterface;
import com.sp.force11.Adapter.winnersAdapter;
import com.sp.force11.Pojo.MegaWinnersGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.CommonFunctions;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WinnersActivity extends AppCompatActivity {

    ConnectionDetector cd;
    GlobalVariables gv;
    RequestQueue requestQueue;
    UserSessionManager session;
    Dialog progressDialog;
    String TAG = WinnersActivity.this.getClass().getSimpleName();

    TextView title;

    RecyclerView winnersData;
    ArrayList<MegaWinnersGetSet> list;
    int user = 0;
    SwitchCompat userGameSwitch;

    ImageView wallet,notification;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_winners);

        cd = new ConnectionDetector(getApplicationContext());
        gv = (GlobalVariables) getApplicationContext();
        requestQueue = Volley.newRequestQueue(getApplicationContext());
        session = new UserSessionManager(getApplicationContext());
        progressDialog = new AppUtils().getProgressDialog(this);

        winnersData = findViewById(R.id.winnersData);
        winnersData.setLayoutManager(new LinearLayoutManager(this));


        title = findViewById(R.id.title);
        wallet = findViewById(R.id.wallet);
        notification = findViewById(R.id.notification);


        title.setText("Winners");
        wallet.setVisibility(View.VISIBLE);
        notification.setVisibility(View.VISIBLE);

        wallet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CommonFunctions.ForWallet(WinnersActivity.this);
            }
        });

        notification.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CommonFunctions.Notification(WinnersActivity.this);
            }
        });

        findViewById(R.id.back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });



        if(cd.isConnectingToInternet())
            getMegaWinners();
        else
            AppUtils.showError_withAction(WinnersActivity.this, "No Internet connection!!", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    getMegaWinners();
                }
            });

        userGameSwitch = findViewById(R.id.userGameSwitch);
        userGameSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if(isChecked){
                    user = 1;
                }else
                    user = 0;
                if(cd.isConnectingToInternet())
                    getMegaWinners();
                else
                    AppUtils.showError_withAction(WinnersActivity.this, "No Internet connection!!", new Flashbar.OnActionTapListener() {
                        @Override
                        public void onActionTapped(@NonNull Flashbar flashbar) {
                            getMegaWinners();
                        }
                    });
            }
        });

    }



    /**
     *
     * API to get the list of all mega winners
     * @user - if user is 1 than data will be of user joined tournaments only.
     * If user is 0 than data will be of all the tournaments.
     *
     * */

    void getMegaWinners(){
        progressDialog.show();
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<MegaWinnersGetSet> call = apiInterface.getMegaWinners(session.getUserAuth(),user);
        call.enqueue(new Callback<MegaWinnersGetSet>() {
            @Override
            public void onResponse(Call<MegaWinnersGetSet> call, Response<MegaWinnersGetSet> response) {
                progressDialog.dismiss();
                if(response.code() == 200){
                    try{
                        list = response.body().getData();
                        winnersData.setAdapter(new winnersAdapter(WinnersActivity.this,list));
                    } catch (Exception t){
                        AppUtils.showLog(TAG,t.getMessage());
                        AppUtils.showRetryOption(WinnersActivity.this, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                getMegaWinners();
                            }
                        });

                    }
                } else if(response.code() == 401){
                    session.LogOut();
                    AppUtils.customToast(WinnersActivity.this,"Session Timeout");
                    startActivity(new Intent(WinnersActivity.this,LoginActivity.class));
                    finishAffinity();
                } else{
                    AppUtils.showRetryOption(WinnersActivity.this, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            getMegaWinners();
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<MegaWinnersGetSet> call, Throwable t) {
                progressDialog.dismiss();
                AppUtils.showLog(TAG,t.getMessage());
                AppUtils.showRetryOption(WinnersActivity.this, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        getMegaWinners();
                    }
                });
            }
        });
    }
}
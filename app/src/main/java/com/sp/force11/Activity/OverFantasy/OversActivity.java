package com.sp.force11.Activity.OverFantasy;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.yasenenko.flashbar.Flashbar;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.sp.force11.API.ApiClient;
import com.sp.force11.API.ApiInterface;
import com.sp.force11.Activity.LoginActivity;
import com.sp.force11.Adapter.OverFantasy.OversAdapter;
import com.sp.force11.Pojo.Overs.OversGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.CommonFunctions;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;

public class OversActivity extends AppCompatActivity {

    ConnectionDetector cd;
    GlobalVariables gv;
    RequestQueue requestQueue;
    UserSessionManager session;
    Dialog progressDialog;
    String TAG = OversActivity.this.getClass().getSimpleName();

    TextView team1Name, team2Name, timeLeft;

    RecyclerView overs;
    SwipeRefreshLayout swipeRefresh;
    String from = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_overs);

        cd = new ConnectionDetector(getApplicationContext());
        gv = (GlobalVariables) getApplicationContext();
        requestQueue = Volley.newRequestQueue(getApplicationContext());
        session = new UserSessionManager(getApplicationContext());
        progressDialog = new AppUtils().getProgressDialog(this);

        findViewById(R.id.back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        findViewById(R.id.wallet).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CommonFunctions.ForWallet(OversActivity.this);
            }
        });

        team1Name = findViewById(R.id.team1Name);
        team2Name = findViewById(R.id.team2Name);
        timeLeft = findViewById(R.id.timeLeft);

        team1Name.setText(gv.getTeam1_name());
        team2Name.setText(gv.getTeam2_name());
        AppUtils.setCountDownTimer_overs(OversActivity.this, gv.getMatch_time(), timeLeft);

        overs = findViewById(R.id.overs);
        overs.setLayoutManager(new LinearLayoutManager(this));

        from = getIntent().getExtras().getString("from");

        swipeRefresh = findViewById(R.id.swipeRefresh);
        swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                swipeRefresh.setRefreshing(false);
                if (cd.isConnectingToInternet()) {
                    getOvers();
                } else {
                    AppUtils.showError_withAction(OversActivity.this, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                        @Override
                        public void onActionTapped(@NonNull Flashbar flashbar) {
                            getOvers();
                        }
                    });
                }
            }
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        if (cd.isConnectingToInternet()) {
            getOvers();
        } else {
            AppUtils.showError_withAction(OversActivity.this, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    getOvers();
                }
            });
        }
    }

    /**
    *
    * API to get the list of Overs for the match [Upcoming & Live Overs are shown]
    * If from = Joined [ this will fatch the all those overs which are joined by the user]
    * if from = upcoming [ this will fetch all the overs either joined or not]
    *
    * */

    void getOvers() {
        progressDialog.show();
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<OversGetSet> call = apiInterface.getOvers(session.getUserAuth(), gv.getMatch_key());
        call.enqueue(new Callback<OversGetSet>() {
            @Override
            public void onResponse(Call<OversGetSet> call, retrofit2.Response<OversGetSet> response) {
                progressDialog.dismiss();
                try {
                    if (response.code() == 200) {  // Success Case
                        ArrayList<OversGetSet> list = response.body().getData();
                        ArrayList<OversGetSet> list1 = new ArrayList<>();  // New list to be set in adapter

                        if(from.equals("joined")){
                            for(OversGetSet zz:list){
                                if(zz.getOver_start_status().equals("notstarted"))
                                    list1.add(zz);
                                else if(zz.isIs_joined_over())
                                    list1.add(zz);
                            }
                        } else
                            list1 = list;

                        overs.setAdapter(new OversAdapter(OversActivity.this, list1));

                    } else if (response.code() == 401) {  // to check if user auth is valid or not .
                        // If invalid auth this will get response in response code 401 and user will be logout automatically.
                        AppUtils.customToast(OversActivity.this, "Session timeout...");
                        session.LogOut();
                        startActivity(new Intent(OversActivity.this, LoginActivity.class));
                        finishAffinity();
                    } else { // In case of error
                        AppUtils.showRetryOption(OversActivity.this, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                getOvers();
                            }
                        });
                    }
                } catch (Exception e) { // Error in API
                    AppUtils.showLog(TAG, e.getMessage());
                    AppUtils.showRetryOption(OversActivity.this, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            getOvers();
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<OversGetSet> call, Throwable t) {  //API Failure
                progressDialog.dismiss();
                AppUtils.showLog(TAG, t.getMessage());
                AppUtils.showLog(TAG, t.toString());
                AppUtils.showRetryOption(OversActivity.this, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        getOvers();
                    }
                });
            }
        });

    }
}
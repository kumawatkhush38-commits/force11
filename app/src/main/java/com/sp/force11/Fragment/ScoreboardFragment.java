package com.sp.force11.Fragment;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ExpandableListView;

import com.yasenenko.flashbar.Flashbar;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.sp.force11.API.ApiClient;
import com.sp.force11.API.ApiInterface;
import com.sp.force11.Activity.LoginActivity;
import com.sp.force11.Adapter.ScroeboardAdapter;
import com.sp.force11.Pojo.Scoreboard.Datum;
import com.sp.force11.Pojo.Scoreboard.ScoreboardGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ScoreboardFragment extends Fragment {

    String match_key;
    Context context;

    UserSessionManager session;
    ConnectionDetector cd;
    GlobalVariables gv;
    ProgressDialog progressDialog;
    RequestQueue requestQueue;
    String TAG = ScoreboardFragment.class.getSimpleName();

    ExpandableListView listScorecard;
    int lastPosition = -1;

    public ScoreboardFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            match_key = getArguments().getString("match_key");
            Log.d(TAG, "fetchStats match_key: " + match_key);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v = inflater.inflate(R.layout.fragment_scorecard, container, false);
        context = getActivity();

        session = new UserSessionManager(context);
        cd = new ConnectionDetector(context);
        gv = (GlobalVariables) context.getApplicationContext();
        progressDialog = AppUtils.getProgressDialog(context);
        requestQueue = Volley.newRequestQueue(context);

        listScorecard = v.findViewById(R.id.listScorecard);
        listScorecard.setOnGroupExpandListener(new ExpandableListView.OnGroupExpandListener() {
            @Override
            public void onGroupExpand(int groupPosition) {
                if (lastPosition != -1
                        && groupPosition != lastPosition) {
                    listScorecard.collapseGroup(lastPosition);
                }
                lastPosition = groupPosition;
                listScorecard.setSelectedGroup(groupPosition);
            }
        });

        if(cd.isConnectingToInternet()){
            getScoreboard();
        } else
            AppUtils.showError_withAction(context, "Internet connection not available!!", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    getScoreboard();
                }
            });

        return v;
    }

    void getScoreboard(){
        progressDialog.show();
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//        Call<ScoreboardGetSet> call = apiInterface.getScoreboard(session.getUserAuth(),"64f871eb35f523dab4e0dea3");
        Call<ScoreboardGetSet> call = apiInterface.getScoreboard(session.getUserAuth(),match_key);
        call.enqueue(new Callback<ScoreboardGetSet>() {
            @Override
            public void onResponse(Call<ScoreboardGetSet> call, Response<ScoreboardGetSet> response) {
                progressDialog.dismiss();
                AppUtils.showLog(TAG,response.message());
                if(response.code() == 200) {
                    try{
                        ArrayList<Datum> list = response.body().getData();
                        if(list != null) {
                            listScorecard.setAdapter(new ScroeboardAdapter(context, list));
                            if (list.size() > 0)
                                listScorecard.expandGroup(list.size() - 1);
                        }
                    } catch (Exception t){
                        AppUtils.showLog(TAG,t.getMessage());
                        AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                getScoreboard();
                            }
                        });
                    }
                } else if(response.code() == 401){
                    AppUtils.customToast(context,"Session Timeout!!");
                    session.LogOut();
                    context.startActivity(new Intent(context, LoginActivity.class));
                    ((Activity)context).finishAffinity();
                } else {
                    AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            getScoreboard();
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<ScoreboardGetSet> call, Throwable t) {
                AppUtils.showLog(TAG,t.getMessage());
                AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        getScoreboard();
                    }
                });
            }
        });
    }
}
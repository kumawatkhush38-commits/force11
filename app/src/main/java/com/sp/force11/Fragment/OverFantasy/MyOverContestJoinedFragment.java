package com.sp.force11.Fragment.OverFantasy;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.yasenenko.flashbar.Flashbar;
import com.sp.force11.API.ApiClient;
import com.sp.force11.API.ApiInterface;
import com.sp.force11.Activity.LoginActivity;
import com.sp.force11.Adapter.OverFantasy.LiveOverChallengeListAdapter;
import com.sp.force11.Pojo.ChallengesGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.UserSessionManager;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;

public class MyOverContestJoinedFragment extends Fragment {

    Context context;
    String match_key,overID;
    UserSessionManager session;
    ConnectionDetector cd;
    ProgressDialog progressDialog;
    RecyclerView challenges;
    LinearLayout noContestLL;
    SwipeRefreshLayout swipeRefresh;

    String TAG;

    public MyOverContestJoinedFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            match_key = getArguments().getString("match_key");
            overID = getArguments().getString("overID");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v = inflater.inflate(R.layout.fragment_my_contest_joined, container, false);
        context = getActivity();

        TAG = ((Activity)context).getClass().getSimpleName();

        session = new UserSessionManager(context);
        cd = new ConnectionDetector(context);
        progressDialog = AppUtils.getProgressDialog(context);

        noContestLL = v.findViewById(R.id.noContestLL);
        swipeRefresh = v.findViewById(R.id.swipeRefresh);

        challenges = v.findViewById(R.id.challenges);
        challenges.setLayoutManager(new LinearLayoutManager(context));

        swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                swipeRefresh.setRefreshing(false);
                if(cd.isConnectingToInternet()) {
                    getContests();
                } else {
                    AppUtils.showError_withAction(context, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                        @Override
                        public void onActionTapped(@NonNull Flashbar flashbar) {
                            getContests();
                        }
                    });
                }
            }
        });

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        if(cd.isConnectingToInternet()) {
            getContests();
        } else {
            AppUtils.showError_withAction(context, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    getContests();
                }
            });
        }
    }

    void getContests(){
        progressDialog.show();
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<ChallengesGetSet> call = apiInterface.myjoinedcontests_overs(session.getUserAuth(),match_key, overID);
        call.enqueue(new Callback<ChallengesGetSet>() {
            @Override
            public void onResponse(Call<ChallengesGetSet> call, retrofit2.Response<ChallengesGetSet> response) {
                progressDialog.dismiss();
                try{
                    if(response.code() == 200){
                        ArrayList<ChallengesGetSet> list = response.body().getData();
                        if(list.size() > 0)
                            noContestLL.setVisibility(View.GONE);
                        else
                            noContestLL.setVisibility(View.VISIBLE);

                        challenges.setAdapter(new LiveOverChallengeListAdapter(context,list));
                    } else if(response.code() == 401){
                        AppUtils.customToast(context,"Session timeout...");
                        session.LogOut();
                        startActivity(new Intent(context, LoginActivity.class));
                        ((Activity)context).finishAffinity();
                    } else {
                        AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                getContests();
                            }
                        });
                    }
                } catch (Exception e){
                    AppUtils.showLog(TAG,e.getMessage());
                    AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            getContests();
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<ChallengesGetSet> call, Throwable t) {
                progressDialog.dismiss();
                AppUtils.showLog(TAG,t.getMessage());
                AppUtils.showLog(TAG,t.toString());
                AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        getContests();
                    }
                });
            }
        });
    }

}
package com.sp.force11.Fragment.OverFantasy;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.yasenenko.flashbar.Flashbar;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.sp.force11.API.ApiClient;
import com.sp.force11.API.ApiInterface;
import com.sp.force11.Activity.LoginActivity;
import com.sp.force11.Activity.OverFantasy.ChallengeOversDetailsActivity;
import com.sp.force11.Adapter.OverFantasy.LeaderboardUpcomingOversAdapter;
import com.sp.force11.Pojo.LeaderboardGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LeaderboardUpcomingOversFragment extends Fragment {

    Context context;
    TextView teamsCount;
    RecyclerView leaderboardRV;

    String challenge_id;
    int maximum_users;

    ConnectionDetector cd;
    GlobalVariables gv;
    RequestQueue requestQueue;
    UserSessionManager session;
    Dialog progressDialog;
    String TAG = LeaderboardUpcomingOversFragment.this.getClass().getSimpleName();
    int skip = 0, limit = 10;
    boolean canLoad = true;
    ArrayList<LeaderboardGetSet> main_list = new ArrayList<>();
    LeaderboardUpcomingOversAdapter adapter;
    SwipeRefreshLayout swipeRefresh;

    public LeaderboardUpcomingOversFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            challenge_id = getArguments().getString("challenge_id");
            maximum_users = getArguments().getInt("maximum_users");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v = inflater.inflate(R.layout.fragment_leaderboard_upcoming, container, false);
        context = getActivity();

        cd = new ConnectionDetector(context);
        gv = (GlobalVariables) context.getApplicationContext();
        requestQueue = Volley.newRequestQueue(context);
        session = new UserSessionManager(context);
        progressDialog = new AppUtils().getProgressDialog(context);

        teamsCount = v.findViewById(R.id.teamsCount);

        leaderboardRV = v.findViewById(R.id.leaderboardRV);
        leaderboardRV.setLayoutManager(new LinearLayoutManager(context));

        swipeRefresh = v.findViewById(R.id.swipeRefresh);
        swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                swipeRefresh.setRefreshing(false);
                if (cd.isConnectingToInternet()) {
                    skip = 0;
                    canLoad = true;
                    main_list = new ArrayList<>();
                    getLeaderboard();
                } else
                    AppUtils.showError_withAction(context, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                        @Override
                        public void onActionTapped(@NonNull Flashbar flashbar) {
                            getLeaderboard();
                        }
                    });
            }
        });

        leaderboardRV.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (!recyclerView.canScrollVertically(1)){
                    if(canLoad && cd.isConnectingToInternet()) {
                        skip = skip+limit;
                        getLeaderboard();
                    }
                }
            }
        });

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (cd.isConnectingToInternet())
            getLeaderboard();
        else
            AppUtils.showError_withAction(context, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    getLeaderboard();
                }
            });
    }

    void getLeaderboard(){
        progressDialog.show();
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<LeaderboardGetSet> call = apiInterface.getLeaderboard_upcoming_overs(session.getUserAuth(),gv.getMatch_key(),challenge_id,skip,limit);
        call.enqueue(new Callback<LeaderboardGetSet>() {
            @Override
            public void onResponse(Call<LeaderboardGetSet> call, Response<LeaderboardGetSet> response) {
                progressDialog.dismiss();
                if(response.code() == 200){
                    try{
                        ArrayList<LeaderboardGetSet> list = response.body().getData();
                        if(list.size() > 0){
                            main_list.addAll(list);
                            if(skip == 0) {
                                int total_joined_teams = response.body().getTotal_joined_teams();
                                int left = maximum_users - total_joined_teams;

                                teamsCount.setText("All Teams - "+total_joined_teams);

                                ChallengeOversDetailsActivity.teamsLeft.setText(left+" Spots Left");
                                ChallengeOversDetailsActivity.teamEnteredPB.setProgress(total_joined_teams);

                                adapter = new LeaderboardUpcomingOversAdapter(context,main_list);
                                leaderboardRV.setAdapter(adapter);
                            } else
                                adapter.notifyDataSetChanged();
                        }else {
                            canLoad= false;
                        }

                    } catch (Exception e){
                        AppUtils.showLog(TAG,e.getMessage());
                        AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                getLeaderboard();
                            }
                        });
                    }
                } else if(response.code() == 401){
                    session.LogOut();
                    context.startActivity(new Intent(context, LoginActivity.class));
                    ((Activity)context).finishAffinity();
                } else {
                    AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            getLeaderboard();
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<LeaderboardGetSet> call, Throwable t) {
                progressDialog.dismiss();
                AppUtils.showLog(TAG,t.getMessage());
                AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        getLeaderboard();
                    }
                });
            }
        });
    }
}
package com.sp.force11.Fragment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.yasenenko.flashbar.Flashbar;
import com.sp.force11.API.ApiClient;
import com.sp.force11.API.ApiInterface;
import com.sp.force11.Activity.CreateTeamActivity;
import com.sp.force11.Activity.LoginActivity;
import com.sp.force11.Adapter.ChallengeCategoryAdapter;
import com.sp.force11.Pojo.ChallengesGetSet;
import com.sp.force11.Pojo.TeamsGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.UserSessionManager;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;

public class ChallengesFragment extends Fragment {

    Context context;
    String match_key;

    ArrayList<TeamsGetSet> teamList = new ArrayList<>();
    ArrayList<ChallengesGetSet> contestList = new ArrayList<>();

    ChallengeCategoryAdapter adapter;

    UserSessionManager session;
    ConnectionDetector cd;
    ProgressDialog progressDialog;
    RecyclerView challenges;
    TextView btnCreateTeam, enterBtn, spotsBtn, prizePoolBtn, winningBtn;
    String TAG;
    SwipeRefreshLayout swipeRefresh;
    TabLayout tabLayout;

    public ChallengesFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            match_key = getArguments().getString("match_key");
        }
    }

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_challenges, container, false);
        context = getActivity();

        TAG = ((Activity) context).getClass().getSimpleName();
        tabLayout = (TabLayout) ((Activity) context).findViewById(R.id.tab_layout);

        session = new UserSessionManager(context);
        cd = new ConnectionDetector(context);
        progressDialog = AppUtils.getProgressDialog(context);

        challenges = v.findViewById(R.id.challenges);
        challenges.setLayoutManager(new LinearLayoutManager(context));

        btnCreateTeam = v.findViewById(R.id.btnCreateTeam);
        btnCreateTeam.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                context.startActivity(
                        new Intent(context, CreateTeamActivity.class)
                                .putExtra("teamNumber", teamList.size() + 1)
                );
            }
        });

        swipeRefresh = v.findViewById(R.id.swipeRefresh);
        swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                swipeRefresh.setRefreshing(false);
                if (cd.isConnectingToInternet()) {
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

        enterBtn = v.findViewById(R.id.entry_btn);
        spotsBtn = v.findViewById(R.id.spots_btn);
        prizePoolBtn = v.findViewById(R.id.prize_pool_btn);
        winningBtn = v.findViewById(R.id.winnings_btn);

        enterBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (adapter != null) {
                    adapter.toggleSortByEntryFee();
                } else {
                    AppUtils.customToast(context, "Adapter is not initialized");
                }
            }
        });

        prizePoolBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (adapter != null) {
                    adapter.toggleSortByWinAmount();
                } else {
                    AppUtils.customToast(context, "Adapter is not initialized");
                }
            }
        });

        winningBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (adapter != null) {
                    adapter.toggleSortByWinnerPercentage();
                } else {
                    AppUtils.customToast(context, "Adapter is not initialized");
                }
            }
        });

        spotsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (adapter != null) {
                    adapter.toggleSortByMaximumUser();
                } else {
                    AppUtils.customToast(context, "Adapter is not initialized");
                }
            }
        });


        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (cd.isConnectingToInternet()) {
            getContests();
            getMyTeams();
            getJoinedContests();
        } else {
            AppUtils.showError_withAction(context, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    getContests();
                    getMyTeams();
                    getJoinedContests();
                }
            });
        }
    }

    void getContests() {
        progressDialog.show();
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<ChallengesGetSet> call = apiInterface.getContests(session.getUserAuth(), match_key);
        call.enqueue(new Callback<ChallengesGetSet>() {
            @Override
            public void onResponse(Call<ChallengesGetSet> call, retrofit2.Response<ChallengesGetSet> response) {
                progressDialog.dismiss();
                try {
                    if (response.code() == 200) {
                        contestList = response.body().getData();
                        adapter = new ChallengeCategoryAdapter(context, contestList);
                        challenges.setAdapter(adapter);
                    } else if (response.code() == 401) {
                        AppUtils.customToast(context, "Session timeout...");
                        session.LogOut();
                        startActivity(new Intent(context, LoginActivity.class));
                        ((Activity) context).finishAffinity();
                    } else {
                        AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                getContests();
                            }
                        });
                    }
                } catch (Exception e) {
                    AppUtils.showLog(TAG, e.getMessage());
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
                AppUtils.showLog(TAG, t.getMessage());
                AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        getContests();
                    }
                });
            }
        });
    }

    void getMyTeams(){
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<TeamsGetSet> call = apiInterface.getMyTeams(session.getUserAuth(),match_key);
        call.enqueue(new Callback<TeamsGetSet>() {
            @Override
            public void onResponse(Call<TeamsGetSet> call, retrofit2.Response<TeamsGetSet> response) {
                progressDialog.dismiss();
                try{
                    if(response.code() == 200){
                        teamList = response.body().getData();

                        if(teamList.size() > 0) {
                            tabLayout.getTabAt(2).setText("My Teams (" + teamList.size() + ")");
                        } else {
                            tabLayout.getTabAt(2).setText("My Teams");
                        }

                        btnCreateTeam.setText("Create Team "+(teamList.size()+1));
                    } else if(response.code() == 401){
                        AppUtils.customToast(context,"Session timeout...");
                        session.LogOut();
                        startActivity(new Intent(context, LoginActivity.class));
                        ((Activity)context).finishAffinity();
                    } else {
                        AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                getMyTeams();
                            }
                        });
                    }
                } catch (Exception e){
                    AppUtils.showLog(TAG,e.getMessage());
                    AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            getMyTeams();
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<TeamsGetSet> call, Throwable t) {
                progressDialog.dismiss();
                AppUtils.showLog(TAG,t.getMessage());
                AppUtils.showLog(TAG,t.toString());
                AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        getMyTeams();
                    }
                });
            }
        });
    }

    void getJoinedContests(){
        progressDialog.show();
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<ChallengesGetSet> call = apiInterface.myjoinedcontests(session.getUserAuth(),match_key);
        call.enqueue(new Callback<ChallengesGetSet>() {
            @Override
            public void onResponse(Call<ChallengesGetSet> call, retrofit2.Response<ChallengesGetSet> response) {
                progressDialog.dismiss();
                try{
                    if(response.code() == 200){
                        ArrayList<ChallengesGetSet> list = response.body().getData();

                        if(list.size() > 0) {
                            tabLayout.getTabAt(1).setText("My Contests (" + list.size() + ")");
                        } else {
                            tabLayout.getTabAt(1).setText("My Contests");
                        }

                    } else if(response.code() == 401){
                        AppUtils.customToast(context,"Session timeout...");
                        session.LogOut();
                        startActivity(new Intent(context, LoginActivity.class));
                        ((Activity)context).finishAffinity();
                    } else {
                        AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                getJoinedContests();
                            }
                        });
                    }
                } catch (Exception e){
                    AppUtils.showLog(TAG,e.getMessage());
                    AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            getJoinedContests();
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
                        getJoinedContests();
                    }
                });
            }
        });
    }
}

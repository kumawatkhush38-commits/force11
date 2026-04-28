package com.sp.force11.Fragment;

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

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.yasenenko.flashbar.Flashbar;
import com.sp.force11.API.ApiClient;
import com.sp.force11.API.ApiInterface;
import com.sp.force11.Activity.CreateTeamActivity;
import com.sp.force11.Activity.LoginActivity;
import com.sp.force11.Adapter.MyTeamsAdapter;
import com.sp.force11.Pojo.SportsData;
import com.sp.force11.Pojo.TeamsGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.UserSessionManager;
import com.google.android.material.tabs.TabLayout;

import org.apache.http.HttpStatus;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;

public class MyTeamsFragment extends Fragment {

    Context context;
    String match_key,from;

    UserSessionManager session;
    ConnectionDetector cd;
    ProgressDialog progressDialog;
    RecyclerView teams;
    LinearLayout noTeamsLL;
    TextView btnCreateTeam;
    String TAG,Status;
    ArrayList<TeamsGetSet> teamList = new ArrayList<>();
    SwipeRefreshLayout swipeRefresh;

    TabLayout tabLayout;

    public MyTeamsFragment(String status) {
        // Required empty public constructor
        Status = status;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            match_key = getArguments().getString("match_key");
            from = getArguments().getString("from");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v = inflater.inflate(R.layout.fragment_my_teams, container, false);
        context = getActivity();

        TAG = ((Activity)context).getClass().getSimpleName();

        session = new UserSessionManager(context);
        cd = new ConnectionDetector(context);
        progressDialog = AppUtils.getProgressDialog(context);

        tabLayout = (TabLayout)((Activity)context).findViewById(R.id.tab_layout);
        teams = v.findViewById(R.id.teams);
        teams.setLayoutManager(new LinearLayoutManager(context));

        noTeamsLL = v.findViewById(R.id.noTeamsLL);

        btnCreateTeam = v.findViewById(R.id.btnCreateTeam);
        btnCreateTeam.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                context.startActivity(
                        new Intent(context, CreateTeamActivity.class)
                                .putExtra("teamNumber",teamList.size()+1)
                );
            }
        });

        swipeRefresh = v.findViewById(R.id.swipeRefresh);
        swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                swipeRefresh.setRefreshing(false);
                if(cd.isConnectingToInternet()) {
                    getMyTeams();
                } else {
                    AppUtils.showError_withAction(context, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                        @Override
                        public void onActionTapped(@NonNull Flashbar flashbar) {
                            getMyTeams();
                        }
                    });
                }
            }
        });

        if(from.equals("upcoming"))
            btnCreateTeam.setVisibility(View.VISIBLE);
        else
            btnCreateTeam.setVisibility(View.GONE);

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        if(cd.isConnectingToInternet()) {
            getMyTeams();
        } else {
            AppUtils.showError_withAction(context, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    getMyTeams();
                }
            });
        }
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
                        SportsData sportsData = response.body().getSport_category();
                        btnCreateTeam.setText("Create Team "+(teamList.size()+1));
                        if(teamList.size() > 0) {
                            if(Status == "upcoming"){
                                tabLayout.getTabAt(2).setText("My Teams (" + teamList.size() + ")");
                            } else if(Status == "live"){
                                tabLayout.getTabAt(1).setText("My Teams (" + teamList.size() + ")");
                            }
                            noTeamsLL.setVisibility(View.GONE);
                            teams.setAdapter(new MyTeamsAdapter(context,teamList,sportsData,"view",from));
                        } else {
                            if(Status == "upcoming"){
                                tabLayout.getTabAt(2).setText("My Teams");
                            } else if(Status == "live"){
                                tabLayout.getTabAt(1).setText("My Teams");
                            }
                            noTeamsLL.setVisibility(View.VISIBLE);
                        }

                    } else if (response.code() == HttpStatus.SC_UNAUTHORIZED || response.code() == HttpStatus.SC_FORBIDDEN) {
                        session.LogOut();
                        startActivity(new Intent(context, LoginActivity.class));
                        ((Activity) context).finishAffinity();
                        try {
                            JSONObject jObjError = new JSONObject(response.errorBody().toString());
                            AppUtils.showLog(TAG, jObjError.toString());
                            AppUtils.customToast(context, jObjError.getJSONObject("error").getString("message"));
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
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

}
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
import com.sp.force11.Adapter.OverFantasy.JoinedOverMatchesAdapter;
import com.sp.force11.Pojo.JoinedMatches;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.UserSessionManager;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;

public class JoinedMatchOverFragment extends Fragment {

    Context context;
    String type;
    RecyclerView matches;
    LinearLayout noContestLL;

    UserSessionManager session;
    ProgressDialog progressDialog;
    ConnectionDetector cd;
    String TAG = JoinedMatchOverFragment.class.getSimpleName();
    SwipeRefreshLayout swipeRefresh;

    public JoinedMatchOverFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            type = getArguments().getString("type");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v = inflater.inflate(R.layout.fragment_joined_match, container, false);
        context = getActivity();

        matches = v.findViewById(R.id.matches);
        matches.setLayoutManager(new LinearLayoutManager(context));

        noContestLL = v.findViewById(R.id.noContestLL);

        session = new UserSessionManager(context);
        cd = new ConnectionDetector(context);
        progressDialog = AppUtils.getProgressDialog(context);

        swipeRefresh = v.findViewById(R.id.swipeRefresh);
        swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                swipeRefresh.setRefreshing(false);
                if(cd.isConnectingToInternet()){
                    getMatches();
                } else
                    AppUtils.showError_withAction(context, "No Internet connection...", new Flashbar.OnActionTapListener() {
                        @Override
                        public void onActionTapped(@NonNull Flashbar flashbar) {
                            getMatches();
                        }
                    });
            }
        });

        if(cd.isConnectingToInternet()){
            getMatches();
        } else
            AppUtils.showError_withAction(context, "No Internet connection...", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    getMatches();
                }
            });

        return v;
    }

    void getMatches(){
        progressDialog.show();
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<JoinedMatches> call;
        if(type.equals("upcoming"))
            call = apiInterface.JoinedMatches_upcoming_overs(session.getUserAuth());
        else if(type.equals("live"))
            call = apiInterface.JoinedMatches_live_overs(session.getUserAuth());
        else
            call = apiInterface.JoinedMatches_completed_overs(session.getUserAuth());
        call.enqueue(new Callback<JoinedMatches>() {
            @Override
            public void onResponse(Call<JoinedMatches> call, retrofit2.Response<JoinedMatches> response) {
                progressDialog.dismiss();
                try{
                    if(response.code() == 200){
                        ArrayList<JoinedMatches> list = response.body().getData();

                        if(list.size() > 0)
                            matches.setAdapter(new JoinedOverMatchesAdapter(context, list, type));
                        else
                            noContestLL.setVisibility(View.VISIBLE);

                    } else if(response.code() == 401){
                        AppUtils.customToast(context,"Session timeout...");
                        session.LogOut();
                        startActivity(new Intent(context, LoginActivity.class));
                        ((Activity)context).finishAffinity();
                    } else {
                        AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                getMatches();
                            }
                        });
                    }
                } catch (Exception e){
                    AppUtils.showLog(TAG,e.getMessage());
                    AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            getMatches();
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<JoinedMatches> call, Throwable t) {
                progressDialog.dismiss();
                AppUtils.showLog(TAG,t.getMessage());
                AppUtils.showLog(TAG,t.toString());
                AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        getMatches();
                    }
                });
            }
        });
    }

}
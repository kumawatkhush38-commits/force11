package com.sp.force11.Fragment;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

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
import com.sp.force11.Adapter.MatchesAdapter;
import com.sp.force11.Pojo.MyUpcomingMatches;
import com.sp.force11.Pojo.UpcomingMatches;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;

public class HomeQuickFragment extends Fragment {

    Context context;
    ArrayList<MyUpcomingMatches> list;
    String type = "quick";
    RecyclerView matches;
    SwipeRefreshLayout swipeRefresh;

    ConnectionDetector cd;
    GlobalVariables gv;
    RequestQueue requestQueue;
    UserSessionManager session;
    Dialog progressDialog;
    String TAG = HomeQuickFragment.this.getClass().getSimpleName();


    public HomeQuickFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v = inflater.inflate(R.layout.fragment_home2, container, false);
        context = getActivity();

        cd = new ConnectionDetector(context);
        gv = (GlobalVariables) context.getApplicationContext();
        requestQueue = Volley.newRequestQueue(context);
        session = new UserSessionManager(context);
        progressDialog = new AppUtils().getProgressDialog(context);

        matches = v.findViewById(R.id.matches);
        matches.setLayoutManager(new LinearLayoutManager(context));

        swipeRefresh = v.findViewById(R.id.swipeRefresh);
        swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                swipeRefresh.setRefreshing(false);
                if (cd.isConnectingToInternet()) {
                    getMatches();
                } else
                    AppUtils.showError_withAction(context, "No Internet Connection!", new Flashbar.OnActionTapListener() {
                        @Override
                        public void onActionTapped(@NotNull Flashbar flashbar) {
                            getMatches();
                        }
                    });
            }
        });

        if (cd.isConnectingToInternet()) {
            getMatches();
        } else
            AppUtils.showError_withAction(context, "No Internet Connection!", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NotNull Flashbar flashbar) {
                    getMatches();
                }
            });

        return v;
    }

    void getMatches(){
        progressDialog.show();
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<UpcomingMatches> call = apiInterface.getMatches_quick(session.getUserAuth());
        call.enqueue(new Callback<UpcomingMatches>() {
            @Override
            public void onResponse(Call<UpcomingMatches> call, retrofit2.Response<UpcomingMatches> response) {
                progressDialog.dismiss();
                try{
                    if(response.code() == 200){
                        list = response.body().getData().getUpcomingMatches();

                        try {
                            matches.setAdapter(new MatchesAdapter(context, list, type));
                        } catch (Exception e){
                            AppUtils.showLog("Exception",e.getMessage());
                        }

                    } else if(response.code() == 401){
                        AppUtils.customToast(context,"Session timeout...");
                        session.LogOut();
                        context.startActivity(new Intent(context, LoginActivity.class));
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
            public void onFailure(Call<UpcomingMatches> call, Throwable t) {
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
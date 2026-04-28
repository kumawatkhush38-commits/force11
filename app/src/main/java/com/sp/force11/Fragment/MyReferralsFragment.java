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
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sp.force11.API.ApiClient;
import com.sp.force11.API.ApiInterface;
import com.sp.force11.Activity.LoginActivity;
import com.sp.force11.Adapter.ReferralsAdapter;
import com.sp.force11.Pojo.ReferralsGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.UserSessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyReferralsFragment extends Fragment {

    Context context;
    Dialog dialog;
    UserSessionManager sessionManager;
    String TAG = MyReferralsFragment.class.getSimpleName();
    RecyclerView ReferralsRV ;
    TextView totalReferalEarned;

    public MyReferralsFragment() {
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {

        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v = inflater.inflate(R.layout.fragment_my_referrals, container, false);
        context = getActivity();

        dialog = new AppUtils().getProgressDialog(context);
        sessionManager = new UserSessionManager(context);
        ReferralsRV = v.findViewById(R.id.ReferralsRV);
        totalReferalEarned = v.findViewById(R.id.totalReferalEarned);

        GetReferrals();
        return v;
    }

    public void GetReferrals() {
        dialog.show();
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<ReferralsGetSet> call = apiInterface.getReferrals(sessionManager.getUserAuth());
        call.enqueue(new Callback<ReferralsGetSet>() {
            @Override
            public void onResponse(Call<ReferralsGetSet> call, Response<ReferralsGetSet> response) {
                try {
                    if (response.code() == 200) {
                        dialog.dismiss();
                        AppUtils.showLog(TAG, response.body().getMessage());
                        ReferralsRV.setLayoutManager(new LinearLayoutManager(context));
                        ReferralsRV.setAdapter(new ReferralsAdapter(context , response.body().getData()));
                        AppUtils.showLog("Ajay", response.body().getMessage());
//                        totalReferalEarned.setText("₹"+response.body().getTotalAmount());

                    } else if (response.code() == 401) {
                        dialog.dismiss();
                        AppUtils.customToast(context, "Session timeout...");
                        sessionManager.LogOut();
                        startActivity(new Intent(context, LoginActivity.class));
                        ((Activity) context).finishAffinity();
                    } else {
                        dialog.dismiss();
                        AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                GetReferrals();
                            }
                        });
                    }
                } catch (Exception e) {
                    dialog.dismiss();
                    AppUtils.showLog(TAG, e.getMessage());
                    AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            GetReferrals();
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<ReferralsGetSet> call, Throwable t) {
                dialog.dismiss();
                AppUtils.showLog(TAG,t.getMessage());
                AppUtils.showLog(TAG,t.toString());
                AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        GetReferrals();
                    }
                });
            }
        });

    }

}
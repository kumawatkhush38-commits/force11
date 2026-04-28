package com.sp.force11.Activity;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sp.force11.API.ApiClient;
import com.sp.force11.API.ApiInterface;
import com.sp.force11.Adapter.TransactionDateAdapter;
import com.sp.force11.Pojo.TransactionGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.UserSessionManager;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TransactionHistoryActivity extends AppCompatActivity {
    ImageView CloseIV;
    TextView TitleTV, WinningTV, DepositTV, BounsTV;
    UserSessionManager sessionManager;
    Dialog progressDialog;
    RecyclerView transactionRV;
    String TAG = TransactionHistoryActivity.this.getClass().getSimpleName();
    TextView allTV,depositTV,winningTV,rewardTV,leagueTV;

    ArrayList<TransactionGetSet> list;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_history);

        CloseIV = findViewById(R.id.CloseIV);
        TitleTV = findViewById(R.id.title);
        transactionRV = findViewById(R.id.transactionRV);
        WinningTV = findViewById(R.id.WinningTV);
        DepositTV = findViewById(R.id.DepositTV);
        BounsTV = findViewById(R.id.BounsTV);

        findViewById(R.id.back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        transactionRV.setLayoutManager(new LinearLayoutManager(getApplicationContext()));

        sessionManager = new UserSessionManager(this);
        progressDialog = new AppUtils().getProgressDialog(this);

        TitleTV.setText("Transaction History");
        WinningTV.setText("₹ " + sessionManager.getWinningBalance());
        DepositTV.setText("₹ " + sessionManager.getDepositBalance());
        BounsTV.setText("₹ " + sessionManager.getBonusBalance());

        allTV = findViewById(R.id.allTV);
        depositTV = findViewById(R.id.depositTV);
        winningTV = findViewById(R.id.winningTV);
        rewardTV = findViewById(R.id.rewardTV);
        leagueTV = findViewById(R.id.leagueTV);

        allTV.setTextColor(getColor(R.color.white));
        depositTV.setTextColor(getColor(R.color.black));
        winningTV.setTextColor(getColor(R.color.black));
        rewardTV.setTextColor(getColor(R.color.black));
        leagueTV.setTextColor(getColor(R.color.black));


        allTV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ResetAll();
                allTV.setBackground(getDrawable(R.drawable.gradient_button));
                allTV.setTextColor(getColor(R.color.white));
                getAllTransactions("all");
            }
        });

        depositTV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ResetAll();
                depositTV.setBackground(getDrawable(R.drawable.gradient_button));
                depositTV.setTextColor(getColor(R.color.white));
                getAllTransactions("deposit");
            }
        });

        winningTV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ResetAll();
                winningTV.setBackground(getDrawable(R.drawable.gradient_button));
                winningTV.setTextColor(getColor(R.color.white));
                getAllTransactions("winning");
            }
        });

        rewardTV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ResetAll();
                rewardTV.setBackground(getDrawable(R.drawable.gradient_button));
                rewardTV.setTextColor(getColor(R.color.white));
                getAllTransactions("reward");
            }
        });

        leagueTV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ResetAll();
                leagueTV.setBackground(getDrawable(R.drawable.gradient_button));
                leagueTV.setTextColor(getColor(R.color.white));
                getAllTransactions("league");
            }
        });

        ResetAll();
        allTV.setTextColor(getColor(R.color.white));
        allTV.setBackground(getDrawable(R.drawable.gradient_button));
        getAllTransactions("all");
    }

    /**
     *
     * Function of reset all the selections.
     *
     * */
    void ResetAll(){
        allTV.setBackground(getDrawable(R.drawable.edit_bg));
        depositTV.setBackground(getDrawable(R.drawable.edit_bg));
        winningTV.setBackground(getDrawable(R.drawable.edit_bg));
        rewardTV.setBackground(getDrawable(R.drawable.edit_bg));
        leagueTV.setBackground(getDrawable(R.drawable.edit_bg));

        allTV.setTextColor(getColor(R.color.black));
        depositTV.setTextColor(getColor(R.color.black));
        winningTV.setTextColor(getColor(R.color.black));
        rewardTV.setTextColor(getColor(R.color.black));
        leagueTV.setTextColor(getColor(R.color.black));
    }

    /**
     *
     * Function to get all the transactions of the users on the date basis.
     * @param type - type of transaction to be shown
     *             1. All
     *             2. Deposit
     *             3. Winning
     *             4. Reward
     *             5. Challenges
     *
     * */
    public void getAllTransactions(String type) {
        progressDialog.show();
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<TransactionGetSet> call = apiInterface.getTransaction(sessionManager.getUserAuth(),type);

        call.enqueue(new Callback<TransactionGetSet>() {
            @Override
            public void onResponse(Call<TransactionGetSet> call, Response<TransactionGetSet> response) {
                try {
                    if (response.code() == 200) {
                        progressDialog.dismiss();
                        AppUtils.showLog(TAG, response.message());

                        list = response.body().getData();
                        transactionRV.setAdapter(new TransactionDateAdapter(TransactionHistoryActivity.this, list));
                    } else if (response.code() == 401) {
                        progressDialog.dismiss();
                        AppUtils.customToast(TransactionHistoryActivity.this, "Session timeout...");
                        sessionManager.LogOut();
                        startActivity(new Intent(TransactionHistoryActivity.this, LoginActivity.class));
                        finishAffinity();
                    } else {
                        progressDialog.dismiss();
                        AppUtils.showRetryOption(TransactionHistoryActivity.this, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                getAllTransactions(type);
                            }
                        });
                    }
                } catch (Exception e) {
                    progressDialog.dismiss();
                    AppUtils.showLog(TAG, e.getMessage());
                    AppUtils.showRetryOption(TransactionHistoryActivity.this, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            getAllTransactions(type);
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<TransactionGetSet> call, Throwable t) {
                progressDialog.dismiss();
                AppUtils.showLog(TAG, t.getMessage());
                AppUtils.showLog(TAG, t.toString());
                AppUtils.showRetryOption(TransactionHistoryActivity.this, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        getAllTransactions(type);
                    }
                });
            }
        });

    }
}
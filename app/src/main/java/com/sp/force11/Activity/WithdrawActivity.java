package com.sp.force11.Activity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;

import com.yasenenko.flashbar.Flashbar;
import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.Constant;
import com.sp.force11.Utils.UserSessionManager;

import org.apache.http.HttpStatus;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class WithdrawActivity extends AppCompatActivity {

    TextView totalBalanceTV;
    UserSessionManager session;
    ConnectionDetector cd;
    RequestQueue requestQueue;
    ProgressDialog progressDialog;
    String TAG = WithdrawActivity.class.getSimpleName();

    EditText amount;
    LinearLayout phonePeLL, gPayLL, bankTransaferLL;
    TextView phonePeNumber, gPayNumber, accountNumber;
    RadioButton phonePeRb, gPayRB;

    String type = "";
    boolean bankDetailsAvailable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_withdraw);

        TextView titleTV = findViewById(R.id.title);
        titleTV.setText("Withdraw");

        findViewById(R.id.back).setOnClickListener(v -> onBackPressed());

        session = new UserSessionManager(this);
        cd = new ConnectionDetector(this);
        progressDialog = AppUtils.getProgressDialog(this);
        requestQueue = Volley.newRequestQueue(this);

        totalBalanceTV = findViewById(R.id.totalBalanceTV);
        totalBalanceTV.setText("₹ " + session.getWinningBalance());

        amount = findViewById(R.id.amount);

        phonePeLL = findViewById(R.id.phonePeLL);
        phonePeNumber = findViewById(R.id.phonePeNumber);
        phonePeRb = findViewById(R.id.phonePeRB);

        gPayLL = findViewById(R.id.gPayLL);
        gPayNumber = findViewById(R.id.gPayNumber);
        gPayRB = findViewById(R.id.gPayRB);

        bankTransaferLL = findViewById(R.id.bankTransaferLL);
        accountNumber = findViewById(R.id.accountNumber);

        phonePeNumber.setText(session.getMobileNumber());
        gPayNumber.setText(session.getMobileNumber());

        setupPaymentOptionListeners();

        if (cd.isConnectingToInternet())
            getBankDetails();
        else
            AppUtils.showError_withAction(WithdrawActivity.this, "No Internet Available!!", flashbar -> getBankDetails());
    }

    private void setupPaymentOptionListeners() {
        phonePeLL.setOnClickListener(v -> {
            resetSelection();
            phonePeRb.setChecked(true);
            type = "phonePe";
            WithdrawPayment(type);
        });

        gPayLL.setOnClickListener(v -> {
            resetSelection();
            gPayRB.setChecked(true);
            type = "gPay";
            WithdrawPayment(type);
        });

        bankTransaferLL.setOnClickListener(v -> {
            resetSelection();
            type = "bank";
            if (bankDetailsAvailable) {
                WithdrawPayment(type);
            } else {
                startActivity(new Intent(WithdrawActivity.this, KYCActivity.class));
            }
        });
    }

    void resetSelection() {
        phonePeRb.setChecked(false);
        gPayRB.setChecked(false);
    }

    boolean isValid() {
        boolean valid = true;

        if (amount.getText().toString().trim().isEmpty()) {
            AppUtils.customToast(WithdrawActivity.this, "Please enter amount first");
            valid = false;
        } else {
            int amt = Integer.parseInt(amount.getText().toString());
            if (amt > 50 && !session.getAccountVerified()) {
                valid = false;
                AppUtils.customToast(WithdrawActivity.this, "Please verify your account first");
            } else if (amt == 0) {
                valid = false;
                AppUtils.customToast(WithdrawActivity.this, "Please enter a valid amount to withdraw");
            } else if (amt > Double.parseDouble(session.getWinningBalance())) {
                valid = false;
                AppUtils.customToast(WithdrawActivity.this, "Insufficient balance to withdraw");
            }
        }

        return valid;
    }

    void WithdrawPayment(String type) {
        if (cd.isConnectingToInternet()) {
            if (isValid()) {
                // API work
                String url = Constant.base_url + Constant.withdraw;
                AppUtils.showLog(TAG, url);
                progressDialog.show();
                StringRequest request = new StringRequest(Request.Method.POST, url,
                        response -> {
                            progressDialog.dismiss();
                            AppUtils.showLog(TAG, response);
                            try {
                                JSONObject jsonObject = new JSONObject(response);
                                if (jsonObject.getBoolean("status")) {
                                    double amt = Double.parseDouble(amount.getText().toString());
                                    double availAmount = Double.parseDouble(session.getWinningBalance());
                                    availAmount -= amt;
                                    session.setWinningBalance(String.valueOf(availAmount));
                                    totalBalanceTV.setText("₹ " + session.getWinningBalance());

                                    AppUtils.customToast(WithdrawActivity.this, jsonObject.getString("message"));
                                    finish();
                                } else {
                                    AppUtils.showError(WithdrawActivity.this, jsonObject.getString("message"));
                                }
                            } catch (JSONException e) {
                                AppUtils.showRetryOption(WithdrawActivity.this, (dialog, which) -> WithdrawPayment(type));
                            }
                        }, error -> {
                    progressDialog.dismiss();
                    handleError(error);
                }) {
                    @Override
                    public Map<String, String> getHeaders() throws AuthFailureError {
                        HashMap<String, String> header = new HashMap<>();
                        header.put("Authorization", session.getUserAuth());
                        return header;
                    }

                    @Nullable
                    @Override
                    protected Map<String, String> getParams() throws AuthFailureError {
                        HashMap<String, String> params = new HashMap<>();
                        params.put("amount", amount.getText().toString());
                        params.put("type", type);
                        params.put("withdrawfrom", "winning");
                        return params;
                    }
                };

                request.setShouldCache(false);
                request.setRetryPolicy(new DefaultRetryPolicy(0, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
                requestQueue.add(request);
            } else {
                resetSelection();
            }
        } else {
            AppUtils.showError_withAction(WithdrawActivity.this, "No Internet Available!!", flashbar -> WithdrawPayment(type));
        }
    }

    private void handleError(VolleyError error) {
        if (error.networkResponse != null && error.networkResponse.statusCode == HttpStatus.SC_UNAUTHORIZED) {
            session.LogOut();
            AppUtils.customToast(WithdrawActivity.this, "Session Timeout");
            startActivity(new Intent(WithdrawActivity.this, LoginActivity.class));
            finishAffinity();
        } else {
            AppUtils.showRetryOption(WithdrawActivity.this, (dialog, which) -> WithdrawPayment(type));
        }
    }

    void getBankDetails() {
        progressDialog.show();
        String url = Constant.base_url + Constant.GetBankDetails;
        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    progressDialog.dismiss();
                    try {
                        JSONObject object = new JSONObject(response);
                        if (object.getBoolean("status")) {
                            JSONObject data = object.getJSONObject("data");
                            accountNumber.setText(data.getString("accno"));
                            bankDetailsAvailable = session.getBankVerified() == 1 && session.getPANVerified() == 1;
                        } else {
                            accountNumber.setText("Account added once cannot be changed later");
                            bankDetailsAvailable = false;
                        }
                    } catch (JSONException e) {
                        AppUtils.showRetryOption(WithdrawActivity.this, (dialog, which) -> getBankDetails());
                    }
                }, error -> {
            progressDialog.dismiss();
            handleError(error);
        }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> header = new HashMap<>();
                header.put("Authorization", session.getUserAuth());
                return header;
            }
        };

        request.setShouldCache(false);
        request.setRetryPolicy(new DefaultRetryPolicy(0, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(request);
    }
}

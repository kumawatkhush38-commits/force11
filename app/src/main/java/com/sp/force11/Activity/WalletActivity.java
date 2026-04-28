package com.sp.force11.Activity;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.razorpay.Checkout;
import com.razorpay.PaymentData;
import com.razorpay.PaymentResultWithDataListener;
import com.sp.force11.API.ApiClient;
import com.sp.force11.API.ApiInterface;
import com.sp.force11.Adapter.RvCouponsAdapter;
import com.sp.force11.Pojo.DataItem1;
import com.sp.force11.Pojo.GetOffers;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.Constant;
import com.sp.force11.Utils.UserSessionManager;
import com.yasenenko.flashbar.Flashbar;

import org.apache.http.HttpStatus;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;

public class WalletActivity extends AppCompatActivity implements PaymentResultWithDataListener { // Implement PaymentResultListener

    private static final int RAZORPAY_REQUEST_CODE = 12345; // Define a request code for Razorpay

    TextView title, totalBalanceTV, withdrawTV;
    TextView WithdrawBtn;
    LinearLayout TransactionLL;
    TextView TitleTV, WinningTV, DepositTV, BounsTV, tvAddToCurrentBalance, tvDepositAmt, tvGST, tvTotalAmt, tvCurrentAmt, tvDiscountPoint;
    EditText amount;
    TextView add10, add20, add50, add100;
    TextView btnAddCash;
    String orderID;

    ConstraintLayout depositLL, gstLL, totalLL, currentBalanceLL, addToBalanceLay;

    ImageView ic_down, ic_up;
    RequestQueue referenceQueue;
    UserSessionManager session;
    ProgressDialog progressDialog;
    ConnectionDetector cd;
    private RvCouponsAdapter adapter;

    RecyclerView rvCoupons;

    View view1, view2, view3;
    String TAG = WalletActivity.this.getClass().getSimpleName();
    private WebView webView;
    UserSessionManager sessionManager;
    public String appliedCouponId; // Variable to store the applied coupon ID


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_wallet);

        webView = findViewById(R.id.webview); // Replace with your Webview ID
        title = findViewById(R.id.title);
        WithdrawBtn = findViewById(R.id.WithdrawBtn);
        TransactionLL = findViewById(R.id.TransactionLL);
        totalBalanceTV = findViewById(R.id.totalBalanceTV);

        withdrawTV = findViewById(R.id.withdrawTV);
        WinningTV = findViewById(R.id.WinningTV);
        DepositTV = findViewById(R.id.DepositTV);
        BounsTV = findViewById(R.id.BounsTV);

        tvAddToCurrentBalance = findViewById(R.id.tvAddToCurrentBalance);
        tvDepositAmt = findViewById(R.id.tvDepositAmt);
        tvGST = findViewById(R.id.tvGst);
        tvTotalAmt = findViewById(R.id.tvTotal);
        tvCurrentAmt = findViewById(R.id.tvCurrentBalance);
        tvDiscountPoint = findViewById(R.id.tvDiscount);
        depositLL = findViewById(R.id.deposit_lay);
        gstLL = findViewById(R.id.gst_lay);
        totalLL = findViewById(R.id.total_lay);
        currentBalanceLL = findViewById(R.id.currentBalance_lay);
        addToBalanceLay = findViewById(R.id.addToBalance_lay);
        ic_down = findViewById(R.id.ic_down);
        ic_up = findViewById(R.id.ic_up);
        view1 = findViewById(R.id.view1);
        view2 = findViewById(R.id.view2);
        view3 = findViewById(R.id.view3);
        rvCoupons = findViewById(R.id.rv_offers);


        session = new UserSessionManager(this);
        referenceQueue = Volley.newRequestQueue(this);
        progressDialog = new AppUtils().getProgressDialog(this);
        cd = new ConnectionDetector(this);

        sessionManager = new UserSessionManager(this);
        WinningTV.setText("₹ " + sessionManager.getWinningBalance());
        DepositTV.setText("₹ " + sessionManager.getDepositBalance());
        BounsTV.setText("₹ " + sessionManager.getBonusBalance());

        ic_down.setOnClickListener(v -> {
            ic_down.setVisibility(View.GONE);
            ic_up.setVisibility(View.VISIBLE);
            depositLL.setVisibility(View.VISIBLE);
            gstLL.setVisibility(View.VISIBLE);
            totalLL.setVisibility(View.VISIBLE);
            currentBalanceLL.setVisibility(View.VISIBLE);
            view1.setVisibility(View.VISIBLE);
            view2.setVisibility(View.VISIBLE);
            view3.setVisibility(View.VISIBLE);
        });

        ic_up.setOnClickListener(v -> {
            ic_down.setVisibility(View.VISIBLE);
            ic_up.setVisibility(View.GONE);
            depositLL.setVisibility(View.GONE);
            gstLL.setVisibility(View.GONE);
            totalLL.setVisibility(View.GONE);
            currentBalanceLL.setVisibility(View.GONE);
            view1.setVisibility(View.GONE);
            view2.setVisibility(View.GONE);
            view3.setVisibility(View.GONE);
        });





        findViewById(R.id.back).setOnClickListener(v -> finish());

        title.setText("Wallet");

        WithdrawBtn.setOnClickListener(view -> startActivity(new Intent(WalletActivity.this, WithdrawActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)));


        TransactionLL.setOnClickListener(view -> startActivity(
                new Intent(WalletActivity.this, TransactionHistoryActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)));

        amount = findViewById(R.id.amount);
        btnAddCash = findViewById(R.id.btnAddCash);
        add10 = findViewById(R.id.add10);
        add20 = findViewById(R.id.add20);
        add50 = findViewById(R.id.add50);
        add100 = findViewById(R.id.add100);


        amount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!s.toString().isEmpty()) {
                    try {
                        // Parse the entered amount
                        double enteredAmount = Double.parseDouble(s.toString());


                        // Calculate Base Amount (Entered Amount includes GST)
                        double baseAmount = enteredAmount / (1 + (28.0 / 100));

                        // Calculate GST
                        double gst = enteredAmount - baseAmount;

                        // Display the Base Amount and GST
                        tvDepositAmt.setText(String.format("₹%.2f", baseAmount));
                        tvAddToCurrentBalance.setText(String.format("₹%.2f", enteredAmount));
                        tvTotalAmt.setText(String.format("₹%.2f", enteredAmount));
                        tvCurrentAmt.setText(String.format("₹%.2f", enteredAmount));
                        tvDiscountPoint.setText(String.format("₹%.2f", gst));
                        tvGST.setText(String.format("₹%.2f", gst));
                    } catch (NumberFormatException e) {
                        // Handle invalid input
                        tvDepositAmt.setText("₹0.00");
                        tvDiscountPoint.setText("₹0.00");
                        tvGST.setText("₹0.00");
                    }
                } else {
                    // Clear the results when input is empty
                    tvDepositAmt.setText("₹0.00");
                    tvDiscountPoint.setText("₹0.00");
                    tvGST.setText("₹0.00");
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Not needed
            }
        });


        // Amount increment logic
        setupAmountIncrements();

        // Button click to add cash
        btnAddCash.setOnClickListener(v -> {
            if (amount.getText().toString().trim().equals("")) {
                AppUtils.showError(WalletActivity.this, "Please enter amount first");
            } else {
                getOrderId(amount.getText().toString(), "razorpay");
            }
        });

        fetchOffers();
        List<DataItem1> couponList = new ArrayList<>();
        rvCoupons.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        adapter = new RvCouponsAdapter(couponList);
        rvCoupons.setAdapter(adapter);
        LinearSnapHelper snapHelper = new LinearSnapHelper();
        snapHelper.attachToRecyclerView(rvCoupons);

        rvCoupons.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    int position = ((LinearLayoutManager) recyclerView.getLayoutManager()).findFirstVisibleItemPosition();
                    Log.d("SnapHelper", "Snapped to position: " + position);
                }
            }
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        myBalance();

        fetchOffers();

    }

    // Setup amount increment buttons
    private void setupAmountIncrements() {
        add10.setOnClickListener(v -> incrementAmount(10));
        add20.setOnClickListener(v -> incrementAmount(20));
        add50.setOnClickListener(v -> incrementAmount(50));
        add100.setOnClickListener(v -> incrementAmount(100));
    }

    // Helper method to increment the amount field
    private void incrementAmount(int incrementValue) {
        if (amount.getText().toString().trim().equals("")) {
            amount.setText(String.valueOf(incrementValue));
        } else {
            int amt = Integer.parseInt(amount.getText().toString());
            amount.setText(String.valueOf(amt + incrementValue));
        }
    }



    /**
     * Api to generate the order id for the transaction of payment gateway.
     *
     * @param amt       - Amount to be added in wallet
     * @param paymentby - Payment gateway
     */
    void getOrderId(String amt, String paymentby) {
        if (cd.isConnectingToInternet()) {
            progressDialog.show();
            String url = Constant.base_url + Constant.requestAddCash;
            AppUtils.showLog(TAG, "Request URL: " + url);

            StringRequest request = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    progressDialog.dismiss();
                    try {
                        AppUtils.showLog(TAG, "Response: " + response);
                        JSONObject jsonObject = new JSONObject(response);
                        JSONObject data = jsonObject.getJSONObject("data");
                        orderID = data.getString("Order_id");

                        // Convert amount to paise for Razorpay
                        String amountInPaise = String.valueOf((int) (Double.parseDouble(amt) * 100));

                        // Call Razorpay payment with order ID and converted amount
                        startPayment(amountInPaise, orderID);

                    } catch (JSONException e) {
                        AppUtils.showLog(TAG, "JSON Parsing Error: " + e.getMessage());
                        AppUtils.showRetryOption(WalletActivity.this, (dialog, which) -> getOrderId(amt, paymentby));
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    progressDialog.dismiss();
                    AppUtils.showLog(TAG, "Volley Error: " + error.getMessage());

                    if (error.networkResponse != null && error.networkResponse.statusCode == HttpStatus.SC_UNAUTHORIZED) {
                        session.LogOut();
                        AppUtils.customToast(WalletActivity.this, "Session Timeout!!");
                        startActivity(new Intent(WalletActivity.this, LoginActivity.class));
                        finishAffinity();
                    } else {
                        AppUtils.showRetryOption(WalletActivity.this, (dialog, which) -> getOrderId(amt, paymentby));
                    }
                }
            }) {
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> map = new HashMap<>();
                    map.put("Authorization", session.getUserAuth());  // Ensure "Bearer " if required
                    AppUtils.showLog("Headers", "Authorization Header: " + map);
                    return map;
                }

                @Nullable
                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    HashMap<String, String> params = new HashMap<>();
                    params.put("amount", amt);
                    params.put("paymentby", paymentby);
                    params.put("offerid", appliedCouponId);
                    return params;
                }
            };

            request.setShouldCache(false);
            request.setRetryPolicy(new DefaultRetryPolicy(
                    0,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_TIMEOUT_MS));
            referenceQueue.add(request);
        } else {
            AppUtils.showError_withAction(WalletActivity.this, "No Internet", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    getOrderId(amt, paymentby);
                }
            });
        }
    }


    @SuppressLint("SetJavaScriptEnabled")
    public void startPayment(String amount, String razorpayOrderId) {



      /*  webView.getSettings().setJavaScriptEnabled(true);
        webView.setWebViewClient(new WebViewClient());

        // Add the CheckoutBridge interface
        webView.addJavascriptInterface(new CheckoutBridge(this), "CheckoutBridge");
*/
        Checkout.preload(this);
        /**
         * Instantiate Checkout
         */
        Checkout checkout = new Checkout();
        checkout.setKeyID("rzp_live_ivYxf3Jfi4r6On");
        /**
         * Set your logo here
         */
        checkout.setImage(R.drawable.logo);


        /**
         * Pass your payment options to the Razorpay Checkout as a JSONObject
         */
        try {
            JSONObject options = new JSONObject();

            options.put("name", "Force11");
            options.put("description", "Wallet Balance");
            options.put("image", "http://example.com/image/rzp.jpg");
            options.put("order_id", razorpayOrderId);//from response of step 3.
            options.put("theme.color", "#3399cc");
            options.put("currency", "INR");
            double amountInRupees = Double.parseDouble(amount);

// Convert to paise by multiplying by 100
            int amountInPaise = (int) (amountInRupees * 100);

// Pass the amount in paise to Razorpay options
            options.put("amount", amountInPaise); //
            options.put("prefill.email", session.getEmailAddress());
            options.put("prefill.contact", session.getMobileNumber());
            JSONObject retryObj = new JSONObject();
            retryObj.put("enabled", true);
            retryObj.put("max_count", 4);
            options.put("retry", retryObj);

            checkout.open(this, options);

        } catch (Exception e) {
            Log.e("Razorpay Error", "Error in starting Razorpay Checkout", e);
        }
    }


    @Override
    public void onPaymentSuccess(String razorpayPaymentID, PaymentData paymentData) {
        // Handle the success of the payment here
        Log.d("Payment Success", "Payment successful: " + razorpayPaymentID);

        // Show success message and update balance
        amount.setText("");
        AppUtils.showSuccess(WalletActivity.this, "Payment successful. Transaction ID: " + razorpayPaymentID);
        myBalance(); // Fetch updated balance or do any other necessary actions
    }


    @Override
    public void onPaymentError(int code, String response, PaymentData paymentData) {
        // Handle the failure of the payment here
        Log.d("Payment Error", "Payment failed: " + response);

        // Show error message
        AppUtils.showError(WalletActivity.this, "Payment failed. Error code: " + code);
    }


    /**
     * API to get the user balances
     */
    public void myBalance() {
        if (cd.isConnectingToInternet()) {
            if (!WalletActivity.this.isFinishing()) {
                progressDialog.show();
            }
            String url = Constant.base_url + Constant.getBalanceWallet;
            AppUtils.showLog(TAG, "" + url);
            StringRequest request = new StringRequest(Request.Method.GET, url, response -> {
                if (!WalletActivity.this.isFinishing()) {
                    progressDialog.dismiss();
                }
                try {
                    JSONObject json = new JSONObject(response);
                    JSONObject jsonObject = json.getJSONObject("data");
                    String totalamount = jsonObject.getString("totalamount");

                    totalBalanceTV.setText("₹ " + totalamount);
                    session.setTotalBalance(totalamount);

                    session.setBonusBalance(jsonObject.getString("bonus"));
                    session.setWinningBalance(jsonObject.getString("winning"));
                    session.setDepositBalance(jsonObject.getString("balance"));
                    withdrawTV.setText("₹ " + jsonObject.getString("winning"));
                } catch (JSONException e) {
                    AppUtils.showLog(TAG, e.getMessage());
                    AppUtils.showRetryOption(WalletActivity.this, (dialog, which) -> myBalance());
                }
            }, error -> {
                if (!WalletActivity.this.isFinishing()) {
                    progressDialog.dismiss();
                }
                AppUtils.showLog(TAG, error.getMessage());

                if (error.networkResponse != null && error.networkResponse.statusCode == HttpStatus.SC_UNAUTHORIZED) {
                    session.LogOut();
                    AppUtils.customToast(WalletActivity.this, "Session Timeout!!");
                    startActivity(new Intent(WalletActivity.this, LoginActivity.class));
                    finishAffinity();
                } else {
                    AppUtils.showRetryOption(WalletActivity.this, (dialog, which) -> myBalance());
                }
            }) {
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> map = new HashMap<>();
                    map.put("Authorization", session.getUserAuth());
                    AppUtils.showLog(TAG, "Header : " + map);
                    return map;
                }
            };
            request.setShouldCache(false);
            referenceQueue.add(request);
        } else {
            AppUtils.showError_withAction(WalletActivity.this, "No Internet", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    myBalance();
                }
            });
        }
    }


    private void fetchOffers() {
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        String authToken = session.getUserAuth();

        apiInterface.getOffers(authToken).enqueue(new Callback<GetOffers>() {
            @Override
            public void onResponse(Call<GetOffers> call, retrofit2.Response<GetOffers> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<DataItem1> offers = response.body().getData();
                    setAdapter(offers);
                } else {
                    Toast.makeText(WalletActivity.this, "Failed to load offers", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<GetOffers> call, Throwable t) {
                Log.e("CouponActivity", "Error: " + t.getMessage());
                Toast.makeText(WalletActivity.this, "Error fetching offers", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setAdapter(List<DataItem1> offers) {
        rvCoupons.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        adapter = new RvCouponsAdapter(offers);

        // Set the listener to receive the applied coupon ID
        adapter.setOnAppliedCouponChangeListener(new RvCouponsAdapter.OnAppliedCouponChangeListener() {
            @Override
            public void onCouponApplied(String appliedCouponId) {
                Log.d("appliedId", "onCouponApplied: "+ appliedCouponId);
                // Store the applied coupon ID in the public variable
                WalletActivity.this.appliedCouponId = appliedCouponId;

                Log.d("appliedId", "onCouponApplied: "+ appliedCouponId);
                // Handle the applied coupon ID (e.g., show a toast)
                Toast.makeText(WalletActivity.this, "Coupon Applied with ID: " + appliedCouponId, Toast.LENGTH_SHORT).show();
            }
        });

        rvCoupons.setAdapter(adapter);
    }


}
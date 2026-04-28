package com.sp.force11.Fragment;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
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
import com.sp.force11.Activity.FragmentManagerActivity;
import com.sp.force11.Activity.LoginActivity;
import com.sp.force11.Activity.TransactionHistoryActivity;
import com.sp.force11.Activity.WithdrawActivity;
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

public class WalletFragment extends Fragment implements PaymentResultWithDataListener {

    private static final int RAZORPAY_REQUEST_CODE = 12345;

    private TextView title, totalBalanceTV, withdrawTV;
    private TextView WithdrawBtn;
    private LinearLayout TransactionLL;
    private TextView WinningTV, DepositTV, BounsTV, tvAddToCurrentBalance, tvDepositAmt, tvGST, tvTotalAmt, tvCurrentAmt, tvDiscountPoint;
    private EditText amount;
    private TextView add10, add20, add50, add100;
    private TextView btnAddCash;
    private String orderID;

    private ConstraintLayout depositLL, gstLL, totalLL, currentBalanceLL, addToBalanceLay;

    private ImageView ic_down, ic_up;
    private RequestQueue referenceQueue;
    private UserSessionManager session;
    private ProgressDialog progressDialog;
    private ConnectionDetector cd;
    private RvCouponsAdapter adapter;

    private RecyclerView rvCoupons;

    private String TAG = WalletFragment.class.getSimpleName();
    private String offerId ;
    private WebView webView;
    private UserSessionManager sessionManager;
    String appliedCouponId ;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_wallet, container, false);

        // Initialize views
        webView = view.findViewById(R.id.webview);
        title = view.findViewById(R.id.title);
        WithdrawBtn = view.findViewById(R.id.WithdrawBtn);
        TransactionLL = view.findViewById(R.id.TransactionLL);
        totalBalanceTV = view.findViewById(R.id.totalBalanceTV);
        withdrawTV = view.findViewById(R.id.withdrawTV);
        WinningTV = view.findViewById(R.id.WinningTV);
        DepositTV = view.findViewById(R.id.DepositTV);
        BounsTV = view.findViewById(R.id.BounsTV);
        tvAddToCurrentBalance = view.findViewById(R.id.tvAddToCurrentBalance);
        tvDepositAmt = view.findViewById(R.id.tvDepositAmt);
        tvGST = view.findViewById(R.id.tvGst);
        tvTotalAmt = view.findViewById(R.id.tvTotal);
        tvCurrentAmt = view.findViewById(R.id.tvCurrentBalance);
        tvDiscountPoint = view.findViewById(R.id.tvDiscount);
        depositLL = view.findViewById(R.id.deposit_lay);
        gstLL = view.findViewById(R.id.gst_lay);
        totalLL = view.findViewById(R.id.total_lay);
        currentBalanceLL = view.findViewById(R.id.currentBalance_lay);
        addToBalanceLay = view.findViewById(R.id .addToBalance_lay);
        ic_down = view.findViewById(R.id.ic_down);
        ic_up = view.findViewById(R.id.ic_up);
        rvCoupons = view.findViewById(R.id.rv_offers);



        session = new UserSessionManager(getContext());
        referenceQueue = Volley.newRequestQueue(getContext());
        progressDialog = new AppUtils().getProgressDialog(getContext());
        cd = new ConnectionDetector(getContext());

        sessionManager = new UserSessionManager(getContext());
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
        });

        ic_up.setOnClickListener(v -> {
            ic_down.setVisibility(View.VISIBLE);
            ic_up.setVisibility(View.GONE);
            depositLL.setVisibility(View.GONE);
            gstLL.setVisibility(View.GONE);
            totalLL.setVisibility(View.GONE);
            currentBalanceLL.setVisibility(View.GONE);
        });

        view.findViewById(R.id.back).setOnClickListener(v->{
            Intent intent = new Intent(v.getContext(), FragmentManagerActivity.class);
            v.getContext().startActivity(intent);

        });

        title.setText("Wallet");

        WithdrawBtn.setOnClickListener(view1 -> startActivity(new Intent(getContext(), WithdrawActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)));

        TransactionLL.setOnClickListener(view12 -> startActivity(
                new Intent(getContext(), TransactionHistoryActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)));

        amount = view.findViewById(R.id.amount);
        btnAddCash = view.findViewById(R.id.btnAddCash);
        add10 = view.findViewById(R.id.add10);
        add20 = view.findViewById(R.id.add20);
        add50 = view.findViewById(R.id.add50);
        add100 = view.findViewById(R.id.add100);

        amount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!s.toString().isEmpty()) {
                    try {
                        double enteredAmount = Double.parseDouble(s.toString());
                        double baseAmount = enteredAmount / (1 + (28.0 / 100));
                        double gst = enteredAmount - baseAmount;
                        tvDepositAmt.setText(String.format("₹%.2f", baseAmount));
                        tvAddToCurrentBalance.setText(String.format("₹%.2f", enteredAmount));
                        tvTotalAmt.setText(String.format("₹%.2f", enteredAmount));
                        tvCurrentAmt.setText(String.format("₹%.2f", enteredAmount));
                        tvDiscountPoint.setText(String.format("₹%.2f", gst));
                        tvGST.setText(String.format("₹%.2f", gst));
                    } catch (NumberFormatException e) {
                        tvDepositAmt.setText("₹0.00");
                        tvDiscountPoint.setText("₹0.00");
                        tvGST.setText("₹0.00");
                    }
                } else {
                    tvDepositAmt.setText("₹0.00");
                    tvDiscountPoint.setText("₹0.00");
                    tvGST.setText("₹0.00");
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        setupAmountIncrements();

        btnAddCash.setOnClickListener(v -> {
            if (amount.getText().toString().trim().equals("")) {
                AppUtils.showError(getContext(), "Please enter amount first");
            } else {
                getOrderId(amount.getText().toString(), "razorpay");
            }
        });

        fetchOffers();
        List<DataItem1> couponList = new ArrayList<>();
        rvCoupons.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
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

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        myBalance();
        fetchOffers();
    }

    private void setupAmountIncrements() {
        add10.setOnClickListener(v -> incrementAmount(10));
        add20.setOnClickListener(v -> incrementAmount(20));
        add50.setOnClickListener(v -> incrementAmount(50));
        add100.setOnClickListener(v -> incrementAmount(100));
    }

    private void incrementAmount(int incrementValue) {
        if (amount.getText().toString().trim().equals("")) {
            amount.setText(String.valueOf(incrementValue));
        } else {
            int amt = Integer.parseInt(amount.getText().toString());
            amount.setText(String.valueOf(amt + incrementValue));
        }
    }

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

                        String amountInPaise = String.valueOf((int) (Double.parseDouble(amt) * 100));
                        startPayment(amountInPaise, orderID);

                    } catch (JSONException e) {
                        AppUtils.showLog(TAG, "JSON Parsing Error: " + e.getMessage());
                        AppUtils.showRetryOption(getContext(), (dialog, which) -> getOrderId(amt, paymentby));
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    progressDialog.dismiss();
                    AppUtils.showLog(TAG, "Volley Error: " + error.getMessage());

                    if (error.networkResponse != null && error.networkResponse.statusCode == HttpStatus.SC_UNAUTHORIZED) {
                        session.LogOut();
                        AppUtils.customToast(getContext(), "Session Timeout!!");
                        startActivity(new Intent(getContext(), LoginActivity.class));
                        requireActivity().finishAffinity();
                    } else {
                        AppUtils.showRetryOption(getContext(), (dialog, which) -> getOrderId(amt, paymentby));
                    }
                }
            }) {
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> map = new HashMap<>();
                    map.put("Authorization", session.getUserAuth());
                    AppUtils.showLog("Headers", "Authorization Header: " + map);
                    return map;
                }

                @Nullable
                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    HashMap<String, String> params = new HashMap<>();
                    params.put("amount", amt);
                    params.put("paymentby", paymentby);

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
            AppUtils.showError_withAction(getContext(), "No Internet", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    getOrderId(amt, paymentby);
                }
            });
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    public void startPayment(String amount, String razorpayOrderId) {
        Checkout.preload(getContext());

        Checkout checkout = new Checkout();
        checkout.setKeyID("rzp_live_ivYxf3Jfi4r6On");
        checkout.setImage(R.drawable.logo);

        try {
            JSONObject options = new JSONObject();
            options.put("name", "Force11");
            options.put("description", "Wallet Balance");
            options.put("image", "http://example.com/image/rzp.jpg");
            options.put("order_id", razorpayOrderId);
            options.put("theme.color", "#3399cc");
            double amountInRupees = Double.parseDouble(amount);
            int amountInPaise = (int) (amountInRupees * 100);
            options.put("amount ", amountInPaise);
            options.put("prefill.email", session.getEmailAddress());
            options.put("prefill.contact", session.getMobileNumber());
            JSONObject retryObj = new JSONObject();
            retryObj.put("enabled", true);
            retryObj.put("max_count", 4);
            options.put("retry", retryObj);

            checkout.open(getActivity(), options);

        } catch (Exception e) {
            Log.e("Razorpay Error", "Error in starting Razorpay Checkout", e);
        }
    }

    @Override
    public void onPaymentSuccess(String razorpayPaymentID, PaymentData paymentData) {
        Log.d("Payment Success", "Payment successful: " + razorpayPaymentID);
        amount.setText("");
        AppUtils.showSuccess(getContext(), "Payment successful. Transaction ID: " + razorpayPaymentID);
        myBalance();
    }

    @Override
    public void onPaymentError(int code, String response, PaymentData paymentData) {
        Log.d("Payment Error", "Payment failed: " + response);
        AppUtils.showError(getContext(), "Payment failed. Error code: " + code);
    }

    public void myBalance() {
        if (cd.isConnectingToInternet()) {
            if (!getActivity().isFinishing()) {
                progressDialog.show();
            }
            String url = Constant.base_url + Constant.getBalanceWallet;
            AppUtils.showLog(TAG, "" + url);
            StringRequest request = new StringRequest(Request.Method.GET, url, response -> {
                if (!getActivity().isFinishing()) {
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
                    AppUtils.showRetryOption(getContext(), (dialog, which) -> myBalance());
                }
            }, error -> {
                if (!getActivity().isFinishing()) {
                    progressDialog.dismiss();
                }
                AppUtils.showLog(TAG, error.getMessage());

                if (error.networkResponse != null && error.networkResponse.statusCode == HttpStatus.SC_UNAUTHORIZED) {
                    session.LogOut();
                    AppUtils.customToast(getContext(), "Session Timeout!!");
                    startActivity(new Intent(getContext(), LoginActivity.class));
                    requireActivity().finishAffinity();
                } else {
                    AppUtils.showRetryOption(getContext(), (dialog, which) -> myBalance());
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
            AppUtils.showError_withAction(getContext(), "No Internet", new Flashbar.OnActionTapListener() {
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
                    offerId = offers.get(0).getId();
                    Log.d("offerId", "onResponse: " + offerId);
                    setAdapter(offers);
                } else {
                    Toast.makeText(getContext(), "Failed to load offers", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<GetOffers> call, Throwable t) {
                Log.e("CouponActivity", "Error: " + t.getMessage());
                Toast.makeText(getContext(), "Error fetching offers", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setAdapter(List<DataItem1> offers) {
        rvCoupons.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        adapter = new RvCouponsAdapter(offers);
        rvCoupons.setAdapter(adapter);
    }
}
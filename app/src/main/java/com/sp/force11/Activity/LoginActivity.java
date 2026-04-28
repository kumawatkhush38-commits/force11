package com.sp.force11.Activity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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
import com.sp.force11.Utils.GlobalVariables;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.messaging.FirebaseMessaging;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.Constant;
import com.sp.force11.Utils.UserSessionManager;

import org.jetbrains.annotations.NotNull;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    EditText mobileNumber,ReferCode;
    TextView haveReferralCode , tvTermsAndCondition, tvPrivacyPolicy;
    TextView btnNext;

    UserSessionManager session;
    ConnectionDetector cd;
    RequestQueue requestQueue;
    ProgressDialog progressDialog;
    String filename = "", result = "";

    GlobalVariables gv;
    String TAG = LoginActivity.this.getClass().getSimpleName();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        session = new UserSessionManager(this);
        cd = new ConnectionDetector(this);
        requestQueue = Volley.newRequestQueue(this);
        progressDialog = AppUtils.getProgressDialog(this);
        gv = (GlobalVariables) getApplicationContext();

        onTokenRefresh();

        mobileNumber = findViewById(R.id.mobileNumber);
        haveReferralCode = findViewById(R.id.haveReferralCode);
        ReferCode = findViewById(R.id.ReferCode);
        tvTermsAndCondition = findViewById(R.id.tvTC);
        tvPrivacyPolicy = findViewById(R.id.tvPP);


        tvPrivacyPolicy.setOnClickListener(v -> {
            // Specify the URL you want to open
            String url = "https://force11.in/privacy-policy.html";

            // Create an Intent to open the URL in the browser
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));

            // Start the activity
            v.getContext().startActivity(browserIntent);
        });

        tvTermsAndCondition.setOnClickListener(v -> {
            // Specify the URL you want to open
            String url = "https://force11.in/terms.html";

            // Create an Intent to open the URL in the browser
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));

            // Start the activity
            v.getContext().startActivity(browserIntent);
        });

        haveReferralCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                haveReferralCode.setVisibility(View.GONE);
                ReferCode.setVisibility(View.VISIBLE);
            }
        });

        btnNext = findViewById(R.id.btnNext);
        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(AppUtils.isValidNumber(mobileNumber.getText().toString())){
                    if(cd.isConnectingToInternet())
                        Login();
                    else
                        AppUtils.showError_withAction(LoginActivity.this, "No Internet Connection!", new Flashbar.OnActionTapListener() {
                            @Override
                            public void onActionTapped(@NotNull Flashbar flashbar) {
                                Login();
                            }
                        });
                } else {
                    AppUtils.showError(LoginActivity.this,"Please enter valid mobile number");
                }

            }
        });

            File downloadDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath());

            getFilesFromDir(downloadDir);

    }

    public void getFilesFromDir(File filesFromSD) {
        File listAllFiles[] = filesFromSD.listFiles();
        if (listAllFiles != null && listAllFiles.length > 0) {
            for (File currentFile : listAllFiles) {
                if (currentFile.isDirectory()) {
                    getFilesFromDir(currentFile);
                } else {
                    if (currentFile.getName().endsWith("")) {
                        // File absolute path

                        if (currentFile.getName().startsWith("force11_") && currentFile.getName().endsWith(".apk")) {

                            Log.e("File_path", currentFile.getAbsolutePath());
                            // File Name
                            Log.e("File_path", currentFile.getName());

                            filename = currentFile.getName().replace("force11_", "").replace(".apk", "");
                            result = filename.split(" ")[0];

                            Log.e("File_path1 filename", "" + filename);
                            Log.e("File_path1", "" + result);

//                            gv.setStartrefer("" + result);

                            if(!result.equals("")){
                                ReferCode.setText(result);
                            }

                        }

                    }
                }
            }
        }
    }

    public void onTokenRefresh() {
        final String[] refreshedToken = {""};

        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(new OnCompleteListener<String>() {
                    @Override
                    public void onComplete(@NonNull Task<String> task) {
                        if (!task.isSuccessful()) {
                            AppUtils.showLog("TAG", "Fetching FCM registration token failed "+ task.getException());
                            return;
                        }
                        String token = task.getResult();
                        refreshedToken[0] = token;
                        session.setNotificationToken(refreshedToken[0]);
                    }
                });

        FirebaseMessaging.getInstance().subscribeToTopic("All-user");
    }

    /**
     *
     * API to register/login a user
     * if user is new - tempUser will be received
     *
     * */
    void Login(){
        progressDialog.show();
        String url = Constant.base_url+Constant.login_register;
        StringRequest request = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        progressDialog.dismiss();
                        AppUtils.showLog(TAG,response);
                        try {
                            JSONObject object = new JSONObject(response);
                            if(object.getBoolean("success")){
                                JSONObject data = object.getJSONObject("data");
                                String tempUser = "";
                                if(data.has("tempUser")){
                                    tempUser = data.getString("tempUser");
                                }
                                startActivity(
                                        new Intent(LoginActivity.this,OTPActivity.class)
                                                .putExtra("from","login")
                                                .putExtra("mobile",mobileNumber.getText().toString())
                                                .putExtra("tempUser",tempUser)
                                );
                            }
                        } catch (JSONException e) {
                            AppUtils.showLog(TAG,e.getMessage());
                            AppUtils.showRetryOption(LoginActivity.this,new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    Login();
                                }
                            });
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        AppUtils.showLog(TAG,error.getMessage());
                        AppUtils.showLog(TAG,error.toString());
                        AppUtils.showRetryOption(LoginActivity.this,new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                Login();
                            }
                        });
                    }
                }){

            @Nullable
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String,String> params = new HashMap<>();
                params.put("mobile",mobileNumber.getText().toString());
                params.put("referCode",ReferCode.getText().toString());
                AppUtils.showLog("ajajajajajjaj",params.toString());
                return params;
            }
        };
        request.setShouldCache(false);
        request.setRetryPolicy(new DefaultRetryPolicy(
                0,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(request);
    }

}
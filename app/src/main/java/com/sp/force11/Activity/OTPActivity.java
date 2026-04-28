package com.sp.force11.Activity;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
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
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.Constant;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;
import com.mukesh.OtpView;

import org.jetbrains.annotations.NotNull;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class OTPActivity extends AppCompatActivity {

    ConnectionDetector cd;
    GlobalVariables gv;
    RequestQueue requestQueue;
    UserSessionManager session;
    Dialog progressDialog;
    String TAG = OTPActivity.this.getClass().getSimpleName();

    OtpView otp;
    EditText editText1,editText2,editText3,editText4;
    TextView btnOTP;
    String type;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp);

        cd= new ConnectionDetector(getApplicationContext());
        gv= (GlobalVariables)getApplicationContext();
        requestQueue = Volley.newRequestQueue(getApplicationContext());
        session= new UserSessionManager(getApplicationContext());
        progressDialog = new AppUtils().getProgressDialog(this);

        type = getIntent().getExtras().getString("from");

        otp=(OtpView)findViewById(R.id.otp);
        btnOTP = findViewById(R.id.btnOTP);

        editText1 = findViewById(R.id.editText1);
        editText2 = findViewById(R.id.editText2);
        editText3 = findViewById(R.id.editText3);
        editText4 = findViewById(R.id.editText4);

        //GenericTextWatcher here works only for moving to next EditText when a number is entered
//first parameter is the current EditText and second parameter is next EditText
        editText1.addTextChangedListener(new GenericTextWatcher(editText1, editText2));
        editText2.addTextChangedListener(new GenericTextWatcher(editText2, editText3));
        editText3.addTextChangedListener(new GenericTextWatcher(editText3, editText4));
        editText4.addTextChangedListener(new GenericTextWatcher(editText4, null));

//GenericKeyEvent here works for deleting the element and to switch back to previous EditText
//first parameter is the current EditText and second parameter is previous EditText
        editText1.setOnKeyListener(new GenericKeyEvent(editText1, null));
        editText2.setOnKeyListener(new GenericKeyEvent(editText2, editText1));
        editText3.setOnKeyListener(new GenericKeyEvent(editText3, editText2));
        editText4.setOnKeyListener(new GenericKeyEvent(editText4,editText3));


        otp.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(otp.length() != 4){
                    btnOTP.setEnabled(false);
                } else {
                    btnOTP.setEnabled(true);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (otp.length() == 4){
                    AppUtils.hideKeyboard(OTPActivity.this);
                }
            }
        });

        btnOTP.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String otp_text = editText1.getText().toString()
                        + editText2.getText().toString()
                        + editText3.getText().toString()
                        + editText4.getText().toString();
                if (otp_text.length() == 4){
                    new AppUtils().hideKeyboard(OTPActivity.this);
                    if(cd.isConnectingToInternet()) {
                        if (type.equals("login"))    // In case of type login : API will be for match OTP and login user.
                            submit(Constant.login_register_OTP);
                    } else {
                        AppUtils.showError_withAction(OTPActivity.this, "No Internet Connection!", new Flashbar.OnActionTapListener() {
                            @Override
                            public void onActionTapped(@NotNull Flashbar flashbar) {
                                if (type.equals("login"))
                                    submit(Constant.login_register_OTP);
                            }
                        });
                    }
                } else
                    AppUtils.showError(OTPActivity.this,"Please enter valid OTP");
            }
        });

    }


    class GenericKeyEvent implements View.OnKeyListener{
        EditText currentView,previousView;

        public GenericKeyEvent(EditText currentView, EditText previousView) {
            this.currentView = currentView;
            this.previousView = previousView;
        }

        @Override
        public boolean onKey(View v, int keyCode, KeyEvent event) {
            if(event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DEL && currentView.getId() != R.id.editText1 && currentView.getText().toString().equals("")) {
                //If current is empty then previous EditText's number will also be deleted
                previousView.setText(null);
                previousView.requestFocus();
                return true;
            }
            return false;
        }
    }

    class GenericTextWatcher implements TextWatcher {
        View currentView,nextView;

        public GenericTextWatcher(View currentView, View nextView) {
            this.currentView = currentView;
            this.nextView = nextView;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {

        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {

        }

        @Override
        public void afterTextChanged(Editable editable) {
            String text = editable.toString();
            switch (currentView.getId()) {
                case R.id.editText1 :
                case R.id.editText2 :
                case R.id.editText3 :
                    if (text.length() == 1)
                        nextView.requestFocus();
                    break;
                case R.id.editText4:
                    if (text.length() == 1)
                        AppUtils.hideKeyboard(OTPActivity.this);
            }
        }
    }

    /**
     *
     * For Login :
     * 1. Match OTP and login user.
     *
    * */

    void submit(String endPoint){
        String url = Constant.base_url+endPoint;
        AppUtils.showLog("URL",url);
        progressDialog.show();
        StringRequest request = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        progressDialog.dismiss();
                        AppUtils.showLog(TAG,response);
                        try {
                            JSONObject object = new JSONObject(response);
                            if(type.equals("login")){
                                if(object.getBoolean("success")){
                                    JSONObject data = object.getJSONObject("data");
                                    session.createUserLoginSession(data.getString("auth_key"),data.getString("userid"));
                                    startActivity(new Intent(OTPActivity.this,FragmentManagerActivity.class));
                                    finishAffinity();
                                } else
                                    AppUtils.showError(OTPActivity.this,object.getString("message"));
                            }
                        } catch (JSONException e) {
                            AppUtils.showLog(TAG,e.getMessage());
                            AppUtils.showRetryOption(OTPActivity.this,new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    submit(endPoint);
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
                        AppUtils.showRetryOption(OTPActivity.this,new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                submit(endPoint);
                            }
                        });
                    }
                }){
            @Nullable
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String,String> params = new HashMap<>();
                String otp_text = editText1.getText().toString()
                        + editText2.getText().toString()
                        + editText3.getText().toString()
                        + editText4.getText().toString();
                if(type.equals("login")) {
                    params.put("tempUser", getIntent().getExtras().getString("tempUser"));
                    params.put("otp", otp_text);
                    params.put("mobile",getIntent().getExtras().getString("mobile"));
                    params.put("appid", session.getNotificationToken());
                }
                AppUtils.showLog("Params",params.toString());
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
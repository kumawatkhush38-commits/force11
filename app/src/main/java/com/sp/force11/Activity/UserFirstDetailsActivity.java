package com.sp.force11.Activity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import com.sp.force11.Fragment.HomeFragment;
import com.yasenenko.flashbar.Flashbar;
import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.sp.force11.Adapter.SpinnerAdapter;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.Constant;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;

import org.apache.http.HttpStatus;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class UserFirstDetailsActivity extends AppCompatActivity {

    ConnectionDetector cd;
    GlobalVariables gv;
    RequestQueue requestQueue;
    UserSessionManager session;
    Dialog progressDialog;
    String TAG = UserFirstDetailsActivity.this.getClass().getSimpleName();

    EditText teamName;
    TextView dob;
    Spinner state;
    Button btnCreateProfile;
    String dob1 = "", stateName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_first_details);

        cd = new ConnectionDetector(getApplicationContext());
        gv = (GlobalVariables) getApplicationContext();
        requestQueue = Volley.newRequestQueue(getApplicationContext());
        session = new UserSessionManager(getApplicationContext());
        progressDialog = new AppUtils().getProgressDialog(this);

        teamName = findViewById(R.id.teamName);
        dob = findViewById(R.id.dob);
        state = findViewById(R.id.state);
        btnCreateProfile = findViewById(R.id.btnCreateProfile);

        dob.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PickDate(dob);
            }
        });

        String[] stateAr = getResources().getStringArray(R.array.india_states);
        state.setAdapter(new SpinnerAdapter(UserFirstDetailsActivity.this, stateAr));

        state.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if(position != 0)
                    stateName = stateAr[position];
                else
                    stateName = "";

                ((TextView)view).setTextColor(getColor(R.color.white));
                ((TextView)view).setBackground(new ColorDrawable(Color.parseColor("#00000000")));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        btnCreateProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validate()) {
                    if (cd.isConnectingToInternet()) {
                        UpdateProfile();
                    } else {
                        AppUtils.showError_withAction(UserFirstDetailsActivity.this, "No Internet Connection!",
                                new Flashbar.OnActionTapListener() {
                                    @Override
                                    public void onActionTapped(@NonNull Flashbar flashbar) {
                                        UpdateProfile();
                                    }
                                });
                    }
                }
            }
        });

    }

    /**
     *
     * Function to validate the users entries
     * 1. Validate team name,
     * 2. validate the DOB &
     * 3. validate the state name.
     *
     * */
    boolean validate() {
        boolean valid = true;
        if (teamName.getText().toString().length() < 3) {
            AppUtils.showError(UserFirstDetailsActivity.this, "Please enter valid team name..");
            valid = false;
        } else if (dob1.equals("")) {
            AppUtils.showError(UserFirstDetailsActivity.this, "Please enter your date of birth");
            valid = false;
        } else if (stateName.equals("")) {
            AppUtils.showError(UserFirstDetailsActivity.this, "Please enter your state");
            valid = false;
        }
        return valid;
    }

    /**
     *
     * API to update the users details
     * 1. team name
     * 2. DOB
     * 3. State Name
     *
     * */

    void UpdateProfile() {
        progressDialog.show();
        String url = Constant.base_url + Constant.editprofile;
        AppUtils.showLog("Url", url);
        StringRequest request = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        progressDialog.dismiss();
                        AppUtils.showLog(TAG, response);
                        try {
                            JSONObject object = new JSONObject(response);
                            if (object.getBoolean("success")) {
                                AppUtils.customToast(UserFirstDetailsActivity.this,object.getString("message"));
                                startActivity(new Intent(UserFirstDetailsActivity.this, HomeFragment.class));
                                finish();
                            } else
                                AppUtils.showError(UserFirstDetailsActivity.this,object.getString("message"));
                        } catch (JSONException e) {
                            AppUtils.showLog(TAG, e.getMessage());
                            AppUtils.showRetryOption(UserFirstDetailsActivity.this, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    UpdateProfile();
                                }
                            });
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        progressDialog.dismiss();
                        AppUtils.showLog(TAG, error.getMessage());
                        AppUtils.showLog(TAG, error.toString());

                        if (error.networkResponse != null && error.networkResponse.statusCode == HttpStatus.SC_UNAUTHORIZED) {
                            AppUtils.customToast(UserFirstDetailsActivity.this, "Session timeout...");
                            session.LogOut();
                            startActivity(new Intent(UserFirstDetailsActivity.this, LoginActivity.class));
                            finishAffinity();
                        } else
                            AppUtils.showRetryOption(UserFirstDetailsActivity.this, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    UpdateProfile();
                                }
                            });
                    }
                }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> header = new HashMap<>();
                header.put("Authorization", session.getUserAuth());
                AppUtils.showLog("header", header.toString());
                return header;
            }

            @Nullable
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap<>();
                params.put("team", teamName.getText().toString());
                params.put("dob", dob1);
                params.put("state", stateName);
                AppUtils.showLog("params", params.toString());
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


    /**
     *
     * Function to choose date of birth from the Date Picker dialog.
    *
    * */
    public void PickDate(final TextView t) {
        Calendar mcurrentDate = Calendar.getInstance();
        int mYear = mcurrentDate.get(Calendar.YEAR);
        int mMonth = mcurrentDate.get(Calendar.MONTH);
        int mDay = mcurrentDate.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog mDatePicker = new DatePickerDialog(UserFirstDetailsActivity.this,R.style.datePickerTheme, new DatePickerDialog.OnDateSetListener() {

            public void onDateSet(DatePicker datepicker, int selectedyear, int selectedmonth, int selectedday) {
                dob1 = (selectedmonth + 1) + "/" + selectedday + "/" + selectedyear;

                Date date1;
                String date2 = null;
                try {
                    DateFormat d1 = new SimpleDateFormat("MM/dd/yyyy");
                    date1 = d1.parse(dob1);
                    DateFormat d2 = new SimpleDateFormat("MMMM dd,yyyy");
                    date2 = d2.format(date1);
                } catch (ParseException e) {
                    e.printStackTrace();
                }

                t.setText(date2);
            }
        }, mYear, mMonth, mDay);

        mDatePicker.getDatePicker().setMaxDate((long) (System.currentTimeMillis() - (5.681e+11)));
        mDatePicker.setTitle("Select Birth Date");
        mDatePicker.setCancelable(false);

        mDatePicker.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialogInterface) {

            }
        });
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            mDatePicker.getDatePicker().setFirstDayOfWeek(Calendar.MONDAY);
        }
        mDatePicker.show();
    }

    @Override
    public void onBackPressed() {
        session.LogOut();
        startActivity(new Intent(UserFirstDetailsActivity.this, LoginActivity.class));
        finishAffinity();
    }

}
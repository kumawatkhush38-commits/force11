package com.sp.force11.Fragment;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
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
import com.sp.force11.Activity.LoginActivity;
import com.sp.force11.Adapter.SpinnerAdapter;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.Constant;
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

public class DetailsFragment extends Fragment {

    Context context;
    UserSessionManager session;
    ConnectionDetector cd;
    RequestQueue requestQueue;
    ProgressDialog progressDialog;
    String TAG = DetailsFragment.this.getClass().getSimpleName();

    EditText name,mobileNumber,emailAddress,pincode;
    Spinner state;
    TextView dob;
    TextView btnSubmit;
    String stateName = "",dob1 = "";

    public DetailsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v = inflater.inflate(R.layout.fragment_details, container, false);
        context = getActivity();

        session = new UserSessionManager(context);
        cd = new ConnectionDetector(context);
        requestQueue = Volley.newRequestQueue(context);
        progressDialog = AppUtils.getProgressDialog(context);

        name = v.findViewById(R.id.name);
        mobileNumber = v.findViewById(R.id.mobileNumber);
        emailAddress = v.findViewById(R.id.emailAddress);
        pincode = v.findViewById(R.id.pincode);
        btnSubmit = v.findViewById(R.id.btnSubmit);

        dob = v.findViewById(R.id.dob);
        dob.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PickDate(dob);
            }
        });

        state = v.findViewById(R.id.state);
        String[] stateAr = getResources().getStringArray(R.array.india_states);

        state.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != 0)
                    stateName = stateAr[position];
                else
                    stateName = "";

                if (view != null) {
                    ((TextView) state.getSelectedView()).setBackground(new ColorDrawable(Color.parseColor("#00000000")));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        state.setAdapter(new SpinnerAdapter(context, stateAr));

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(valid()){
                    if(cd.isConnectingToInternet())
                        submitDetails();
                    else
                        AppUtils.showError_withAction(context, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                            @Override
                            public void onActionTapped(@NonNull Flashbar flashbar) {
                                submitDetails();
                            }
                        });
                }
            }
        });

        name.setText(session.getUserName());
        emailAddress.setText(session.getEmailAddress());
        mobileNumber.setText(session.getMobileNumber());
        pincode.setText(session.getPinCode());
        String stateName = session.getState();
        for(int i=0; i<stateAr.length;i++){
            if(stateName.equals(stateAr[i]))
                state.setSelection(i);
        }

        return v;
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

        DatePickerDialog mDatePicker = new DatePickerDialog(context,R.style.datePickerTheme, new DatePickerDialog.OnDateSetListener() {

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

    boolean valid(){
        boolean valid = true;

        if(!AppUtils.isValidName(name.getText().toString())){
            name.setError("Please enter valid name");
            valid = false;
        } else name.setError(null);

        if(!AppUtils.isValidPincode(pincode.getText().toString())){
            pincode.setError("Please enter valid pincode");
            valid = false;
        } else pincode.setError(null);

        if(!AppUtils.isValidEmail(emailAddress.getText().toString())){
            valid = false;
            emailAddress.setError("Please enter valid email address");
        } else emailAddress.setError(null);

        if(!AppUtils.isValidNumber(mobileNumber.getText().toString())){
            valid = false;
            mobileNumber.setError("Please enter valid mobile number");
        } else mobileNumber.setError(null);

        if(stateName.equals("")){
            valid = false;
            AppUtils.showError(context,"Please select your state first");
        } else if(dob1.equals("")){
            valid = false;
            AppUtils.showError(context,"Please select your DOB first");
        }

        return valid;
    }

    void submitDetails(){
        progressDialog.show();
        String url = Constant.base_url+Constant.editprofile;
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
                                AppUtils.showSuccess(context,object.getString("message"));
                                session.setUserName(name.getText().toString());
                                session.setMobileNumber(mobileNumber.getText().toString());
                                session.setEmailAddress(emailAddress.getText().toString());
                                session.setPinCode(pincode.getText().toString());
                                session.setState(stateName);
                            } else
                                AppUtils.showError(context,object.getString("message"));
                        } catch (JSONException e) {
                            AppUtils.showLog(TAG, e.getMessage());
                            AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    submitDetails();
                                }
                            });
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progressDialog.dismiss();
                AppUtils.showLog(TAG, error.getMessage());
                AppUtils.showLog(TAG, error.toString());

                if (error.networkResponse != null && error.networkResponse.statusCode == HttpStatus.SC_UNAUTHORIZED) {
                    AppUtils.customToast(context, "Session timeout...");
                    session.LogOut();
                    startActivity(new Intent(context, LoginActivity.class));
                    ((Activity)context).finishAffinity();
                } else
                    AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            submitDetails();
                        }
                    });

            }
        }){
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
                params.put("username", name.getText().toString());
                params.put("email", emailAddress.getText().toString());
                params.put("mobile", mobileNumber.getText().toString());
                params.put("pincode", pincode.getText().toString());
                params.put("state",stateName);
                params.put("dob", dob1);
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
}
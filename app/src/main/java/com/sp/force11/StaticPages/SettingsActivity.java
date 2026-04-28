package com.sp.force11.StaticPages;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.text.Html;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import com.sp.force11.Adapter.SpinnerAdapter;
import com.sp.force11.Fragment.DetailsFragment;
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
import com.sp.force11.BuildConfig;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.Constant;
import com.sp.force11.Utils.UserSessionManager;

import org.apache.http.HttpStatus;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLConnection;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class SettingsActivity extends AppCompatActivity {

    UserSessionManager session;
    ConnectionDetector cd;
    ProgressDialog progressDialog;
    RequestQueue requestQueue;
    String TAG = SettingsActivity.class.getSimpleName();
    SwitchCompat notificationSound;
    TextView version;

    String apk_url,apk_name;
    EditText name,mobileNumber,emailAddress,pincode;
    Spinner state;
    TextView dob;
    TextView btnSubmit;
    String stateName = "",dob1 = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        findViewById(R.id.back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        TextView title = findViewById(R.id.title);
        title.setText("Settings");

        session = new UserSessionManager(this);
        cd = new ConnectionDetector(this);
        progressDialog = AppUtils.getProgressDialog(this);
        requestQueue = Volley.newRequestQueue(this);

        notificationSound = findViewById(R.id.notificationSound);
        notificationSound.setChecked(session.isNotificationSound());
        notificationSound.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                session.setNotificationSound(isChecked);
            }
        });

        findViewById(R.id.Logout).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                session.LogOut();
                startActivity(new Intent(SettingsActivity.this, LoginActivity.class));
                finishAffinity();
            }
        });

        findViewById(R.id.checkUpdate).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(cd.isConnectingToInternet()){
                    CheckUpdate();
                } else
                    AppUtils.showError_withAction(SettingsActivity.this, "No Internet Connection", new Flashbar.OnActionTapListener() {
                        @Override
                        public void onActionTapped(@NonNull Flashbar flashbar) {
                            CheckUpdate();
                        }
                    });
            }
        });

        findViewById(R.id.delete).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(SettingsActivity.this);
                builder.setMessage("Deleting your account will result in the loss of all your data and balance.\n" +
                        "Are you sure you want to delete your account?");
                builder.setTitle("Delete Account");
                builder.setPositiveButton("Delete Account", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        if(cd.isConnectingToInternet()){
                            DeleteAccount();
                        } else
                            AppUtils.showError_withAction(SettingsActivity.this, "No Internet Connection", new Flashbar.OnActionTapListener() {
                                @Override
                                public void onActionTapped(@NonNull Flashbar flashbar) {
                                    DeleteAccount();
                                }
                            });
                    }
                });
                builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                });
                builder.show();
            }
        });

        version = findViewById(R.id.version);
        String version_name = BuildConfig.VERSION_NAME;
        version.setText("Force11 Game Version "+version_name);

        session = new UserSessionManager(this);
        cd = new ConnectionDetector(this);
        requestQueue = Volley.newRequestQueue(this);
        progressDialog = AppUtils.getProgressDialog(this);

        name = findViewById(R.id.name);
        mobileNumber = findViewById(R.id.mobileNumber);
        emailAddress = findViewById(R.id.emailAddress);
        pincode = findViewById(R.id.pincode);
        btnSubmit = findViewById(R.id.btnSubmit);

        dob = findViewById(R.id.dob);
        dob.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PickDate(dob);
            }
        });

        state = findViewById(R.id.state);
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

        state.setAdapter(new SpinnerAdapter(this, stateAr));

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(valid()){
                    if(cd.isConnectingToInternet())
                        submitDetails();
                    else
                        AppUtils.showError_withAction(SettingsActivity.this, "No Internet Available!!", new Flashbar.OnActionTapListener() {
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

        DatePickerDialog mDatePicker = new DatePickerDialog(this,R.style.datePickerTheme, new DatePickerDialog.OnDateSetListener() {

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
            AppUtils.showError(this,"Please select your state first");
        } else if(dob1.equals("")){
            valid = false;
            AppUtils.showError(this,"Please select your DOB first");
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
                                AppUtils.showSuccess(SettingsActivity.this,object.getString("message"));
                                session.setUserName(name.getText().toString());
                                session.setMobileNumber(mobileNumber.getText().toString());
                                session.setEmailAddress(emailAddress.getText().toString());
                                session.setPinCode(pincode.getText().toString());
                                session.setState(stateName);
                            } else
                                AppUtils.showError(SettingsActivity.this,object.getString("message"));
                        } catch (JSONException e) {
                            AppUtils.showLog(TAG, e.getMessage());
                            AppUtils.showRetryOption(SettingsActivity.this, new DialogInterface.OnClickListener() {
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
                    AppUtils.customToast(SettingsActivity.this, "Session timeout...");
                    session.LogOut();
                    startActivity(new Intent(SettingsActivity.this, LoginActivity.class));
                    ((Activity)SettingsActivity.this).finishAffinity();
                } else
                    AppUtils.showRetryOption(SettingsActivity.this, new DialogInterface.OnClickListener() {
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

    void CheckUpdate(){
        int currentVersion = BuildConfig.VERSION_CODE;
        progressDialog.show();
        String url = Constant.base_url+Constant.Update_version;
        AppUtils.showLog(TAG,url);
        StringRequest request = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try{
                            progressDialog.dismiss();
                            JSONObject jsonObject = new JSONObject(response);
                            int NewVersion = jsonObject.getInt("version");

                            if(NewVersion <= currentVersion){
                                AppUtils.customToast(SettingsActivity.this,"You are using updated version of application");
                            } else {
                                apk_url = jsonObject.getString("apkurl");
                                String points = jsonObject.getString("updationpoints");
                                String [] ar = apk_url.split("/");
                                apk_name = ar[ar.length-1];
                                AppUtils.showLog(TAG,apk_name);
                                UpdateDialog(apk_url,points,apk_name);
                            }

                        } catch (Exception error){
                            progressDialog.dismiss();
                            AppUtils.showLog(TAG, error.getMessage());
                            AppUtils.showLog(TAG, error.toString());
                            AppUtils.showRetryOption(SettingsActivity.this, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    CheckUpdate();
                                }
                            });
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                AppUtils.showLog(TAG, error.getMessage());
                AppUtils.showLog(TAG, error.toString());
                progressDialog.dismiss();

                if (error.networkResponse != null && error.networkResponse.statusCode == HttpStatus.SC_UNAUTHORIZED) {
                    AppUtils.customToast(SettingsActivity.this,"Session timeout...");
                    session.LogOut();
                    startActivity(new Intent(SettingsActivity.this, LoginActivity.class));
                    finishAffinity();
                } else
                    AppUtils.showRetryOption(SettingsActivity.this, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            CheckUpdate();
                        }
                    });
            }
        }){

        };
        request.setShouldCache(false);
        request.setRetryPolicy(new DefaultRetryPolicy(0,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(request);
    }

    void DeleteAccount(){
        progressDialog.show();
        String url = Constant.base_url+Constant.deactivateAccount;
        AppUtils.showLog(TAG,url);
        StringRequest request = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try{
                            progressDialog.dismiss();
                            JSONObject jsonObject = new JSONObject(response);
                            AppUtils.customToast(SettingsActivity.this,jsonObject.getString("message"));

                            if(jsonObject.getBoolean("success")) {
                                session.LogOut();
                                startActivity(new Intent(SettingsActivity.this, LoginActivity.class));
                                finishAffinity();
                            }
                        } catch (Exception error){
                            progressDialog.dismiss();
                            AppUtils.showLog(TAG, error.getMessage());
                            AppUtils.showLog(TAG, error.toString());
                            AppUtils.showRetryOption(SettingsActivity.this, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    DeleteAccount();
                                }
                            });
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                AppUtils.showLog(TAG, error.getMessage());
                AppUtils.showLog(TAG, error.toString());
                progressDialog.dismiss();

                if (error.networkResponse != null && error.networkResponse.statusCode == HttpStatus.SC_UNAUTHORIZED) {
                    AppUtils.customToast(SettingsActivity.this,"Session timeout...");
                    session.LogOut();
                    startActivity(new Intent(SettingsActivity.this, LoginActivity.class));
                    finishAffinity();
                } else
                    AppUtils.showRetryOption(SettingsActivity.this, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            DeleteAccount();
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
        };
        request.setShouldCache(false);
        request.setRetryPolicy(new DefaultRetryPolicy(0,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(request);

    }

    private static String[] PERMISSIONS_STORAGE = {
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
    };

    public boolean verifyStoragePermissions(Activity activity) {
        // Check if we have write permission
        int permission = ActivityCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE);

        if (permission != PackageManager.PERMISSION_GRANTED) {
            // We don't have permission so prompt the user
            return false;
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (verifyStoragePermissions(SettingsActivity.this)) {
            new DownloadFile().execute(apk_url,apk_name);
        }
    }

    void UpdateDialog(String url, String points, String apk_name){
        Dialog dialog = new Dialog(SettingsActivity.this);
        dialog.setContentView(R.layout.update_dialog);

        TextView updatePoints = dialog.findViewById(R.id.points);
        TextView btnUpdate = dialog.findViewById(R.id.btnUpdate);

        updatePoints.setText(Html.fromHtml(points));
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                if (verifyStoragePermissions(SettingsActivity.this)) {
                    new DownloadFile().execute(url,apk_name);
                } else {
                    ActivityCompat.requestPermissions(SettingsActivity.this, PERMISSIONS_STORAGE, 1);
                }
            }
        });

        dialog.getWindow().setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();
    }

    private class DownloadFile extends AsyncTask<String, String, String> {

        private ProgressDialog progressDialog;
        private String fileName;
        private String folder;
        String apk_name;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            this.progressDialog = new ProgressDialog(SettingsActivity.this);
            this.progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
            this.progressDialog.setCancelable(false);
            this.progressDialog.show();
        }

        @Override
        protected String doInBackground(String... f_url) {
            int count;
            try {
                URL url = new URL(f_url[0]);
                apk_name = f_url[1];
                URLConnection connection = url.openConnection();
                connection.connect();

                int lengthOfFile = connection.getContentLength();
                AppUtils.showLog("logfile1", String.valueOf(lengthOfFile));
                InputStream input = new BufferedInputStream(url.openStream(), 8192);
                fileName = f_url[0].substring(f_url[0].lastIndexOf('/') + 1, f_url[0].length());
                folder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator;


                AppUtils.showLog("logfile2", folder);
                File directory = new File(folder);
                if (!directory.exists()) {
                    AppUtils.showLog("logfile3", "directory not exist");
                    directory.mkdirs();
                }

                OutputStream output = new FileOutputStream(folder + fileName);

                byte data[] = new byte[1024];
                long total = 0;
                while ((count = input.read(data)) != -1) {
                    total += count;
                    publishProgress("" + (int) ((total * 100) / lengthOfFile));
                    AppUtils.showLog("Dowoading...", "Progress: " + (int) ((total * 100) / lengthOfFile));
                    output.write(data, 0, count);
                }
                output.flush();

                output.close();
                input.close();
                MediaScannerConnection.scanFile(SettingsActivity.this, new String[]{String.valueOf(directory)}, new String[]{"image/jpeg"}, null);
                return "Downloaded at: " + folder + fileName;

            } catch (Exception e) {
                e.printStackTrace();
            }

            return "Something went wrong";
        }

        /**
         * Updating progress bar
         */
        protected void onProgressUpdate(String... progress) {
            progressDialog.setProgress(Integer.parseInt(progress[0]));
        }


        @Override
        protected void onPostExecute(String message) {
            this.progressDialog.dismiss();
            AppUtils.showLog(TAG,apk_name);
            AppUtils.customToast(SettingsActivity.this, "Downloaded at: " + folder + fileName);
            String PATH = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator;
            AppUtils.showLog("logfile4", PATH);
            if (new File(PATH +apk_name).exists())
                install_apk(new File(PATH + fileName));
            else
                AppUtils.showLog("logfile4", "Apk not found");
        }
    }


    public void install_apk(File file) {
        AppUtils.showLog("File", file.getAbsolutePath());
        try {
            if (file.exists()) {
                String[] fileNameArray = file.getName().split(Pattern.quote("."));
                if (fileNameArray[fileNameArray.length - 1].equals("apk")) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        Uri downloaded_apk = getFileUri(SettingsActivity.this, file);
                        AppUtils.showLog("downloaded", downloaded_apk.getPath());
                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.setDataAndType(downloaded_apk, "application/vnd.android.package-archive");
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        startActivity(intent);
                    } else {
                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.setDataAndType(Uri.fromFile(file), "application/vnd.android.package-archive");
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                    }
                }
            } else {
                AppUtils.showLog("Check", "Here");
            }
        } catch (Exception e) {
//            e.printStackTrace();
            AppUtils.showLog("Error Exception :",e.getMessage());
        }
    }

    public Uri getFileUri(Context context, File file) {
        return FileProvider.getUriForFile(context, context.getApplicationContext().getPackageName() + ".provider", file);
    }
}
package com.sp.force11.Activity;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.provider.Settings;
import android.text.Html;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.yasenenko.flashbar.Flashbar;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.sp.force11.BuildConfig;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.Constant;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;
import com.google.firebase.messaging.FirebaseMessaging;
import com.sp.force11.R;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLConnection;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Timer;
import java.util.TimerTask;
import java.util.regex.Pattern;

import static java.lang.Thread.sleep;

import org.apache.http.HttpStatus;
import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    ConnectionDetector connectionDetector;
    UserSessionManager userSessionManager;
    Dialog progressDialog, d;
    RequestQueue requestQueue;
    UserSessionManager session;
    int currentVersion;

    final static int REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS = 1;
    private static int CODE_AUTHENTICATION_VERIFICATION = 241;

    ProgressBar progress;

    String filename = "", result = "", apk_url = "", apk_name = "";
    GlobalVariables gv;

    String[] perarr = new String[]{Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_NETWORK_STATE,
            Manifest.permission.CAMERA,
            Manifest.permission.ACCESS_WIFI_STATE,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.MANAGE_EXTERNAL_STORAGE,
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_AUDIO,
            Manifest.permission.READ_MEDIA_VIDEO};

    String TAG = MainActivity.this.getClass().getSimpleName();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_main);

        gv = (GlobalVariables) getApplicationContext();


        PrintHashKey();

        session = new UserSessionManager(MainActivity.this);

        requestQueue = Volley.newRequestQueue(getApplicationContext());

        connectionDetector = new ConnectionDetector(getApplicationContext());
        userSessionManager = new UserSessionManager(getApplicationContext());



        final int[] prog = {0};

        progress = findViewById(R.id.progress);
        progress.setMax(100);

        Timer timer;
        final long DELAY_MS = 80; //delay in milliseconds before task is to be executed
        final long PERIOD_MS = 80; // time in milliseconds between successive task executions.

        final Handler handler = new Handler();
        final Runnable Update = new Runnable() {
            public void run() {
                if (prog[0] == 100) prog[0] = 0;
                prog[0]++;
                progress.setProgress(prog[0]);
            }
        };

        timer = new Timer(); // This will create a new Thread
        timer.schedule(new TimerTask() { // task to be scheduled

            @Override
            public void run() {
                handler.post(Update);
            }
        }, DELAY_MS, PERIOD_MS);

        checkpoint();// Check and request permissions

    }

    public void checkpoint() {
        String packageName = BuildConfig.APPLICATION_ID;
        Uri uri = Uri.parse("package:" + packageName);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, uri);
                startActivity(intent);
            }
        }
        ActivityCompat.requestPermissions(MainActivity.this, perarr, REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        switch (requestCode) {
            case REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS:
                try {
                    currentVersion = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;

                    CheckCode();
                } catch (PackageManager.NameNotFoundException e) {
                    checkpoint();
                    e.printStackTrace();
                }

                    /*if (grantResults.length > 0
                            && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                        // permission was granted
                        try {
                            currentVersion = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;
                            CheckCode();
                        } catch (PackageManager.NameNotFoundException e) {
                            e.printStackTrace();
                        }
                        Log.i("Current Version", String.valueOf(currentVersion));
                    } else {
                        // permission denied
                        Toast.makeText(this, "Permission Not granted", Toast.LENGTH_SHORT).show();
                        finish();
                    }*/
        }

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && requestCode == CODE_AUTHENTICATION_VERIFICATION)
            checkpoint();
        else finishAffinity();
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

                            Log.e("File_path1", "" + result);

                            gv.setStartrefer("" + result);

                        }

                    }
                }
            }
        }
    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    public void setStatusBarGradiant(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = activity.getWindow();
            Drawable background = activity.getResources().getDrawable(R.drawable.gredientheader);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(activity.getResources().getColor(android.R.color.transparent));
            window.setNavigationBarColor(activity.getResources().getColor(android.R.color.black));
            window.setBackgroundDrawable(background);
            View decorView = getWindow().getDecorView();
        }
    }

    private void PrintHashKey() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo("com.sp.force11", PackageManager.GET_SIGNATURES);
            for (Signature signature : info.signatures) {
                MessageDigest md = MessageDigest.getInstance("SHA");
                md.update(signature.toByteArray());
                Log.d("KeyHash:", Base64.encodeToString(md.digest(), Base64.DEFAULT));
                System.out.print("Key hash is" + Base64.encodeToString(md.digest(), Base64.DEFAULT));
            }
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }

    }


    public void CheckCode() {
        File downloadDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath());

        getFilesFromDir(downloadDir);

        if (!connectionDetector.isConnectingToInternet()) {
            android.app.AlertDialog.Builder d = new android.app.AlertDialog.Builder(MainActivity.this);
            d.setTitle("Internet connection");
            d.setCancelable(false);
            d.setMessage("Please check your internet connection");
            android.app.AlertDialog.Builder retry = d.setPositiveButton("Retry", new DialogInterface.OnClickListener() {
                private DialogInterface dialog;
                private int which;

                @Override
                public void onClick(DialogInterface dialog, int which) {
                    this.dialog = dialog;
                    this.which = which;
                    CheckCode();
                }
            });
            d.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                }
            });
            try {
                if (d != null) {
                    d.show();
                }
            } catch (Exception f) {
                f.printStackTrace();
            }
        } else {
            getVersionApi();
        }
    }

    private void getVersionApi() {
        int currentVersion = 0;
        try {
            currentVersion = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;
            //Toast.makeText(this, "Current Version"+ currentVersion, Toast.LENGTH_SHORT).show();
        } catch (PackageManager.NameNotFoundException e) {
            throw new RuntimeException(e);
        }
        String url = Constant.base_url+Constant.Update_version;
        AppUtils.showLog(TAG,url);
        double finalCurrentVersion = currentVersion;
        StringRequest request = new StringRequest(Request.Method.GET, url,
                new com.android.volley.Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try{
                            JSONObject jsonObject = new JSONObject(response);
                            int NewVersion = (int) jsonObject.getDouble("version");
                            Log.e("versionCheck NewVersion", String.valueOf(NewVersion));
                            Log.e("versionCheck finalCurrentVersion", String.valueOf(finalCurrentVersion));
                            if(NewVersion > finalCurrentVersion){
                                apk_url =  getResources().getString(R.string.apk_url);
                                String points = jsonObject.getString("updationpoints");
                                apk_name =  getResources().getString(R.string.apk_name);

                                Dialog dialog = new Dialog(MainActivity.this);
                                dialog.setContentView(R.layout.update_dialog);

                                TextView updatePoints = dialog.findViewById(R.id.points);
                                TextView btnUpdate = dialog.findViewById(R.id.btnUpdate);

                                updatePoints.setText(Html.fromHtml(points));
                                btnUpdate.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        dialog.dismiss();

                                        new DownloadFile().execute(apk_url,apk_name);

                                    }
                                });

                                dialog.getWindow().setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                                dialog.show();
                            }else {
                                sleep(2000);
                                if(connectionDetector.isConnectingToInternet()){
                                    FirebaseMessaging.getInstance().subscribeToTopic("All");
                                    if(!session.checkUserLogin())
                                        startActivity(new Intent(MainActivity.this,LoginActivity.class));
                                    else
                                        startActivity(new Intent(MainActivity.this,FragmentManagerActivity.class));
                                    finish();
                                } else {
                                    AppUtils.showError_withAction(MainActivity.this, "No Internet Connection!", new Flashbar.OnActionTapListener() {
                                        @Override
                                        public void onActionTapped(@NotNull Flashbar flashbar) {
                                            getVersionApi();
                                        }
                                    });
                                }
                            }
                        } catch (Exception error){
                            AppUtils.showLog(TAG, error.getMessage());
                            AppUtils.showLog(TAG, error.toString());
                            AppUtils.showRetryOption(MainActivity.this, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    getVersionApi();
                                }
                            });
                        }
                    }
                }, new com.android.volley.Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                AppUtils.showLog(TAG, error.getMessage());
                AppUtils.showLog(TAG, error.toString());

                if (error.networkResponse != null && error.networkResponse.statusCode == HttpStatus.SC_UNAUTHORIZED) {
                    AppUtils.customToast(MainActivity.this,"Session timeout...");
                    session.LogOut();
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                    finishAffinity();
                } else
                    AppUtils.showRetryOption(MainActivity.this, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            getVersionApi();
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


    private class DownloadFile extends AsyncTask<String, String, String> {

        private ProgressDialog progressDialog;
        private String fileName;
        private String folder;
        String apk_name;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            this.progressDialog = new ProgressDialog(MainActivity.this);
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
                AppUtils.showLog("logfile1", String.valueOf(f_url[1]));
                AppUtils.showLog("logfile1", String.valueOf(lengthOfFile));
                InputStream input = new BufferedInputStream(url.openStream(), 8192);
                fileName = f_url[0].substring(f_url[0].lastIndexOf('/') + 1, f_url[0].length());
                folder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator;

                AppUtils.showLog("logfile2", folder);
                AppUtils.showLog("fileName123", folder);
                File directory = new File(folder);

                if (!directory.exists()) {
                    AppUtils.showLog("logfile3", "directory not exist");
                    directory.mkdirs();
                }
                OutputStream output = null;
                AppUtils.showLog("fileName1232", String.valueOf("count"));
                try {
                    output  = new FileOutputStream(folder + fileName);

                } catch (Exception e) {
                    e.printStackTrace();
                }

                AppUtils.showLog("fileName1233", String.valueOf("count"));
                byte data[] = new byte[1024];
                long total = 0;
                while ((count = input.read(data)) != -1) {
                    AppUtils.showLog("fileName123", String.valueOf(count));
                    total += count;
                    publishProgress("" + (int) ((total * 100) / lengthOfFile));
                    AppUtils.showLog("Dowoading...", "Progress: " + (int) ((total * 100) / lengthOfFile));
                    output.write(data, 0, count);
                }
                output.flush();

                output.close();
                input.close();
                MediaScannerConnection.scanFile(MainActivity.this, new String[]{String.valueOf(directory)}, new String[]{"image/jpeg"}, null);
                return "Downloaded at sssssssssssssssss: " + folder + fileName;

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
            AppUtils.customToast(MainActivity.this, "Downloaded at: " + folder + fileName);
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
                        Uri downloaded_apk = getFileUri(MainActivity.this, file);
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

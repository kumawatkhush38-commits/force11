package com.sp.force11.Activity;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.yasenenko.flashbar.Flashbar;
import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.HttpHeaderParser;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.canhub.cropper.CropImage;
import com.canhub.cropper.CropImageView;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.Constant;
import com.sp.force11.Utils.UserSessionManager;
import com.sp.force11.Utils.VolleyMultipartRequest;
import com.mikelau.croperino.Croperino;
import com.mikelau.croperino.CroperinoConfig;
import com.mikelau.croperino.CroperinoFileUtil;
import com.squareup.picasso.Picasso;

import org.apache.http.HttpStatus;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

public class RequestAmoutActivity extends AppCompatActivity {
    TextView title,requestAmount,upiname,upiid;
    LinearLayout txtImageLL;
    ImageView txtImage,qrImage;
    File ImageFile;
    EditText txt;
    Button btnAddCash;
    int fileType = 0;

    String amtadd;

    RequestQueue requestQueue;
    RequestQueue referenceQueue;
    UserSessionManager session;
    ProgressDialog progressDialog;
    ConnectionDetector cd;
    String TAG = RequestAmoutActivity.this.getClass().getSimpleName();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_amout);
        title = findViewById(R.id.title);
        requestAmount = findViewById(R.id.requestAmount);
        txtImageLL = findViewById(R.id.txtImageLL);
        txtImage = findViewById(R.id.txtImage);
        qrImage = findViewById(R.id.qrImage);
        txt = findViewById(R.id.txt);
        upiname = findViewById(R.id.upiname);
        upiid = findViewById(R.id.upiid);
        session = new UserSessionManager(this);
        referenceQueue = Volley.newRequestQueue(this);
        requestQueue = Volley.newRequestQueue(RequestAmoutActivity.this);
        progressDialog = new AppUtils().getProgressDialog(this);
        cd = new ConnectionDetector(this);
        findViewById(R.id.back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        title.setText("Request Amount");

        Intent intent = getIntent();

        if (intent.hasExtra("requestAmount")) {
            String amt = intent.getStringExtra("requestAmount");
            requestAmount.setText("₹ " + amt);
            amtadd = amt;
        }
        txtImageLL.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkPermission();
            }
        });

        btnAddCash = findViewById(R.id.btnAddCash);
        btnAddCash.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(cd.isConnectingToInternet()){

                    if(txt.getText().toString().trim().equals("")){
                        AppUtils.showError(RequestAmoutActivity.this,"Please enter transaction id");
                    } else if(fileType == 0 ){
                        AppUtils.showError(RequestAmoutActivity.this,"Please upload screenshot");
                    }  else if(fileType == 2 ){
                    } else {
                        submitDetails();
                    }
                }
                else
                    AppUtils.showError_withAction(RequestAmoutActivity.this, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                        @Override
                        public void onActionTapped(@NonNull Flashbar flashbar) {
                            submitDetails();
                        }
                    });
            }
        });

    }

    public void checkPermission() {
        String[] perarr = new String[]{
                android.Manifest.permission.READ_EXTERNAL_STORAGE,
                android.Manifest.permission.WRITE_EXTERNAL_STORAGE,
                android.Manifest.permission.INTERNET,
                android.Manifest.permission.CAMERA,
                android.Manifest.permission.ACCESS_NETWORK_STATE
        };

        mMultipleResults.launch(perarr);
    }

    private ActivityResultLauncher<String[]> mMultipleResults = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(),
            new ActivityResultCallback<Map<String, Boolean>>() {
                @Override
                public void onActivityResult(Map<String, Boolean> result) {
                    if (!result.isEmpty()) {
                        selectImage();
                    } else
                        Toast.makeText(RequestAmoutActivity.this, "Permission Not Granted", Toast.LENGTH_SHORT).show();
                }
            }
    );

    void selectImage(){
        CropImage.activity()
                .setScaleType(CropImageView.ScaleType.FIT_CENTER)
                .setGuidelines(CropImageView.Guidelines.ON)
                .setAspectRatio(16,9)
                .setCropMenuCropButtonTitle("Next")
                .start(RequestAmoutActivity.this);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CropImage.CROP_IMAGE_ACTIVITY_REQUEST_CODE) {
            CropImage.ActivityResult result = CropImage.getActivityResult(data);
            try {
                String image_path = result.getUriFilePath(RequestAmoutActivity.this, true);

                File file = new File(image_path);
                if(file.exists()) {
                    ImageFile = file;
                    Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
                    txtImage.setImageBitmap(bitmap);
                    fileType = 1;
                } else
                    AppUtils.customToast(RequestAmoutActivity.this,"Please select image again...");
            } catch (Exception e) {
                AppUtils.showLog(TAG,e.getMessage());
            }
        }

        switch (requestCode) {
            case CroperinoConfig.REQUEST_TAKE_PHOTO:
                if (resultCode == RESULT_OK) {
//                     Parameters of runCropImage = File, Activity Context, Image is Scalable or Not, Aspect Ratio X, Aspect Ratio Y, Button Bar Color, Background Color
                    Croperino.runCropImage(CroperinoFileUtil.getTempFile(), RequestAmoutActivity.this, false, 0, 0, R.color.font_color, R.color.white);
                }
                break;
            case CroperinoConfig.REQUEST_PICK_FILE:
                if (resultCode == RESULT_OK) {
                    CroperinoFileUtil.newGalleryFile(data, RequestAmoutActivity.this);
                    Croperino.runCropImage(CroperinoFileUtil.getTempFile(), RequestAmoutActivity.this, false, 0, 0, R.color.font_color, R.color.white);
                }
                break;
            case CroperinoConfig.REQUEST_CROP_PHOTO:
                if (resultCode == RESULT_OK) {
                    Uri uri = Uri.fromFile(CroperinoFileUtil.getTempFile());
                    txtImage.setImageURI(uri);
                }
        }

    }

    @Override
    protected void onResume() {
        super.onResume();
        getDetails();
    }

    public void getDetails() {
        if(cd.isConnectingToInternet()) {
            progressDialog.show();
            String url = Constant.base_url + Constant.getVersion;
            AppUtils.showLog(TAG, "" + url);
            StringRequest request = new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    progressDialog.dismiss();
                    try {
                        JSONObject json = new JSONObject(response); // Parse the main JSON object
                        JSONObject dataObject = json.getJSONObject("data"); // Extract the "data" object
                        String paymentDetails = dataObject.getString("paymentDetails");
                        JSONArray jsonArray = new JSONArray(paymentDetails);
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            String qrcode = jsonObject.getString("qrcode");
                            String upi = jsonObject.getString("upi");
                            String name = jsonObject.getString("name");
                            upiname.setText(name);
                            upiid.setText(upi);
                            Picasso.get().load(qrcode).into(qrImage);


                            upiid.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                                    clipboard.setText(upi);
                                    AppUtils.customToast(RequestAmoutActivity.this, "Copied to clipboard");
                                }
                            });
                        }
                        Log.d("API_Response", String.valueOf(jsonArray));
                    } catch (JSONException e) {
                        /*AppUtils.showLog(TAG, e.getMessage());
                        AppUtils.showRetryOption(RequestAmoutActivity.this, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                getDetails();
                            }
                        });*/
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    AppUtils.showLog(TAG, error.getMessage());

                    if (error.networkResponse.statusCode == HttpStatus.SC_UNAUTHORIZED) {
                        session.LogOut();
                        AppUtils.customToast(RequestAmoutActivity.this, "Session Timeout!!");
                        startActivity(new Intent(RequestAmoutActivity.this, LoginActivity.class));
                        finishAffinity();
                    } else {
                       /* AppUtils.showRetryOption(RequestAmoutActivity.this, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                getDetails();
                            }
                        });*/
                    }
                }
            }) {
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> map = new HashMap<>();
                    map.put("Authorization", session.getUserAuth());
                    AppUtils.showLog(TAG, "" + map);
                    return map;
                }
            };
            request.setShouldCache(false);
            request.setRetryPolicy(new DefaultRetryPolicy(0,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_TIMEOUT_MS));
            referenceQueue.add(request);
        } else
            AppUtils.showError_withAction(RequestAmoutActivity.this, "No Internet connection", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    getDetails();
                }
            });
    }


    void submitDetails(){
        progressDialog.show();
        String url = Constant.base_url + Constant.pastAddCash;
        AppUtils.showLog(TAG,url);
        VolleyMultipartRequest request = new VolleyMultipartRequest(Request.Method.POST, url,
                new Response.Listener<NetworkResponse>() {
                    @Override
                    public void onResponse(NetworkResponse res) {
                        progressDialog.dismiss();
                        String response = null;
                        try {
                            response = new String(res.data, HttpHeaderParser.parseCharset(res.headers));
                        } catch (UnsupportedEncodingException e) {
                            throw new RuntimeException(e);
                        }
                        AppUtils.showLog(TAG, response);
                        try {
                            JSONObject object = new JSONObject(response);
                            if (object.getBoolean("status")) {
                                AppUtils.showSuccess(RequestAmoutActivity.this,object.getString("message"));
                                fileType = 2;
                                new Handler().postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        // Inside your current activity
                                        Intent intent = new Intent(RequestAmoutActivity.this, TransactionHistoryActivity.class);
                                        startActivity(intent);
                                        finish(); // Finish the current activity
                                    }
                                }, 2000); // 2000 milliseconds = 2 seconds
                            } else
                                AppUtils.showError(RequestAmoutActivity.this,object.getString("message"));
                        } catch (JSONException e) {
                            /*AppUtils.showLog(TAG, e.getMessage());
                            AppUtils.showRetryOption(RequestAmoutActivity.this, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    submitDetails();
                                }
                            });*/
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progressDialog.dismiss();
                AppUtils.showLog(TAG, error.getMessage());
                AppUtils.showLog(TAG, error.toString());

                if (error.networkResponse != null && error.networkResponse.statusCode == HttpStatus.SC_UNAUTHORIZED) {
                    AppUtils.customToast(RequestAmoutActivity.this, "Session timeout...");
                    session.LogOut();
                    startActivity(new Intent(RequestAmoutActivity.this, LoginActivity.class));
                    (RequestAmoutActivity.this).finishAffinity();
                } else
                    AppUtils.showRetryOption(RequestAmoutActivity.this, new DialogInterface.OnClickListener() {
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
                params.put("typename", "deposit");
                params.put("amount", amtadd);
                params.put("userTransactionId", txt.getText().toString());
                AppUtils.showLog("params", params.toString());
                return params;
            }

            protected Map<String, DataPart> getByteData() {
                Map<String, DataPart> params = new HashMap<>();
                params.put("image", new VolleyMultipartRequest.DataPart("image.png", convertToByte(ImageFile.getAbsolutePath()), "image/jpg"));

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

    public byte[] convertToByte(String path) {
        File file = new File(path);
        byte[] b = new byte[(int) file.length()];
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            fileInputStream.read(b);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e1) {
            e1.printStackTrace();
        }
        return b;
    }

}
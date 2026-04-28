package com.sp.force11.Activity;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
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
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class EditProfileActivity extends AppCompatActivity {

    File ImageFile;

    UserSessionManager session;
    ConnectionDetector cd;
    RequestQueue requestQueue;
    ProgressDialog progressDialog;
    String TAG = EditProfileActivity.this.getClass().getSimpleName();

    EditText teamName,name,mobileNumber,emailAddress,pincode;
    CircleImageView userImage;
    ImageView editImage;
    TextView btnSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        findViewById(R.id.back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        TextView title = findViewById(R.id.title);
        title.setText("Edit Profile");

        session = new UserSessionManager(this);
        cd = new ConnectionDetector(this);
        requestQueue = Volley.newRequestQueue(this);
        progressDialog = AppUtils.getProgressDialog(this);

        teamName = findViewById(R.id.teamName);
        name = findViewById(R.id.name);
        mobileNumber = findViewById(R.id.mobileNumber);
        emailAddress = findViewById(R.id.emailAddress);
        pincode = findViewById(R.id.pincode);
        btnSubmit = findViewById(R.id.btnSubmit);

        userImage = findViewById(R.id.userImage);
        editImage = findViewById(R.id.editImage);

        teamName.setEnabled(!session.isTeamNameEdited());

        editImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkPermission();
            }
        });

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(valid()){
                    if(cd.isConnectingToInternet())
                        submitDetails();
                    else
                        AppUtils.showError_withAction(EditProfileActivity.this, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                            @Override
                            public void onActionTapped(@NonNull Flashbar flashbar) {
                                submitDetails();
                            }
                        });
                }
            }
        });

        teamName.setText(session.getTeamName());
        name.setText(session.getUserName());
        emailAddress.setText(session.getEmailAddress());
        mobileNumber.setText(session.getMobileNumber());
        pincode.setText(session.getPinCode());
        if(!session.getUserImage().equals(""))
            Picasso.get().load(session.getUserImage()).into(userImage);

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
                        Toast.makeText(EditProfileActivity.this, "Permission Not Granted", Toast.LENGTH_SHORT).show();
                }
            }
    );

    void selectImage(){
        CropImage.activity()
                .setScaleType(CropImageView.ScaleType.FIT_CENTER)
                .setGuidelines(CropImageView.Guidelines.ON)
                .setAspectRatio(1,1)
                .setCropShape(CropImageView.CropShape.OVAL)
                .setCropMenuCropButtonTitle("Next")
                .start(this);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CropImage.CROP_IMAGE_ACTIVITY_REQUEST_CODE) {
            CropImage.ActivityResult result = CropImage.getActivityResult(data);
            try {
                String image_path = result.getUriFilePath(EditProfileActivity.this, true);

                File file = new File(image_path);
                if(file.exists()) {
                    ImageFile = file;
                    Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
                    userImage.setImageBitmap(bitmap);

                    UploadImage();

                } else
                    AppUtils.customToast(EditProfileActivity.this,"Please select image again...");
            } catch (Exception e) {
                AppUtils.showLog(TAG,e.getMessage());
            }
        }

        switch (requestCode) {
            case CroperinoConfig.REQUEST_TAKE_PHOTO:
                if (resultCode == RESULT_OK) {
//                     Parameters of runCropImage = File, Activity Context, Image is Scalable or Not, Aspect Ratio X, Aspect Ratio Y, Button Bar Color, Background Color
                    Croperino.runCropImage(CroperinoFileUtil.getTempFile(), EditProfileActivity.this, false, 0, 0, R.color.font_color, R.color.white);
                }
                break;
            case CroperinoConfig.REQUEST_PICK_FILE:
                if (resultCode == RESULT_OK) {
                    CroperinoFileUtil.newGalleryFile(data, EditProfileActivity.this);
                    Croperino.runCropImage(CroperinoFileUtil.getTempFile(), EditProfileActivity.this, false, 0, 0, R.color.font_color, R.color.white);
                }
                break;
            case CroperinoConfig.REQUEST_CROP_PHOTO:
                if (resultCode == RESULT_OK) {
                    Uri uri = Uri.fromFile(CroperinoFileUtil.getTempFile());
                    userImage.setImageURI(uri);
                }
        }

    }

    boolean valid(){
        boolean valid = true;

        if(!session.isTeamNameEdited()) {
            if(!AppUtils.isValidTeamName(teamName.getText().toString())){
                teamName.setError("Please enter valid team name");
                valid = false;
            } else teamName.setError(null);
        }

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
                                session.setTeamName_edited(true);
                                teamName.setEnabled(false);
                                AppUtils.showSuccess(EditProfileActivity.this,object.getString("message"));
                                session.setUserName(name.getText().toString());
                                session.setMobileNumber(mobileNumber.getText().toString());
                                session.setEmailAddress(emailAddress.getText().toString());
                                session.setPinCode(pincode.getText().toString());
                            } else
                                AppUtils.showError(EditProfileActivity.this,object.getString("message"));
                        } catch (JSONException e) {
                            AppUtils.showLog(TAG, e.getMessage());
                            AppUtils.showRetryOption(EditProfileActivity.this, new DialogInterface.OnClickListener() {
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
                    AppUtils.customToast(EditProfileActivity.this, "Session timeout...");
                    session.LogOut();
                    startActivity(new Intent(EditProfileActivity.this, LoginActivity.class));
                    finishAffinity();
                } else
                    AppUtils.showRetryOption(EditProfileActivity.this, new DialogInterface.OnClickListener() {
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
                if(!session.isTeamNameEdited())
                    params.put("team", teamName.getText().toString());
                params.put("username", name.getText().toString());
                params.put("email", emailAddress.getText().toString());
                params.put("mobile", mobileNumber.getText().toString());
                params.put("pincode", pincode.getText().toString());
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

    void UploadImage(){
        if(cd.isConnectingToInternet()){
            progressDialog.show();
            String url = Constant.base_url+Constant.imageUploadUser;
            AppUtils.showLog("Url", url);
            VolleyMultipartRequest request = new VolleyMultipartRequest(Request.Method.POST, url,
                    new Response.Listener<NetworkResponse>() {
                        @Override
                        public void onResponse(NetworkResponse res) {
                            progressDialog.dismiss();
                            String response = null;
                            try {
                                response = new String(res.data, HttpHeaderParser.parseCharset(res.headers));
                                JSONObject jsonObject = new JSONObject(response);
                                if(jsonObject.getBoolean("status")) {
                                    JSONObject data = jsonObject.getJSONObject("data");
                                    session.setUserImage(data.getString("image_url"));
                                    Picasso.get().load(session.getUserImage()).into(userImage);
                                    AppUtils.showSuccess(EditProfileActivity.this, jsonObject.getString("message"));
                                } else
                                    AppUtils.showError(EditProfileActivity.this,jsonObject.getString("message"));
                            } catch (UnsupportedEncodingException | JSONException e) {
                                AppUtils.showLog(TAG, e.getMessage());
                                AppUtils.showLog(TAG, e.toString());
                                AppUtils.showRetryOption(EditProfileActivity.this, new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        submitDetails();
                                    }
                                });
                            }
                            AppUtils.showLog(TAG, response);
                        }
                    }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    progressDialog.dismiss();
                    AppUtils.showLog(TAG, error.getMessage());
                    AppUtils.showLog(TAG, error.toString());

                    if (error.networkResponse != null && error.networkResponse.statusCode == HttpStatus.SC_UNAUTHORIZED) {
                        AppUtils.customToast(EditProfileActivity.this, "Session timeout...");
                        session.LogOut();
                        startActivity(new Intent(EditProfileActivity.this, LoginActivity.class));
                        finishAffinity();
                    } else
                        AppUtils.showRetryOption(EditProfileActivity.this, new DialogInterface.OnClickListener() {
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
                    params.put("typename", "uploads");
                    AppUtils.showLog("params", params.toString());
                    return params;
                }

                protected Map<String, DataPart> getByteData() {
                    Map<String, DataPart> params = new HashMap<>();
                    params.put("image", new VolleyMultipartRequest.DataPart("front_image.png", convertToByte(ImageFile.getAbsolutePath()), "image/jpg"));
                    return params;
                }

            };
            request.setShouldCache(false);
            request.setRetryPolicy(new DefaultRetryPolicy(
                    0,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(request);
        } else
            AppUtils.showError_withAction(EditProfileActivity.this, "No Internet Connection!!", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    UploadImage();
                }
            });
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
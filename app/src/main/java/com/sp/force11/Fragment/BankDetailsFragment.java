package com.sp.force11.Fragment;

import static android.app.Activity.RESULT_OK;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.NetworkResponse;
import com.canhub.cropper.CropImage;
import com.canhub.cropper.CropImageView;
import com.mikelau.croperino.Croperino;
import com.mikelau.croperino.CroperinoConfig;
import com.mikelau.croperino.CroperinoFileUtil;
import com.sp.force11.Utils.VolleyMultipartRequest;
import com.squareup.picasso.Picasso;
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
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.Constant;
import com.sp.force11.Utils.UserSessionManager;

import org.apache.http.HttpStatus;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class BankDetailsFragment extends Fragment {

    Context context;

    UserSessionManager session;
    ConnectionDetector cd;
    RequestQueue requestQueue;
    int fileType = 0;

    File frontImageFile;

    LinearLayout frontImageLL;

    ImageView frontImage;
    ProgressDialog progressDialog;
    String TAG = BankDetailsFragment.class.getSimpleName();

    TextView savingAccount,currentAccount;
    EditText name,accountNumber,confirmAccountNumber,ifsc;
    TextView btnSubmit;
    String accountType = "";
    TextView rejectedDetails;

    public BankDetailsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v = inflater.inflate(R.layout.fragment_bank_details, container, false);
        context = getActivity();

        session = new UserSessionManager(context);
        cd = new ConnectionDetector(context);
        requestQueue = Volley.newRequestQueue(context);
        progressDialog = AppUtils.getProgressDialog(context);

        savingAccount = v.findViewById(R.id.savingAccount);
        currentAccount = v.findViewById(R.id.currentAccount);
        rejectedDetails = v.findViewById(R.id.rejectedDetails);


        frontImage = v.findViewById(R.id.bFrontImage);


        frontImageLL = v.findViewById(R.id.bFrontImageLL);

        frontImageLL.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                fileType = 1;
                checkPermission();
            }
        });



        savingAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reset();
                savingAccount.setTextColor(context.getColor(R.color.white));
                savingAccount.setBackground(context.getDrawable(R.drawable.gradient_button));

                accountType = "Saving";
            }
        });

        currentAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reset();
                currentAccount.setTextColor(context.getColor(R.color.white));
                currentAccount.setBackground(context.getDrawable(R.drawable.gradient_button));

                accountType = "Current";
            }
        });

        savingAccount.setTextColor(context.getColor(R.color.white));
        savingAccount.setBackground(context.getDrawable(R.drawable.gradient_button));

        accountType = "Saving";

        name = v.findViewById(R.id.name);
        accountNumber = v.findViewById(R.id.accountNumber);
        confirmAccountNumber = v.findViewById(R.id.confirmAccountNumber);
        ifsc = v.findViewById(R.id.ifsc);

        btnSubmit = v.findViewById(R.id.btnSubmit);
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

        if(cd.isConnectingToInternet())
            getbankdetails();
        else
            AppUtils.showError_withAction(context, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    getbankdetails();
                }
            });

        return v;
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
                        Toast.makeText(context, "Permission Not Granted", Toast.LENGTH_SHORT).show();
                }
            }
    );

    void selectImage(){
        CropImage.activity()
                .setScaleType(CropImageView.ScaleType.FIT_CENTER)
                .setGuidelines(CropImageView.Guidelines.ON)
                .setAspectRatio(16,9)
                .setCropMenuCropButtonTitle("Next")
                .start(getContext(),this);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CropImage.CROP_IMAGE_ACTIVITY_REQUEST_CODE) {
            CropImage.ActivityResult result = CropImage.getActivityResult(data);
            try {
                String image_path = result.getUriFilePath(context, true);

                File file = new File(image_path);
                if(file.exists()) {
                    if (fileType == 1) {
                        frontImageFile = file;
                        Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
                        frontImage.setImageBitmap(bitmap);
                    }
                } else
                    AppUtils.customToast(context,"Please select image again...");
            } catch (Exception e) {
                AppUtils.showLog(TAG,e.getMessage());
            }
        }

        switch (requestCode) {
            case CroperinoConfig.REQUEST_TAKE_PHOTO:
                if (resultCode == RESULT_OK) {
//                     Parameters of runCropImage = File, Activity Context, Image is Scalable or Not, Aspect Ratio X, Aspect Ratio Y, Button Bar Color, Background Color
                    Croperino.runCropImage(CroperinoFileUtil.getTempFile(), (Activity) context, false, 0, 0, R.color.font_color, R.color.white);
                }
                break;
            case CroperinoConfig.REQUEST_PICK_FILE:
                if (resultCode == RESULT_OK) {
                    CroperinoFileUtil.newGalleryFile(data, (Activity) context);
                    Croperino.runCropImage(CroperinoFileUtil.getTempFile(), (Activity) context, false, 0, 0, R.color.font_color, R.color.white);
                }
                break;
            case CroperinoConfig.REQUEST_CROP_PHOTO:
                if (resultCode == RESULT_OK) {
                    Uri uri = Uri.fromFile(CroperinoFileUtil.getTempFile());
                    if(fileType == 1)
                        frontImage.setImageURI(uri);

                }
        }

    }


    void reset() {
        savingAccount.setTextColor(context.getColor(R.color.black));
        currentAccount.setTextColor(context.getColor(R.color.black));

        savingAccount.setBackground(context.getDrawable(R.drawable.edit_bg));
        currentAccount.setBackground(context.getDrawable(R.drawable.edit_bg));
    }

    boolean valid(){
        boolean valid = true;

        if(name.getText().toString().length() < 3){
            name.setError("Please enter valid name");
            valid = false;
        } else name.setError(null);

        if(accountNumber.getText().toString().length() < 6){
            valid = false;
            accountNumber.setError("Please enter valid account number");
        } else accountNumber.setError(null);

        if(!accountNumber.getText().toString().equals(confirmAccountNumber.getText().toString())) {
            valid = false;
            confirmAccountNumber.setError("Account number & confirm account number doesn't matched");
        } else confirmAccountNumber.setError(null);

        if(!AppUtils.isValidIFSC(ifsc.getText().toString())){
            valid = false;
            ifsc.setError("Please enter valid IFSC Code");
        } else ifsc.setError(null);

        return valid;
    }

    void submitDetails() {
        progressDialog.show();
        String url = Constant.base_url + Constant.BankRequest;
        AppUtils.showLog("Url", url);

        VolleyMultipartRequest request = new VolleyMultipartRequest(Request.Method.POST, url,
                new Response.Listener<NetworkResponse>() {
                    @Override
                    public void onResponse(NetworkResponse response) {
                        Log.d("accType", "onResponse: "+accountType);
                        progressDialog.dismiss();
                        try {
                            String jsonResponse = new String(response.data);
                            JSONObject object = new JSONObject(jsonResponse);
                            if (object.getBoolean("success")) {
                                AppUtils.showSuccess(context, object.getString("message"));
                                if (object.getString("message").equals("Your bank account request has been submitted successfully.")) {
                                    session.setBankVerified(0);
                                    getbankdetails();
                                }
                            } else {
                                AppUtils.showError(context, object.getString("message"));
                            }
                        } catch (JSONException e) {
                            AppUtils.showLog(TAG, e.getMessage()+ "error");
                            AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    submitDetails();
                                }
                            });
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        progressDialog.dismiss();
                        AppUtils.showLog(TAG, error.getMessage()+"error");
                        AppUtils.showLog(TAG, error.toString()+"error");

                        if (error.networkResponse != null && error.networkResponse.statusCode == HttpStatus.SC_UNAUTHORIZED) {
                            AppUtils.customToast(context, "Session timeout...");
                            session.LogOut();
                            startActivity(new Intent(context, LoginActivity.class));
                            ((Activity) context).finishAffinity();
                        } else {
                            AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    submitDetails();
                                }
                            });
                        }
                    }
                }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap<>();
                params.put("typename", "bank");
                params.put("type", accountType);
                params.put("accountholder", name.getText().toString());
                params.put("accno", accountNumber.getText().toString());
                params.put("confirm_accno", confirmAccountNumber.getText().toString());
                params.put("ifsc", ifsc.getText().toString());
                AppUtils.showLog("params", params.toString());
                return params;
            }

            protected Map<String, DataPart> getByteData() {
                Map<String, DataPart> params = new HashMap<>();
                params.put("image", new VolleyMultipartRequest.DataPart("front_image.png", convertToByte(frontImageFile.getAbsolutePath()), "image/jpg"));
                //params.put("back", new VolleyMultipartRequest.DataPart("back_image.png", convertToByte(backImageFile.getAbsolutePath()), "image/jpg"));

                return params;
            }

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> header = new HashMap<>();
                header.put("Authorization", session.getUserAuth());
                AppUtils.showLog("header", header.toString());
                return header;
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


    void getbankdetails(){
        progressDialog.show();
        String url = Constant.base_url+Constant.GetBankDetails;
        AppUtils.showLog("Url", url);
        StringRequest request = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @SuppressLint("ResourceAsColor")
                    @Override
                    public void onResponse(String response) {
                        progressDialog.dismiss();
                        AppUtils.showLog(TAG, response);
                        try {
                            JSONObject object = new JSONObject(response);
                            if (object.getBoolean("status")) {
                                JSONObject data = object.getJSONObject("data");
                                frontImageLL.setEnabled(false);
                                /*backImageLL.setEnabled(false);*/
                                Picasso.get().load(data.getString("image")).into(frontImage);
                                name.setText(data.getString("accountholdername"));
                                accountNumber.setText(data.getString("accno"));
                                confirmAccountNumber.setText(data.getString("confirm_accno"));
                                ifsc.setText(data.getString("ifsc"));

                                if(data.getString("type").equals("Saving")){
                                    reset();
                                    savingAccount.setTextColor(context.getColor(R.color.white));
                                    savingAccount.setBackground(context.getDrawable(R.drawable.gradient_button));
                                } else {
                                    reset();
                                    currentAccount.setTextColor(context.getColor(R.color.black));
                                    currentAccount.setBackground(context.getDrawable(R.drawable.gradient_button));
                                }


                                if(session.getBankVerified() == 1 || session.getBankVerified() == 0){
                                    currentAccount.setEnabled(false);
                                    savingAccount.setEnabled(false);
                                    name.setEnabled(false);
                                    accountNumber.setEnabled(false);
                                    confirmAccountNumber.setEnabled(false);
                                    ifsc.setEnabled(false);
                                    btnSubmit.setVisibility(View.GONE);
                                }

                                if(session.getBankVerified() == 0){
                                    rejectedDetails.setVisibility(View.VISIBLE);
                                    rejectedDetails.setText("Your details sent for verification");
                                    rejectedDetails.setTextColor(context.getColor(R.color.green_color));
                                }
                                if(session.getBankVerified() == 2){
                                    rejectedDetails.setVisibility(View.VISIBLE);
                                }


                            }
                        } catch (JSONException e) {
                            AppUtils.showLog(TAG, e.getMessage());
                            AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    getbankdetails();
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
                            getbankdetails();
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
        request.setRetryPolicy(new DefaultRetryPolicy(
                0,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(request);
    }

}
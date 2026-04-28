package com.sp.force11.Fragment;

import static android.app.Activity.RESULT_OK;


import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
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
import android.widget.DatePicker;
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
import com.sp.force11.Activity.LoginActivity;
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
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class IDProofFragment extends Fragment {

    Context context;

    UserSessionManager session;
    ConnectionDetector cd;
    RequestQueue requestQueue;
    ProgressDialog progressDialog;
    String TAG = IDProofFragment.class.getSimpleName();

    TextView panCard, aadharCard, voterID;
    LinearLayout frontImageLL, backImageLL;
    ImageView frontImage, backImage;
    TextView btnSubmit;

    String documentType;
    File frontImageFile, backImageFile;
    int fileType = 0;
    TextView rejectedDetails;

    String dob1 = "";
    TextView dob;
    EditText etName;
    EditText etPanNumber;

    String panNumber,name;

    public IDProofFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v = inflater.inflate(R.layout.fragment_i_d_proof, container, false);
        context = getActivity();

        session = new UserSessionManager(context);
        cd = new ConnectionDetector(context);
        requestQueue = Volley.newRequestQueue(context);
        progressDialog = AppUtils.getProgressDialog(context);

        panCard = v.findViewById(R.id.panCard);
        aadharCard = v.findViewById(R.id.aadharCard);
        voterID = v.findViewById(R.id.voterID);
        rejectedDetails = v.findViewById(R.id.rejectedDetails);

        panCard.setTextColor(context.getColor(R.color.black));
        panCard.setBackground(context.getDrawable(R.drawable.gradient_button));

        documentType = "PAN";

        panCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reset();
                panCard.setTextColor(context.getColor(R.color.black));
                panCard.setBackground(context.getDrawable(R.drawable.gradient_button));

                documentType = "PAN";
            }
        });

        dob = v.findViewById(R.id.dob);
        dob.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PickDate(dob);
            }
        });

        etName = v.findViewById(R.id.name);
        etPanNumber = v.findViewById(R.id.panNumber);
        Log.d("TAG", "onCreateView: " + name);
        Log.d("TAG", "onCreateView: " + panNumber);
        Log.d("TAG", "onCreateView: " + dob);


        /*aadharCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reset();
                aadharCard.setTextColor(context.getColor(R.color.black));
                aadharCard.setBackground(context.getDrawable(R.drawable.gradient_button));

                documentType = "AADHAAR";
            }
        });*/

        /*voterID.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reset();
                voterID.setTextColor(context.getColor(R.color.black));
                voterID.setBackground(context.getDrawable(R.drawable.gradient_button));

                documentType = "VOTERID";
            }
        });*/

        frontImage = v.findViewById(R.id.frontImage);
        backImage = v.findViewById(R.id.backImage);

        frontImageLL = v.findViewById(R.id.frontImageLL);
        backImageLL = v.findViewById(R.id.backImageLL);

        frontImageLL.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                fileType = 1;
                checkPermission();
            }
        });

        backImageLL.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                fileType = 2;
                checkPermission();
            }
        });

        btnSubmit = v.findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {



                panNumber = etPanNumber.getText().toString().trim();
                name = etName.getText().toString().trim();
                panNumber = etPanNumber.getText().toString().trim();

                Log.d("TAG", "onCreateView: " + name);
                Log.d("TAG", "onCreateView: " + panNumber);
                Log.d("TAG", "onCreateView: " + dob);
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
        });

        if(cd.isConnectingToInternet())
            getIDDetails();
        else
            AppUtils.showError_withAction(context, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    getIDDetails();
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
                    } else {
                        backImageFile = file;
                        Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
                        backImage.setImageBitmap(bitmap);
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
                    else
                        backImage.setImageURI(uri);
                }
        }

    }

    void reset() {
        panCard.setTextColor(context.getColor(R.color.blue_text_color));
        aadharCard.setTextColor(context.getColor(R.color.blue_text_color));
        voterID.setTextColor(context.getColor(R.color.blue_text_color));

        panCard.setBackground(context.getDrawable(R.drawable.edit_bg));
        aadharCard.setBackground(context.getDrawable(R.drawable.edit_bg));
        voterID.setBackground(context.getDrawable(R.drawable.edit_bg));
    }


    /**
     *  Api to submit the ID Proof
     *  1. PAN Card
     *  2. Aadhar Card
     *  3. Voter ID
     *
     *  */

    void submitDetails(){
        progressDialog.show();
        String url = Constant.base_url + Constant.uploadIdProof;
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
                                AppUtils.showSuccess(context,object.getString("message"));
                                if(object.getString("message").equals("Your idProof details has been updated.")){
                                    session.setPANVerified(0);
                                }
                                getIDDetails();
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
                params.put("typename", "pancard");
                params.put("type", documentType);
                params.put("comment","this");

                // Add PAN details
                params.put("pannumber", panNumber); // Replace with your actual PAN number variable
                params.put("dob", dob1); // Replace with your actual DoB variable (format: yyyy-mm-dd)
                params.put("panname", name); // Replace with your actual PAN name variable

                AppUtils.showLog("params", params.toString());

                Log.d("TAG", "onCreateView: " + name);
                Log.d("TAG", "onCreateView: " + panNumber);
                Log.d("TAG", "onCreateView: " + dob);
                return params;
            }

            protected Map<String, DataPart> getByteData() {
                Map<String, DataPart> params = new HashMap<>();
                params.put("image", new VolleyMultipartRequest.DataPart("front_image.png", convertToByte(frontImageFile.getAbsolutePath()), "image/jpg"));
                //params.put("back", new VolleyMultipartRequest.DataPart("back_image.png", convertToByte(backImageFile.getAbsolutePath()), "image/jpg"));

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

    void getIDDetails(){

        progressDialog.show();
        String url = Constant.base_url+Constant.getIdProofDetails;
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


                                if(data.getString("type").equals("pancard")){
                                    reset();
                                    panCard.setTextColor(context.getColor(R.color.black));
                                    panCard.setBackground(context.getDrawable(R.drawable.gradient_button));
                                }
                                if(session.getPANVerified() == 1 || session.getPANVerified() == 0){
                                    panCard.setEnabled(false);


                                    frontImageLL.setEnabled(false);
                                    /*backImageLL.setEnabled(false);*/
                                    Picasso.get().load(data.getString("image")).into(frontImage);
                                    String panName = data.getString("panname"); // Getting the pan name from the data object
                                    etName.setText(panName); // Setting the pan name into the EditText
                                    etName.setEnabled(false);
                                    String panNumber = data.getString("pannumber"); // Getting the PAN number
                                    etPanNumber.setText(panNumber); // Setting the PAN number into the EditText
                                    etPanNumber.setEnabled(false);
                                    String panDOB = data.getString("pandob"); // Getting the date of birth from the PAN details
                                    dob.setText(panDOB); // Setting the date of birth into the EditText
                                    dob.setEnabled(false);
                                    btnSubmit.setVisibility(View.GONE);
                                }


                                if(session.getPANVerified() == 0){
                                    rejectedDetails.setVisibility(View.VISIBLE);
                                    rejectedDetails.setText("Your details sent for verification");
                                    rejectedDetails.setTextColor(context.getColor(R.color.green_color));
                                }
                                if(session.getPANVerified() == 2){
                                    rejectedDetails.setVisibility(View.VISIBLE);
                                }
                            }
                        } catch (JSONException e) {
                            AppUtils.showLog(TAG, e.getMessage());
                            AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    getIDDetails();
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
                            getIDDetails();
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

    public void PickDate(final TextView t) {
        Calendar mcurrentDate = Calendar.getInstance();
        int mYear = mcurrentDate.get(Calendar.YEAR);
        int mMonth = mcurrentDate.get(Calendar.MONTH);
        int mDay = mcurrentDate.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog mDatePicker = new DatePickerDialog(context,R.style.datePickerTheme, new DatePickerDialog.OnDateSetListener() {

            public void onDateSet(DatePicker datepicker, int selectedyear, int selectedmonth, int selectedday) {
                dob1 = selectedyear+ "-" +(selectedmonth + 1)+ "-" + selectedday ;

                Date date1;
                String date2 = null;
                try {
                    DateFormat d1 = new SimpleDateFormat("yyyy-MM-dd");
                    date1 = d1.parse(dob1);
                    DateFormat d2 = new SimpleDateFormat("yyyy-MM-dd");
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

}
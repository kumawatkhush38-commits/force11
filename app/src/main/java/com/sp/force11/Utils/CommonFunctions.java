package com.sp.force11.Utils;

import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.sp.force11.Activity.LoginActivity;
import com.sp.force11.Activity.NotificationActivity;
import com.sp.force11.Activity.OverFantasy.CreateOversTeamActivity;
import com.sp.force11.Activity.WalletActivity;
import com.sp.force11.Fragment.WalletFragment;
import com.sp.force11.Pojo.Overs.Questions;
import com.sp.force11.R;

import org.apache.http.HttpStatus;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class CommonFunctions {

    public static void CheckBalance_overFantasy(Context context, String challenge_id, ArrayList<Questions> questions_list, String TAG){
        ProgressDialog progressDialog = AppUtils.getProgressDialog(context);
        progressDialog.show();

        UserSessionManager session = new UserSessionManager(context);
        RequestQueue requestQueue = Volley.newRequestQueue(context);

        String url = Constant.base_url+Constant.getBalance_overs+"?matchchallengeid="+challenge_id;
        AppUtils.showLog(TAG,url);
        StringRequest request = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        AppUtils.showLog(TAG,response);
                        progressDialog.dismiss();
                        try{
                            Dialog d = new Dialog(context);
                            d.setContentView(R.layout.dialog_contest_join);

                            JSONObject jsonObject = new JSONObject(response);
                            JSONObject data = jsonObject.getJSONObject("data");

                            TextView entryFee = d.findViewById(R.id.entryFee);
                            entryFee.setText("₹ "+data.getString("entryfee"));

                            TextView cashBonus = d.findViewById(R.id.cashBonus);
                            cashBonus.setText("₹ "+data.getString("bonus"));

                            CheckBox termsCC = d.findViewById(R.id.termsCC);

                            double toPayAmount = data.getDouble("entryfee") - data.getDouble("bonus");
                            double differencePayment = data.getDouble("usablebalance") -  data.getDouble("entryfee");

                            d.findViewById(R.id.close).setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    d.dismiss();
                                }
                            });

                            TextView toPay = d.findViewById(R.id.toPay);
                            toPay.setText("₹ "+toPayAmount);

                            Button btnJoinContest = d.findViewById(R.id.btnJoinContest);
                            btnJoinContest.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    if(termsCC.isChecked()) {
                                        d.dismiss();
                                        if (differencePayment > 0) {
                                            context.startActivity(
                                                    new Intent(context, CreateOversTeamActivity.class)
                                                            .putParcelableArrayListExtra("questions",questions_list)
                                            );
                                        } else {
                                            context.startActivity(new Intent(context, WalletFragment.class));
                                        }
                                    } else
                                        AppUtils.customToast(context,"Please accept terms & conditions first");
                                }
                            });

                            d.setCancelable(false);
                            d.getWindow().setBackgroundDrawable(new ColorDrawable(context.getColor(R.color.transparent)));
                            d.getWindow().setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                            d.show();
                        } catch (Exception error){
                            AppUtils.showLog(TAG, error.getMessage());
                            AppUtils.showLog(TAG, error.toString());

                            AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    CheckBalance_overFantasy(context, challenge_id, questions_list, TAG);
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
                    context.startActivity(new Intent(context, LoginActivity.class));
                    ((Activity)context).finishAffinity();
                } else
                    AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            CheckBalance_overFantasy(context, challenge_id, questions_list, TAG);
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

    public static void JoinContest_Overs(Context context, String selectedTeams, String challenge_id, String overId, JSONArray answers,String TAG){
        ProgressDialog progressDialog = AppUtils.getProgressDialog(context);
        progressDialog.show();

        UserSessionManager session = new UserSessionManager(context);
        RequestQueue requestQueue = Volley.newRequestQueue(context);

        String url = Constant.base_url+Constant.joinContest_overs;
        AppUtils.showLog(TAG,url);

        JSONObject params = new JSONObject();
        try {
            params.put("matchchallengeid",challenge_id);
            params.put("jointeamid",selectedTeams);
            params.put("overId",overId);
            params.put("answers",answers);
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        AppUtils.showLog("Params", params.toString());

        JsonObjectRequest request = new JsonObjectRequest( url,params,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject object) {
                        progressDialog.dismiss();
                        AppUtils.showLog(TAG,"response : "+object);
                        try{
                            if(object.getBoolean("success")){
                                ((Activity)context).finish();
                            } else
                                AppUtils.showError(context,object.getString("message"));
                        } catch (Exception error){
                            AppUtils.showLog(TAG, error.getMessage());
                            AppUtils.showLog(TAG, error.toString());

                            AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    JoinContest_Overs(context, selectedTeams, challenge_id, overId, answers, TAG);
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
                            AppUtils.customToast(context, "Session timeout...");
                            session.LogOut();
                            context.startActivity(new Intent(context, LoginActivity.class));
                            ((Activity)context).finishAffinity();
                        } else
                            AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    JoinContest_Overs(context, selectedTeams, challenge_id, overId, answers, TAG);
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

    public static void CheckBalance(Context context, String challenge_id, String teamId,
                                    RequestQueue requestQueue,UserSessionManager session,String TAG, boolean toFinish){
        ProgressDialog progressDialog = AppUtils.getProgressDialog(context);
        progressDialog.show();
        String url = Constant.base_url+Constant.getBalance+"?matchchallengeid="+challenge_id;
        AppUtils.showLog(TAG,url);
        StringRequest request = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        AppUtils.showLog(TAG,response);
                        progressDialog.dismiss();
                        try{
                            Dialog d = new Dialog(context);
                            d.setContentView(R.layout.dialog_contest_join);

                            JSONObject jsonObject = new JSONObject(response);
                            JSONObject data = jsonObject.getJSONObject("data");
                            String inputString = teamId;

                            String[] substrings = inputString.split(",");
                            Toast.makeText(context, substrings.length+"", Toast.LENGTH_SHORT).show();
                            TextView entryFee = d.findViewById(R.id.entryFee);

                            double toPayAmount;
                            double differencePayment;
                            if(substrings.length > 1){
                                entryFee.setText("₹ "+(data.getInt("entryfee")*substrings.length));
                                toPayAmount = data.getDouble("entryfee")*substrings.length - data.getDouble("bonus");
                                differencePayment = data.getDouble("usablebalance") -  data.getDouble("entryfee")*substrings.length;
                            }else {
                                entryFee.setText("₹ " + data.getString("entryfee"));
                                toPayAmount = data.getDouble("entryfee") - data.getDouble("bonus");
                                differencePayment = data.getDouble("usablebalance") -  data.getDouble("entryfee");
                            }

                            TextView cashBonus = d.findViewById(R.id.cashBonus);
                            cashBonus.setText("₹ "+data.getString("bonus"));

                            CheckBox termsCC = d.findViewById(R.id.termsCC);

                            d.findViewById(R.id.close).setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    d.dismiss();
                                }
                            });

                            TextView toPay = d.findViewById(R.id.toPay);
                            toPay.setText("₹ "+toPayAmount);

                            Button btnJoinContest = d.findViewById(R.id.btnJoinContest);
                            btnJoinContest.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    if(termsCC.isChecked()) {
                                        d.dismiss();
                                        if (differencePayment > 0)
                                            JoinContest(context, teamId, challenge_id, requestQueue, session, TAG, toFinish);
                                        else {
                                            context.startActivity(new Intent(context, WalletFragment.class));
                                        }
                                    } else
                                        AppUtils.customToast(context,"Please accept terms & conditions first");
                                }
                            });

                            d.setCancelable(false);
                            d.getWindow().setBackgroundDrawable(new ColorDrawable(context.getColor(R.color.transparent)));
                            d.getWindow().setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                            d.show();
                        } catch (Exception error){
                            AppUtils.showLog(TAG, error.getMessage());
                            AppUtils.showLog(TAG, error.toString());

                            AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    CheckBalance(context, challenge_id, teamId, requestQueue, session, TAG, toFinish);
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
                    context.startActivity(new Intent(context, LoginActivity.class));
                    ((Activity)context).finishAffinity();
                } else
                    AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            CheckBalance(context, challenge_id, teamId, requestQueue, session, TAG, toFinish);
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

    public static void switchTeam(String match_key,Context context, String teamID, String joinID, String challenge_id,
                                  RequestQueue requestQueue, UserSessionManager session,String TAG){
        ProgressDialog progressDialog = AppUtils.getProgressDialog(context);
        progressDialog.show();
        String url = Constant.base_url+Constant.switchTeam;
        AppUtils.showLog(TAG,url);
        StringRequest request = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        progressDialog.dismiss();
                        AppUtils.showLog(TAG,"response : "+response);
                        try{
                            JSONObject object = new JSONObject(response);
                            if(object.getBoolean("success")){
                                AppUtils.customToast(context,object.getString("message"));
                                ((Activity)context).finish();
                            } else
                                AppUtils.showError(context,object.getString("message"));
                        } catch (Exception error){
                            AppUtils.showLog(TAG, error.getMessage());
                            AppUtils.showLog(TAG, error.toString());

                            AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    switchTeam(match_key,context, teamID,joinID, challenge_id, requestQueue, session, TAG);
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
                            AppUtils.customToast(context, "Session timeout...");
                            session.LogOut();
                            context.startActivity(new Intent(context, LoginActivity.class));
                            ((Activity)context).finishAffinity();
                        } else
                            AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    switchTeam(match_key,context, teamID,joinID, challenge_id, requestQueue, session, TAG);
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
                JSONObject switchteam = new JSONObject();
                try {
                    switchteam.put("joinleaugeid",joinID);
                    switchteam.put("newjointeamid",teamID);
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
                JSONArray switchTeamArray = new JSONArray();
                switchTeamArray.put(switchteam);

                HashMap<String,String> params = new HashMap<>();
                params.put("matchkey",match_key);
                params.put("switchteam",switchTeamArray.toString());
                AppUtils.showLog("Params", params.toString());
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

    public static void JoinContest(Context context,String selectedTeams, String challenge_id,RequestQueue requestQueue,
                                   UserSessionManager session,String TAG, boolean toFinish){
        ProgressDialog progressDialog = AppUtils.getProgressDialog(context);
        progressDialog.show();
        String url = Constant.base_url+Constant.joinContest;
        AppUtils.showLog(TAG,url);
        StringRequest request = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        progressDialog.dismiss();
                        AppUtils.showLog(TAG,"response : "+response);
                        try{
                            JSONObject object = new JSONObject(response);
                            if(object.getBoolean("success")){
                                if(toFinish)
                                    ((Activity)context).finish();
                            } else
                                AppUtils.showError(context,object.getString("message"));
                        } catch (Exception error){
                            AppUtils.showLog(TAG, error.getMessage());
                            AppUtils.showLog(TAG, error.toString());

                            AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    JoinContest(context, selectedTeams, challenge_id, requestQueue, session, TAG, toFinish);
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
                            AppUtils.customToast(context, "Session timeout...");
                            session.LogOut();
                            context.startActivity(new Intent(context, LoginActivity.class));
                            ((Activity)context).finishAffinity();
                        } else
                            AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    JoinContest(context, selectedTeams, challenge_id, requestQueue, session, TAG, toFinish);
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
                HashMap<String,String> params = new HashMap<>();
                params.put("matchchallengeid",challenge_id);
                params.put("jointeamid",selectedTeams);
                AppUtils.showLog("Params", params.toString());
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

    public static void ForWallet(Context context){
        Intent intent = new Intent(context , WalletActivity.class);
        context.startActivity(intent);
    }

    public static void Notification(Context context){
        Intent intent = new Intent(context , NotificationActivity.class);
        context.startActivity(intent);
    }

}

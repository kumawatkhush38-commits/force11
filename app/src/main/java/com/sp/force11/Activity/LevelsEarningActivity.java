package com.sp.force11.Activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ExpandableListView;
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
import com.sp.force11.Adapter.LevelListAdapter;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.Constant;
import com.sp.force11.Utils.UserSessionManager;

import org.apache.http.HttpStatus;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class LevelsEarningActivity extends AppCompatActivity {

    TextView title;

    RequestQueue referenceQueue;
    UserSessionManager session;
    ProgressDialog progressDialog;
    ConnectionDetector cd;
    ExpandableListView levelList;
    int lastPosition = -1;
    String TAG = LevelsEarningActivity.this.getClass().getSimpleName();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_levels_earning);

        title = findViewById(R.id.title);

        session = new UserSessionManager(this);
        referenceQueue = Volley.newRequestQueue(this);
        progressDialog = new AppUtils().getProgressDialog(this);
        cd = new ConnectionDetector(this);


        findViewById(R.id.back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        title.setText("My Levels Earning");

        levelList = findViewById(R.id.levelList);
        levelList.setGroupIndicator(null);
        levelList.setOnGroupExpandListener(new ExpandableListView.OnGroupExpandListener() {
            @Override
            public void onGroupExpand(int groupPosition) {
                if (lastPosition != -1
                        && groupPosition != lastPosition) {
                    levelList.collapseGroup(lastPosition);
                }
                lastPosition = groupPosition;
                levelList.setSelectedGroup(groupPosition);
            }
        });

        if(cd.isConnectingToInternet()){
            getLevelData();
        } else
            AppUtils.showError_withAction(LevelsEarningActivity.this, "Internet connection not available!!", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    getLevelData();
                }
            });
    }


    @Override
    protected void onResume() {
        super.onResume();
        getLevelData();
    }

    void getLevelData(){

        if(cd.isConnectingToInternet()) {
            progressDialog.show();
            String url = Constant.base_url + Constant.userAllReferList;
            AppUtils.showLog(TAG, "" + url);
            StringRequest request = new StringRequest(Request.Method.GET, url, new com.android.volley.Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    progressDialog.dismiss();
                    try {
                        JSONObject json = new JSONObject(response); // Parse the main JSON object
                        JSONArray dataObject = json.getJSONArray("data");
                        JSONObject firstDataObject = dataObject.getJSONObject(0);
                        JSONArray childrenArray = firstDataObject.getJSONArray("children");
                        Log.d("API_Response", childrenArray.toString());
//                        if(childrenArray.length() > 0){
                            levelList.setAdapter(new LevelListAdapter(LevelsEarningActivity.this, childrenArray,childrenArray.length()));
//                        }


                    } catch (JSONException e) {
                        AppUtils.showLog(TAG, e.getMessage());
                        AppUtils.showRetryOption(LevelsEarningActivity.this, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                getLevelData();
                            }
                        });
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    AppUtils.showLog(TAG, error.getMessage());

                    if (error.networkResponse.statusCode == HttpStatus.SC_UNAUTHORIZED) {
                        session.LogOut();
                        AppUtils.customToast(LevelsEarningActivity.this, "Session Timeout!!");
                        startActivity(new Intent(LevelsEarningActivity.this, LoginActivity.class));
                        finishAffinity();
                    } else {
                        AppUtils.showRetryOption(LevelsEarningActivity.this, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                getLevelData();
                            }
                        });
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
            AppUtils.showError_withAction(LevelsEarningActivity.this, "No Internet connection", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    getLevelData();
                }
            });

//        levelList.setAdapter(new LevelListAdapter(LevelsEarningActivity.this, new ArrayList<>()));
//                            if (list.size() > 0)
//                                listScorecard.expandGroup(list.size() - 1);

//        progressDialog.show();
//        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
////        Call<ScoreboardGetSet> call = apiInterface.getScoreboard(session.getUserAuth(),"64f871eb35f523dab4e0dea3");
//        Call<ScoreboardGetSet> call = apiInterface.getScoreboard(session.getUserAuth(),match_key);
//        call.enqueue(new Callback<ScoreboardGetSet>() {
//            @Override
//            public void onResponse(Call<ScoreboardGetSet> call, Response<ScoreboardGetSet> response) {
//                progressDialog.dismiss();
//                AppUtils.showLog(TAG,response.message());
//                if(response.code() == 200) {
//                    try{
//                        ArrayList<Datum> list = response.body().getData();
//                        if(list != null) {
//                            listScorecard.setAdapter(new ScroeboardAdapter(context, list));
//                            if (list.size() > 0)
//                                listScorecard.expandGroup(list.size() - 1);
//                        }
//                    } catch (Exception t){
//                        AppUtils.showLog(TAG,t.getMessage());
//                        AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
//                            @Override
//                            public void onClick(DialogInterface dialog, int which) {
//                                getScoreboard();
//                            }
//                        });
//                    }
//                } else if(response.code() == 401){
//                    AppUtils.customToast(context,"Session Timeout!!");
//                    session.LogOut();
//                    context.startActivity(new Intent(context, LoginActivity.class));
//                    ((Activity)context).finishAffinity();
//                } else {
//                    AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
//                        @Override
//                        public void onClick(DialogInterface dialog, int which) {
//                            getScoreboard();
//                        }
//                    });
//                }
//            }
//
//            @Override
//            public void onFailure(Call<ScoreboardGetSet> call, Throwable t) {
//                AppUtils.showLog(TAG,t.getMessage());
//                AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
//                    @Override
//                    public void onClick(DialogInterface dialog, int which) {
//                        getScoreboard();
//                    }
//                });
//            }
//        });
    }
}
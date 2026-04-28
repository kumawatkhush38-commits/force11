package com.sp.force11.Activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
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
import com.sp.force11.Adapter.PlayerStatsAdapter;
import com.sp.force11.Pojo.PlayerStatsGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.Constant;
import com.sp.force11.Utils.ExpandableHeightListView;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;
import com.squareup.picasso.Picasso;

import org.apache.http.HttpStatus;
import org.json.JSONArray;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class PLayerDetailsActivity extends AppCompatActivity {
    ExpandableHeightListView statsList;
    LinearLayout back;
    TextView bats,bowls,nationality,birthday;
    CircleImageView img;
    String key;
    TextView title,credit,points;
    RequestQueue referenceQueue;

    String TAG="Stats";
    MainActivity ma;
    ConnectionDetector cd;
    GlobalVariables gv;
    UserSessionManager session;
    RequestQueue requestQueue;
    ArrayList<PlayerStatsGetSet> list = new ArrayList<>();

    Dialog progressDialog;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player_details);

        ma = new MainActivity();
        session = new UserSessionManager(getApplicationContext());
        gv= (GlobalVariables)getApplicationContext();
        cd = new ConnectionDetector(getApplicationContext());
        referenceQueue = Volley.newRequestQueue(this);
        progressDialog = new AppUtils().getProgressDialog(this);
        requestQueue = Volley.newRequestQueue(getApplicationContext());

        back=(LinearLayout)findViewById(R.id.back);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        key= getIntent().getExtras().getString("playerId");

        title=(TextView)findViewById(R.id.title);
        title.setText(getIntent().getExtras().getString("PlayerName"));

        statsList=(ExpandableHeightListView)findViewById(R.id.statsList);
        statsList.setExpanded(true);

        img=(CircleImageView)findViewById(R.id.img);
        credit=(TextView)findViewById(R.id.credits);
        points=(TextView)findViewById(R.id.points);
        birthday=(TextView)findViewById(R.id.birthday);
        nationality=(TextView)findViewById(R.id.nationality);
        bowls=(TextView)findViewById(R.id.bowls);
        bats=(TextView)findViewById(R.id.bats);

        if(cd.isConnectingToInternet()) {
            getPlayers();
        }else {
            AppUtils.showError_withAction(PLayerDetailsActivity.this, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                @Override
                public void onActionTapped(@NonNull Flashbar flashbar) {
                    getPlayers();
                }
            });
        }


    }

    void getPlayers() {
        progressDialog.show();
        try{
            String url = Constant.base_url + Constant.getPlayerInfo+"?playerid="+key+"&matchkey="+gv.getMatch_key();
            AppUtils.showLog(TAG, url);
            StringRequest request = new StringRequest(Request.Method.GET, url,
                    new com.android.volley.Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            progressDialog.dismiss();
                            AppUtils.showLog(TAG,response);
                            try{
                                JSONObject json = new JSONObject(response); // Parse the main JSON objectparams
                                JSONObject list = json.getJSONObject("data");
                                AppUtils.showLog(TAG, "" + list);
                                JSONArray matches = list.getJSONArray("matches");
                                if (matches != null){
                                    statsList.setAdapter(new PlayerStatsAdapter(PLayerDetailsActivity.this, matches));

                                }
                                credit.setText(list.getString("playercredit"));
                                title.setText(list.getString("playername"));
                                Picasso.get().load(list.getString("playerimage")).into(img);
                                points.setText(list.getString("playerpoints"));
                                nationality.setText(list.getString("playercountry"));
                                bats.setText(list.getString("battingstyle"));
                                bowls.setText(list.getString("bowlingstyle"));

                                if(!list.getString("playerdob").equals("")) {
                                    try {
                                        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd");
                                        SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd,yyyy");

                                        birthday.setText(outputFormat.format(inputFormat.parse(list.getString("playerdob"))));
                                    } catch (ParseException e) {
                                        e.printStackTrace();
                                    }
                                }

                            } catch (Exception error){
                                AppUtils.showLog(TAG, error.toString());
//                                AppUtils.showRetryOption(PLayerDetailsActivity.this, new DialogInterface.OnClickListener() {
//                                    @Override
//                                    public void onClick(DialogInterface dialog, int which) {
//                                        getPlayers();
//                                    }
//                                });
                            }
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            progressDialog.dismiss();
                            AppUtils.showLog(TAG, error.toString());
                            if (error.networkResponse.statusCode == HttpStatus.SC_UNAUTHORIZED) {
                                session.LogOut();
                                AppUtils.customToast(PLayerDetailsActivity.this, "Session timeout");
                                startActivity(new Intent(PLayerDetailsActivity.this, LoginActivity.class));
                                finishAffinity();
                            } else
                                AppUtils.showRetryOption(PLayerDetailsActivity.this, new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        getPlayers();
                                    }
                                });
                        }
                    }) {
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    HashMap<String, String> header = new HashMap<>();
                    header.put("Authorization", session.getUserAuth());
                    AppUtils.showLog(TAG, header.toString());
                    return header;
                }
            };
            request.setShouldCache(false);
            request.setRetryPolicy(new DefaultRetryPolicy(
                    0,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
            ));
            requestQueue.add(request);
        } catch (Exception e){
            AppUtils.showLog(TAG,e.getMessage());
            AppUtils.showRetryOption(PLayerDetailsActivity.this, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    getPlayers();
                }
            });
        }
    }
}

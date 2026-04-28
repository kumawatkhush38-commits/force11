package com.sp.force11.Activity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;

import com.yasenenko.flashbar.Flashbar;
import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.sp.force11.Adapter.captainListAdapter;
import com.sp.force11.Pojo.PlayerPosition;
import com.sp.force11.Pojo.PlayersGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.CommonFunctions;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.Constant;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;

import org.apache.http.HttpStatus;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

public class CaptainActivity extends AppCompatActivity {

    ConnectionDetector cd;
    GlobalVariables gv;
    RequestQueue requestQueue;
    UserSessionManager session;
    Dialog progressDialog;
    String TAG = CaptainActivity.this.getClass().getSimpleName();

    ListView playerList;
    Button btnPreview, btnContinue;

    ArrayList<PlayersGetSet> list = new ArrayList<>();
    ArrayList<PlayerPosition> player_position;
    public static captainListAdapter adapter;
    String category, selectedPlayers = "", captain_id = "", viceCaptain_id = "", challenge_id = "";
    int teamNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_captain);

        cd = new ConnectionDetector(getApplicationContext());
        gv = (GlobalVariables) getApplicationContext();
        requestQueue = Volley.newRequestQueue(getApplicationContext());
        session = new UserSessionManager(getApplicationContext());
        progressDialog = new AppUtils().getProgressDialog(this);

        findViewById(R.id.back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        findViewById(R.id.info).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });

        category = getIntent().getExtras().getString("category");
        list = getIntent().getParcelableArrayListExtra("selectedPlayers");
        player_position = getIntent().getParcelableArrayListExtra("player_position");
        teamNumber = getIntent().getExtras().getInt("teamNumber");
        challenge_id = getIntent().getExtras().getString("challenge_id");

        btnContinue = (Button) findViewById(R.id.btnContinue);
        btnPreview = (Button) findViewById(R.id.btnPreview);
        btnContinue.setTextColor(getResources().getColor(R.color.white));

        playerList = findViewById(R.id.playerList);
//        playerList.setLayoutManager(new LinearLayoutManager(this));

        for (PlayerPosition zz : player_position) {
            for (int i = 0; i < list.size(); i++) {
                if (zz.getCode().equals(list.get(i).getRole()))
                    list.get(i).setPosition_new(zz.getName());
            }
        }

        ArrayList<ArrayList<PlayersGetSet>> listSinglePlayers;
        ArrayList<String> titles;

        listSinglePlayers = new ArrayList<>();
        titles = new ArrayList<>();

        for (PlayerPosition zz : player_position) {
            listSinglePlayers.add(new ArrayList<>());
            titles.add(zz.getFull_name());
        }

        for (int i = 0; i < player_position.size(); i++) {
            for (PlayersGetSet zz : list) {
                if (zz.getPosition_new().equals(player_position.get(i).getName()))
                    listSinglePlayers.get(i).add(zz);
            }
        }

        adapter = new captainListAdapter(this, list,  list, category, gv.getTeam1_name());
        playerList.setAdapter(adapter);

        findViewById(R.id.players).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Collections.sort(list, new Comparator<PlayersGetSet>() {
                    @Override
                    public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                        char l = Character.toUpperCase(ob1.getName().charAt(0));
                        if (l < 'A' || l > 'Z')
                            l += 'Z';
                        char r = Character.toUpperCase(ob2.getName().charAt(0));
                        if (r < 'A' || r > 'Z')
                            r += 'Z';
                        String s1 = l + ob1.getName().substring(1);
                        String s2 = r + ob2.getName().substring(1);
                        return s1.compareTo(s2);
                    }
                });
                playerList.setAdapter(adapter);
            }
        });

        findViewById(R.id.points).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Collections.sort(list, new Comparator<PlayersGetSet>() {
                    @Override
                    public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                        return (ob1.getPoints() > ob2.getPoints()) ? -1 : (ob1.getPoints() > ob2.getPoints()) ? 1 : 0;
                    }
                });
                playerList.setAdapter(adapter);
            }
        });

        findViewById(R.id.perC).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Collections.sort(list, new Comparator<PlayersGetSet>() {
                    @Override
                    public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                        return (ob1.getCaptain_selection_percentage() > ob2.getCaptain_selection_percentage()) ? -1 : (ob1.getCaptain_selection_percentage() > ob2.getCaptain_selection_percentage()) ? 1 : 0;
                    }
                });
                playerList.setAdapter(adapter);
            }
        });

        findViewById(R.id.perVC).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Collections.sort(list, new Comparator<PlayersGetSet>() {
                    @Override
                    public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                        return (ob1.getVice_captain_selection_percentage() > ob2.getVice_captain_selection_percentage()) ? -1 : (ob1.getVice_captain_selection_percentage() > ob2.getVice_captain_selection_percentage()) ? 1 : 0;
                    }
                });
                playerList.setAdapter(adapter);
            }
        });

        btnPreview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(
                        new Intent(CaptainActivity.this, PreviewActivity.class)
                                .putParcelableArrayListExtra("selectedPlayers", list)
                                .putParcelableArrayListExtra("player_position", player_position)
                                .putExtra("totalPlayers", getIntent().getExtras().getInt("totalPlayers"))
                                .putExtra("teamNumber",0)
                                .putExtra("maxCredit", getIntent().getExtras().getInt("maxCredit"))
                                .putExtra("category", category)
                );
            }
        });
        btnContinue.setTextColor(getResources().getColor(R.color.white));

        btnContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                selectedPlayers = "";
                for (PlayersGetSet zz : list) {
                    if (selectedPlayers.equals(""))
                        selectedPlayers = zz.getPlayerid();
                    else
                        selectedPlayers = selectedPlayers + "," + zz.getPlayerid();

                    AppUtils.showLog("Selected players sent", zz.getPlayerid() + ",");

                    if (zz.isCaptain())
                        captain_id = zz.getPlayerid();
                    if (zz.isVicecaptain())
                        viceCaptain_id = zz.getPlayerid();
                }

                if (cd.isConnectingToInternet())
                    CreateTeam();
                else
                    AppUtils.showError_withAction(CaptainActivity.this, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                        @Override
                        public void onActionTapped(@NonNull Flashbar flashbar) {
                            CreateTeam();
                        }
                    });
            }
        });
    }

    /**
     *
     * API to Create the team of 11 players for Classic Fantasy.
     *
     */

    void CreateTeam() {
        try{
            progressDialog.show();
            String url = Constant.base_url + Constant.createTeam;
            AppUtils.showLog(TAG,url);
            StringRequest request = new StringRequest(Request.Method.POST, url,
                    new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            progressDialog.dismiss();
                            try {
                                AppUtils.showLog(TAG, response);
                                JSONObject jsonObject = new JSONObject(response.toString());
                                if (jsonObject.getBoolean("success")) {
                                    JSONObject data = jsonObject.getJSONObject("data");
                                    String teamid = data.getString("teamid");
                                    if(challenge_id.equals("")) {
                                        finish();
                                        CreateTeamActivity.fa.finish();
                                    } else {
                                        CreateTeamActivity.fa.finish();
                                        CommonFunctions.CheckBalance(
                                                CaptainActivity.this,
                                                challenge_id,
                                                teamid,
                                                requestQueue,
                                                session,
                                                TAG,
                                                true
                                        );
                                    }
                                } else
                                    AppUtils.showError(CaptainActivity.this, jsonObject.getString("message"));
                            } catch (Exception e) {
                                AppUtils.showLog(TAG, e.getMessage());
                                AppUtils.showRetryOption(CaptainActivity.this, new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        CreateTeam();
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
                                AppUtils.customToast(CaptainActivity.this, "Session timeout...");
                                session.LogOut();
                                startActivity(new Intent(CaptainActivity.this, LoginActivity.class));
                                finishAffinity();
                            } else
                                AppUtils.showRetryOption(CaptainActivity.this, new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        CreateTeam();
                                    }
                                });
                        }
                    }) {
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
                    params.put("matchkey", gv.getMatch_key());
                    params.put("teamnumber", String.valueOf(teamNumber));
                    params.put("players", selectedPlayers);
                    params.put("captain",captain_id);
                    params.put("vicecaptain",viceCaptain_id);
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
        } catch (Exception e){
            AppUtils.showLog(TAG, e.getMessage());
            AppUtils.showRetryOption(CaptainActivity.this, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    CreateTeam();
                }
            });
        }
    }

}
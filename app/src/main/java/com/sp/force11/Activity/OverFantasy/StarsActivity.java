package com.sp.force11.Activity.OverFantasy;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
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
import com.sp.force11.Activity.LoginActivity;
import com.sp.force11.Activity.PreviewActivity;
import com.sp.force11.Adapter.OverFantasy.answersAdapter;
import com.sp.force11.Adapter.OverFantasy.starListAdapter;
import com.sp.force11.Pojo.Overs.Options;
import com.sp.force11.Pojo.Overs.Questions;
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
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class StarsActivity extends AppCompatActivity {

    ConnectionDetector cd;
    GlobalVariables gv;
    RequestQueue requestQueue;
    UserSessionManager session;
    Dialog progressDialog;
    String TAG = StarsActivity.this.getClass().getSimpleName();

    ListView playerList;
    Button btnContinue;
    TextView btnPreview;

    ArrayList<PlayersGetSet> list = new ArrayList<>();
    ArrayList<Questions> questions_list;
    ArrayList<PlayerPosition> player_position;
    public static starListAdapter adapter;
    String category, selectedPlayers = "", challenge_id = "", oneStarID = "", twoStarID = "", threeStarID = "";
    int teamNumber,current_question = 0;
    ArrayList<String> selectedAnswer = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stars);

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

        questions_list = getIntent().getParcelableArrayListExtra("questions");
        category = getIntent().getExtras().getString("category");
        list = getIntent().getParcelableArrayListExtra("selectedPlayers");
        player_position = getIntent().getParcelableArrayListExtra("player_position");
        teamNumber = getIntent().getExtras().getInt("teamNumber");
        challenge_id = getIntent().getExtras().getString("challenge_id");

        btnContinue = (Button) findViewById(R.id.btnContinue);
        btnPreview = (Button) findViewById(R.id.btnPreview);

        playerList = findViewById(R.id.playerList);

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

        adapter = new starListAdapter(this, list, list, category, gv.getTeam1_name());
        playerList.setAdapter(adapter);

        btnPreview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(
                        new Intent(StarsActivity.this, PreviewActivity.class)
                                .putParcelableArrayListExtra("selectedPlayers", list)
                                .putParcelableArrayListExtra("player_position", player_position)
                                .putExtra("totalPlayers", getIntent().getExtras().getInt("totalPlayers"))
                                .putExtra("teamNumber", 0)
                                .putExtra("maxCredit", getIntent().getExtras().getInt("maxCredit"))
                                .putExtra("category", category)
                );
            }
        });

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

                    if (zz.isStar1())
                        oneStarID = zz.getPlayerid();
                    if (zz.isStar2())
                        twoStarID = zz.getPlayerid();
                    if (zz.isStar3())
                        threeStarID = zz.getPlayerid();
                }

                if (cd.isConnectingToInternet())
                    CreateTeam();
                else
                    AppUtils.showError_withAction(StarsActivity.this, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                        @Override
                        public void onActionTapped(@NonNull Flashbar flashbar) {
                            CreateTeam();
                        }
                    });
            }
        });

    }

    /*
    *
    * Show dialog to user to ask them questions [3] on which they will be awarded points.
    * teamID : This is the id of the team created in previous API.
    *
    * */

    void AskQuestions(String teamID){
        Dialog dialog = new Dialog(StarsActivity.this);
        dialog.setContentView(R.layout.ask_questions_dialog);

        Button btnOK = dialog.findViewById(R.id.btnOK);
        btnOK.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(cd.isConnectingToInternet()) {
                    selectedAnswer = new ArrayList<>();
                    dialog.dismiss();
                    LoadQuestions(teamID);
                }
            }
        });

        dialog.getWindow().setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();
    }

    /**
     *
     * Show dialog to user and show them question
     * This will run a loop of questions until the list of questions ends.
     * For every question user is given time of 10 sec.
     * teamID : This is the id of the team created in previous API.
     *
     * */
    void LoadQuestions(String teamID){
        Dialog dialog = new Dialog(StarsActivity.this);
        dialog.setContentView(R.layout.questions_dialog);

        TextView questionsNumber = dialog.findViewById(R.id.questionsNumber);
        questionsNumber.setText("Question "+(current_question+1));

        TextView timer = dialog.findViewById(R.id.timer);
        CountDownTimer ct = new CountDownTimer(10000,1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timer.setText(String.format(String.format("%02d", TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished)) + " : "
                        + String.format("%02d", TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) - TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished)))));
            }

            @Override
            public void onFinish() {
                selectedAnswer.add("");

                current_question++;
                if(current_question == questions_list.size()){
                    JSONArray jsonArray = new JSONArray();
                    for(int i = 0; i<questions_list.size();i++){
                        JSONObject object = new JSONObject();
                        try {
                            object.put("id",questions_list.get(i).get_id());
                            object.put("answer",selectedAnswer.get(i));
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                        jsonArray.put(object);
                    }
                    CommonFunctions.JoinContest_Overs(StarsActivity.this,teamID,challenge_id,gv.getOver_key(),jsonArray,TAG);
                } else {
                    dialog.dismiss();
                    LoadQuestions(teamID);
                }
            }
        };
        ct.start();

        TextView question = dialog.findViewById(R.id.question);
        question.setText(questions_list.get(current_question).getQuestion());

        RecyclerView answers = dialog.findViewById(R.id.answers);
        answers.setLayoutManager(new GridLayoutManager(StarsActivity.this,5));
        answers.setAdapter(new answersAdapter(StarsActivity.this,questions_list.get(current_question).getOptions()));

        Button btnSubmit = dialog.findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ct.cancel();
                boolean selected = false;
                for(Options zz:questions_list.get(current_question).getOptions()){
                    if(zz.isSelected()) {
                        selected = true;
                        selectedAnswer.add(zz.getValue());
                    }
                }

                if(selected){
                    current_question++;
                    if(current_question == questions_list.size()){
                        dialog.dismiss();
                        JSONArray jsonArray = new JSONArray();
                        for(int i = 0; i<questions_list.size();i++){
                            JSONObject object = new JSONObject();
                            try {
                                object.put("id",questions_list.get(i).get_id());
                                object.put("answer",selectedAnswer.get(i));
                            } catch (JSONException e) {
                                throw new RuntimeException(e);
                            }
                            jsonArray.put(object);
                        }
                        CommonFunctions.JoinContest_Overs(StarsActivity.this,teamID,challenge_id,gv.getOver_key(),jsonArray,TAG);
                    } else {
                        dialog.dismiss();
                        LoadQuestions(teamID);
                    }
                } else {
                    AppUtils.showError(StarsActivity.this,"Please select one option");
                }
            }
        });

        dialog.getWindow().setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();
    }

    /**
     *
     * API to Create the team of 5 players for Quick Fantasy/Over Fantasy.
     *
     */
    void CreateTeam() {
        try {
            progressDialog.show();
            String url = Constant.base_url + Constant.CreateTeamOvers;
            AppUtils.showLog(TAG, url);
            StringRequest request = new StringRequest(Request.Method.POST, url,
                    new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            progressDialog.dismiss();
                            try {
                                AppUtils.showLog(TAG, response);
                                JSONObject jsonObject = new JSONObject(response.toString());
                                if (jsonObject.getBoolean("success")) {
                                    CreateOversTeamActivity.fa.finish();
                                    JSONObject data = jsonObject.getJSONObject("data");
                                    String teamid = data.getString("teamid");

                                    AskQuestions(teamid);
                                } else
                                    AppUtils.showError(StarsActivity.this, jsonObject.getString("message"));
                            } catch (Exception e) {
                                AppUtils.showLog(TAG, e.getMessage());
                                AppUtils.showRetryOption(StarsActivity.this, new DialogInterface.OnClickListener() {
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
                                AppUtils.customToast(StarsActivity.this, "Session timeout...");
                                session.LogOut();
                                startActivity(new Intent(StarsActivity.this, LoginActivity.class));
                                finishAffinity();
                            } else
                                AppUtils.showRetryOption(StarsActivity.this, new DialogInterface.OnClickListener() {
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
                    params.put("onestar", oneStarID);
                    params.put("twostar", twoStarID);
                    params.put("threestar", threeStarID);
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
        } catch (Exception e) {
            AppUtils.showLog(TAG, e.getMessage());
            AppUtils.showRetryOption(StarsActivity.this, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    CreateTeam();
                }
            });
        }
    }

}
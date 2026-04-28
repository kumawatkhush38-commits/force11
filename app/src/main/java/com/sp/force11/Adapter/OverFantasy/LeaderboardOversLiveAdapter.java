package com.sp.force11.Adapter.OverFantasy;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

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
import com.sp.force11.Pojo.LiveLeaderboardGetSet;
import com.sp.force11.Pojo.Overs.PreviewQuestionsGetSet;
import com.sp.force11.Pojo.PlayerPosition;
import com.sp.force11.Pojo.PlayersGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.Constant;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;
import com.squareup.picasso.Picasso;

import org.apache.http.HttpStatus;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class LeaderboardOversLiveAdapter extends RecyclerView.Adapter<LeaderboardOversLiveAdapter.LeaderboardViewHolder>{

    Context context;
    ArrayList<LiveLeaderboardGetSet> list;
    UserSessionManager session;
    ConnectionDetector cd;
    ProgressDialog progressDialog;
    RequestQueue requestQueue;
    GlobalVariables gv;
    String TAG = LeaderboardOversLiveAdapter.class.getSimpleName();

    //Constructor
    public LeaderboardOversLiveAdapter(Context context, ArrayList<LiveLeaderboardGetSet> list) {
        this.context = context;
        this.list = list;

        session = new UserSessionManager(context);
        cd = new ConnectionDetector(context);
        progressDialog = AppUtils.getProgressDialog(context);
        requestQueue = Volley.newRequestQueue(context);
        gv = (GlobalVariables) context.getApplicationContext();
    }

    @NonNull
    @Override
    public LeaderboardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new LeaderboardViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.live_leaderboard_single,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull LeaderboardViewHolder holder, int pos) {
        int position = holder.getAdapterPosition();
        if(!list.get(position).getImage().equals(""))
            Picasso.get().load(list.get(position).getImage()).into(holder.userImage);

        holder.teamName.setText(list.get(position).getTeamname());
        holder.teamNumber.setText("T"+list.get(position).getTeamnumber());

        holder.points.setText(list.get(position).getPoints()+" Pts");
        holder.rank.setText("#"+list.get(position).getGetcurrentrank());

        if(session.getTeamName().equals(list.get(position).getTeamname())) {  // Check if my team
            holder.rank.setTextColor(context.getColor(R.color.colorAccent));
            holder.points.setTextColor(context.getColor(R.color.colorAccent));
            holder.itemView.setBackground(new ColorDrawable(Color.parseColor("#8012408A")));
        } else {
            holder.rank.setTextColor(context.getColor(R.color.white));
            holder.points.setTextColor(context.getColor(R.color.blue_text_color));
            holder.itemView.setBackground(new ColorDrawable(Color.parseColor("#0012408A")));
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(cd.isConnectingToInternet()){
                    ViewTeam(list.get(position).getJointeamid(),list.get(position).getTeamnumber());
                } else
                    AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            ViewTeam(list.get(position).getJointeamid(),list.get(position).getTeamnumber());
                        }
                    });
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class LeaderboardViewHolder extends RecyclerView.ViewHolder {

        CircleImageView userImage;
        TextView teamName,teamNumber,points,rank;

        public LeaderboardViewHolder(@NonNull View itemView) {
            super(itemView);
            userImage = itemView.findViewById(R.id.userImage);
            teamName = itemView.findViewById(R.id.teamName);
            teamNumber = itemView.findViewById(R.id.teamNumber);
            points = itemView.findViewById(R.id.points);
            rank = itemView.findViewById(R.id.rank);
        }
    }


    /**
     *
     * API to view Team of any player
     *
     * */

    void ViewTeam(String teamID, int teamNumber){
        progressDialog.show();
        String url = Constant.base_url+Constant.viewteam_overs+"?matchkey="+gv.getMatch_key()+"&jointeamid="+teamID+"&teamnumber="+teamNumber;
        AppUtils.showLog(TAG,url);
        StringRequest request = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try{
                            progressDialog.dismiss();
                            AppUtils.showLog(TAG,response);

                            JSONObject jsonObject = new JSONObject(response);
                            JSONArray data = jsonObject.getJSONArray("data");
                            ArrayList<PlayersGetSet> list = new ArrayList<>();

                            /*loop for all players to be added to the list*/
                            for(int i=0; i<data.length(); i++){
                                JSONObject job = data.getJSONObject(i);
                                PlayersGetSet ob = new PlayersGetSet();

                                ob.setTeam(job.getString("team"));
                                ob.setPoints(job.getDouble("points"));
                                ob.setPosition_new(job.getString("role"));
                                ob.setRole(job.getString("role"));
                                ob.setCredit(job.getDouble("credit"));
                                ob.setP_id(job.getString("id"));
                                ob.setPlayerid(job.getString("id"));
                                ob.setName(job.getString("name"));
                                ob.setPlayingstatus(job.getInt("playingstatus"));
                                ob.setImage(job.getString("image"));
                                if(job.getInt("onestar") == 1)
                                    ob.setStar1(true);
                                else
                                    ob.setStar1(false);
                                if(job.getInt("twostar") == 1)
                                    ob.setStar2(true);
                                else
                                    ob.setStar2(false);
                                if(job.getInt("threestar") == 1)
                                    ob.setStar3(true);
                                else
                                    ob.setStar3(false);
                                ob.setPoints(job.getDouble("points"));

                                list.add(ob);
                            }

                            JSONObject sport_category = jsonObject.getJSONObject("sport_category");
                            JSONArray player_positions = sport_category.getJSONArray("player_positions");

                            ArrayList<PlayerPosition> sportsData = new ArrayList();

                            /* loop for all the categories of players */
                            for(int i = 0; i<player_positions.length(); i++){
                                PlayerPosition ob = new PlayerPosition();
                                JSONObject job = player_positions.getJSONObject(i);

                                ob.setCode(job.getString("code"));
                                ob.setId(job.getInt("id"));
                                ob.setSport_category_id(job.getInt("sport_category_id"));
                                ob.setName(job.getString("name"));
                                ob.setFull_name(job.getString("full_name"));
                                ob.setMin_players_per_team(job.getInt("min_players_per_team"));
                                ob.setMax_players_per_team(job.getInt("max_players_per_team"));

                                sportsData.add(ob);
                            }

                            JSONArray questions = jsonObject.getJSONArray("questions");
                            ArrayList<PreviewQuestionsGetSet> questionsList = new ArrayList<>();

                            for(int i=0; i<questions.length();i++){
                                PreviewQuestionsGetSet ob = new PreviewQuestionsGetSet();
                                JSONObject job = questions.getJSONObject(i);

                                ob.set_id(job.getString("_id"));
                                ob.setActual_point(job.getDouble("actual_point"));
                                ob.setGiven_answer(job.getString("given_answer"));
                                ob.setCorrect_answer(job.getString("correct_answer"));
                                ob.setQuestion(job.getString("question"));

                                questionsList.add(ob);
                            }


                            context.startActivity(
                                    new Intent(context, PreviewActivity.class)
                                            .putParcelableArrayListExtra("selectedPlayers",list)
                                            .putParcelableArrayListExtra("player_position",sportsData)
                                            .putExtra("teamNumber",0)
                                            .putExtra("totalPlayers",sport_category.getInt("max_players"))
                                            .putExtra("maxCredit",sport_category.getInt("max_credits"))
                                            .putExtra("overs",true)
                                            .putParcelableArrayListExtra("questionsList",questionsList)
                            );

                        } catch (Exception error){
                            progressDialog.dismiss();
                            AppUtils.showLog(TAG, error.getMessage());
                            AppUtils.showLog(TAG, error.toString());
                            AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    ViewTeam(teamID, teamNumber);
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
                                    ViewTeam(teamID, teamNumber);
                                }
                            });
                    }
                }){
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String , String> map = new HashMap<>();
                map.put("Authorization" , session.getUserAuth());
                AppUtils.showLog(TAG,"" + map);
                return map;
            }
        };
        request.setShouldCache(false);
        request.setRetryPolicy(new DefaultRetryPolicy(0,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS));
        requestQueue.add(request);
    }

}

package com.sp.force11.Adapter.OverFantasy;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.yasenenko.flashbar.Flashbar;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.sp.force11.API.ApiClient;
import com.sp.force11.API.ApiInterface;
import com.sp.force11.Activity.ChooseTeamActivity;
import com.sp.force11.Activity.CreateTeamActivity;
import com.sp.force11.Activity.LoginActivity;
import com.sp.force11.Activity.OverFantasy.ChallengeOversDetailsActivity;
import com.sp.force11.Pojo.ChallengesGetSet;
import com.sp.force11.Pojo.SportsData;
import com.sp.force11.Pojo.TeamsGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.CommonFunctions;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.Constant;
import com.sp.force11.Utils.GlobalVariables;
import com.sp.force11.Utils.UserSessionManager;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;


public class OverChallengeListAdapter extends RecyclerView.Adapter<OverChallengeListAdapter.challengesViewHolder>{

    Context context;
    ArrayList<ChallengesGetSet> list;
    GlobalVariables gv;
    UserSessionManager session;
    ProgressDialog progressDialog;
    RequestQueue requestQueue;
    ConnectionDetector cd;

    public OverChallengeListAdapter(Context context, ArrayList<ChallengesGetSet> list) {
        this.context = context;
        this.list = list;

        gv = (GlobalVariables) context.getApplicationContext();
        session = new UserSessionManager(context);
        cd = new ConnectionDetector(context);
        progressDialog = AppUtils.getProgressDialog(context);
        requestQueue = Volley.newRequestQueue(context);
    }

    @NonNull
    @Override
    public challengesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new challengesViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.challenge_single,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull challengesViewHolder holder, int position) {
        if(list.get(position).getIs_bonus() == 1){ // Check if bonus allowed
            holder.bonus.setText(list.get(position).getBonus_percentage()+"% Bonus");
            holder.bonus.setVisibility(View.VISIBLE);
        } else
            holder.bonus.setVisibility(View.GONE);

//        if(list.get(position).getConfirmed_challenge() == 1)
//            holder.confirmed.setVisibility(View.VISIBLE);
//        else
//            holder.confirmed.setVisibility(View.GONE);

        if(list.get(position).getMulti_entry() == 0)  // Check if multi entry in contest allowed
            holder.entries.setText("Single Entry");
        else
            holder.entries.setText(list.get(position).getTeam_limit()+" Entries");

        if(list.get(position).getMatchpricecards().size() > 0){
            holder.firstprize.setText("₹"+AppUtils.StringifyNumber(list.get(position).getMatchpricecards().get(0).getPrice()));
        } else
            holder.firstprize.setText("₹"+AppUtils.StringifyNumber(list.get(position).getWin_amount()));

        if(list.get(position).getContest_type().equals("Amount")){    // If price card exists than, price cards 1st prize/ price
            holder.teamEnteredPB.setMax(list.get(position).getMaximum_user());
            holder.teamEnteredPB.setProgress(list.get(position).getJoinedusers());

            holder.teamsLeft.setText((list.get(position).getMaximum_user() - list.get(position).getJoinedusers())+" Spots left");
            holder.totalTeams.setText("Total "+list.get(position).getMaximum_user()+" Spots");
        } else {
            holder.teamEnteredPB.setMax(list.get(position).getJoinedusers());
            holder.teamEnteredPB.setProgress(list.get(position).getJoinedusers());

            holder.teamsLeft.setText(list.get(position).getJoinedusers()+" Spots joined");
            holder.totalTeams.setText("Unlimited Spots");
        }

        if(list.get(position).isIsselected()){  // Check if user can join more contest or not
            holder.entryFee.setText("Invite");
        } else {
            holder.entryFee.setText("₹"+AppUtils.StringifyNumber(list.get(position).getEntryfee()));
        }

        if(list.get(position).getWin_amount().equals("0")){
            holder.prizeAmount.setText("Net Practice");
        } else
            holder.prizeAmount.setText("₹"+AppUtils.StringifyNumber(list.get(position).getWin_amount()));

        holder.entryFee.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(list.get(position).isIsselected()){ // If user can't join more contest than they can invite other users to join the same contest
                    String shareBody = Constant.contestShareMessage
                            .replace("%TeamName%",session.getTeamName())
                            .replace("%Team1%",gv.getTeam1_name())
                            .replace("%Team2%",gv.getTeam2_name())
                            .replace("%AppName%",context.getString(R.string.app_name))
                            .replace("%inviteCode%",list.get(position).getRefercode());

                    Intent sharingIntent = new Intent(Intent.ACTION_SEND);
                    sharingIntent.setType("text/plain");

                    sharingIntent.putExtra(Intent.EXTRA_TEXT, shareBody);
                    context.startActivity(Intent.createChooser(sharingIntent, "Share via"));
                } else {
                    if(cd.isConnectingToInternet())
                        MyTeams(list.get(position).getMatchchallengeid(), Integer.parseInt(list.get(position).getTeam_limit()));
                    else
                        AppUtils.showError_withAction(context, "No Internet Available!!", new Flashbar.OnActionTapListener() {
                            @Override
                            public void onActionTapped(@NonNull Flashbar flashbar) {
                                MyTeams(list.get(position).getMatchchallengeid(), Integer.parseInt(list.get(position).getTeam_limit()));
                            }
                        });
                }
            }
        });

        // For Joined contests only.
        // Show the joined teams in the contest
        if (list.get(position).getUserTeams() != null && list.get(position).getUserTeams().size() > 0) {
            holder.teamCountLL.setVisibility(View.VISIBLE);
            holder.teamCountRV.setLayoutManager(new LinearLayoutManager(context));
            holder.teamCountRV.setVisibility(View.GONE);
            holder.teamCountRV.setAdapter(new joinedTeamOverContestAdapter(context, list.get(position).getUserTeams()));

            holder.teamCount.setText("Joined with "+list.get(position).getUserTeams().size()+" Teams");

            final boolean[] shown = {false};
            holder.teamCountLL.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (shown[0]) {
                        holder.showRV.setImageDrawable(context.getDrawable(R.drawable.ic_down));
                        shown[0] = false;
                        holder.teamCountRV.setVisibility(View.GONE);
                    } else {
                        holder.showRV.setImageDrawable(context.getDrawable(R.drawable.ic_up));
                        shown[0] = true;
                        holder.teamCountRV.setVisibility(View.VISIBLE);
                    }
                }
            });
        } else {
            holder.teamCountLL.setVisibility(View.GONE);
        }


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                gv.setChallenge_id(list.get(position).getMatchchallengeid());
                context.startActivity(
                        new Intent(context, ChallengeOversDetailsActivity.class)
                                .putExtra("datum",list.get(position))
                );
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class challengesViewHolder extends RecyclerView.ViewHolder {

        TextView prizeAmount,bonus,entryFee,teamsLeft,totalTeams,firstprize,percentageWinner,confirmed,entries;
        ProgressBar teamEnteredPB;
        LinearLayout teamCountLL;
        TextView teamCount;
        ImageView showRV;
        RecyclerView teamCountRV;
        public challengesViewHolder(@NonNull View v) {
            super(v);
            prizeAmount = v.findViewById(R.id.prizeAmount);
            bonus = v.findViewById(R.id.bonus);
            entryFee = v.findViewById(R.id.entryFee);
            teamsLeft = v.findViewById(R.id.teamsLeft);
            totalTeams = v.findViewById(R.id.totalTeams);
            firstprize = v.findViewById(R.id.firstprize);
            percentageWinner = v.findViewById(R.id.percentageWinner);
            teamEnteredPB = v.findViewById(R.id.teamEnteredPB);
            confirmed = v.findViewById(R.id.confirmed);
            entries = v.findViewById(R.id.entries);

            teamCountLL = v.findViewById(R.id.teamCountLL);
            showRV = v.findViewById(R.id.showRV);
            teamCount = v.findViewById(R.id.teamCount);
            teamCountRV = v.findViewById(R.id.teamCountRV);
        }
    }

    /**
     *
     * API to get my teams of users with challenge id
     *
     * */
    void MyTeams(String challenge_id, int max_teams) {
        String TAG = "ChallengeAdapter";
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<TeamsGetSet> call = apiInterface.getMyTeams(session.getUserAuth(),gv.getMatch_key(),challenge_id);
        call.enqueue(new Callback<TeamsGetSet>() {
            @Override
            public void onResponse(Call<TeamsGetSet> call, retrofit2.Response<TeamsGetSet> response) {
                progressDialog.dismiss();
                try{
                    if(response.code() == 200){
                        ArrayList<TeamsGetSet> teamList = response.body().getData();
                        SportsData sportsData = response.body().getSport_category();

                        int count = 0, joined = 0;
                        String teamid = "";
                        for(TeamsGetSet zz:teamList){
                            if(!zz.isSelected()) {
                                count++;
                                teamid = zz.getJointeamid();
                            } else
                                joined++;
                        }
                        int canJoin = max_teams - joined;

                        if(count == 0){  // if no team available to join than go to create team
                            context.startActivity(
                                    new Intent(context, CreateTeamActivity.class)
                                            .putExtra("teamNumber",teamList.size()+1)
                                            .putExtra("challenge_id",challenge_id)
                            );
                        }else if(count == 1){  // If only single team available than join it
                            CommonFunctions.CheckBalance(
                                    context,
                                    challenge_id,
                                    teamid,
                                    requestQueue,
                                    session,
                                    TAG,
                                    false
                            );
                        } else {  // If more than 1 available than give user option to choose the team.
                            context.startActivity(
                                    new Intent(context, ChooseTeamActivity.class)
                                            .putExtra("challenge_id",challenge_id)
                                            .putParcelableArrayListExtra("teams",teamList)
                                            .putExtra("sportsData",sportsData)
                                            .putExtra("maxTeams",canJoin)
                            );
                        }

                    } else if(response.code() == 401){
                        AppUtils.customToast(context,"Session timeout...");
                        session.LogOut();
                        context.startActivity(new Intent(context, LoginActivity.class));
                        ((Activity)context).finishAffinity();
                    } else {
                        AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                MyTeams(challenge_id,max_teams);
                            }
                        });
                    }
                } catch (Exception e){
                    AppUtils.showLog(TAG,e.getMessage());
                    AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            MyTeams(challenge_id,max_teams);
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<TeamsGetSet> call, Throwable t) {
                progressDialog.dismiss();
                AppUtils.showLog(TAG,t.getMessage());
                AppUtils.showLog(TAG,t.toString());
                AppUtils.showRetryOption(context, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        MyTeams(challenge_id,max_teams);
                    }
                });
            }
        });
    }
}

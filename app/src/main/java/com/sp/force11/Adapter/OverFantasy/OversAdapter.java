package com.sp.force11.Adapter.OverFantasy;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sp.force11.Activity.OverFantasy.OverChallengesActivity;
import com.sp.force11.Activity.OverFantasy.OverLiveChallengesActivity;
import com.sp.force11.Pojo.Overs.OversGetSet;
import com.sp.force11.Pojo.Overs.Score;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.GlobalVariables;

import java.util.ArrayList;

public class OversAdapter extends RecyclerView.Adapter<OversAdapter.OversViewHolder> {

    Context context;
    ArrayList<OversGetSet> list;

    GlobalVariables gv;
    String TAG = OversAdapter.class.getSimpleName();

    public OversAdapter(Context context, ArrayList<OversGetSet> list) {
        this.context = context;
        this.list = list;
        gv = (GlobalVariables) context.getApplicationContext();
    }

    @NonNull
    @Override
    public OversViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new OversViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.overs_single, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull OversViewHolder holder, int position) {
        holder.overNumber.setText(AppUtils.ProcessOverNumber(list.get(position).getOverNo()) + " Over (" + list.get(position).getTeamName() + ")");

        ArrayList<Score> scores = new ArrayList<>();
        scores = list.get(position).getScore();
        int lastBall = 0, runs = 0, wickets = 0;
        if (scores.size() > 0) {
            lastBall = Integer.parseInt(scores.get(scores.size() - 1).getBall());
            for (Score zz : scores) {
                runs += zz.getBat_run() + zz.getBye_run() + zz.getLegbye_run() + zz.getNoball_run() + zz.getWide_run();
                if (zz.isWicket())
                    wickets++;
            }
        }

        AppUtils.showLog("TAG","Last Ball : "+lastBall);

        holder.overScore.setText(runs + "/" + wickets);

        if (lastBall != 6) {
            for (int i = 6; i > lastBall; i--) {
                Score ob = new Score();
                ob.setScore("");
                ob.setBall(String.valueOf(i));
                scores.add(ob);
            }
        }

        holder.overData.setLayoutManager(new LinearLayoutManager(context, RecyclerView.HORIZONTAL, false));
        AppUtils.showLog(TAG,"Overs : "+scores.size());
        holder.overData.setAdapter(new OversScoresAdapter(context, scores));

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                gv.setOver_key(list.get(position).getOverId());
                AppUtils.showLog("TAG","overID -1: "+list.get(position).getOverId());

                if (list.get(position).getOver_start_status().equals("notstarted"))
                    context.startActivity(
                            new Intent(context, OverChallengesActivity.class)
                                    .putParcelableArrayListExtra("questions", list.get(position).getQuestions())
                    );
                else {
                    AppUtils.showLog("TAG","overID 0: "+gv.getOver_key());
                    context.startActivity(new Intent(context, OverLiveChallengesActivity.class));
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class OversViewHolder extends RecyclerView.ViewHolder {

        TextView overNumber, overScore;
        RecyclerView overData;

        public OversViewHolder(@NonNull View itemView) {
            super(itemView);
            overNumber = itemView.findViewById(R.id.overNumber);
            overData = itemView.findViewById(R.id.overData);
            overScore = itemView.findViewById(R.id.overScore);
        }
    }
}

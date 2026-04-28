package com.sp.force11.Adapter.OverFantasy;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.core.graphics.ColorUtils;

import com.sp.force11.Activity.OverFantasy.StarsActivity;
import com.sp.force11.Activity.PLayerDetailsActivity;
import com.sp.force11.Pojo.PlayersGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.GlobalVariables;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class starListAdapter extends BaseAdapter {

    Context context;
    ArrayList<PlayersGetSet> list,list1;
    String category, homeTeamName;
    Button btnContinue;
    GlobalVariables gv;

    public starListAdapter(Context context, ArrayList<PlayersGetSet> list, ArrayList<PlayersGetSet> list1, String category, String homeTeamName) {
        this.context = context;
        this.list = list;
        this.list1 = list1;
        this.category = category;
        this.homeTeamName = homeTeamName;

        gv = (GlobalVariables) context.getApplicationContext();
    }

    @Override
    public int getCount() {
        return list.size();
    }

    @Override
    public Object getItem(int i) {
        return null;
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {

        LayoutInflater inflater = (LayoutInflater)context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View v = inflater.inflate(R.layout.star_list,null);

        TextView playerName, team, points;
        CircleImageView playerImage;
        RatingBar stars;

        stars = v.findViewById(R.id.stars);
        playerImage = v.findViewById(R.id.playerImage);

        playerName = (TextView) v.findViewById(R.id.playerName);
        team = (TextView) v.findViewById(R.id.teamName);
        points = (TextView) v.findViewById(R.id.points);

        btnContinue = ((Activity) context).findViewById(R.id.btnContinue);

        playerImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int playing_status = list.get(i).getPlayingstatus();
                context.startActivity(
                        new Intent(context, PLayerDetailsActivity.class)
                                .putExtra("playerId", list.get(i).getPlayerid())
                                .putExtra("categoryName", category)
                                .putExtra("playingStatus", playing_status)
                );
            }
        });

        playerName.setText(list.get(i).getName());
        points.setText(list.get(i).getPosition_new()+" | "+list.get(i).getPoints() + " Points");

        // Check team and set their background color and text color
        if(list.get(i).getTeam().equals("team1")) {
            team.setText(gv.getTeam1_name());
            if(!gv.getTeam1Color().equals("")) {
                team.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam1Color())));
                playerImage.setBorderColor(Color.parseColor(gv.getTeam1Color()));

                if(ColorUtils.calculateLuminance(Color.parseColor(gv.getTeam1Color())) < 0.5)
                    team.setTextColor(context.getResources().getColor(R.color.white));
                else
                    team.setTextColor(context.getResources().getColor(R.color.text_color));
            }
        } else {
            team.setText(gv.getTeam2_name());
            if(!gv.getTeam2Color().equals("")) {
                team.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(gv.getTeam2Color())));
                playerImage.setBorderColor(Color.parseColor(gv.getTeam2Color()));

                if(ColorUtils.calculateLuminance(Color.parseColor(gv.getTeam2Color())) < 0.5)
                    team.setTextColor(context.getResources().getColor(R.color.white));
                else
                    team.setTextColor(context.getResources().getColor(R.color.text_color));
            }
        }

        if (list.get(i).getImage() != null && !list.get(i).getImage().equals(""))
            Picasso.get().load(list.get(i).getImage()).into(playerImage);

        // Loop to check the stars of players
        for (int ii = 0; ii < list1.size(); ii++) {
            if (list.get(i).getP_id() == list1.get(ii).getP_id()) {
                if(list1.get(ii).isStar1())
                    stars.setRating(1.0f);
                else if(list1.get(ii).isStar2())
                    stars.setRating(2.0f);
                else if(list1.get(ii).isStar3())
                    stars.setRating(3.0f);
                else
                    stars.setRating(0.0f);
            }
        }

        String[] stars_value = {"","",""};

        for (PlayersGetSet zz : list1) {
            if (zz.isStar1())
                stars_value[0] = String.valueOf(zz.getP_id());
            else if (zz.isStar2())
                stars_value[1] = String.valueOf(zz.getP_id());
            else if (zz.isStar3())
                stars_value[2] = String.valueOf(zz.getP_id());
        }

        stars.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            @Override
            public void onRatingChanged(RatingBar ratingBar, float rating, boolean fromUser) {
                if(rating == 1){
                    for (int ii = 0; ii < list1.size(); ii++) {
                        if (list.get(i).getP_id() != list1.get(ii).getP_id()) {
                            list1.get(ii).setStar1(false);
                        } else {
                            list1.get(ii).setStar1(true);
                            list1.get(ii).setStar2(false);
                            list1.get(ii).setStar3(false);
                        }
                    }
                } else if(rating == 2){
                    for (int ii = 0; ii < list1.size(); ii++) {
                        if (list.get(i).getP_id() != list1.get(ii).getP_id()) {
                            list1.get(ii).setStar2(false);
                        } else {
                            list1.get(ii).setStar1(false);
                            list1.get(ii).setStar2(true);
                            list1.get(ii).setStar3(false);
                        }
                    }
                } else if(rating == 3){
                    for (int ii = 0; ii < list1.size(); ii++) {
                        if (list.get(i).getP_id() != list1.get(ii).getP_id()) {
                            list1.get(ii).setStar3(false);
                        } else {
                            list1.get(ii).setStar1(false);
                            list1.get(ii).setStar2(false);
                            list1.get(ii).setStar3(true);
                        }
                    }
                }

                StarsActivity.adapter.notifyDataSetChanged();
            }
        });

        if (!stars_value[0].equals("") && !stars_value[1].equals("")  && !stars_value[2].equals("")) {
            btnContinue.setBackgroundTintList(null);
            btnContinue.setEnabled(true);
            btnContinue.setTextColor(context.getColor(R.color.white));
        } else {
            btnContinue.setBackgroundTintList(ColorStateList.valueOf(context.getColor(R.color.colorAccent_disabled)));
            btnContinue.setEnabled(false);
            btnContinue.setTextColor(context.getColor(R.color.black));
        }

        return v;
    }

}
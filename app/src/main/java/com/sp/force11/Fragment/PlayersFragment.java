package com.sp.force11.Fragment;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import com.sp.force11.Activity.CreateTeamActivity;
import com.sp.force11.Adapter.PlayerListAdapter;
import com.sp.force11.Pojo.PlayerPosition;
import com.sp.force11.Pojo.PlayersGetSet;
import com.sp.force11.Pojo.SportsData;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class PlayersFragment extends Fragment {

    Context context;
    ArrayList<PlayersGetSet> list,list1,list2;
    String title_text;
    int Max_Players,MaxCredits;
    SportsData SportCategory;
    ArrayList<PlayerPosition> player_position;
    String TAG = "PlayersFragment";

    int checkStatus = 0;
    ListView playersList;
    TextView selectionText;
    LinearLayout players,points,credits;
    TextView playerIcon,pointsIcon,creditsIcon;

    String sortByCredit="asc";
    String sortByPoint="asc";
    String sortByName="z";

    public PlayersFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            list = getArguments().getParcelableArrayList("list");
            list1 = getArguments().getParcelableArrayList("list1");
            list2 = getArguments().getParcelableArrayList("list1");
            title_text = getArguments().getString("text");
            Max_Players = getArguments().getInt("Max_Players");
            MaxCredits = getArguments().getInt("MaxCredits");
            SportCategory = getArguments().getParcelable("SportCategory");
            player_position = getArguments().getParcelableArrayList("player_position");

            AppUtils.showLog(TAG,"list size : "+list.size());
            AppUtils.showLog(TAG,"list1 size : "+list1.size());
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v = inflater.inflate(R.layout.fragment_players, container, false);
        context = getActivity();

        playersList = v.findViewById(R.id.playersList);
        players = v.findViewById(R.id.players);
        points = v.findViewById(R.id.points);
        credits = v.findViewById(R.id.credits);

        playerIcon = v.findViewById(R.id.playerIcon);
        pointsIcon = v.findViewById(R.id.pointsIcon);
        creditsIcon = v.findViewById(R.id.creditsIcon);

        selectionText = v.findViewById(R.id.selectionText);
        selectionText.setText(title_text);

        LocalBroadcastManager.getInstance(context).registerReceiver(mMessageReceiver,
                new IntentFilter("SortBy"));

        if(CreateTeamActivity.sortBy.equals("selectionPercentage_desc")) {
            Collections.sort(list2, new Comparator<PlayersGetSet>() {
                @Override
                public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                    return (ob1.getPlayer_selection_percentage() > ob2.getPlayer_selection_percentage()) ? -1: (ob1.getPlayer_selection_percentage() > ob2.getPlayer_selection_percentage()) ? 1:0 ;
                }
            });
            pointsIcon.setText("");
            creditsIcon.setText("");

            sortByName="z";
            playerIcon.setText(Html.fromHtml("&#x2191;"));
        } else if(CreateTeamActivity.sortBy.equals("selectionPercentage_asc")) {
            Collections.sort(list2, new Comparator<PlayersGetSet>() {
                @Override
                public int compare(PlayersGetSet ob2, PlayersGetSet ob1) {
                    return (ob1.getPlayer_selection_percentage() > ob2.getPlayer_selection_percentage()) ? -1: (ob1.getPlayer_selection_percentage() > ob2.getPlayer_selection_percentage()) ? 1:0 ;
                }
            });
            pointsIcon.setText("");
            creditsIcon.setText("");

            sortByName="a";
            playerIcon.setText(Html.fromHtml("&#x2193;"));
        } else if(CreateTeamActivity.sortBy.equals("credit_asc")) {
            Collections.sort(list2, new Comparator<PlayersGetSet>() {
                @Override
                public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                    return (ob1.getCredit() < ob2.getCredit()) ? -1: (ob1.getCredit() > ob2.getCredit()) ? 1:0 ;
                }
            });
            pointsIcon.setText("");
            playerIcon.setText("");

            sortByCredit="asc";
            creditsIcon.setText(Html.fromHtml("&#x2191;"));
        } else if(CreateTeamActivity.sortBy.equals("credit_desc")) {
            Collections.sort(list2, new Comparator<PlayersGetSet>() {
                @Override
                public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                    return (ob1.getCredit() > ob2.getCredit()) ? -1: (ob1.getCredit() > ob2.getCredit()) ? 1:0 ;
                }
            });
            pointsIcon.setText("");
            playerIcon.setText("");

            sortByCredit="desc";
            creditsIcon.setText(Html.fromHtml("&#x2193;"));
        } else if(CreateTeamActivity.sortBy.equals("points_asc")) {
            Collections.sort(list2, new Comparator<PlayersGetSet>() {
                @Override
                public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                    return (ob1.getPoints() < ob2.getPoints()) ? -1: (ob1.getPoints() > ob2.getPoints()) ? 1:0 ;
                }
            });
            playerIcon.setText("");
            creditsIcon.setText("");

            sortByPoint="asc";
            pointsIcon.setText(Html.fromHtml("&#x2193;"));
        } else if(CreateTeamActivity.sortBy.equals("points_desc")) {
            Collections.sort(list2, new Comparator<PlayersGetSet>() {
                @Override
                public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                    return (ob1.getPoints() > ob2.getPoints()) ? -1: (ob1.getPoints() > ob2.getPoints()) ? 1:0 ;
                }
            });
            playerIcon.setText("");
            creditsIcon.setText("");

            sortByPoint="desc";
            pointsIcon.setText(Html.fromHtml("&#x2191;"));
        }

        for (PlayersGetSet obj : list2) {
            if (obj.getPlayingstatus() == 1){
                checkStatus = 1;
            }
        }
        if(checkStatus == 1){
            Collections.sort(list2, new Comparator<PlayersGetSet>() {
                @Override
                public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                    return (ob1.getPlayingstatus() > ob2.getPlayingstatus()) ? -1 : (ob1.getPlayingstatus() > ob2.getPlayingstatus()) ? 1 : 0;
                }
            });
        }

        playersList.setAdapter(new PlayerListAdapter(context,list,list2,Max_Players,player_position,MaxCredits,SportCategory));

        points.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                playerIcon.setText("");
                creditsIcon.setText("");

                if(sortByPoint.equals("asc")){
                    Collections.sort(list2, new Comparator<PlayersGetSet>() {
                        @Override
                        public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                            return (ob1.getPoints() > ob2.getPoints()) ? -1: (ob1.getPoints() > ob2.getPoints()) ? 1:0 ;
                        }
                    });
                    sortByPoint="desc";
                    pointsIcon.setText(Html.fromHtml("&#x2191;"));
                    CreateTeamActivity.sortBy = "points_desc";
                }else{
                    Collections.sort(list2, new Comparator<PlayersGetSet>() {
                        @Override
                        public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                            return (ob1.getPoints() < ob2.getPoints()) ? -1: (ob1.getPoints() > ob2.getPoints()) ? 1:0 ;
                        }
                    });
                    sortByPoint="asc";
                    pointsIcon.setText(Html.fromHtml("&#x2193;"));
                    CreateTeamActivity.sortBy = "points_asc";
                }

                Intent intent = new Intent("SortBy");
                // You can also include some extra data.
                intent.putExtra("sortBy", CreateTeamActivity.sortBy);
                LocalBroadcastManager.getInstance(context).sendBroadcast(intent);

                playersList.setAdapter(new PlayerListAdapter(context,list,list2,Max_Players,player_position,MaxCredits,SportCategory));
            }
        });

        credits.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                playerIcon.setText("");
                pointsIcon.setText("");

                if(sortByCredit.equals("asc")){
                    Collections.sort(list2, new Comparator<PlayersGetSet>() {
                        @Override
                        public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                            return (ob1.getCredit() > ob2.getCredit()) ? -1: (ob1.getCredit() > ob2.getCredit()) ? 1:0 ;
                        }
                    });
                    sortByCredit="desc";
                    creditsIcon.setText(Html.fromHtml("&#x2191;"));
                    CreateTeamActivity.sortBy = "credit_desc";
                }else{
                    Collections.sort(list2, new Comparator<PlayersGetSet>() {
                        @Override
                        public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                            return (ob1.getCredit() < ob2.getCredit()) ? -1: (ob1.getCredit() > ob2.getCredit()) ? 1:0 ;
                        }
                    });
                    sortByCredit="asc";
                    creditsIcon.setText(Html.fromHtml("&#x2193;"));
                    CreateTeamActivity.sortBy = "credit_asc";
                }
                Intent intent = new Intent("SortBy");
                // You can also include some extra data.
                intent.putExtra("sortBy", CreateTeamActivity.sortBy);
                LocalBroadcastManager.getInstance(context).sendBroadcast(intent);

                playersList.setAdapter(new PlayerListAdapter(context,list,list2,Max_Players,player_position,MaxCredits,SportCategory));
            }
        });

        players.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pointsIcon.setText("");
                creditsIcon.setText("");

                if(sortByName.equals("a")){
                    Collections.sort(list2, new Comparator<PlayersGetSet>() {
                        @Override
                        public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                            return (ob1.getPlayer_selection_percentage() > ob2.getPlayer_selection_percentage()) ? -1: (ob1.getPlayer_selection_percentage() > ob2.getPlayer_selection_percentage()) ? 1:0 ;
                        }
                    });

                    CreateTeamActivity.sortBy = "selectionPercentage_desc";
                    sortByName="z";
                    playerIcon.setText(Html.fromHtml("&#x2191;"));
                }
                else {
                    Collections.sort(list2, new Comparator<PlayersGetSet>() {
                        @Override
                        public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                            return (ob1.getPlayer_selection_percentage() < ob2.getPlayer_selection_percentage()) ? -1: (ob1.getPlayer_selection_percentage() > ob2.getPlayer_selection_percentage()) ? 1:0 ;
                        }
                    });
                    CreateTeamActivity.sortBy = "selectionPercentage_asc";
                    sortByName="a";
                    playerIcon.setText(Html.fromHtml("&#x2193;"));
                }

                Intent intent = new Intent("SortBy");
                // You can also include some extra data.
                intent.putExtra("sortBy", CreateTeamActivity.sortBy);
                LocalBroadcastManager.getInstance(context).sendBroadcast(intent);

                playersList.setAdapter(new PlayerListAdapter(context,list,list2,Max_Players,player_position,MaxCredits,SportCategory));
            }
        });

        return v;
    }

    private BroadcastReceiver mMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            // Get extra data included in the Intent
            if(intent.hasExtra("sortBy")) {
                String sortBy = intent.getStringExtra("sortBy");

                if (sortBy.equals("selectionPercentage_desc")) {
                    Collections.sort(list2, new Comparator<PlayersGetSet>() {
                        @Override
                        public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                            return (ob1.getPlayer_selection_percentage() > ob2.getPlayer_selection_percentage()) ? -1 : (ob1.getPlayer_selection_percentage() > ob2.getPlayer_selection_percentage()) ? 1 : 0;
                        }
                    });
                    pointsIcon.setText("");
                    creditsIcon.setText("");

                    sortByName = "z";
                    playerIcon.setText(Html.fromHtml("&#x2191;"));
                } else if (sortBy.equals("selectionPercentage_asc")) {
                    Collections.sort(list2, new Comparator<PlayersGetSet>() {
                        @Override
                        public int compare(PlayersGetSet ob2, PlayersGetSet ob1) {
                            return (ob1.getPlayer_selection_percentage() > ob2.getPlayer_selection_percentage()) ? -1 : (ob1.getPlayer_selection_percentage() > ob2.getPlayer_selection_percentage()) ? 1 : 0;
                        }
                    });
                    pointsIcon.setText("");
                    creditsIcon.setText("");

                    sortByName = "a";
                    playerIcon.setText(Html.fromHtml("&#x2193;"));
                } else if (sortBy.equals("credit_asc")) {
                    Collections.sort(list2, new Comparator<PlayersGetSet>() {
                        @Override
                        public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                            return (ob1.getCredit() < ob2.getCredit()) ? -1 : (ob1.getCredit() > ob2.getCredit()) ? 1 : 0;
                        }
                    });
                    pointsIcon.setText("");
                    playerIcon.setText("");

                    sortByCredit = "asc";
                    creditsIcon.setText(Html.fromHtml("&#x2193 ;"));
                } else if (sortBy.equals("credit_desc")) {
                    Collections.sort(list2, new Comparator<PlayersGetSet>() {
                        @Override
                        public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                            return (ob1.getCredit() > ob2.getCredit()) ? -1 : (ob1.getCredit() > ob2.getCredit()) ? 1 : 0;
                        }
                    });
                    pointsIcon.setText("");
                    playerIcon.setText("");

                    sortByCredit = "desc";
                    creditsIcon.setText(Html.fromHtml("&#x2191;"));
                } else if (sortBy.equals("points_asc")) {
                    Collections.sort(list2, new Comparator<PlayersGetSet>() {
                        @Override
                        public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                            return (ob1.getPoints() < ob2.getPoints()) ? -1 : (ob1.getPoints() > ob2.getPoints()) ? 1 : 0;
                        }
                    });
                    playerIcon.setText("");
                    creditsIcon.setText("");

                    sortByPoint = "asc";
                    pointsIcon.setText(Html.fromHtml("&#x2193;"));
                } else if (sortBy.equals("points_desc")) {
                    Collections.sort(list2, new Comparator<PlayersGetSet>() {
                        @Override
                        public int compare(PlayersGetSet ob1, PlayersGetSet ob2) {
                            return (ob1.getPoints() > ob2.getPoints()) ? -1 : (ob1.getPoints() > ob2.getPoints()) ? 1 : 0;
                        }
                    });
                    playerIcon.setText("");
                    creditsIcon.setText("");

                    sortByPoint = "desc";
                    pointsIcon.setText(Html.fromHtml("&#x2191;"));
                }

                playersList.setAdapter(new PlayerListAdapter(context, list, list2, Max_Players,player_position,MaxCredits,SportCategory));
            }
        }
    };
}
package com.sp.force11.API;

import com.sp.force11.Pojo.ChallengesGetSet;
import com.sp.force11.Pojo.FAQGetSet;
import com.sp.force11.Pojo.GetOffers;
import com.sp.force11.Pojo.JoinedMatches;
import com.sp.force11.Pojo.LeaderboardGetSet;
import com.sp.force11.Pojo.LiveLeaderboardGetSet;
import com.sp.force11.Pojo.MegaWinnersGetSet;
import com.sp.force11.Pojo.NotificationGetSet;
import com.sp.force11.Pojo.Overs.OversGetSet;
import com.sp.force11.Pojo.PlayerStatsGetSet;
import com.sp.force11.Pojo.PlayersGetSet;
import com.sp.force11.Pojo.ReferralsGetSet;
import com.sp.force11.Pojo.Scoreboard.ScoreboardGetSet;
import com.sp.force11.Pojo.StatsGetSet;
import com.sp.force11.Pojo.TeamsGetSet;
import com.sp.force11.Pojo.TransactionGetSet;
import com.sp.force11.Pojo.UpcomingMatches;
import com.sp.force11.Pojo.bannersGetSet;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiInterface {

    @GET("getmatchlist")
    Call<UpcomingMatches> getMatches(@Header("Authorization") String Auth);

    @GET("getoffers")
    Call<GetOffers> getOffers(@Header("Authorization") String Auth);

    @GET("getmainbanner")
    Call<bannersGetSet> getmainbanner();

    @GET("getAllNewContests")
    Call<ChallengesGetSet> getContests(@Header("Authorization") String Auth, @Query("matchkey") String matchkey);

    @GET("myjoinedcontests")
    Call<ChallengesGetSet> myjoinedcontests(@Header("Authorization") String Auth, @Query("matchkey") String matchkey);

    @GET("getMyTeams")
    Call<TeamsGetSet> getMyTeams(@Header("Authorization") String Auth, @Query("matchkey") String matchkey);

    @GET("getMyTeams")
    Call<TeamsGetSet> getMyTeams(@Header("Authorization") String Auth,
                                 @Query("matchkey") String matchkey,
                                 @Query("matchchallengeid") String matchchallengeid);

    @GET("getallplayers/{matchkey}")
    Call<PlayersGetSet> getPlayers(@Header("Authorization") String Auth, @Path("matchkey") String matchkey);

    @GET("getPlayerInfo")
    Call<PlayerStatsGetSet> PlayerStats(@Header("Authorization") String Auth, @Query("playerid") String playerid, @Query("matchkey") String matchkey);

    @GET("mytransactions")
    Call<TransactionGetSet> getTransaction(@Header("Authorization") String Auth, @Query("type") String type);

    @POST("getReferDetails")
    Call<ReferralsGetSet> getReferrals(@Header("Authorization") String Auth);

    @GET("myleaderboard")
    Call<LeaderboardGetSet> getLeaderboard_upcoming(@Header("Authorization") String Auth,
                                                    @Query("matchkey") String matchkey,
                                                    @Query("matchchallengeid") String matchchallengeid,
                                                    @Query("skip") int skip,
                                                    @Query("limit") int limit);

    @GET("liveRanksLeaderboard")
    Call<LiveLeaderboardGetSet> getLeaderboard_live(@Header("Authorization") String Auth,
                                                    @Query("matchkey") String matchkey,
                                                    @Query("matchchallengeid") String matchchallengeid,
                                                    @Query("skip") int skip,
                                                    @Query("limit") int limit);

    @GET("newjoinedmatches")
    Call<JoinedMatches> JoinedMatches_upcoming(@Header("Authorization") String Auth);

    @GET("livematches")
    Call<JoinedMatches> JoinedMatches_live(@Header("Authorization") String Auth);

    @GET("all-completed-matches")
    Call<JoinedMatches> JoinedMatches_completed(@Header("Authorization") String Auth);

    @GET("matchlivescore")
    Call<ScoreboardGetSet> getScoreboard(@Header("Authorization") String Auth, @Query("matchkey") String matchkey);

    @GET("megawinners")
    Call<MegaWinnersGetSet> getMegaWinners(@Header("Authorization") String Auth, @Query("user") int user);

    @GET("getnotification")
    Call<NotificationGetSet> getNotification(@Header("Authorization") String Auth);

    @GET("faq_question")
    Call<FAQGetSet> getFAQ();

    // Overs Fantasy

    @GET("overfantasy/getMatchList")
    Call<UpcomingMatches> getMatches_quick(@Header("Authorization") String Auth);

    @GET("overfantasy/getMatchOverList/{matchkey}")
    Call<OversGetSet> getOvers(@Header("Authorization") String Auth, @Path("matchkey") String matchkey);

    @GET("overfantasy/getJoinedMatchOvers/{matchkey}")
    Call<OversGetSet> getOvers_joined(@Header("Authorization") String Auth, @Path("matchkey") String matchkey);

    @GET("overfantasy/getAllOverContest")
    Call<ChallengesGetSet> getContests_overs(@Header("Authorization") String Auth, @Query("matchkey") String matchkey, @Query("overId") String overId);

    @GET("overfantasy/myoverjoinedcontests")
    Call<ChallengesGetSet> myjoinedcontests_overs(@Header("Authorization") String Auth, @Query("matchkey") String matchkey, @Query("overId") String overId);

    @GET("overfantasy/getallplayers/{matchkey}")
    Call<PlayersGetSet> getPlayers_overs(@Header("Authorization") String Auth, @Path("matchkey") String matchkey);

    @GET("overfantasy/myleaderboard")
    Call<LeaderboardGetSet> getLeaderboard_upcoming_overs(@Header("Authorization") String Auth,
                                                          @Query("matchkey") String matchkey,
                                                          @Query("matchchallengeid") String matchchallengeid,
                                                          @Query("skip") int skip,
                                                          @Query("limit") int limit);



    @GET("viewPlayerState")
    Call<StatsGetSet> STATS_GET_SET(@Query("matchkey") String matchkey);

    @GET("overfantasy/newjoinedmatches")
    Call<JoinedMatches> JoinedMatches_upcoming_overs(@Header("Authorization") String Auth);

    @GET("overfantasy/livematches")
    Call<JoinedMatches> JoinedMatches_live_overs(@Header("Authorization") String Auth);

    @GET("overfantasy/allCompletedMatches")
    Call<JoinedMatches> JoinedMatches_completed_overs(@Header("Authorization") String Auth);

    @GET("overfantasy/liverankleaderboard")
    Call<LiveLeaderboardGetSet> getLeaderboard_live_overs(@Header("Authorization") String Auth,
                                                          @Query("matchkey") String matchkey,
                                                          @Query("matchchallengeid") String matchchallengeid,
                                                          @Query("overId") String overId,
                                                          @Query("skip") int skip,
                                                          @Query("limit") int limit
    );



}

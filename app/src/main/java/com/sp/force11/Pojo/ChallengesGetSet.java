package com.sp.force11.Pojo;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.util.ArrayList;

public class ChallengesGetSet implements Parcelable{

    ArrayList<ChallengesGetSet> data;

    protected ChallengesGetSet(Parcel in) {
        data = in.createTypedArrayList(ChallengesGetSet.CREATOR);
        catname = in.readString();
        catid = in.readString();
        matchpricecards = in.createTypedArrayList(priceCardGetSet.CREATOR);
        userTeams = in.createTypedArrayList(UserTeams.CREATOR);
        _id = in.readString();
        contest_cat = in.readString();
        challenge_id = in.readString();
        matchOverContestid = in.readString();
        matchkey = in.readString();
        fantasy_type = in.readString();
        entryfee = in.readString();
        win_amount = in.readString();
        multiple_entryfee = in.readString();
        team_limit = in.readString();
        gift_image = in.readString();
        created_by = in.readString();
        contest_type = in.readString();
        expert_name = in.readString();
        contest_name = in.readString();
        amount_type = in.readString();
        bonus_percentage = in.readString();
        pricecard_type = in.readString();
        image = in.readString();
        c_type = in.readString();
        gift_type = in.readString();
        refercode = in.readString();
        matchchallengeid = in.readString();
        type = in.readString();
        win_amount_str = in.readString();
        maximum_user = in.readInt();
        joinedusers = in.readInt();
        mega_status = in.readInt();
        is_bonus = in.readInt();
        minimum_user = in.readInt();
        confirmed_challenge = in.readInt();
        confirmed_flexible = in.readInt();
        multi_entry = in.readInt();
        is_private = in.readInt();
        is_running = in.readInt();
        is_expert = in.readInt();
        is_duplicated = in.readInt();
        userteamnumber = in.readInt();
        userrank = in.readInt();
        totalwinners = in.readInt();
        is_deleted = in.readByte() != 0;
        isselected = in.readByte() != 0;
        winning_percentage = in.readDouble();
        userpoints = in.readDouble();
        totalwinning = in.readDouble();
        discounted_price = in.readInt();
    }

    public static final Creator<ChallengesGetSet> CREATOR = new Creator<ChallengesGetSet>() {
        @Override
        public ChallengesGetSet createFromParcel(Parcel in) {
            return new ChallengesGetSet(in);
        }

        @Override
        public ChallengesGetSet[] newArray(int size) {
            return new ChallengesGetSet[size];
        }
    };

    public ArrayList<ChallengesGetSet> getData() {
        return data;
    }

    public void setData(ArrayList<ChallengesGetSet> data) {
        this.data = data;
    }

    String catname;
    String catid;
    ArrayList<priceCardGetSet> matchpricecards;
    ArrayList<UserTeams> userTeams = new ArrayList<>();
    String _id,contest_cat,matchOverContestid,challenge_id,matchkey,fantasy_type,entryfee,win_amount,multiple_entryfee,team_limit,gift_image,
            created_by,contest_type,expert_name,contest_name,amount_type,bonus_percentage,pricecard_type,image,c_type
            ,gift_type,refercode = "",matchchallengeid,type,win_amount_str;
    int maximum_user,joinedusers,mega_status,is_bonus,minimum_user,confirmed_flexible,confirmed_challenge,multi_entry,is_private,
            is_running,is_expert,is_duplicated,userteamnumber,userrank,totalwinners;

    Integer discounted_price;
    boolean is_deleted,isselected;
    double winning_percentage,userpoints,totalwinning;

    public ArrayList<UserTeams> getUserTeams() {
        return userTeams;
    }

    public void setUserTeams(ArrayList<UserTeams> userTeams) {
        this.userTeams = userTeams;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCatname() {
        return catname;
    }

    public void setCatname(String catname) {
        this.catname = catname;
    }

    public String getCatid() {
        return catid;
    }

    public void setCatid(String catid) {
        this.catid = catid;
    }

    public ArrayList<priceCardGetSet> getMatchpricecards() {
        return matchpricecards;
    }

    public void setMatchpricecards(ArrayList<priceCardGetSet> matchpricecards) {
        this.matchpricecards = matchpricecards;
    }

    public String get_id() {
        return _id;
    }

    public void set_id(String _id) {
        this._id = _id;
    }

    public String getContest_cat() {
        return contest_cat;
    }

    public void setContest_cat(String contest_cat) {
        this.contest_cat = contest_cat;
    }

    public String getChallenge_id() {
        return challenge_id;
    }

    public void setChallenge_id(String challenge_id) {
        this.challenge_id = challenge_id;
    }

    public String getMatchkey() {
        return matchkey;
    }

    public void setMatchkey(String matchkey) {
        this.matchkey = matchkey;
    }

    public String getFantasy_type() {
        return fantasy_type;
    }

    public void setFantasy_type(String fantasy_type) {
        this.fantasy_type = fantasy_type;
    }

    public String getEntryfee() {
        return entryfee;
    }

    public void setEntryfee(String entryfee) {
        this.entryfee = entryfee;
    }

    public String getWin_amount() {
        return win_amount;
    }

    public void setWin_amount(String win_amount) {
        this.win_amount = win_amount;
    }

    public String getMultiple_entryfee() {
        return multiple_entryfee;
    }

    public void setMultiple_entryfee(String multiple_entryfee) {
        this.multiple_entryfee = multiple_entryfee;
    }

    public String getTeam_limit() {
        return team_limit;
    }

    public void setTeam_limit(String team_limit) {
        this.team_limit = team_limit;
    }

    public String getGift_image() {
        return gift_image;
    }

    public void setGift_image(String gift_image) {
        this.gift_image = gift_image;
    }

    public String getCreated_by() {
        return created_by;
    }

    public void setCreated_by(String created_by) {
        this.created_by = created_by;
    }

    public String getContest_type() {
        return contest_type;
    }

    public void setContest_type(String contest_type) {
        this.contest_type = contest_type;
    }

    public String getExpert_name() {
        return expert_name;
    }

    public void setExpert_name(String expert_name) {
        this.expert_name = expert_name;
    }

    public String getContest_name() {
        return contest_name;
    }

    public void setContest_name(String contest_name) {
        this.contest_name = contest_name;
    }

    public String getAmount_type() {
        return amount_type;
    }

    public void setAmount_type(String amount_type) {
        this.amount_type = amount_type;
    }

    public String getBonus_percentage() {
        return bonus_percentage;
    }

    public void setBonus_percentage(String bonus_percentage) {
        this.bonus_percentage = bonus_percentage;
    }

    public String getPricecard_type() {
        return pricecard_type;
    }

    public void setPricecard_type(String pricecard_type) {
        this.pricecard_type = pricecard_type;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getC_type() {
        return c_type;
    }

    public void setC_type(String c_type) {
        this.c_type = c_type;
    }

    public String getGift_type() {
        return gift_type;
    }

    public void setGift_type(String gift_type) {
        this.gift_type = gift_type;
    }

    public String getRefercode() {
        return refercode;
    }

    public void setRefercode(String refercode) {
        this.refercode = refercode;
    }

    public String getMatchchallengeid() {
        return matchchallengeid;
    }

    public void setMatchchallengeid(String matchchallengeid) {
        this.matchchallengeid = matchchallengeid;
    }

    public int getMaximum_user() {
        return maximum_user;
    }

    public void setMaximum_user(int maximum_user) {
        this.maximum_user = maximum_user;
    }

    public int getJoinedusers() {
        return joinedusers;
    }

    public void setJoinedusers(int joinedusers) {
        this.joinedusers = joinedusers;
    }

    public int getMega_status() {
        return mega_status;
    }

    public void setMega_status(int mega_status) {
        this.mega_status = mega_status;
    }

    public Integer getDiscounted_price() {
        return discounted_price;
    }

    public void setDiscounted_price(Integer discounted_price) {
        this.discounted_price = discounted_price;
    }

    public int getIs_bonus() {
        return is_bonus;
    }

    public void setIs_bonus(int is_bonus) {
        this.is_bonus = is_bonus;
    }

    public int getMinimum_user() {
        return minimum_user;
    }

    public void setMinimum_user(int minimum_user) {
        this.minimum_user = minimum_user;
    }

    public int getConfirmed_challenge() {
        return confirmed_challenge;
    }

    public void setConfirmed_challenge(int confirmed_challenge) {
        this.confirmed_challenge = confirmed_challenge;
    }

    public int getConfirmed_flexible() {
        return confirmed_flexible;
    }

    public void setConfirmed_flexible(int confirmed_flexible) {
        this.confirmed_flexible = confirmed_flexible;
    }

    public int getMulti_entry() {
        return multi_entry;
    }

    public void setMulti_entry(int multi_entry) {
        this.multi_entry = multi_entry;
    }

    public int getIs_private() {
        return is_private;
    }

    public void setIs_private(int is_private) {
        this.is_private = is_private;
    }

    public int getIs_running() {
        return is_running;
    }

    public void setIs_running(int is_running) {
        this.is_running = is_running;
    }

    public int getIs_expert() {
        return is_expert;
    }

    public void setIs_expert(int is_expert) {
        this.is_expert = is_expert;
    }

    public int getIs_duplicated() {
        return is_duplicated;
    }

    public void setIs_duplicated(int is_duplicated) {
        this.is_duplicated = is_duplicated;
    }

    public boolean isIs_deleted() {
        return is_deleted;
    }

    public void setIs_deleted(boolean is_deleted) {
        this.is_deleted = is_deleted;
    }

    public boolean isIsselected() {
        return isselected;
    }

    public void setIsselected(boolean isselected) {
        this.isselected = isselected;
    }

    public double getWinning_percentage() {
        return winning_percentage;
    }

    public void setWinning_percentage(double winning_percentage) {
        this.winning_percentage = winning_percentage;
    }

    public String getWin_amount_str() {
        return win_amount_str;
    }

    public void setWin_amount_str(String win_amount_str) {
        this.win_amount_str = win_amount_str;
    }

    public int getUserteamnumber() {
        return userteamnumber;
    }

    public void setUserteamnumber(int userteamnumber) {
        this.userteamnumber = userteamnumber;
    }

    public int getUserrank() {
        return userrank;
    }

    public void setUserrank(int userrank) {
        this.userrank = userrank;
    }

    public double getUserpoints() {
        return userpoints;
    }

    public void setUserpoints(double userpoints) {
        this.userpoints = userpoints;
    }

    public double getTotalwinning() {
        return totalwinning;
    }

    public void setTotalwinning(double totalwinning) {
        this.totalwinning = totalwinning;
    }

    public String getMatchOverContestid() {
        return matchOverContestid;
    }

    public void setMatchOverContestid(String matchOverContestid) {
        this.matchOverContestid = matchOverContestid;
    }

    public int getTotalwinners() {
        return totalwinners;
    }

    public void setTotalwinners(int totalwinners) {
        this.totalwinners = totalwinners;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeTypedList(data);
        dest.writeString(catname);
        dest.writeString(catid);
        dest.writeTypedList(matchpricecards);
        dest.writeTypedList(userTeams);
        dest.writeString(_id);
        dest.writeString(contest_cat);
        dest.writeString(challenge_id);
        dest.writeString(matchOverContestid);
        dest.writeString(matchkey);
        dest.writeString(fantasy_type);
        dest.writeString(entryfee);
        dest.writeString(win_amount);
        dest.writeString(multiple_entryfee);
        dest.writeString(team_limit);
        dest.writeString(gift_image);
        dest.writeString(created_by);
        dest.writeString(contest_type);
        dest.writeString(expert_name);
        dest.writeString(contest_name);
        dest.writeString(amount_type);
        dest.writeString(bonus_percentage);
        dest.writeString(pricecard_type);
        dest.writeString(image);
        dest.writeString(c_type);
        dest.writeString(gift_type);
        dest.writeString(refercode);
        dest.writeString(matchchallengeid);
        dest.writeString(type);
        dest.writeString(win_amount_str);
        dest.writeInt(maximum_user);
        dest.writeInt(joinedusers);
        dest.writeInt(mega_status);
        dest.writeInt(is_bonus);
        dest.writeInt(minimum_user);
        dest.writeInt(confirmed_challenge);
        dest.writeInt(multi_entry);
        dest.writeInt(is_private);
        dest.writeInt(is_running);
        dest.writeInt(is_expert);
        dest.writeInt(is_duplicated);
        dest.writeInt(userteamnumber);
        dest.writeInt(userrank);
        dest.writeInt(totalwinners);
        dest.writeByte((byte) (is_deleted ? 1 : 0));
        dest.writeByte((byte) (isselected ? 1 : 0));
        dest.writeDouble(winning_percentage);
        dest.writeDouble(userpoints);
        dest.writeDouble(totalwinning);
    }
}

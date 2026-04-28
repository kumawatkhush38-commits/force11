package com.sp.force11.Fragment;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.sp.force11.API.ApiClient;
import com.sp.force11.API.ApiInterface;
import com.sp.force11.Adapter.StatsAdapter;
import com.sp.force11.Pojo.DataItem;
import com.sp.force11.Pojo.DataItem1;
import com.sp.force11.Pojo.StatsGetSet;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.ConnectionDetector;
import com.sp.force11.Utils.UserSessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StatsFragment extends Fragment {

    private Context context;
    private UserSessionManager session;

    public String match_key;
    private ConnectionDetector cd;
    private ProgressDialog progressDialog;
    private RecyclerView statsRecyclerView;
    private LinearLayout noContestLL;
    private SwipeRefreshLayout swipeRefresh;
    private String TAG;
    private StatsAdapter statsAdapter;
    private List<DataItem> dataItems; // Use DataItem directly for the adapter
    private boolean isLoading = false;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d("fetchStats", "accessed1");
        if (getArguments() != null) {
            match_key = getArguments().getString("match_key");
            Log.d("fetchStats", "onCreate: " + match_key);
        } else {
            Log.d("fetchStats", "onCreate: no");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_stats, container, false);
        context = getActivity();

        TAG = ((Activity) context).getClass().getSimpleName();
        session = new UserSessionManager(context);
        cd = new ConnectionDetector(context);
        progressDialog = AppUtils.getProgressDialog(context);

        noContestLL = v.findViewById(R.id.noTeamsLL);
        statsRecyclerView = v.findViewById(R.id.stats);
        swipeRefresh = v.findViewById(R.id.swipeRefresh);

        // Initialize the list for the adapter
        dataItems = new ArrayList<>();
        statsAdapter = new StatsAdapter(dataItems); // Pass dataItems to the adapter

        // Set RecyclerView LayoutManager and Adapter
        statsRecyclerView.setLayoutManager(new LinearLayoutManager(context));
        statsRecyclerView.setAdapter(statsAdapter);

        // Fetch stats data on first load
        fetchStatsData();

        // Handle swipe refresh
        swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                fetchStatsData(); // Refresh the data
            }
        });

        return v;
    }

    private void fetchStatsData() {
        if (!cd.isConnectingToInternet()) {
            Toast.makeText(context, "No internet connection", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isLoading) return; // Prevent multiple calls
        isLoading = true;
        progressDialog.show();

        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<StatsGetSet> call = apiInterface.STATS_GET_SET(match_key);

        call.enqueue(new Callback<StatsGetSet>() {
            @Override
            public void onResponse(@NonNull Call<StatsGetSet> call, @NonNull Response<StatsGetSet> response) {
                progressDialog.dismiss();
                isLoading = false;
                if (response.isSuccessful() && response.body() != null) {
                    StatsGetSet statsGetSet = response.body();
                    if (statsGetSet.isSuccess()) {
                        dataItems.clear(); // Clear previous data
                        dataItems.addAll(statsGetSet.getData()); // Add new data
                        statsAdapter.notifyDataSetChanged(); // Notify the adapter
                        noContestLL.setVisibility(dataItems.isEmpty() ? View.VISIBLE : View.GONE);
                    } else {
                        Toast.makeText(context, statsGetSet.getMessage(), Toast.LENGTH_SHORT).show();
                        noContestLL.setVisibility(View.VISIBLE); // Show no data view
                    }
                } else {
                    Toast.makeText(context, "Failed to fetch data", Toast.LENGTH_SHORT).show();
                    noContestLL.setVisibility(View.VISIBLE); // Show no data view
                }
                swipeRefresh.setRefreshing(false); // Stop refreshing
            }

            @Override
            public void onFailure(@NonNull Call<StatsGetSet> call, @NonNull Throwable t) {
                progressDialog.dismiss();
                isLoading = false;
                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.d("Error", "onFailure: " + t.getMessage());
                noContestLL.setVisibility(View.VISIBLE); // Show no data view
                swipeRefresh.setRefreshing(false); // Stop refreshing
            }
        });
    }
}

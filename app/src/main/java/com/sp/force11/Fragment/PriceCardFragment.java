package com.sp.force11.Fragment;

import android.content.Context;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.sp.force11.Adapter.PriceCardAdapter;
import com.sp.force11.Pojo.priceCardGetSet;
import com.sp.force11.R;

import java.util.ArrayList;

public class PriceCardFragment extends Fragment {

    Context context;
    RecyclerView priceCardRV;
    ArrayList<priceCardGetSet> list;

    public PriceCardFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            list= getArguments().getParcelableArrayList("price_list");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v = inflater.inflate(R.layout.fragment_price_card, container, false);
        context = getActivity();

        priceCardRV = v.findViewById(R.id.priceCardRV);
        priceCardRV.setLayoutManager(new LinearLayoutManager(context));
        priceCardRV.setAdapter(new PriceCardAdapter(context,list));

        return v;
    }

}
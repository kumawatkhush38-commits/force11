package com.sp.force11.Activity.OverFantasy;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.sp.force11.Adapter.OverFantasy.previewQuestionsAdapter;
import com.sp.force11.Pojo.Overs.PreviewQuestionsGetSet;
import com.sp.force11.R;

import java.util.ArrayList;

public class PreviewQuestionActivity extends AppCompatActivity {

    RecyclerView questions;
    ArrayList<PreviewQuestionsGetSet> questionsList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preview_question);

        findViewById(R.id.back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        TextView title = findViewById(R.id.title);
        title.setText("Question Answer");

        questionsList = getIntent().getParcelableArrayListExtra("questionsList");

        questions = findViewById(R.id.questions);
        questions.setLayoutManager(new LinearLayoutManager(PreviewQuestionActivity.this));
        questions.setAdapter(new previewQuestionsAdapter(PreviewQuestionActivity.this,questionsList));
    }
}
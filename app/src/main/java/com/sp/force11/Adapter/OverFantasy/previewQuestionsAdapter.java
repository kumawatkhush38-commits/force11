package com.sp.force11.Adapter.OverFantasy;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sp.force11.Pojo.Overs.PreviewQuestionsGetSet;
import com.sp.force11.R;

import java.util.ArrayList;

public class previewQuestionsAdapter extends RecyclerView.Adapter<previewQuestionsAdapter.QuestionsViewHolder>{

    Context context;
    ArrayList<PreviewQuestionsGetSet> list;

    public previewQuestionsAdapter(Context context, ArrayList<PreviewQuestionsGetSet> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public QuestionsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new QuestionsViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.preview_question_single,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull QuestionsViewHolder holder, int position) {
        holder.questionNumber.setText("Question "+(position+1));
        holder.question.setText(list.get(position).getQuestion());
        holder.givenAnswer.setText(list.get(position).getGiven_answer());
        holder.result.setText(list.get(position).getCorrect_answer());
        holder.points.setText(list.get(position).getActual_point()+" Pts");

        if(list.get(position).getCorrect_answer().equals("")){
            holder.givenAnswer.setTextColor(context.getColor(R.color.blue_text_color));
            holder.title_correct_answer.setVisibility(View.GONE);
            holder.result.setVisibility(View.GONE);
            holder.points.setVisibility(View.GONE);
        } else if(list.get(position).getGiven_answer().equals(list.get(position).getCorrect_answer())){
            holder.givenAnswer.setTextColor(context.getColor(R.color.green_color));
            holder.title_correct_answer.setVisibility(View.GONE);
            holder.result.setVisibility(View.GONE);
            holder.points.setVisibility(View.VISIBLE);
        } else {
            holder.givenAnswer.setTextColor(context.getColor(R.color.red));
            holder.title_correct_answer.setVisibility(View.VISIBLE);
            holder.result.setVisibility(View.VISIBLE);
            holder.points.setVisibility(View.VISIBLE);
        }

        if(list.get(position).getGiven_answer().equals(""))
            holder.givenAnswer.setText("-");
        else
            holder.givenAnswer.setText(list.get(position).getGiven_answer());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class QuestionsViewHolder extends RecyclerView.ViewHolder {

        TextView question,questionNumber,givenAnswer,result,points,title_correct_answer;

        public QuestionsViewHolder(@NonNull View itemView) {
            super(itemView);
            questionNumber = itemView.findViewById(R.id.questionNumber);
            question = itemView.findViewById(R.id.question);
            givenAnswer = itemView.findViewById(R.id.givenAnswer);
            result = itemView.findViewById(R.id.result);
            points = itemView.findViewById(R.id.points);
            title_correct_answer = itemView.findViewById(R.id.title_correct_answer);
        }
    }
}

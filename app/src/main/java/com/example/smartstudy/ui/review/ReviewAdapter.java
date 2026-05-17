package com.example.smartstudy.ui.review;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartstudy.R;
import com.example.smartstudy.domain.model.Quiz;

import java.util.ArrayList;
import java.util.List;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.VH> {

    private final List<Quiz.Question> questions = new ArrayList<>();
    private final List<Integer> userAnswers = new ArrayList<>();

    public void setData(List<Quiz.Question> qs, List<Integer> answers) {
        questions.clear();
        questions.addAll(qs);
        userAnswers.clear();
        if (answers != null) userAnswers.addAll(answers);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_review, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Quiz.Question q = questions.get(position);
        Integer userIdx = position < userAnswers.size() ? userAnswers.get(position) : null;
        int correctIdx = q.getCorrectAnswerIndex();
        String correct = q.getOptions().get(correctIdx);

        holder.tvQuestionNumber.setText("Question " + (position + 1));
        holder.tvQuestionText.setText(q.getText());

        String userAnswer;
        boolean isCorrect = userIdx != null && userIdx == correctIdx;
        if (userIdx == null || userIdx < 0 || userIdx >= q.getOptions().size()) {
            userAnswer = holder.itemView.getContext().getString(R.string.review_no_answer);
        } else {
            userAnswer = q.getOptions().get(userIdx);
        }
        holder.tvYourAnswer.setText(holder.itemView.getContext()
                .getString(R.string.review_your_answer, userAnswer));
        holder.tvYourAnswer.setTextColor(isCorrect ? Color.parseColor("#2E7D32") : Color.parseColor("#C62828"));

        holder.tvCorrectAnswer.setText(holder.itemView.getContext()
                .getString(R.string.review_correct_answer, correct));
        holder.tvCorrectAnswer.setVisibility(isCorrect ? View.GONE : View.VISIBLE);
    }

    @Override
    public int getItemCount() {
        return questions.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvQuestionNumber, tvQuestionText, tvYourAnswer, tvCorrectAnswer;

        VH(@NonNull View itemView) {
            super(itemView);
            tvQuestionNumber = itemView.findViewById(R.id.tvQuestionNumber);
            tvQuestionText = itemView.findViewById(R.id.tvQuestionText);
            tvYourAnswer = itemView.findViewById(R.id.tvYourAnswer);
            tvCorrectAnswer = itemView.findViewById(R.id.tvCorrectAnswer);
        }
    }
}

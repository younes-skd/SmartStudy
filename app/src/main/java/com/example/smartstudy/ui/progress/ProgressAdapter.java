package com.example.smartstudy.ui.progress;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartstudy.R;
import com.example.smartstudy.domain.model.Quiz;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProgressAdapter extends RecyclerView.Adapter<ProgressAdapter.ViewHolder> {

    public interface OnClickListener {
        void onClick(Quiz quiz);
    }

    private final List<Quiz> history = new ArrayList<>();
    private final OnClickListener listener;

    public ProgressAdapter(OnClickListener listener) {
        this.listener = listener;
    }

    public void setHistory(List<Quiz> newHistory) {
        history.clear();
        history.addAll(newHistory);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_quiz_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Quiz quiz = history.get(position);
        holder.bind(quiz);
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(quiz);
        });
    }

    @Override
    public int getItemCount() {
        return history.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTopic, tvScore, tvDate;
        private final SimpleDateFormat dateFormat =
                new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTopic = itemView.findViewById(R.id.tvTopic);
            tvScore = itemView.findViewById(R.id.tvScore);
            tvDate = itemView.findViewById(R.id.tvDate);
        }

        public void bind(Quiz quiz) {
            tvTopic.setText(quiz.getTopic());
            int total = quiz.getQuestions().size();
            if (total > 0) {
                tvScore.setText("Score: " + quiz.getScore() + " / " + total);
            } else {
                tvScore.setText("Score: " + quiz.getScore());
            }
            tvDate.setText(dateFormat.format(new Date(quiz.getDate())));
        }
    }
}

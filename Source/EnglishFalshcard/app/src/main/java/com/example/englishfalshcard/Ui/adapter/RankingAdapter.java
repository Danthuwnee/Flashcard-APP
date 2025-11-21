package com.example.englishfalshcard.Model;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.englishfalshcard.R;

import java.util.List;

public class RankingAdapter extends RecyclerView.Adapter<RankingAdapter.ViewHolder> {

    private List<Participant> participants;

    // Constructor để nhận danh sách dữ liệu
    public RankingAdapter(List<Participant> participants) {
        this.participants = participants;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate layout item_ranking.xml
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.itemrank, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // Gán dữ liệu cho mỗi item
        Participant participant = participants.get(position);
        holder.rankTextView.setText(String.valueOf(position + 1)); // Hiển thị xếp hạng
        holder.nameTextView.setText(participant.getName());        // Hiển thị tên người dùng
        holder.scoreTextView.setText(String.valueOf(participant.getScore())); // Hiển thị điểm
    }

    @Override
    public int getItemCount() {
        // Trả về số lượng phần tử
        return participants.size();
    }

    // ViewHolder để ánh xạ các thành phần trong layout
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView rankTextView, nameTextView, scoreTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            rankTextView = itemView.findViewById(R.id.rank);
            nameTextView = itemView.findViewById(R.id.name);
            scoreTextView = itemView.findViewById(R.id.score);
        }
    }
}

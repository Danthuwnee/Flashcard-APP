package com.example.englishfalshcard.Ui.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.englishfalshcard.Model.Topic;
import com.example.englishfalshcard.R;
import com.bumptech.glide.Glide;
import com.example.englishfalshcard.Ui.main.main.EditTopic;
import com.example.englishfalshcard.Ui.main.main.InfomationTopic;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class TopicAdapter extends RecyclerView.Adapter<TopicAdapter.TopicViewHolder> {

    private List<Topic> topics;
    private OnTopicClickListener clickListener;
    private Boolean issetting;
    private Context context;
    // Constructor
    public TopicAdapter(List<Topic> topics, OnTopicClickListener clickListener, Boolean issetting, Context context) {
        this.topics = topics;
        this.clickListener = clickListener;
        this.issetting = issetting;
        this.context = context;
    }

    // Phương thức setTopics để cập nhật dữ liệu mới
    public void setTopics(List<Topic> newTopics) {
        this.topics = newTopics;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TopicViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_topic, parent, false);
        return new TopicViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TopicViewHolder holder, int position) {
        if (topics != null && position < topics.size()) {
            Topic topic = topics.get(position);
            // Hiển thị thông tin
            holder.topicTitle.setText(topic.getName());
            holder.topicDre.setText(topic.getDescription());
            holder.createdByName.setText("Created by: " + topic.getCreatedByName());

            // Ẩn hoặc hiển thị nút Settings tùy theo điều kiện (ví dụ: trang hiện tại)
            if (issetting) {
                holder.issetting.setVisibility(View.VISIBLE);
                holder.issetting.setOnClickListener(v -> {
                    Intent intent = new Intent(context, EditTopic.class);
                    intent.putExtra("topicId", topic.getId()); // Chỉ truyền ID của Topic
                    context.startActivity(intent);
                });
                holder.isdelete.setVisibility(View.VISIBLE);
            }
            if (topic.isLocked()) {
                holder.isLock.setImageResource(R.drawable.lock); // Đặt hình ảnh khi bị khóa
            } else {
                holder.isLock.setImageResource(R.drawable.padlock);    // Đặt hình ảnh khi không bị khóa
            }
            // Nếu bạn muốn sử dụng Glide để load ảnh (nếu có)
            Glide.with(holder.itemView.getContext())
                    .load(topic.getImageUrl()) // URL hình ảnh từ Firebase hoặc link trực tuyến
                    .placeholder(R.drawable.macdinh) // Hình ảnh mặc định khi load
                    .into(holder.topicImage);

            // Hiển thị trạng thái khóa


            // Gán sự kiện click
            holder.itemView.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onTopicClick(topic);
                    Intent intent = new Intent(context, InfomationTopic.class);
                    intent.putExtra("topicId", topic.getId()); // Chỉ truyền ID của Topic
                    context.startActivity(intent);
                }
            });

            // Xử lý sự kiện xóa topic
            holder.isdelete.setOnClickListener(v -> {
                deleteTopic(topic, position);
            });
        }
    }

    @Override
    public int getItemCount() {
        return (topics != null) ? topics.size() : 0;
    }
    // ViewHolder
    public static class TopicViewHolder extends RecyclerView.ViewHolder {
        TextView topicTitle, topicDre, createdByName;
        ImageView isLock, topicImage, issetting, isdelete;

        public TopicViewHolder(@NonNull View itemView) {
            super(itemView);
            topicTitle = itemView.findViewById(R.id.topicTitle);
            topicDre = itemView.findViewById(R.id.topicDre);
            createdByName = itemView.findViewById(R.id.createdByName);
            isLock = itemView.findViewById(R.id.isLock);
            topicImage = itemView.findViewById(R.id.topicImage);
            issetting = itemView.findViewById(R.id.isseting);
            isdelete = itemView.findViewById(R.id.isdelete);
        }
    }
    // Phương thức để xóa topic
// Phương thức để xóa topic
    private void deleteTopic(final Topic topic, final int position) {
        // Tạo một AlertDialog yêu cầu người dùng xác nhận
        new AlertDialog.Builder(context)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa topic này?")
                .setPositiveButton("OK", (dialog, which) -> {
                    // Xóa topic khỏi Firestore
                    FirebaseFirestore db = FirebaseFirestore.getInstance();
                    db.collection("topics")
                            .document(topic.getId())  // Sử dụng topic.getId() để lấy đúng documentId
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                // Xóa thành công từ Firestore, bây giờ xóa nó khỏi danh sách
                                if (position >= 0 && position < topics.size()) {
                                    topics.remove(position); // Xóa phần tử khỏi danh sách topics
                                    notifyItemRemoved(position); // Cập nhật RecyclerView
                                    // Kiểm tra nếu có các phần tử phía sau cần cập nhật lại vị trí
                                    if (position < topics.size()) {
                                        notifyItemRangeChanged(position, topics.size());
                                    }

                                    // Cập nhật thông báo cho người dùng
                                    Toast.makeText(context, "Topic deleted successfully!", Toast.LENGTH_SHORT).show();
                                }
                            })
                            .addOnFailureListener(e -> {
                                // Nếu có lỗi khi xóa từ Firestore
                                Toast.makeText(context, "Failed to delete topic. Please try again.", Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("Hủy", (dialog, which) -> {
                    dialog.dismiss();
                })
                .show();
    }



    // Interface để xử lý sự kiện click
    public interface OnTopicClickListener {
        void onTopicClick(Topic topic);
    }
}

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
import androidx.recyclerview.widget.RecyclerView;

import com.example.englishfalshcard.Model.Folder;
import com.example.englishfalshcard.Model.Topic;
import com.example.englishfalshcard.R;
import com.example.englishfalshcard.Ui.main.main.InfomationTopic;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;
 // Whether multi-select is enabled

    // Constructor
    public class TopicAdapter2 extends RecyclerView.Adapter<TopicAdapter2.TopicViewHolder2> {

        private List<Topic> topics;
        private List<Topic> selectedTopics; // Danh sách các chủ đề đã chọn
        private Context context;
        private boolean isMultiSelectEnabled; // Kiểm tra chế độ đa chọn
        private FirebaseFirestore firestore;
        private String folderid;

        // Constructor
        public TopicAdapter2(List<Topic> topics, Context context, boolean isMultiSelectEnabled,String folderid) {
            this.topics = topics;
            this.selectedTopics = new ArrayList<>();
            this.context = context;
            this.isMultiSelectEnabled = isMultiSelectEnabled;
            this.firestore = FirebaseFirestore.getInstance();
            this.folderid = folderid;

        }

        // Lấy danh sách các chủ đề đã chọn
        public List<Topic> getSelectedTopics() {
            return selectedTopics;
        }

        @NonNull
        @Override
        public TopicViewHolder2 onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            // Inflate layout cho mỗi item
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.itemtopic2, parent, false);
            return new TopicViewHolder2(view);
        }

        @Override
        public void onBindViewHolder(@NonNull TopicViewHolder2 holder, int position) {
            Topic topic = topics.get(position);
            // Hiển thị thông tin cơ bản
            holder.topicTitle.setText(topic.getName());
            holder.topicDre.setText(topic.getDescription());
            holder.createdByName.setText("Created by: " + topic.getCreatedByName());

            // Hiển thị/ẩn các phần tử UI dựa trên chế độ đa chọn
            if (isMultiSelectEnabled) {
                holder.isdelete.setVisibility(View.VISIBLE); // Hiển thị biểu tượng xóa
                holder.topicaddfolder.setVisibility(View.GONE);
                holder.itemView.setOnClickListener(view -> {
                    Intent intent = new Intent(context, InfomationTopic.class);
                    intent.putExtra("topicId", topic.getId()); // Chỉ truyền ID của Topic
                    context.startActivity(intent);// Cập nhật UI sau khi chuyển đổi
                });// Ẩn biểu tượng thêm
            } else {
                holder.isdelete.setVisibility(View.GONE); // Ẩn biểu tượng xóa
                holder.topicaddfolder.setVisibility(View.VISIBLE);
                holder.itemView.setOnClickListener(v -> {
                    toggleSelection(topic);
                    updateSelectionUI(holder, topic); // Cập nhật UI sau khi chuyển đổi
                });// Hiển thị biểu tượng thêm
            }
            // Cập nhật UI về trạng thái chọn của chủ đề
            updateSelectionUI(holder, topic);

            // Xử lý sự kiện nhấn vào để chuyển đổi lựa chọn (nếu chế độ đa chọn đang được bật)


            // Xử lý sự kiện nhấn vào biểu tượng xóa
            holder.isdelete.setOnClickListener(v -> {
                // Gọi phương thức để xóa ID của chủ đề khỏi thư mục trong Firebase
                removeTopicFromFolder(topic,folderid);
            });
        }

        @Override
        public int getItemCount() {
            return topics != null ? topics.size() : 0;
        }

        // Cập nhật UI phản ánh trạng thái chọn (thêm/xóa lựa chọn)
        private void updateSelectionUI(TopicViewHolder2 holder, Topic topic) {
            // Kiểm tra trạng thái chọn và cập nhật UI tương ứng
            if (selectedTopics.contains(topic)) {
                holder.topicaddfolder.setImageResource(R.drawable.minus); // Hiển thị "minus" cho chủ đề đã chọn
            } else {
                holder.topicaddfolder.setImageResource(R.drawable.add); // Hiển thị "add" cho chủ đề chưa chọn
            }
        }

        // Chuyển đổi lựa chọn chủ đề (thêm/xóa)
        private void toggleSelection(Topic topic) {
            if (selectedTopics.contains(topic)) {
                selectedTopics.remove(topic); // Bỏ chọn nếu đã chọn
            } else {
                selectedTopics.add(topic); // Chọn nếu chưa chọn
            }
        }

        // Phương thức để xóa chủ đề khỏi thư mục trong Firebase
        private void removeTopicFromFolder(Topic topic, String folderid) {
            // Giả sử chúng ta có một collection "folders" lưu trữ các thư mục
            // Chúng ta sẽ xóa ID của chủ đề khỏi thư mục mà không xóa chủ đề thực tế// Giả sử chủ đề có ID thư mục
            if (folderid != null) {
                // Tham chiếu đến tài liệu thư mục
                DocumentReference folderRef = firestore.collection("folders").document(folderid);

                // Xóa ID của chủ đề khỏi mảng "topics" trong thư mục
                folderRef.update("topicIds", FieldValue.arrayRemove(topic.getId()))
                        .addOnSuccessListener(aVoid -> {
                            // Xóa ID chủ đề khỏi thư mục thành công
                            Toast.makeText(context, "Chủ đề đã bị xóa khỏi thư mục", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> {
                            // Lỗi khi xóa ID chủ đề khỏi thư mục
                            Toast.makeText(context, "Xóa chủ đề thất bại", Toast.LENGTH_SHORT).show();
                        });
            }
        }

        // Cập nhật danh sách các chủ đề (khi dữ liệu thay đổi)
        public void setTopics(List<Topic> topics) {
            this.topics = topics;
            notifyDataSetChanged();
        }

        // ViewHolder đại diện cho mỗi item trong RecyclerView
        public static class TopicViewHolder2 extends RecyclerView.ViewHolder {
            TextView topicTitle, topicDre, createdByName;
            ImageView topicaddfolder, isdelete;

            public TopicViewHolder2(@NonNull View itemView) {
                super(itemView);
                topicTitle = itemView.findViewById(R.id.topicTitle);
                topicDre = itemView.findViewById(R.id.topicDre);
                createdByName = itemView.findViewById(R.id.createdByName); // TextView cho tên người tạo
                topicaddfolder = itemView.findViewById(R.id.topicaddfolder); // ImageView cho việc thêm/xóa lựa chọn
                isdelete = itemView.findViewById(R.id.isdelete); // ImageView cho xóa
            }
        }
    }


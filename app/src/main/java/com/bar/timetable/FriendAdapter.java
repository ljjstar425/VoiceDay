package com.bar.timetable;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class FriendAdapter extends RecyclerView.Adapter<FriendAdapter.FriendViewHolder> {

    public interface OnFriendClickListener {
        void onFriendClick(@NonNull Friend friend);
    }

    public static final int VIEW_TYPE_STAR = 0;
    public static final int VIEW_TYPE_RADIO = 1;

    private final List<Friend> originalList;
    private final List<Friend> filteredList;
    private final OnFriendClickListener listener;
    private final int viewType; // ⭐ or 🔘 모드

    public FriendAdapter(@NonNull List<Friend> friends,
                         @NonNull OnFriendClickListener listener,
                         int viewType) {
        this.originalList = friends;
        this.filteredList = new ArrayList<>(friends);
        this.listener = listener;
        this.viewType = viewType;
    }

    @NonNull
    @Override
    public FriendViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewTypeParam) {
        int layoutId = (viewType == VIEW_TYPE_RADIO)
                ? R.layout.item_friend_radio
                : R.layout.item_friend_star;

        View view = LayoutInflater.from(parent.getContext())
                .inflate(layoutId, parent, false);
        return new FriendViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FriendViewHolder holder, int position) {
        Friend friend = filteredList.get(position);
        holder.bind(friend);
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    /** 검색 필터 */
    public void filter(String query) {
        filteredList.clear();
        if (query == null || query.trim().isEmpty()) {
            filteredList.addAll(originalList);
        } else {
            String lower = query.toLowerCase();
            for (Friend f : originalList) {
                if (f.getName().toLowerCase().contains(lower)) {
                    filteredList.add(f);
                }
            }
        }
        notifyDataSetChanged();
    }

    class FriendViewHolder extends RecyclerView.ViewHolder {

        View iconLeft;      // ⭐ 또는 🔘
        TextView tvName;

        FriendViewHolder(@NonNull View itemView) {
            super(itemView);
            iconLeft = itemView.findViewById(R.id.iconLeft);
            tvName = itemView.findViewById(R.id.tvFriendName);
        }

        void bind(Friend friend) {
            tvName.setText(friend.getName());

            // 🔘 모드일 때는 RadioButton 체크 표시
            if (iconLeft instanceof RadioButton) {
                RadioButton rb = (RadioButton) iconLeft;
                rb.setChecked(friend.isSelected());
            } else {
                // ⭐ 모드일 때는 선택 여부에 따라 state 변경 (선택 시 꽉 찬 별로 바꾸고 싶으면 여기서 변경)
                iconLeft.setSelected(friend.isSelected());
            }

            itemView.setOnClickListener(v -> {
                // 하나만 선택되도록 originalList 기준으로 isSelected 갱신
                for (Friend f : originalList) {
                    f.setSelected(f == friend);
                }
                notifyDataSetChanged();

                if (listener != null) {
                    listener.onFriendClick(friend);
                }
            });
        }
    }
}

package com.example.itor.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.itor.R;
import java.util.List;

public class TimeSlotAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    // הגדרת סוגי הפריטים
    public static final int TYPE_HEADER = 0;
    public static final int TYPE_SLOT = 1;

    // מחלקה פנימית שמייצגת פריט ברשימה (או כותרת או שעה)
    public static class SlotItem {
        public String text;
        public int type; // TYPE_HEADER או TYPE_SLOT

        public SlotItem(String text, int type) {
            this.text = text;
            this.type = type;
        }
    }

    private List<SlotItem> items;
    private OnTimeSlotClickListener listener;
    private int selectedPosition = -1;

    public interface OnTimeSlotClickListener {
        void onTimeSlotClicked(String time);
    }

    public TimeSlotAdapter(List<SlotItem> items, OnTimeSlotClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    // פונקציה שאומרת לאדפטר איזה סוג פריט זה (כותרת או שעה)
    @Override
    public int getItemViewType(int position) {
        return items.get(position).type;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            // טעינת עיצוב כותרת
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_time_header, parent, false);
            return new HeaderViewHolder(view);
        } else {
            // טעינת עיצוב שעה רגילה
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_time_slot, parent, false);
            return new SlotViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        SlotItem item = items.get(position);

        if (getItemViewType(position) == TYPE_HEADER) {
            // טיפול בכותרת
            HeaderViewHolder headerHolder = (HeaderViewHolder) holder;
            headerHolder.tvHeaderTitle.setText(item.text);
        } else {
            // טיפול בשעה
            SlotViewHolder slotHolder = (SlotViewHolder) holder;
            slotHolder.tvTime.setText(item.text);

            // לוגיקה של בחירה וצבעים
            if (selectedPosition == position) {
                slotHolder.cardView.setCardBackgroundColor(Color.parseColor("#6200EE"));
                slotHolder.tvTime.setTextColor(Color.WHITE);
            } else {
                slotHolder.cardView.setCardBackgroundColor(Color.WHITE);
                slotHolder.tvTime.setTextColor(Color.BLACK);
            }

            slotHolder.itemView.setOnClickListener(v -> {
                int previousPos = selectedPosition;
                selectedPosition = holder.getBindingAdapterPosition();
                notifyItemChanged(previousPos);
                notifyItemChanged(selectedPosition);
                listener.onTimeSlotClicked(item.text);
            });
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // ViewHolder לשעה
    public static class SlotViewHolder extends RecyclerView.ViewHolder {
        TextView tvTime;
        CardView cardView;
        public SlotViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tvTime);
            cardView = itemView.findViewById(R.id.cardTimeSlot);
        }
    }

    // ViewHolder לכותרת
    public static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvHeaderTitle;
        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHeaderTitle = itemView.findViewById(R.id.tvHeaderTitle);
        }
    }
}

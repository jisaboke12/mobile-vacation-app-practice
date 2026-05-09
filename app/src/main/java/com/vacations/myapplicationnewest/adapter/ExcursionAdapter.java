package com.vacations.myapplicationnewest.adapter;

import android.app.Activity;
import android.content.Context;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.vacations.myapplicationnewest.R;
import com.vacations.myapplicationnewest.database.AppDatabase;
import com.vacations.myapplicationnewest.entities.Excursion;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ExcursionAdapter extends RecyclerView.Adapter<ExcursionAdapter.ExcursionViewHolder> {

    private List<Excursion> excursions = new ArrayList<>();
    private final ExcursionClickListener clickListener;
    private final Context context;
    private AppDatabase db;

    public interface ExcursionClickListener {
        void onEditClick(Excursion excursion);
        void onDeleteClick(Excursion excursion);
    }

    public ExcursionAdapter(ExcursionClickListener clickListener, Context context) {
        this.clickListener = clickListener;
        this.context = context;
        this.db = AppDatabase.getDatabase(context);
    }

    @NonNull
    @Override
    public ExcursionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.excursion_item, parent, false);
        return new ExcursionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExcursionViewHolder holder, int position) {
        Excursion current = excursions.get(position);
        holder.bind(current);
    }

    @Override
    public int getItemCount() {
        return excursions.size();
    }

    public void setExcursions(List<Excursion> excursions) {
        this.excursions = excursions;
        notifyDataSetChanged();
    }

    class ExcursionViewHolder extends RecyclerView.ViewHolder {
        private final TextView excursionTitle;
        private final TextView excursionDate;
        private final TextView alertStatus;
        private final ImageButton editButton;
        private final ImageButton deleteButton;

        private ExcursionViewHolder(View itemView) {
            super(itemView);
            excursionTitle = itemView.findViewById(R.id.excursion_title);
            excursionDate = itemView.findViewById(R.id.excursion_date);
            alertStatus = itemView.findViewById(R.id.alert_status);
            editButton = itemView.findViewById(R.id.edit_button);
            deleteButton = itemView.findViewById(R.id.delete_button);

            editButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    clickListener.onEditClick(excursions.get(position));
                }
            });

            deleteButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    showDeleteConfirmationDialog(excursions.get(position), position);
                }
            });
        }

        public void bind(Excursion excursion) {
            excursionTitle.setText(excursion.getExcursionName());

            SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
            String dateStr = excursion.getExcursionDate() != null ?
                    dateFormat.format(excursion.getExcursionDate()) : "Date not set";
            excursionDate.setText("Date: " + dateStr);

            alertStatus.setText("Alert: " + (excursion.isHasAlert() ? "On" : "Off"));
        }
    }

    private void showDeleteConfirmationDialog(Excursion excursion, int position) {
        Context dialogContext = new ContextThemeWrapper(context, R.style.CustomDatePickerDialog);
        new AlertDialog.Builder(dialogContext)
                .setTitle("Delete Excursion")
                .setMessage("Are you sure you want to delete this excursion?")
                .setPositiveButton("OK", (dialog, which) -> {
                    new Thread(() -> {
                        db.excursionDao().delete(excursion);
                        ((Activity) context).runOnUiThread(() -> {
                            excursions.remove(position);
                            notifyItemRemoved(position);
                            Toast.makeText(context, "Excursion deleted", Toast.LENGTH_SHORT).show();
                        });
                    }).start();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

}

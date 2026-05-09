package com.vacations.myapplicationnewest.adapter;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.vacations.myapplicationnewest.R;
import com.vacations.myapplicationnewest.entities.Vacation;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VacationAdapter extends RecyclerView.Adapter<VacationAdapter.VacationViewHolder> {
    private List<Vacation> vacations = new ArrayList<>();
    private final VacationClickListener clickListener;
    private static final String TAG = "VacationAdapter";

    public interface VacationClickListener {
        void onVacationClick(Vacation vacation);
        void onDeleteClick(Vacation vacation);
    }

    public VacationAdapter(VacationClickListener clickListener) {
        this.clickListener = clickListener;
        Log.d(TAG, "Adapter was created");
    }

    @NonNull
    @Override
    public VacationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.vacation_item, parent, false);
        return new VacationViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull VacationViewHolder holder, int position) {
        Vacation currentVacation = vacations.get(position);
        holder.bind(currentVacation);
    }

    @Override
    public int getItemCount() {
        return vacations.size();
    }

    public void setVacations(List<Vacation> vacations) {
        this.vacations = vacations != null ? vacations : new ArrayList<>();
        notifyDataSetChanged();
    }

    class VacationViewHolder extends RecyclerView.ViewHolder {
        private final TextView vacationTitle;
        private final TextView vacationDestination;
        private final TextView vacationDates;
        private final TextView alertStatus;
        private final ImageButton deleteButton;

        public VacationViewHolder(View itemView) {
            super(itemView);
            vacationTitle = itemView.findViewById(R.id.vacation_title);
            vacationDestination = itemView.findViewById(R.id.vacation_destination);
            vacationDates = itemView.findViewById(R.id.vacation_dates);
            alertStatus = itemView.findViewById(R.id.alert_status);
            deleteButton = itemView.findViewById(R.id.delete_button);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    clickListener.onVacationClick(vacations.get(position));
                }
            });

            deleteButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    clickListener.onDeleteClick(vacations.get(position));
                }
            });
        }

        public void bind(Vacation vacation) {
            if (vacation != null) {
                vacationTitle.setText(vacation.getVacationName());
                vacationDestination.setText(vacation.getDestination());

                SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
                String startDateStr = vacation.getStartDate() != null ?
                        dateFormat.format(vacation.getStartDate()) : "Not set";
                String endDateStr = vacation.getEndDate() != null ?
                        dateFormat.format(vacation.getEndDate()) : "Not set";

                vacationDates.setText("From: " + startDateStr + " To: " + endDateStr);

                alertStatus.setText("Alerts: " + (vacation.isHasAlert() ? "On" : "Off"));
                Log.d(TAG, "Bound vacation: " + vacation.getVacationName());
            } else {
                Log.e(TAG, "Null Vacation");
            }
        }
    }
}

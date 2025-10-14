package com.mikiuwu.taskmaster.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mikiuwu.taskmaster.R;
import com.mikiuwu.taskmaster.TaskFormActivity;
import com.mikiuwu.taskmaster.models.Task;
import com.mikiuwu.taskmaster.DashboardActivity;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private List<Task> taskList;
    private Context context;

    public TaskAdapter(List<Task> taskList, Context context) {
        this.taskList = taskList;
        this.context = context;
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView title, description;
        CheckBox checkbox;
        Button edit, delete;

        public TaskViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.taskTitle);
            description = itemView.findViewById(R.id.taskDescription);
            checkbox = itemView.findViewById(R.id.taskCheckbox);
            edit = itemView.findViewById(R.id.editButton);
            delete = itemView.findViewById(R.id.deleteButton);
        }
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);

        holder.title.setText(task.getTitle());
        holder.description.setText(task.getDescription());

        // Desvincular listener previo antes de actualizar el estado
        holder.checkbox.setOnCheckedChangeListener(null);
        holder.checkbox.setChecked(task.isCompleted());

        // Estilo visual si está completada
        if (task.isCompleted()) {
            holder.title.setPaintFlags(holder.title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.title.setPaintFlags(holder.title.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }

        // Reasignar listener después de actualizar el estado
        holder.checkbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            task.setCompleted(isChecked);
            notifyItemChanged(holder.getAdapterPosition());
        });

        holder.edit.setOnClickListener(v -> {
            Intent intent = new Intent(context, TaskFormActivity.class);
            intent.putExtra("index", holder.getAdapterPosition());
            intent.putExtra("title", task.getTitle());
            intent.putExtra("description", task.getDescription());
            context.startActivity(intent);
        });

        holder.delete.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            DashboardActivity.taskList.remove(currentPosition);
            notifyItemRemoved(currentPosition);
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }
}
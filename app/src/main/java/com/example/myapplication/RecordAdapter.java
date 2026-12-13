package com.example.myapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

public class RecordAdapter extends ArrayAdapter<RecordModel> {

    private Context context;
    private List<RecordModel> recordList;

    public RecordAdapter(@NonNull Context context, @NonNull List<RecordModel> recordList) {
        super(context, R.layout.item_record, recordList);
        this.context = context;
        this.recordList = recordList;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_record, parent, false);
        }

        RecordModel record = recordList.get(position);

        TextView tvFirst = convertView.findViewById(R.id.tvRecordFirst);
        TextView tvSecond = convertView.findViewById(R.id.tvRecordSecond);

        if (record != null) {
            tvFirst.setText(record.getFirstText());
            tvSecond.setText(record.getSecondText());
        }

        return convertView;
    }
}

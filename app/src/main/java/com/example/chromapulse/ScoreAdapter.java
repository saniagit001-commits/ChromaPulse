package com.example.chromapulse;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class ScoreAdapter extends BaseAdapter {

    public interface OnMoreClickListener {
        void onMoreClick(View anchor, Score score);
    }

    private final Context context;
    private final OnMoreClickListener listener;
    private final List<Score> items = new ArrayList<>();

    public ScoreAdapter(Context context, OnMoreClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    /** Replace the data and tell the ListView to redraw. */
    public void setData(List<Score> data) {
        items.clear();
        items.addAll(data);
        notifyDataSetChanged();
    }

    // The 3 methods every adapter must answer
    @Override
    public int getCount() { return items.size(); }

    @Override
    public Score getItem(int position) { return items.get(position); }

    @Override
    public long getItemId(int position) { return items.get(position).id; }

    // ViewHolder: remembers the row's views so findViewById runs only once per row
    private static class ViewHolder {
        TextView player, meta, points;
        ImageButton more;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder h;
        if (convertView == null) {
            // Row is created only when no recycled row is available
            convertView = LayoutInflater.from(context).inflate(R.layout.item_score, parent, false);
            h = new ViewHolder();
            h.player = convertView.findViewById(R.id.tvPlayer);
            h.meta = convertView.findViewById(R.id.tvMeta);
            h.points = convertView.findViewById(R.id.tvPoints);
            h.more = convertView.findViewById(R.id.btnMore);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }

        Score s = getItem(position);
        h.player.setText(s.player);
        h.meta.setText(context.getString(R.string.score_meta, s.mode, s.date));
        h.points.setText(context.getString(R.string.score_points, s.score));
        h.more.setOnClickListener(v -> listener.onMoreClick(v, s));

        return convertView;
    }
}
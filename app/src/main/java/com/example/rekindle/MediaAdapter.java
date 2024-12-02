package com.example.rekindle;

import android.content.Context;
import android.media.MediaPlayer;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.VideoView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.rekindle.R;
import java.util.List;
import com.example.rekindle.MediaItem;

public class MediaAdapter extends RecyclerView.Adapter<MediaAdapter.MediaViewHolder> {

    private List<MediaItem> mediaList;

    public MediaAdapter(List<MediaItem> mediaList) {
        this.mediaList = mediaList;
    }

    @NonNull
    @Override
    public MediaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_media, parent, false);
        return new MediaViewHolder(view);
    }

    private boolean isImageUri(Context context, Uri uri) {
        String type = context.getContentResolver().getType(uri);
        return type != null && type.startsWith("image");
    }

    @Override
    public void onBindViewHolder(@NonNull MediaViewHolder holder, int position) {
        MediaItem mediaItem = mediaList.get(position);
        Uri mediaUri = Uri.parse(mediaItem.getMediaUri());
        Context context = holder.itemView.getContext();

        if (isImageUri(context, mediaUri)) {
            // Display image
            holder.imageView.setVisibility(View.VISIBLE);
            holder.videoView.setVisibility(View.GONE);
            Glide.with(context)
                    .load(mediaUri)
                    .into(holder.imageView);
        } else {
            // Display video
            holder.imageView.setVisibility(View.GONE);
            holder.videoView.setVisibility(View.VISIBLE);

            holder.videoView.setVideoURI(mediaUri);
            holder.videoView.setOnPreparedListener(mediaPlayer -> mediaPlayer.setLooping(true));
            holder.videoView.setOnErrorListener((mp, what, extra) -> true); // Suppress error dialog
            holder.videoView.start();
            holder.videoView.seekTo(0);
            holder.videoView.pause();
            holder.videoView.setOnClickListener( (v) -> {
                if(((VideoView)v).isPlaying()) {
                    ((VideoView) v).pause();
                }
                else {
                    ((VideoView) v).resume();
                }
            });
            holder.videoView.setOnCompletionListener(mp -> {
                mp.start();
                mp.seekTo(0);
                mp.pause();
            });
        }
    }

    @Override
    public int getItemCount() {
        return mediaList.size();
    }

    public static class MediaViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        VideoView videoView;

        public MediaViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
            videoView = itemView.findViewById(R.id.videoView);
        }
    }
}

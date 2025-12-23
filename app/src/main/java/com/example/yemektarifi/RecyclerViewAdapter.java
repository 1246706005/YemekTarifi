package com.example.yemektarifi;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RecyclerViewAdapter extends RecyclerView.Adapter<RecyclerViewAdapter.ViewHolder>{

    private final List<Food> foodList;
    private final Context context;

    public RecyclerViewAdapter(List<Food> _foodList, Context _context){
        this.foodList = _foodList;
        this.context = _context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_items, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        if (position >= foodList.size() || position < 0) return;

        Food currentFood = foodList.get(position);

        // 1. Resmi Çekme ve Ayarlama
        byte[] bytes = currentFood.getImage();
        if (bytes != null && bytes.length > 0) {
            Bitmap image = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            holder.foodImage.setImageBitmap(image);
        } else {
            holder.foodImage.setImageResource(R.drawable.outline_add_photo_alternate_24);
        }

        // 2. Adı Ayarlama
        holder.foodName.setText(currentFood.getName());

        // 3. Tıklama İşlemi
        holder.rcView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentPosition = holder.getAdapterPosition();
                if (currentPosition != RecyclerView.NO_POSITION) {
                    Intent intent = new Intent(context, InsertUpdate.class);
                    intent.putExtra("event", "update");
                    intent.putExtra("foodId", String.valueOf(foodList.get(currentPosition).getId()));
                    context.startActivity(intent);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return foodList != null ? foodList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder{

        RelativeLayout rcView;
        ImageView foodImage;
        TextView foodName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            rcView = itemView.findViewById(R.id.listItemRCView);
            foodName = itemView.findViewById(R.id.listItemName);
            foodImage = itemView.findViewById(R.id.listItemImage);
        }
    }
}

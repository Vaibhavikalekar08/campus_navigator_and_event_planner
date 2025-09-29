package com.example.players_recyclerview;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class PlayerAdapter extends RecyclerView.Adapter<PlayerAdapter.MyViewHolder>{

    private final com.example.players_recyclerview.MainActivity MainActivity;
    private ArrayList<Player> players;
    private MainActivity mainActivity;
    public PlayerAdapter(MainActivity mainActivity, ArrayList<Player> playerArrayList) {

        this.MainActivity=mainActivity;
        this.players=playerArrayList;
    }


    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View itemView= LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list,parent,false);
        return  new MyViewHolder(itemView);

    }

    @Override
    public void onBindViewHolder(@NonNull PlayerAdapter.MyViewHolder holder, int position) {

        Player currentPlayer=players.get(position);
        holder.playername.setText(currentPlayer.getpPlayername());
        holder.playerphone.setText(currentPlayer.getPlayerphone());

    }




    @Override
    public int getItemCount() {
        return players.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }
}

package com.example.chromapulse;

public class Score {
    public int id;
    public String player;
    public int score;
    public String mode;
    public String date;

    public Score(int id, String player, int score, String mode, String date) {
        this.id = id;
        this.player = player;
        this.score = score;
        this.mode = mode;
        this.date = date;
    }
}
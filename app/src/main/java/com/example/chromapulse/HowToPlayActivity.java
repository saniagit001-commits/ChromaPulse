package com.example.chromapulse;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

public class HowToPlayActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_how_to_play);

        // Data source: a string-array from res/values/arrays.xml
        String[] rules = getResources().getStringArray(R.array.rules);

        // DEFAULT adapter: built-in ArrayAdapter + built-in row layout
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, rules);

        ListView listRules = findViewById(R.id.listRules);
        listRules.setAdapter(adapter);
    }
}
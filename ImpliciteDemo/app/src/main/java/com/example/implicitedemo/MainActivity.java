package com.example.implicitedemo;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {
    Button call, dial, Browse;


    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        call = findViewById(R.id.call);
        dial = findViewById(R.id.dial);
        Browse = findViewById(R.id.Browse);

        call.setOnClickListener(this);
        dial.setOnClickListener(this);
        Browse.setOnClickListener(this);


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.call) {
            Intent i = new Intent(Intent.ACTION_CALL, Uri.parse("tel:8625897099"));
            startActivity(i);
        } else if (view.getId() == R.id.dial) {
            Intent i = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:8625897099"));
            startActivity(i);
        } else {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("https://youtube.com"));
            startActivity(i);
        }
    }
}
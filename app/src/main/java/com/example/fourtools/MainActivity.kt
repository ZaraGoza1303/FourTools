package com.example.fourtools

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.fourtools.databinding.ActivityMainBinding
import com.example.fourtools.util.DatabaseHelper
import android.widget.Toast

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        var dbhelper = DatabaseHelper(this)
        dbhelper.writableDatabase

        binding.btnAllUser.setOnClickListener {
            dbhelper.selectAllUser()
            Toast.makeText(this, "Data berhasil di simpan", Toast.LENGTH_LONG).show()
        }
    }
}
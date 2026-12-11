package com.example.carrental.ui.author

import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.core.view.isVisible
import com.example.carrental.R
import com.example.carrental.databinding.ActivityAuthorBinding

class AuthorActivity : ComponentActivity() {

    private var _binding: ActivityAuthorBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        _binding = ActivityAuthorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.statusBarColor = getColor(R.color.author_background)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnDetails.setOnClickListener {
            val isExpanded = binding.tvExtraInfo.isVisible

            binding.tvExtraInfo.isVisible = !isExpanded

            if (isExpanded) {
                binding.btnDetails.text = getString(R.string.author_details)
            } else {
                binding.btnDetails.text = getString(R.string.author_hide_details)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
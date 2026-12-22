package com.example.drivenext.ui.lessor

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.drivenext.R
import com.example.drivenext.ui.main.MainActivity

class AddCarSuccessFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_add_car_success, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.btnGoHome).setOnClickListener {
            val activity = requireActivity()
            if (activity is MainActivity) {
                activity.navigateToHomeTab()
            }
        }
    }
}
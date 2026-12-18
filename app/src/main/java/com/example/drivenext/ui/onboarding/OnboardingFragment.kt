package com.example.drivenext.ui.onboarding

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.drivenext.R

class OnboardingFragment : Fragment(R.layout.fragment_onboarding) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val args = requireArguments()
        view.findViewById<TextView>(R.id.tvTitle).text = args.getString(ARG_TITLE)
        view.findViewById<TextView>(R.id.tvDescription).text = args.getString(ARG_DESCRIPTION)
        view.findViewById<ImageView>(R.id.ivImage).setImageResource(args.getInt(ARG_IMAGE))
    }

    companion object {
        private const val ARG_TITLE = "title"
        private const val ARG_DESCRIPTION = "description"
        private const val ARG_IMAGE = "image"

        fun newInstance(page: OnboardingPage): OnboardingFragment {
            return OnboardingFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_TITLE, page.title)
                    putString(ARG_DESCRIPTION, page.description)
                    putInt(ARG_IMAGE, page.imageRes)
                }
            }
        }
    }
}
package com.example.abil.Admin

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.abil.LoginActivity
import com.example.abil.databinding.FragmentAdminProfileBinding

class AdminProfileFragment : Fragment() {

    private var _binding: FragmentAdminProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminProfileBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        aturToolbar()

        val pref = requireContext().getSharedPreferences(
            "user_pref",
            Context.MODE_PRIVATE
        )

        binding.tvNamaAdmin.text =
            pref.getString("username", "Admin")

        binding.tvNikAdmin.text =
            pref.getString("nik", "-")

        binding.tvRoleAdmin.text = "ADMIN"

        binding.btnAdminLogout.setOnClickListener {
            konfirmasiLogout()
        }
    }

    private fun aturToolbar() {
        val activity = requireActivity() as AppCompatActivity

        activity.setSupportActionBar(binding.toolbar)
        activity.supportActionBar?.title = "Profil Admin"
        activity.supportActionBar?.setDisplayHomeAsUpEnabled(false)

        binding.toolbar.setTitleTextColor(Color.WHITE)
        binding.toolbar.setBackgroundColor(Color.parseColor("#1E5631"))
    }

    private fun konfirmasiLogout() {
        AlertDialog.Builder(requireContext())
            .setTitle("Keluar dari akun")
            .setMessage("Apakah kamu yakin ingin logout?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Keluar") { _, _ ->

                requireContext()
                    .getSharedPreferences(
                        "user_pref",
                        Context.MODE_PRIVATE
                    )
                    .edit()
                    .clear()
                    .apply()

                val intent = Intent(
                    requireContext(),
                    LoginActivity::class.java
                ).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                }

                startActivity(intent)
                requireActivity().finish()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

package org.hyperskill.simplebankmanager

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import org.hyperskill.simplebankmanager.databinding.FragmentViewBalanceBinding


class ViewBalanceFragment : Fragment() {

    private lateinit var binding: FragmentViewBalanceBinding

    private var balance: Double = VIEW_BALANCE_DEFAULT_BALANCE

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentViewBalanceBinding.inflate(inflater)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        balance = arguments?.getDouble(VIEW_BALANCE_BALANCE_KEY) ?: VIEW_BALANCE_DEFAULT_BALANCE

        setupViews()
    }

    @RequiresApi(Build.VERSION_CODES.N)
    private fun setupViews() {
        binding.viewBalanceAmountTextView.text =
            getString(R.string.balance_text, makeDoubleFormat(balance))
    }

    companion object {
        const val VIEW_BALANCE_BALANCE_KEY = "view_balance_balance"

        private const val VIEW_BALANCE_DEFAULT_BALANCE = 0.00
    }
}
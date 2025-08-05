package org.hyperskill.simplebankmanager

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResultListener
import androidx.navigation.fragment.findNavController
import org.hyperskill.simplebankmanager.PayBillsFragment.Companion.PAY_BILLS_BALANCE_KEY
import org.hyperskill.simplebankmanager.PayBillsFragment.Companion.PAY_BILLS_REQUEST_KEY
import org.hyperskill.simplebankmanager.TransferFundsFragment.Companion.TRANSFER_FUNDS_BALANCE_KEY
import org.hyperskill.simplebankmanager.TransferFundsFragment.Companion.TRANSFER_REQUEST_KEY
import org.hyperskill.simplebankmanager.ViewBalanceFragment.Companion.VIEW_BALANCE_BALANCE_KEY
import org.hyperskill.simplebankmanager.databinding.FragmentUserMenuBinding


class UserMenuFragment : Fragment() {

    private lateinit var binding: FragmentUserMenuBinding

    private var balance = 0.0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentUserMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        balance = arguments?.getDouble(USER_MENU_BALANCE_KEY) ?: 0.0

        setFragmentResultListener(TRANSFER_REQUEST_KEY) { _, bundle ->
            balance = bundle.getDouble(USER_MENU_BALANCE_KEY)
        }

        setFragmentResultListener(PAY_BILLS_REQUEST_KEY) { _, bundle ->
            balance = bundle.getDouble(USER_MENU_BALANCE_KEY)
        }

        setViews()
    }

    private fun setViews() {
        binding.userMenuWelcomeTextView.text = getString(
            R.string.welcome_username_text,
            arguments?.getString(USER_MENU_USERNAME_KEY) ?: "ERROR"
        )

        setClicks()
    }

    private fun setClicks() {
        binding.userMenuViewBalanceButton.setOnClickListener {
            findNavController()
                .navigate(
                    R.id.action_userMenuFragment_to_viewBalanceFragment,
                    bundleOf(VIEW_BALANCE_BALANCE_KEY to balance)
                )
        }

        binding.userMenuTransferFundsButton.setOnClickListener {
            findNavController()
                .navigate(
                    R.id.action_userMenuFragment_to_transferFundsFragment,
                    bundleOf(TRANSFER_FUNDS_BALANCE_KEY to balance)
                )
        }

        binding.userMenuExchangeCalculatorButton.setOnClickListener {
            findNavController()
                .navigate(R.id.action_userMenuFragment_to_calculateExchangeFragment)
        }

        binding.userMenuPayBillsButton.setOnClickListener {
            findNavController()
                .navigate(
                    R.id.action_userMenuFragment_to_payBillsFragment,
                    bundleOf(PAY_BILLS_BALANCE_KEY to balance)
                )
        }
    }

    companion object {
        const val USER_MENU_USERNAME_KEY = "username"
        const val USER_MENU_BALANCE_KEY = "balance"
    }
}
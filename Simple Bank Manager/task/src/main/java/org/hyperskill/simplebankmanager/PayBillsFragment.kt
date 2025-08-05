package org.hyperskill.simplebankmanager

import android.app.AlertDialog
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResult
import org.hyperskill.simplebankmanager.UserMenuFragment.Companion.USER_MENU_BALANCE_KEY
import org.hyperskill.simplebankmanager.databinding.FragmentPayBillsBinding
import java.util.HashMap


class PayBillsFragment : Fragment() {

    private lateinit var binding: FragmentPayBillsBinding

    private val defaultBillInfoMap = mapOf(
        "ELEC" to Triple("Electricity", "ELEC", 45.0),
        "GAS" to Triple("Gas", "GAS", 20.0),
        "WTR" to Triple("Water", "WTR", 25.5)
    )

    private var billInfoMap: Map<String, Triple<String, String, Double>> = emptyMap()

    private var currentBalance: Double = 0.0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentPayBillsBinding.inflate(inflater)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rawMap = requireActivity().intent.extras?.getSerializable("billInfo") as? Map<*, *>

        billInfoMap = rawMap?.mapNotNull { (key, value) ->
            val k = key as? String ?: return@mapNotNull null
            val triple = value as? Triple<*, *, *> ?: return@mapNotNull null
            val first = triple.first as? String ?: return@mapNotNull null
            val second = triple.second as? String ?: return@mapNotNull null
            val third = triple.third as? Double ?: return@mapNotNull null
            k to Triple(first, second, third)
        }?.toMap() ?: defaultBillInfoMap

        setViews()
    }

    @RequiresApi(Build.VERSION_CODES.N)
    private fun setViews() {

        currentBalance = arguments?.getDouble(PAY_BILLS_BALANCE_KEY) ?: 0.0

        binding.payBillsShowBillInfoButton.setOnClickListener {

            val billCode = binding.payBillsCodeInputEditText.text.toString()

            if (billCode !in billInfoMap.keys) {
                AlertDialog.Builder(requireContext())
                    .setTitle(getString(R.string.alert_error_title))
                    .setMessage(getString(R.string.alert_wrong_code_message))
                    .setPositiveButton(getString(R.string.alert_ok_btn)) { _, _ -> }
                    .show()
            } else {
                val (billName, billCode, billAmount) = billInfoMap.getValue(billCode)

                AlertDialog.Builder(requireContext())
                    .setTitle(getString(R.string.alert_bill_info_title))
                    .setMessage(
                        getString(
                            R.string.name_billcode_amount_message,
                            billName,
                            billCode,
                            makeDoubleFormat(billAmount)
                        )
                    )
                    .setPositiveButton(getString(R.string.confirm_btn)) { _, _ ->

                        if (currentBalance >= billAmount) {
                            Toast.makeText(
                                requireContext(),
                                getString(R.string.payment_successful, billName),
                                Toast.LENGTH_SHORT
                            ).show()

                            currentBalance = currentBalance - billAmount

                            setFragmentResult(
                                PAY_BILLS_REQUEST_KEY,
                                bundleOf(USER_MENU_BALANCE_KEY to currentBalance)
                            )
                        } else {
                            openNotEnoughFundsAlert()
                        }
                    }
                    .setNegativeButton(getString(R.string.cancel_btn)) { _, _ -> }
                    .show()
            }


        }
    }

    private fun openNotEnoughFundsAlert() {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.alert_error_title))
            .setMessage(getString(R.string.alert_not_enough_funds_message))
            .setPositiveButton(getString(R.string.alert_ok_btn)) { _, _ -> }
            .show()
    }

    companion object {
        const val PAY_BILLS_BALANCE_KEY = "payBillsBalanceKey"
        const val PAY_BILLS_REQUEST_KEY = "payBills_request_key"
        private const val PAY_BILLS_MAP_KEY = "billInfo"
    }
}

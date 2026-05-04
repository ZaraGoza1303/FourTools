package com.example.fourtools.fragment

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.CycleInterpolator
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.fourtools.databinding.BottomSheetPinBinding
import com.example.fourtools.repository.UserRepository
import com.example.fourtools.util.PreferenceHelper
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch
import java.security.MessageDigest

class PinBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetPinBinding? = null
    private val binding get() = _binding!!

    // Mode: SET_PIN, CONFIRM_PIN, VERIFY_OLD_PIN, CHANGE_NEW_PIN, CONFIRM_NEW_PIN
    enum class PinMode { SET_PIN, CONFIRM_PIN, VERIFY_OLD_PIN, CHANGE_NEW_PIN, CONFIRM_NEW_PIN }

    private var currentMode = PinMode.SET_PIN
    private var pinInput = StringBuilder()
    private var tempNewPin = ""  // store first entry during confirm step
    private var onPinSetListener: (() -> Unit)? = null

    companion object {
        private const val ARG_HAS_PIN = "has_pin"

        fun newInstance(hasPin: Boolean, onDone: () -> Unit): PinBottomSheet {
            val fragment = PinBottomSheet()
            val args = Bundle()
            args.putBoolean(ARG_HAS_PIN, hasPin)
            fragment.arguments = args
            fragment.onPinSetListener = onDone
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetPinBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val hasPin = arguments?.getBoolean(ARG_HAS_PIN) ?: false
        currentMode = if (hasPin) PinMode.VERIFY_OLD_PIN else PinMode.SET_PIN

        updateUI()
        setupNumpad()
    }

    private fun updateUI() {
        pinInput.clear()
        updateDots()

        when (currentMode) {
            PinMode.SET_PIN -> {
                binding.tvPinTitle.text = "Buat PIN"
                binding.tvPinSubtitle.text = "Masukkan 4 digit PIN baru Anda"
            }
            PinMode.CONFIRM_PIN -> {
                binding.tvPinTitle.text = "Konfirmasi PIN"
                binding.tvPinSubtitle.text = "Masukkan ulang PIN Anda"
            }
            PinMode.VERIFY_OLD_PIN -> {
                binding.tvPinTitle.text = "Verifikasi PIN"
                binding.tvPinSubtitle.text = "Masukkan PIN lama Anda"
            }
            PinMode.CHANGE_NEW_PIN -> {
                binding.tvPinTitle.text = "PIN Baru"
                binding.tvPinSubtitle.text = "Masukkan 4 digit PIN baru Anda"
            }
            PinMode.CONFIRM_NEW_PIN -> {
                binding.tvPinTitle.text = "Konfirmasi PIN Baru"
                binding.tvPinSubtitle.text = "Masukkan ulang PIN baru Anda"
            }
        }
    }

    private fun setupNumpad() {
        val numberKeys = listOf(
            binding.btn0 to "0", binding.btn1 to "1", binding.btn2 to "2",
            binding.btn3 to "3", binding.btn4 to "4", binding.btn5 to "5",
            binding.btn6 to "6", binding.btn7 to "7", binding.btn8 to "8",
            binding.btn9 to "9"
        )

        numberKeys.forEach { (btn, digit) ->
            btn.setOnClickListener {
                if (pinInput.length < 4) {
                    pinInput.append(digit)
                    updateDots()
                    if (pinInput.length == 4) {
                        handlePinComplete()
                    }
                }
            }
        }

        binding.btnBackspace.setOnClickListener {
            if (pinInput.isNotEmpty()) {
                pinInput.deleteCharAt(pinInput.length - 1)
                updateDots()
            }
        }
    }

    private fun updateDots() {
        val dots = listOf(binding.dot1, binding.dot2, binding.dot3, binding.dot4)
        dots.forEachIndexed { index, dot ->
            dot.setBackgroundResource(
                if (index < pinInput.length) com.example.fourtools.R.drawable.bg_pin_dot_filled
                else com.example.fourtools.R.drawable.bg_pin_dot_empty
            )
        }
    }

    private fun setDotsError() {
        val dots = listOf(binding.dot1, binding.dot2, binding.dot3, binding.dot4)
        dots.forEach { it.setBackgroundResource(com.example.fourtools.R.drawable.bg_pin_dot_error) }
        shakeDotsAnimation()
    }

    private fun shakeDotsAnimation() {
        val shake = ObjectAnimator.ofFloat(binding.llPinDots, "translationX", 0f, 18f, -18f, 12f, -12f, 6f, -6f, 0f)
        shake.duration = 400
        shake.interpolator = CycleInterpolator(1f)
        shake.start()
    }

    private fun handlePinComplete() {
        val context = requireContext()
        val enteredPin = pinInput.toString()
        val enteredHash = hashPin(enteredPin)

        when (currentMode) {
            PinMode.SET_PIN -> {
                // First entry: store temp and move to confirm
                tempNewPin = enteredHash
                currentMode = PinMode.CONFIRM_PIN
                updateUI()
            }

            PinMode.CONFIRM_PIN -> {
                if (enteredHash == tempNewPin) {
                    savePinToDatabase(enteredHash)
                } else {
                    setDotsError()
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        currentMode = PinMode.SET_PIN
                        tempNewPin = ""
                        updateUI()
                    }, 600)
                    Toast.makeText(context, "PIN tidak cocok, coba lagi", Toast.LENGTH_SHORT).show()
                }
            }

            PinMode.VERIFY_OLD_PIN -> {
                val storedPin = PreferenceHelper.getUser(context).pin
                if (enteredHash == storedPin) {
                    // Old PIN correct — proceed to change
                    currentMode = PinMode.CHANGE_NEW_PIN
                    updateUI()
                } else {
                    setDotsError()
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        pinInput.clear()
                        updateDots()
                    }, 600)
                    Toast.makeText(context, "PIN salah, coba lagi", Toast.LENGTH_SHORT).show()
                }
            }

            PinMode.CHANGE_NEW_PIN -> {
                tempNewPin = enteredHash
                currentMode = PinMode.CONFIRM_NEW_PIN
                updateUI()
            }

            PinMode.CONFIRM_NEW_PIN -> {
                if (enteredHash == tempNewPin) {
                    savePinToDatabase(enteredHash)
                } else {
                    setDotsError()
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        currentMode = PinMode.CHANGE_NEW_PIN
                        tempNewPin = ""
                        updateUI()
                    }, 600)
                    Toast.makeText(context, "PIN tidak cocok, coba lagi", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun savePinToDatabase(pinHash: String) {
        val context = requireContext()
        val user = PreferenceHelper.getUser(context)

        lifecycleScope.launch {
            try {
                val result = UserRepository.updatePin(user.id, pinHash)
                if (result.isSuccess) {
                    // Update session lokal
                    val updatedUser = user.copy(pin = pinHash)
                    PreferenceHelper.saveUser(context, updatedUser, PreferenceHelper.isRemembered(context))
                    
                    Toast.makeText(context, "PIN berhasil disimpan!", Toast.LENGTH_SHORT).show()
                    onPinSetListener?.invoke()
                    dismiss()
                } else {
                    Toast.makeText(context, "Gagal simpan ke server: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun hashPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(pin.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

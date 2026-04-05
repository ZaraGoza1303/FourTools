package com.example.fourtools.fragment

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.cardview.widget.CardView
import com.example.fourtools.R
import com.example.fourtools.model.Barang
import com.example.fourtools.util.ImageHelper
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class BarangDetailBottomSheet : BottomSheetDialogFragment() {

    private var barang: Barang? = null
    private var mode: String = "user"
    private var onEditClick: ((Barang) -> Unit)? = null

    fun setOnEditClickListener(listener: (Barang) -> Unit) {
        onEditClick = listener
    }

    companion object {
        private const val ARG_BARANG_ID = "barang_id"
        private const val ARG_NAMA = "nama"
        private const val ARG_KATEGORI = "kategori"
        private const val ARG_LOKASI = "lokasi"
        private const val ARG_JUMLAH_TERSEDIA = "jumlah_tersedia"
        private const val ARG_JUMLAH_TOTAL = "jumlah_total"
        private const val ARG_STATUS = "status"
        private const val ARG_DESKRIPSI = "deskripsi"
        private const val ARG_GAMBAR = "gambar"
        private const val ARG_MODE = "mode"

        fun newInstance(barang: Barang, mode: String = "user"): BarangDetailBottomSheet {
            val fragment = BarangDetailBottomSheet()
            val args = Bundle().apply {
                putString(ARG_MODE, mode)
                putInt(ARG_BARANG_ID, barang.id)
                putString(ARG_NAMA, barang.nama)
                putString(ARG_KATEGORI, barang.kategori)
                putString(ARG_LOKASI, barang.lokasi)
                putInt(ARG_JUMLAH_TERSEDIA, barang.jumlahTersedia)
                putInt(ARG_JUMLAH_TOTAL, barang.jumlahTotal)
                putString(ARG_STATUS, barang.status)
                putString(ARG_DESKRIPSI, barang.deskripsi)
                putString(ARG_GAMBAR, barang.gambar)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialogTheme)
        arguments?.let {
            mode = it.getString(ARG_MODE, "user")
            barang = Barang(
                id = it.getInt(ARG_BARANG_ID),
                gambar = it.getString(ARG_GAMBAR),
                nama = it.getString(ARG_NAMA) ?: "",
                lokasi = it.getString(ARG_LOKASI) ?: "",
                jumlahTotal = it.getInt(ARG_JUMLAH_TOTAL),
                jumlahTersedia = it.getInt(ARG_JUMLAH_TERSEDIA),
                status = it.getString(ARG_STATUS) ?: "",
                kategori = it.getString(ARG_KATEGORI) ?: "",
                deskripsi = it.getString(ARG_DESKRIPSI) ?: ""
            )
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottom_sheet_barang_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        barang?.let { bindData(view, it) }
    }

    private fun bindData(view: View, barang: Barang) {
        val cardIcon = view.findViewById<CardView>(R.id.card_icon_detail)
        val ivIcon = view.findViewById<ImageView>(R.id.iv_barang_icon_detail)
        val tvNama = view.findViewById<TextView>(R.id.tv_detail_nama)
        val tvKategori = view.findViewById<TextView>(R.id.tv_detail_kategori)
        val tvLokasi = view.findViewById<TextView>(R.id.tv_detail_lokasi)
        val tvStok = view.findViewById<TextView>(R.id.tv_detail_stok)
        val tvStatus = view.findViewById<TextView>(R.id.tv_detail_status)
        val tvDeskripsi = view.findViewById<TextView>(R.id.tv_detail_deskripsi)
        val progressStok = view.findViewById<ProgressBar>(R.id.progress_stok_detail)
        val btnPinjam = view.findViewById<CardView>(R.id.btn_pinjam_detail)
        val btnTutup = view.findViewById<TextView>(R.id.btn_tutup_detail)

        tvNama.text = barang.nama
        tvKategori.text = barang.kategori
        tvLokasi.text = barang.lokasi
        tvStok.text = "${barang.jumlahTersedia} / ${barang.jumlahTotal} Unit Tersedia"
        tvDeskripsi.text = if (barang.deskripsi.isEmpty()) "Tidak ada deskripsi." else barang.deskripsi

        // Status badge
        val isAvailable = barang.jumlahTersedia > 0
        tvStatus.text = if (isAvailable) "Tersedia" else "Tidak Tersedia"
        tvStatus.setTextColor(if (isAvailable) Color.parseColor("#065F46") else Color.parseColor("#991B1B"))
        tvStatus.setBackgroundColor(if (isAvailable) Color.parseColor("#D1FAE5") else Color.parseColor("#FEE2E2"))

        // Progress bar
        val percentage = if (barang.jumlahTotal > 0)
            (barang.jumlahTersedia.toFloat() / barang.jumlahTotal.toFloat() * 100).toInt()
        else 0
        progressStok.progress = percentage
        progressStok.progressTintList = ColorStateList.valueOf(
            if (percentage < 20) Color.parseColor("#EF4444") else Color.parseColor("#3B82F6")
        )

        // Load gambar
        if (!barang.gambar.isNullOrEmpty() && barang.gambar != "null") {
            val bitmap = ImageHelper.loadImageFromInternalStorage(requireContext(), barang.gambar!!)
            if (bitmap != null) {
                ivIcon.setImageBitmap(bitmap)
                ivIcon.scaleType = ImageView.ScaleType.CENTER_CROP
                ivIcon.clearColorFilter()
                cardIcon.setCardBackgroundColor(Color.WHITE)
            } else {
                setDefaultIcon(ivIcon, cardIcon, barang.kategori)
            }
        } else {
            setDefaultIcon(ivIcon, cardIcon, barang.kategori)
        }

        // Tombol aksi — beda behavior tergantung mode
        if (mode == "admin") {
            btnPinjam.isEnabled = true
            btnPinjam.alpha = 1f
            btnPinjam.setCardBackgroundColor(Color.parseColor("#10B981"))

            // Ganti teks tombol jadi "Edit Barang"
            val tvBtnLabel = btnPinjam.getChildAt(0) as? TextView
            tvBtnLabel?.text = "Edit Barang"

            btnPinjam.setOnClickListener {
                dismiss()
                onEditClick?.invoke(barang)
            }
        } else {
            // Mode user — logic pinjam seperti biasa
            if (isAvailable) {
                btnPinjam.isEnabled = true
                btnPinjam.alpha = 1f
                btnPinjam.setCardBackgroundColor(Color.parseColor("#3B82F6"))
            } else {
                btnPinjam.isEnabled = false
                btnPinjam.alpha = 0.5f
            }

            btnPinjam.setOnClickListener {
                dismiss()
                val formPinjam = FormPinjamFragment()
                formPinjam.setBarangData(barang)
                formPinjam.show(parentFragmentManager, "FormPinjamSheet")
            }
        }

        btnTutup.setOnClickListener { dismiss() }
    }

    private fun setDefaultIcon(ivIcon: ImageView, cardIcon: CardView, kategori: String) {
        val iconRes = when (kategori) {
            "Elektronik" -> android.R.drawable.ic_menu_myplaces
            "Olahraga" -> android.R.drawable.ic_menu_compass
            "Lab" -> android.R.drawable.ic_menu_info_details
            else -> android.R.drawable.ic_menu_gallery
        }
        val iconColor = when (kategori) {
            "Elektronik" -> Color.parseColor("#3B82F6")
            "Olahraga" -> Color.parseColor("#10B981")
            "Lab" -> Color.parseColor("#8B5CF6")
            else -> Color.parseColor("#64748B")
        }
        val bgColor = when (kategori) {
            "Elektronik" -> Color.parseColor("#EFF6FF")
            "Olahraga" -> Color.parseColor("#F0FDF4")
            "Lab" -> Color.parseColor("#F5F3FF")
            else -> Color.parseColor("#F1F5F9")
        }
        ivIcon.setImageResource(iconRes)
        ivIcon.setColorFilter(iconColor)
        ivIcon.scaleType = ImageView.ScaleType.FIT_CENTER
        cardIcon.setCardBackgroundColor(bgColor)
    }
}
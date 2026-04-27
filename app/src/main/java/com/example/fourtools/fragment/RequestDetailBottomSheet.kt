package com.example.fourtools.fragment

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import coil.load
import com.example.fourtools.R
import com.example.fourtools.model.PinjamRequest
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton

class RequestDetailBottomSheet : BottomSheetDialogFragment() {

    private var pinjamRequest: PinjamRequest? = null
    private var barangGambar: String? = null
    private var lokasiAmbil: String? = null
    private var isAdmin: Boolean = false
    private var isKmMode: Boolean = false
    private var onApproveClick: ((PinjamRequest) -> Unit)? = null
    private var onRejectClick: ((PinjamRequest) -> Unit)? = null
    private var onDeleteClick: ((PinjamRequest) -> Unit)? = null
    private var onCancelClick: ((PinjamRequest) -> Unit)? = null

    companion object {
        private const val ARG_REQUEST = "request"
        private const val ARG_GAMBAR = "gambar"
        private const val ARG_LOKASI = "lokasi"
        private const val ARG_IS_ADMIN = "is_admin"
        private const val ARG_IS_KM_MODE = "is_km_mode"

        fun newInstance(
            request: PinjamRequest,
            gambar: String?,
            lokasi: String?,
            isAdmin: Boolean = false,
            isKmMode: Boolean = false,
            onApprove: ((PinjamRequest) -> Unit)? = null,
            onReject: ((PinjamRequest) -> Unit)? = null,
            onDelete: ((PinjamRequest) -> Unit)? = null,
            onCancel: ((PinjamRequest) -> Unit)? = null
        ): RequestDetailBottomSheet {
            val fragment = RequestDetailBottomSheet()
            val args = Bundle().apply {
                putString("id", request.id)
                putString("barang_id", request.barangId)
                putString("user_id", request.userId)
                putString("barang_nama", request.barangNama)
                putString("username", request.username)
                putString("jurisdiction", request.jurisdictionPeminjam)
                putInt("jumlah", request.jumlah)
                putString("tgl_pinjam", request.tanggalPinjam)
                putString("tgl_kembali", request.tanggalKembali)
                putString("status", request.status)
                putString("alasan", request.alasan)
                putString("tgl_diambil", request.tanggalDiambil)
                putString("status_ambil", request.statusDiambil)
                putString("qr_code", request.qrCode)
                putString(ARG_GAMBAR, gambar)
                putString(ARG_LOKASI, lokasi)
                putBoolean(ARG_IS_ADMIN, isAdmin)
                putBoolean(ARG_IS_KM_MODE, isKmMode)
            }
            fragment.arguments = args
            fragment.onApproveClick = onApprove
            fragment.onRejectClick = onReject
            fragment.onDeleteClick = onDelete
            fragment.onCancelClick = onCancel
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialogTheme)
        
        arguments?.let { args ->
            barangGambar = args.getString(ARG_GAMBAR)
            lokasiAmbil = args.getString(ARG_LOKASI)
            isAdmin = args.getBoolean(ARG_IS_ADMIN, false)
            isKmMode = args.getBoolean(ARG_IS_KM_MODE, false)
            
            pinjamRequest = PinjamRequest(
                id = args.getString("id") ?: "",
                barangId = args.getString("barang_id") ?: "",
                userId = args.getString("user_id") ?: "",
                barangNama = args.getString("barang_nama") ?: "",
                username = args.getString("username") ?: "",
                jurisdictionPeminjam = args.getString("jurisdiction") ?: "",
                jumlah = args.getInt("jumlah"),
                tanggalPinjam = args.getString("tgl_pinjam") ?: "",
                tanggalKembali = args.getString("tgl_kembali") ?: "",
                status = args.getString("status") ?: "",
                alasan = args.getString("alasan") ?: "",
                tanggalDiambil = args.getString("tgl_diambil") ?: "",
                statusDiambil = args.getString("status_ambil") ?: "belum_ambil",
                qrCode = args.getString("qr_code") ?: ""
            )
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottom_sheet_request_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        pinjamRequest?.let { bindData(view, it) }
    }

    private fun bindData(view: View, request: PinjamRequest) {
        val cardIcon = view.findViewById<CardView>(R.id.card_icon_detail)
        val ivIcon = view.findViewById<ImageView>(R.id.iv_barang_icon_detail)
        val tvNama = view.findViewById<TextView>(R.id.tv_detail_nama)
        val tvJumlah = view.findViewById<TextView>(R.id.tv_detail_jumlah)
        val tvStatus = view.findViewById<TextView>(R.id.tv_detail_status)
        val tvTanggalPinjam = view.findViewById<TextView>(R.id.tv_detail_tanggal_pinjam)
        val tvTanggalKembali = view.findViewById<TextView>(R.id.tv_detail_tanggal_kembali)
        val tvAlasan = view.findViewById<TextView>(R.id.tv_detail_alasan)
        val layoutLokasi = view.findViewById<LinearLayout>(R.id.layout_lokasi_ambil)
        val tvLokasi = view.findViewById<TextView>(R.id.tv_detail_lokasi)
        val layoutTglDiambil = view.findViewById<LinearLayout>(R.id.layout_tanggal_diambil)
        val tvTglDiambil = view.findViewById<TextView>(R.id.tv_detail_tgl_diambil)
        val tvPeminjam = view.findViewById<TextView>(R.id.tv_detail_peminjam)
        val tvJurusan = view.findViewById<TextView>(R.id.tv_detail_jurusan)
        val layoutActions = view.findViewById<LinearLayout>(R.id.layout_actions)
        val btnApprove = view.findViewById<MaterialButton>(R.id.btn_approve)
        val btnReject = view.findViewById<MaterialButton>(R.id.btn_reject)
        val layoutDelete = view.findViewById<LinearLayout>(R.id.layout_delete)
        val btnDelete = view.findViewById<MaterialButton>(R.id.btn_delete)
        val layoutCancel = view.findViewById<LinearLayout>(R.id.layout_cancel)
        val btnCancel = view.findViewById<MaterialButton>(R.id.btn_cancel)

        tvNama.text = request.barangNama
        tvJumlah.text = "${request.jumlah} Unit"
        tvTanggalPinjam.text = request.tanggalPinjam
        tvTanggalKembali.text = request.tanggalKembali ?: "-"
        tvAlasan.text = request.alasan ?: "-"
        tvPeminjam.text = request.username
        tvJurusan.text = request.jurisdictionPeminjam.ifEmpty { "-" }

        val (statusText, bgColor, textColor) = when (request.status) {
            "pending" -> Triple("Menunggu", "#FEF3C7", "#92400E")
            "approved" -> Triple("Disetujui", "#D1FAE5", "#065F46")
            "taken" -> Triple("Diambil", "#3B82F6", "#FFFFFF")
            "rejected" -> Triple("Ditolak", "#FEE2E2", "#991B1B")
            "returned" -> Triple("Dikembalikan", "#10B981", "#FFFFFF")
            else -> Triple(request.status, "#F1F5F9", "#64748B")
        }

        tvStatus.text = statusText
        tvStatus.setTextColor(Color.parseColor(textColor))
        tvStatus.setBackgroundColor(Color.parseColor(bgColor))

        if (request.status == "approved" || request.status == "taken" || request.status == "returned") {
            if (!lokasiAmbil.isNullOrEmpty()) {
                layoutLokasi.visibility = View.VISIBLE
                tvLokasi.text = lokasiAmbil
            }
        }

        if (request.statusDiambil == "sudah_ambil" && !request.tanggalDiambil.isNullOrEmpty()) {
            layoutTglDiambil.visibility = View.VISIBLE
            tvTglDiambil.text = request.tanggalDiambil
        }

        if (isAdmin && request.status.lowercase() == "pending") {
            layoutActions.visibility = View.VISIBLE
            btnApprove.setOnClickListener {
                onApproveClick?.invoke(request)
                dismiss()
            }
            btnReject.setOnClickListener {
                onRejectClick?.invoke(request)
                dismiss()
            }
        } else {
            layoutActions.visibility = View.GONE
        }

        if (isAdmin && request.status.lowercase() in listOf("rejected", "returned")) {
            layoutDelete.visibility = View.VISIBLE
            btnDelete.setOnClickListener {
                onDeleteClick?.invoke(request)
                dismiss()
            }
        } else {
            layoutDelete.visibility = View.GONE
        }

        if (isKmMode && request.status == "pending") {
            layoutCancel.visibility = View.VISIBLE
            btnCancel.setOnClickListener {
                onCancelClick?.invoke(request)
                dismiss()
            }
        } else {
            layoutCancel.visibility = View.GONE
        }

        if (!barangGambar.isNullOrEmpty() && barangGambar != "null") {
            ivIcon.load(barangGambar) {
                crossfade(true)
                error(android.R.drawable.ic_menu_myplaces)
                fallback(android.R.drawable.ic_menu_myplaces)
            }
            ivIcon.scaleType = ImageView.ScaleType.CENTER_CROP
            cardIcon.setCardBackgroundColor(Color.WHITE)
        } else {
            setDefaultIcon(ivIcon, cardIcon)
        }
    }

    private fun setDefaultIcon(ivIcon: ImageView, cardIcon: CardView) {
        ivIcon.setImageResource(android.R.drawable.ic_menu_myplaces)
        ivIcon.setColorFilter(Color.parseColor("#3B82F6"))
        ivIcon.scaleType = ImageView.ScaleType.FIT_CENTER
        cardIcon.setCardBackgroundColor(Color.parseColor("#EFF6FF"))
    }
}
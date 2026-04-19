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
import com.example.fourtools.R
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.util.ImageHelper
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class RequestDetailBottomSheet : BottomSheetDialogFragment() {

    private var pinjamRequest: PinjamRequest? = null
    private var barangGambar: String? = null
    private var lokasiAmbil: String? = null

    companion object {
        private const val ARG_REQUEST = "request"
        private const val ARG_GAMBAR = "gambar"
        private const val ARG_LOKASI = "lokasi"

        fun newInstance(request: PinjamRequest, gambar: String?, lokasi: String?): RequestDetailBottomSheet {
            val fragment = RequestDetailBottomSheet()
            val args = Bundle().apply {
                putInt("id", request.id)
                putInt("barang_id", request.barangId)
                putInt("user_id", request.userId)
                putString("barang_nama", request.barangNama)
                putString("username", request.username)
                putString("jurisdiction", request.jurisdictionPeminjam)
                putInt("jumlah", request.jumlah)
                putString("tgl_pinjam", request.tanggalPinjam)
                putString("tgl_kembali", request.tanggalKembali)
                putString("status", request.status)
                putString("alasan", request.alasan)
                putString("pj", request.penanggungJawab)
                putString("tgl_diambil", request.tanggalDiambil)
                putString("status_ambil", request.statusDiambil)
                putString("qr_code", request.qrCode)
                putString("guru_nama", request.guruNama)
                putString(ARG_GAMBAR, gambar)
                putString(ARG_LOKASI, lokasi)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialogTheme)
        
        arguments?.let { args ->
            barangGambar = args.getString(ARG_GAMBAR)
            lokasiAmbil = args.getString(ARG_LOKASI)
            
            pinjamRequest = PinjamRequest(
                id = args.getInt("id"),
                barangId = args.getInt("barang_id"),
                userId = args.getInt("user_id"),
                barangNama = args.getString("barang_nama") ?: "",
                username = args.getString("username") ?: "",
                jurisdictionPeminjam = args.getString("jurisdiction") ?: "",
                jumlah = args.getInt("jumlah"),
                tanggalPinjam = args.getString("tgl_pinjam") ?: "",
                tanggalKembali = args.getString("tgl_kembali") ?: "",
                status = args.getString("status") ?: "",
                alasan = args.getString("alasan") ?: "",
                penanggungJawab = args.getString("pj") ?: "",
                tanggalDiambil = args.getString("tgl_diambil") ?: "",
                statusDiambil = args.getString("status_ambil") ?: "belum_ambil",
                qrCode = args.getString("qr_code") ?: "",
                guruNama = args.getString("guru_nama") ?: ""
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
        val tvTanggal = view.findViewById<TextView>(R.id.tv_detail_tanggal)
        val tvAlasan = view.findViewById<TextView>(R.id.tv_detail_alasan)
        val layoutLokasi = view.findViewById<LinearLayout>(R.id.layout_lokasi_ambil)
        val tvLokasi = view.findViewById<TextView>(R.id.tv_detail_lokasi)
        val layoutPj = view.findViewById<LinearLayout>(R.id.layout_penanggung_jawab)
        val tvPj = view.findViewById<TextView>(R.id.tv_detail_pj)
        val layoutTglDiambil = view.findViewById<LinearLayout>(R.id.layout_tanggal_diambil)
        val tvTglDiambil = view.findViewById<TextView>(R.id.tv_detail_tgl_diambil)
        val tvPeminjam = view.findViewById<TextView>(R.id.tv_detail_peminjam)
        val tvJurusan = view.findViewById<TextView>(R.id.tv_detail_jurusan)
        val layoutGuru = view.findViewById<LinearLayout>(R.id.layout_guru)
        val tvGuru = view.findViewById<TextView>(R.id.tv_detail_guru)

        tvNama.text = request.barangNama
        tvJumlah.text = "${request.jumlah} Unit"
        tvTanggal.text = "${request.tanggalPinjam} - ${request.tanggalKembali}"
        tvAlasan.text = if (request.alasan.isEmpty()) "-" else request.alasan
        tvPeminjam.text = request.username
        tvJurusan.text = request.jurisdictionPeminjam.ifEmpty { "-" }

        if (request.guruNama.isNotEmpty()) {
            layoutGuru.visibility = View.VISIBLE
            tvGuru.text = request.guruNama
        }

        val (statusText, bgColor, textColor) = when (request.status) {
            "pending" -> Triple("Pending", "#FEF3C7", "#92400E")
            "admin_approved" -> Triple("Menunggu Guru", "#DBEAFE", "#1E40AF")
            "guru_approved" -> Triple("QR Ready", "#D1FAE5", "#065F46")
            "taken" -> Triple("Diambil", "#3B82F6", "#FFFFFF")
            "rejected" -> Triple("Ditolak", "#FEE2E2", "#991B1B")
            "returned" -> Triple("Dikembalikan", "#10B981", "#FFFFFF")
            else -> Triple(request.status, "#F1F5F9", "#64748B")
        }

        tvStatus.text = statusText
        tvStatus.setTextColor(Color.parseColor(textColor))
        tvStatus.setBackgroundColor(Color.parseColor(bgColor))

        if (request.status == "admin_approved" || request.status == "guru_approved" || request.status == "taken" || request.status == "returned") {
            if (!lokasiAmbil.isNullOrEmpty()) {
                layoutLokasi.visibility = View.VISIBLE
                tvLokasi.text = lokasiAmbil
            }
            
            if (request.penanggungJawab.isNotEmpty()) {
                layoutPj.visibility = View.VISIBLE
                tvPj.text = request.penanggungJawab
            }
        }

        if (request.statusDiambil == "sudah_ambil" && request.tanggalDiambil.isNotEmpty()) {
            layoutTglDiambil.visibility = View.VISIBLE
            tvTglDiambil.text = request.tanggalDiambil
        }

        if (!barangGambar.isNullOrEmpty() && barangGambar != "null") {
            val bitmap = ImageHelper.loadImageFromInternalStorage(requireContext(), barangGambar!!)
            if (bitmap != null) {
                ivIcon.setImageBitmap(bitmap)
                ivIcon.scaleType = ImageView.ScaleType.CENTER_CROP
                cardIcon.setCardBackgroundColor(Color.WHITE)
            } else {
                setDefaultIcon(ivIcon, cardIcon)
            }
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
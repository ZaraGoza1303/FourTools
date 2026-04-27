package com.example.fourtools.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.example.fourtools.R
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.util.DateTimeUtils

class KmRequestAdapter(
    private var requestList: List<PinjamRequest>,
    private var lokasiMap: Map<String, String>,
    private var gambarMap: Map<String, String>,
    private val onItemClick: (PinjamRequest) -> Unit,
    private val onKembalikanClick: (PinjamRequest) -> Unit
) : RecyclerView.Adapter<KmRequestAdapter.RequestViewHolder>() {

    inner class RequestViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivBarangGambar: ImageView = itemView.findViewById(R.id.iv_barang_gambar)
        val tvBarangNama: TextView = itemView.findViewById(R.id.tv_barang_nama)
        val tvUsername: TextView = itemView.findViewById(R.id.tv_username)
        val tvJurusan: TextView = itemView.findViewById(R.id.tv_jurusan)
        val tvJumlah: TextView = itemView.findViewById(R.id.tv_jumlah)
        val tvTanggalPinjam: TextView = itemView.findViewById(R.id.tv_tanggal_pinjam)
        val tvTanggalKembali: TextView = itemView.findViewById(R.id.tv_tanggal_kembali)
        val tvStatus: TextView = itemView.findViewById(R.id.tv_status)
        val cardStatus: CardView = itemView.findViewById(R.id.card_status)
        val layoutLokasiAmbil: LinearLayout = itemView.findViewById(R.id.layout_lokasi_ambil)
        val tvLokasiAmbil: TextView = itemView.findViewById(R.id.tv_lokasi_ambil)
        val layoutTanggalDiambil: LinearLayout = itemView.findViewById(R.id.layout_tanggal_diambil)
        val tvTanggalDiambil: TextView = itemView.findViewById(R.id.tv_tanggal_diambil)
        
        val layoutQrKm: LinearLayout = itemView.findViewById(R.id.layout_qr_km)
        val btnShowQr: CardView = itemView.findViewById(R.id.btn_show_qr)
        val btnAmbilBarang: CardView = itemView.findViewById(R.id.btn_ambil_barang)
        val btnKembalikan: CardView = itemView.findViewById(R.id.btn_kembalikan)

        fun bind(request: PinjamRequest) {
            val gambarUrl = gambarMap[request.barangId] ?: ""
            if (gambarUrl.isNotEmpty()) {
                ivBarangGambar.load(gambarUrl) {
                    crossfade(true)
                    placeholder(R.drawable.ic_barang_placeholder)
                    error(R.drawable.ic_barang_placeholder)
                    transformations(RoundedCornersTransformation(24f))
                }
            } else {
                ivBarangGambar.setImageResource(R.drawable.ic_barang_placeholder)
            }

            tvBarangNama.text = request.barangNama
            tvUsername.text = request.username
            tvJurusan.text = request.jurisdictionPeminjam
            tvJumlah.text = "${request.jumlah} Unit"
            tvTanggalPinjam.text = request.tanggalPinjam
            tvTanggalKembali.text = request.tanggalKembali ?: "-"

            val statusText = when (request.status) {
                "pending" -> "Menunggu"
                "approved" -> {
                    if (request.tokenExpiresAt.isNullOrEmpty()) "Menunggu"
                    else if (DateTimeUtils.isExpired(request.tokenExpiresAt)) "Token Expired" 
                    else "Siap Diambil"
                }
                "taken" -> "Diambil"
                "waiting_confirmation" -> "Menunggu Konfirmasi"
                "returned" -> "Returned"
                "rejected" -> "Ditolak"
                else -> request.status
            }
            tvStatus.text = statusText

            val (bgColor, textColor) = when (request.status) {
                "pending" -> Pair("#FEF3C7", "#92400E")
                "approved" -> {
                    if (request.tokenExpiresAt.isNullOrEmpty()) Pair("#DBEAFE", "#1E40AF")
                    else if (DateTimeUtils.isExpired(request.tokenExpiresAt)) Pair("#FEE2E2", "#991B1B") 
                    else Pair("#D1FAE5", "#065F46")
                }
                "rejected" -> Pair("#FEE2E2", "#991B1B")
                "taken" -> Pair("#3B82F6", "#FFFFFF")
                "waiting_confirmation" -> Pair("#FCD34D", "#92400E")
                "returned" -> Pair("#8B5CF6", "#FFFFFF")
                else -> Pair("#F1F5F9", "#64748B")
            }

            cardStatus.setCardBackgroundColor(Color.parseColor(bgColor))
            tvStatus.setTextColor(Color.parseColor(textColor))

            if (request.status == "approved" || request.status == "taken" || request.status == "returned") {
                layoutLokasiAmbil.visibility = View.VISIBLE
                tvLokasiAmbil.text = lokasiMap[request.barangId] ?: "Tunggu persetujuan"
            }

            if (request.statusDiambil == "sudah_ambil" && !request.tanggalDiambil.isNullOrEmpty()) {
                layoutTanggalDiambil.visibility = View.VISIBLE
                tvTanggalDiambil.text = request.tanggalDiambil
            }

            layoutQrKm.visibility = View.GONE
            btnAmbilBarang.visibility = View.GONE
            btnKembalikan.visibility = View.GONE
            
            if (request.status == "approved" && 
                !request.tokenExpiresAt.isNullOrEmpty() && 
                !DateTimeUtils.isExpired(request.tokenExpiresAt)) {
                layoutQrKm.visibility = View.VISIBLE
                btnShowQr.visibility = View.GONE
                btnAmbilBarang.visibility = View.VISIBLE
                btnAmbilBarang.isClickable = false
                btnAmbilBarang.setCardBackgroundColor(Color.parseColor("#FEF3C7"))
                
                for (i in 0 until btnAmbilBarang.childCount) {
                    val child = btnAmbilBarang.getChildAt(i)
                    if (child is TextView) {
                        child.text = "Silakan Scan QR di header"
                        child.setTextColor(Color.parseColor("#92400E"))
                    }
                }
            }

            if (request.status == "taken") {
                btnKembalikan.visibility = View.VISIBLE
                btnKembalikan.setOnClickListener { onKembalikanClick(request) }
            }

            itemView.setOnClickListener { onItemClick(request) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_request_km, parent, false)
        return RequestViewHolder(view)
    }

    override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
        holder.bind(requestList[position])
    }

    override fun getItemCount(): Int = requestList.size

    fun updateList(newList: List<PinjamRequest>) {
        requestList = newList
        notifyDataSetChanged()
    }

    fun updateLokasiMap(newLokasiMap: Map<String, String>) {
        lokasiMap = newLokasiMap
        notifyDataSetChanged()
    }

    fun updateGambarMap(newGambarMap: Map<String, String>) {
        gambarMap = newGambarMap
        notifyDataSetChanged()
    }
}
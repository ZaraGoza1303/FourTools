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
import com.example.fourtools.R
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.util.DateTimeUtils

class KmRequestAdapter(
    private var requestList: List<PinjamRequest>,
    private val lokasiMap: Map<String, String>,
    private val onItemClick: (PinjamRequest) -> Unit
) : RecyclerView.Adapter<KmRequestAdapter.RequestViewHolder>() {

    inner class RequestViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvBarangNama: TextView = itemView.findViewById(R.id.tv_barang_nama)
        val tvUsername: TextView = itemView.findViewById(R.id.tv_username)
        val tvJurusan: TextView = itemView.findViewById(R.id.tv_jurusan)
        val tvJumlah: TextView = itemView.findViewById(R.id.tv_jumlah)
        val tvTanggal: TextView = itemView.findViewById(R.id.tv_tanggal)
        val tvStatus: TextView = itemView.findViewById(R.id.tv_status)
        val cardStatus: CardView = itemView.findViewById(R.id.card_status)
        val layoutLokasiAmbil: LinearLayout = itemView.findViewById(R.id.layout_lokasi_ambil)
        val tvLokasiAmbil: TextView = itemView.findViewById(R.id.tv_lokasi_ambil)
        val layoutGuruPj: LinearLayout = itemView.findViewById(R.id.layout_guru_pj)
        val tvGuruPj: TextView = itemView.findViewById(R.id.tv_guru_pj)
        val layoutTanggalDiambil: LinearLayout = itemView.findViewById(R.id.layout_tanggal_diambil)
        val tvTanggalDiambil: TextView = itemView.findViewById(R.id.tv_tanggal_diambil)
        
        val layoutQrKm: LinearLayout = itemView.findViewById(R.id.layout_qr_km)
        val btnShowQr: CardView = itemView.findViewById(R.id.btn_show_qr)
        val btnAmbilBarang: CardView = itemView.findViewById(R.id.btn_ambil_barang)

        fun bind(request: PinjamRequest) {
            tvBarangNama.text = request.barangNama
            tvUsername.text = request.username
            tvJurusan.text = request.jurisdictionPeminjam
            tvJumlah.text = "${request.jumlah} Unit"
            tvTanggal.text = "${request.tanggalPinjam} - ${request.tanggalKembali}"

            val statusText = when (request.status) {
                "pending" -> "Menunggu"
                "admin_approved" -> "Menunggu Guru"
                "guru_approved" -> {
                    if (request.tokenExpiresAt.isNullOrEmpty()) "Menunggu"
                    else if (DateTimeUtils.isExpired(request.tokenExpiresAt)) "Token Expired" 
                    else "Siap Diambil"
                }
                "taken" -> "Diambil"
                "rejected" -> "Ditolak"
                "returned" -> "Dikembalikan"
                else -> request.status
            }
            tvStatus.text = statusText

            val (bgColor, textColor) = when (request.status) {
                "pending" -> Pair("#FEF3C7", "#92400E")
                "admin_approved" -> Pair("#DBEAFE", "#1E40AF")
                "guru_approved" -> {
                    if (request.tokenExpiresAt.isNullOrEmpty()) Pair("#DBEAFE", "#1E40AF")
                    else if (DateTimeUtils.isExpired(request.tokenExpiresAt)) Pair("#FEE2E2", "#991B1B") 
                    else Pair("#D1FAE5", "#065F46")
                }
                "rejected" -> Pair("#FEE2E2", "#991B1B")
                "taken" -> Pair("#3B82F6", "#FFFFFF")
                "returned" -> Pair("#10B981", "#FFFFFF")
                else -> Pair("#F1F5F9", "#64748B")
            }

            cardStatus.setCardBackgroundColor(Color.parseColor(bgColor))
            tvStatus.setTextColor(Color.parseColor(textColor))

            // Tampilkan penanggung jawab
            if (request.status == "admin_approved" || request.status == "guru_approved" || request.status == "taken" || request.status == "returned") {
                if (!request.penanggungJawab.isNullOrEmpty()) {
                    layoutGuruPj.visibility = View.VISIBLE
                    tvGuruPj.text = request.penanggungJawab
                }
                layoutLokasiAmbil.visibility = View.VISIBLE
                tvLokasiAmbil.text = lokasiMap[request.barangId] ?: "Tunggu persetujuan"
            }

            // Tampilkan tanggal diambil
            if (request.statusDiambil == "sudah_ambil" && !request.tanggalDiambil.isNullOrEmpty()) {
                layoutTanggalDiambil.visibility = View.VISIBLE
                tvTanggalDiambil.text = request.tanggalDiambil
            }

            // Tampilkan instruksi scan - HANYA untuk guru_approved dengan token valid
            layoutQrKm.visibility = View.GONE
            btnAmbilBarang.visibility = View.GONE
            
            if (request.status == "guru_approved" && 
                !request.tokenExpiresAt.isNullOrEmpty() && 
                !DateTimeUtils.isExpired(request.tokenExpiresAt)) {
                layoutQrKm.visibility = View.VISIBLE
                btnShowQr.visibility = View.GONE
                
                // Tampilkan text instruksi saja
                btnAmbilBarang.visibility = View.VISIBLE
                btnAmbilBarang.isClickable = false
                btnAmbilBarang.setCardBackgroundColor(Color.parseColor("#FEF3C7"))
                
                // Set text pada button
                for (i in 0 until btnAmbilBarang.childCount) {
                    val child = btnAmbilBarang.getChildAt(i)
                    if (child is TextView) {
                        child.text = "Silakan Scan QR di header"
                        child.setTextColor(Color.parseColor("#92400E"))
                    }
                }
            }

            // Click untuk detail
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
}
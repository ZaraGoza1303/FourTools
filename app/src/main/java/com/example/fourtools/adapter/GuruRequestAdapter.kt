package com.example.fourtools.adapter

import android.graphics.Bitmap
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.R
import com.example.fourtools.model.PinjamRequest
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

class GuruRequestAdapter(
    private var requestList: List<PinjamRequest>,
    private val onApproveClick: (PinjamRequest) -> Unit,
    private val onRejectClick: (PinjamRequest) -> Unit,
    private val onReturnClick: (PinjamRequest) -> Unit,
    private val onItemClick: (PinjamRequest) -> Unit
) : RecyclerView.Adapter<GuruRequestAdapter.RequestViewHolder>() {

    inner class RequestViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvBarangNama: TextView = itemView.findViewById(R.id.tv_barang_nama)
        val tvBorrower: TextView = itemView.findViewById(R.id.tv_borrower_name)
        val tvJurusan: TextView = itemView.findViewById(R.id.tv_jurusan)
        val tvJumlah: TextView = itemView.findViewById(R.id.tv_jumlah)
        val tvTanggal: TextView = itemView.findViewById(R.id.tv_tanggal)
        val tvStatus: TextView = itemView.findViewById(R.id.tv_status)
        val cardStatus: CardView = itemView.findViewById(R.id.card_status)
        val layoutActions: LinearLayout = itemView.findViewById(R.id.layout_actions)
        val btnApprove: Button = itemView.findViewById(R.id.btn_approve)
        val btnReject: Button = itemView.findViewById(R.id.btn_reject)
        val tvLokasi: TextView = itemView.findViewById(R.id.tv_lokasi)
        val tvAlasan: TextView = itemView.findViewById(R.id.tv_alasan)
        
        // QR Section
        val layoutQr: LinearLayout = itemView.findViewById(R.id.layout_qr)
        val btnShowQr: Button = itemView.findViewById(R.id.btn_show_qr)
        val ivQrCode: ImageView = itemView.findViewById(R.id.iv_qr_code)

        fun bind(request: PinjamRequest) {
            tvBarangNama.text = request.barangNama
            tvBorrower.text = request.username
            tvJurusan.text = request.jurisdictionPeminjam
            tvJumlah.text = "${request.jumlah} Unit"
            tvTanggal.text = "${request.tanggalPinjam} - ${request.tanggalKembali}"
            tvAlasan.text = request.alasan.ifEmpty { "-" }
            
            // Tampilkan status
            tvStatus.text = when (request.status) {
                "pending" -> "Menunggu Persetujuan Guru"
                "guru_approved" -> "Disetujui - QR Generated"
                "taken" -> "Diambil KM"
                "rejected" -> "Ditolak"
                "returned" -> "Dikembalikan"
                else -> request.status
            }
            
            // Status badge color
            val (bgColor, textColor) = when (request.status) {
                "pending" -> Pair("#FEF3C7", "#92400E")
                "guru_approved" -> Pair("#D1FAE5", "#065F46")
                "taken" -> Pair("#3B82F6", "#FFFFFF")
                "rejected" -> Pair("#FEE2E2", "#991B1B")
                "returned" -> Pair("#10B981", "#FFFFFF")
                else -> Pair("#F1F5F9", "#64748B")
            }
            
            cardStatus.setCardBackgroundColor(Color.parseColor(bgColor))
            tvStatus.setTextColor(Color.parseColor(textColor))
            
            // Show/hide approve/reject buttons based on status
            if (request.status == "pending") {
                layoutActions.visibility = View.VISIBLE
                btnApprove.text = "Setuju"
                btnReject.text = "Tolak"
            } else if (request.status == "taken") {
                layoutActions.visibility = View.VISIBLE
                btnApprove.text = "Sudah Dikembalikan"
                btnReject.visibility = View.GONE
            } else {
                layoutActions.visibility = View.GONE
            }
            
            // Hide QR section - KM yang menampilkan QR, bukan guru
            layoutQr.visibility = View.GONE
            
            btnApprove.setOnClickListener { 
                if (request.status == "taken") {
                    onReturnClick(request)
                } else {
                    onApproveClick(request)
                }
            }
            btnReject.setOnClickListener { onRejectClick(request) }

            // Item click listener
            itemView.setOnClickListener { onItemClick(request) }
        }
        
        private fun generateQrCode(content: String): Bitmap? {
            return try {
                val writer = QRCodeWriter()
                val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, 512, 512)
                val width = bitMatrix.width
                val height = bitMatrix.height
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                
                for (x in 0 until width) {
                    for (y in 0 until height) {
                        bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
                    }
                }
                bitmap
            } catch (e: Exception) {
                null
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_request_guru, parent, false)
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

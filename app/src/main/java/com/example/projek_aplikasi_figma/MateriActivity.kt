package com.example.projek_aplikasi_figma

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import com.google.android.material.bottomnavigation.BottomNavigationView

// Enum untuk kategori soal
enum class QuestionCategory {
    KOTA,
    MAKANAN
}

// Enum untuk tingkat kesulitan
enum class DifficultyLevel {
    MUDAH,
    NORMAL,
    SULIT
}

data class Question(
    val questionText: String,
    val imageResId: Int,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val correctAnswerDescription: String,
    val category: QuestionCategory,
    val difficulty: DifficultyLevel
)

class MateriActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var tvTitle: TextView
    private lateinit var tvQuestionCounter: TextView
    private lateinit var tvQuestion: TextView
    private lateinit var tvDifficultyLabel: TextView

    private lateinit var btnAnswer1: Button
    private lateinit var btnAnswer2: Button
    private lateinit var btnAnswer3: Button
    private lateinit var btnAnswer4: Button
    private lateinit var cvFeedback: CardView
    private lateinit var tvFeedbackTitle: TextView
    private lateinit var tvFeedbackDescription: TextView
    private lateinit var btnNextQuestion: Button
    private lateinit var bottomNavigationView: BottomNavigationView
    private lateinit var tvScore: TextView

    // Daftar semua soal tentang kota dan makanan khas daerah dengan tingkat kesulitan
    private val allQuestions = listOf(
        // ============================================
        // === SOAL MUDAH - Pengetahuan umum dasar ===
        // ============================================
        Question("Ibukota Negara Indonesia adalah?", R.drawable.img_icon_app, listOf("Jakarta", "Bandung", "Semarang", "Surabaya"), 0, "Jakarta adalah ibukota Negara Indonesia.", QuestionCategory.KOTA, DifficultyLevel.MUDAH),
        Question("Kota manakah yang dijuluki 'Kota Hujan'?", R.drawable.img_kota, listOf("Bandung", "Bogor", "Surabaya", "Jakarta"), 1, "Bogor dijuluki Kota Hujan karena curah hujannya yang tinggi sepanjang tahun.", QuestionCategory.KOTA, DifficultyLevel.MUDAH),
        Question("Kota manakah yang dijuluki 'Kota Pahlawan'?", R.drawable.img_icon_app, listOf("Surabaya", "Jakarta", "Bandung", "Bogor"), 0, "Surabaya dijuluki Kota Pahlawan karena pertempuran heroik pada 10 November 1945.", QuestionCategory.KOTA, DifficultyLevel.MUDAH),
        Question("Kota manakah yang dijuluki 'Kota Kembang'?", R.drawable.img_icon_app, listOf("Surabaya", "Jakarta", "Bandung", "Bogor"), 2, "Bandung dijuluki Kota Kembang karena banyaknya pohon dan bunga yang tumbuh di sana.", QuestionCategory.KOTA, DifficultyLevel.MUDAH),
        Question("Kota manakah yang dijuluki 'Kota Gudeg'?", R.drawable.img_icon_app, listOf("Yogyakarta", "Solo", "Semarang", "Malang"), 0, "Yogyakarta terkenal dengan makanan khasnya yaitu Gudeg.", QuestionCategory.KOTA, DifficultyLevel.MUDAH),
        Question("Ibukota Provinsi Jawa Barat adalah?", R.drawable.img_icon_app, listOf("Jakarta", "Bandung", "Semarang", "Surabaya"), 1, "Bandung adalah ibukota Provinsi Jawa Barat.", QuestionCategory.KOTA, DifficultyLevel.MUDAH),
        Question("Pulau terbesar di Indonesia adalah?", R.drawable.img_icon_app, listOf("Jawa", "Sumatera", "Kalimantan", "Papua"), 2, "Kalimantan adalah pulau terbesar di Indonesia.", QuestionCategory.KOTA, DifficultyLevel.MUDAH),
        Question("Bali terkenal dengan julukan apa?", R.drawable.img_icon_app, listOf("Pulau Dewata", "Pulau Seribu", "Pulau Komodo", "Pulau Tidung"), 0, "Bali dikenal dengan julukan Pulau Dewata karena banyaknya pura dan budaya Hindu.", QuestionCategory.KOTA, DifficultyLevel.MUDAH),
        Question("Monumen Nasional (Monas) terletak di kota mana?", R.drawable.img_icon_app, listOf("Bandung", "Yogyakarta", "Jakarta", "Surabaya"), 2, "Monumen Nasional (Monas) terletak di Jakarta.", QuestionCategory.KOTA, DifficultyLevel.MUDAH),
        Question("Candi Borobudur terletak di provinsi mana?", R.drawable.img_icon_app, listOf("Jawa Barat", "Jawa Tengah", "DIY", "Jawa Timur"), 1, "Candi Borobudur terletak di Provinsi Jawa Tengah.", QuestionCategory.KOTA, DifficultyLevel.MUDAH),
        Question("Makanan khas dari Yogyakarta yang terbuat dari nangka muda adalah?", R.drawable.img_icon_app, listOf("Rawon", "Gudeg", "Soto", "Pecel"), 1, "Gudeg adalah makanan khas Yogyakarta yang terbuat dari nangka muda yang dimasak dengan santan dan gula merah.", QuestionCategory.MAKANAN, DifficultyLevel.MUDAH),
        Question("Rendang adalah makanan khas dari daerah mana?", R.drawable.img_icon_app, listOf("Aceh", "Minangkabau", "Riau", "Jambi"), 1, "Rendang adalah makanan khas Minangkabau (Padang) yang terbuat dari daging dan rempah-rempah.", QuestionCategory.MAKANAN, DifficultyLevel.MUDAH),
        Question("Pempek adalah makanan khas dari daerah mana?", R.drawable.img_icon_app, listOf("Lampung", "Jambi", "Palembang", "Bengkulu"), 2, "Pempek adalah makanan khas Palembang yang terbuat dari ikan dan sagu.", QuestionCategory.MAKANAN, DifficultyLevel.MUDAH),
        Question("Sate Madura berasal dari pulau apa?", R.drawable.img_icon_app, listOf("Jawa", "Sumatera", "Kalimantan", "Madura"), 3, "Sate Madura adalah makanan khas Pulau Madura yang terkenal dengan bumbu kacangnya.", QuestionCategory.MAKANAN, DifficultyLevel.MUDAH),
        Question("Nasi Goreng adalah makanan populer dari negara mana?", R.drawable.img_icon_app, listOf("Malaysia", "Thailand", "Indonesia", "Singapura"), 2, "Nasi Goreng adalah makanan khas Indonesia yang populer di seluruh dunia.", QuestionCategory.MAKANAN, DifficultyLevel.MUDAH),
        Question("Bakso adalah makanan yang terbuat dari apa?", R.drawable.img_icon_app, listOf("Ayam", "Ikan", "Daging sapi", "Udang"), 2, "Bakso adalah makanan yang terbuat dari daging sapi yang digiling dan dibentuk bulat.", QuestionCategory.MAKANAN, DifficultyLevel.MUDAH),
        Question("Tempe adalah makanan yang terbuat dari apa?", R.drawable.img_icon_app, listOf("Kacang tanah", "Kedelai", "Jagung", "Beras"), 1, "Tempe adalah makanan yang terbuat dari kedelai yang difermentasi.", QuestionCategory.MAKANAN, DifficultyLevel.MUDAH),
        Question("Soto adalah jenis makanan berupa apa?", R.drawable.img_icon_app, listOf("Nasi", "Sup", "Mie", "Kue"), 1, "Soto adalah jenis makanan berkuah yang populer di Indonesia.", QuestionCategory.MAKANAN, DifficultyLevel.MUDAH),
        Question("Gado-gado adalah makanan yang menggunakan saus apa?", R.drawable.img_icon_app, listOf("Kecap", "Sambal", "Kacang", "Tomat"), 2, "Gado-gado menggunakan saus kacang sebagai bumbu utamanya.", QuestionCategory.MAKANAN, DifficultyLevel.MUDAH),
        Question("Martabak adalah makanan yang biasa dimakan sebagai apa?", R.drawable.img_icon_app, listOf("Sarapan", "Makan siang", "Camilan", "Makan malam"), 2, "Martabak adalah makanan yang biasa dimakan sebagai camilan.", QuestionCategory.MAKANAN, DifficultyLevel.MUDAH),

        // =====================================================
        // === SOAL NORMAL - Pengetahuan daerah cukup populer ===
        // =====================================================
        Question("Kota manakah yang dijuluki 'Kota Metropolitan'?", R.drawable.img_icon_app, listOf("Surabaya", "Jakarta", "Bandung", "Bogor"), 1, "Jakarta dijuluki Kota Metropolitan karena Kota Terbesar, Tersibuk, Pusat Pemerintahan dan Ekonomi.", QuestionCategory.KOTA, DifficultyLevel.NORMAL),
        Question("Kota manakah yang dijuluki 'Kota Apel'?", R.drawable.img_icon_app, listOf("Yogyakarta", "Solo", "Semarang", "Malang"), 3, "Malang dikenal sebagai penghasil apel berkualitas tinggi di Indonesia.", QuestionCategory.KOTA, DifficultyLevel.NORMAL),
        Question("Ibukota Provinsi Jawa Tengah adalah?", R.drawable.img_icon_app, listOf("Jakarta", "Bandung", "Semarang", "Surabaya"), 2, "Semarang adalah ibukota Provinsi Jawa Tengah.", QuestionCategory.KOTA, DifficultyLevel.NORMAL),
        Question("Ibukota Provinsi Jawa Timur adalah?", R.drawable.img_icon_app, listOf("Jakarta", "Bandung", "Semarang", "Surabaya"), 3, "Surabaya adalah ibukota Provinsi Jawa Timur.", QuestionCategory.KOTA, DifficultyLevel.NORMAL),
        Question("Apa julukan untuk kota Semarang?", R.drawable.img_icon_app, listOf("Kota Lumpia", "Kota Bakpia", "Kota Pempek", "Kota Rendang"), 0, "Semarang dikenal dengan julukan Kota Lumpia.", QuestionCategory.KOTA, DifficultyLevel.NORMAL),
        Question("Kota manakah yang dijuluki 'Kota Pelajar'?", R.drawable.img_icon_app, listOf("Jakarta", "Bandung", "Yogyakarta", "Surabaya"), 2, "Yogyakarta dijuluki Kota Pelajar karena banyaknya perguruan tinggi dan pelajar yang menuntut ilmu di sana.", QuestionCategory.KOTA, DifficultyLevel.NORMAL),
        Question("Ibukota Provinsi Bali adalah?", R.drawable.img_icon_app, listOf("Ubud", "Denpasar", "Kuta", "Singaraja"), 1, "Denpasar adalah ibukota Provinsi Bali.", QuestionCategory.KOTA, DifficultyLevel.NORMAL),
        Question("Ibukota Provinsi Sumatera Utara adalah?", R.drawable.img_icon_app, listOf("Padang", "Medan", "Pekanbaru", "Palembang"), 1, "Medan adalah ibukota Provinsi Sumatera Utara.", QuestionCategory.KOTA, DifficultyLevel.NORMAL),
        Question("Ibukota Provinsi Sulawesi Selatan adalah?", R.drawable.img_icon_app, listOf("Manado", "Makassar", "Gorontalo", "Kendari"), 1, "Makassar adalah ibukota Provinsi Sulawesi Selatan.", QuestionCategory.KOTA, DifficultyLevel.NORMAL),
        Question("Kota Solo terkenal dengan julukan apa?", R.drawable.img_icon_app, listOf("Kota Batik", "Kota Budaya", "Kota Emas", "Kota Santri"), 1, "Solo dikenal dengan julukan Kota Budaya karena kekayaan budaya Jawa-nya.", QuestionCategory.KOTA, DifficultyLevel.NORMAL),
        Question("Danau Toba terletak di provinsi mana?", R.drawable.img_icon_app, listOf("Sumatera Barat", "Sumatera Utara", "Riau", "Jambi"), 1, "Danau Toba terletak di Provinsi Sumatera Utara.", QuestionCategory.KOTA, DifficultyLevel.NORMAL),
        Question("Candi Prambanan terletak di provinsi mana?", R.drawable.img_icon_app, listOf("Jawa Barat", "Jawa Tengah", "DIY", "Jawa Timur"), 2, "Candi Prambanan terletak di perbatasan DIY dan Jawa Tengah.", QuestionCategory.KOTA, DifficultyLevel.NORMAL),
        Question("Makanan khas Semarang yang terbuat dari rebung adalah?", R.drawable.img_icon_app, listOf("Lumpia", "Tahu Gimbal", "Wingko", "Bandeng Presto"), 0, "Lumpia Semarang adalah makanan khas yang terbuat dari rebung, udang, dan daging.", QuestionCategory.MAKANAN, DifficultyLevel.NORMAL),
        Question("Rawon adalah makanan khas dari daerah mana?", R.drawable.img_icon_app, listOf("Jawa Barat", "Jawa Tengah", "Jawa Timur", "Madura"), 2, "Rawon adalah makanan khas Jawa Timur yang merupakan sup daging dengan kuah hitam dari kluwek.", QuestionCategory.MAKANAN, DifficultyLevel.NORMAL),
        Question("Kerak Telor adalah makanan khas dari daerah mana?", R.drawable.img_icon_app, listOf("Bandung", "Jakarta", "Surabaya", "Semarang"), 1, "Kerak Telor adalah makanan khas Betawi (Jakarta) yang terbuat dari beras ketan, telur, dan ebi.", QuestionCategory.MAKANAN, DifficultyLevel.NORMAL),
        Question("Makanan khas Bandung yang berupa nasi dengan lauk lengkap adalah?", R.drawable.img_icon_app, listOf("Nasi Padang", "Nasi Liwet", "Nasi Timbel", "Nasi Uduk"), 2, "Nasi Timbel adalah makanan khas Bandung yang disajikan dengan lauk lengkap dan dibungkus daun pisang.", QuestionCategory.MAKANAN, DifficultyLevel.NORMAL),
        Question("Soto Lamongan berasal dari provinsi mana?", R.drawable.img_icon_app, listOf("Jawa Barat", "Jawa Tengah", "Jawa Timur", "DIY"), 2, "Soto Lamongan adalah makanan khas Lamongan, Jawa Timur yang terkenal dengan kuahnya yang gurih.", QuestionCategory.MAKANAN, DifficultyLevel.NORMAL),
        Question("Makanan khas Aceh yang berupa mie dengan kuah kari adalah?", R.drawable.img_icon_app, listOf("Mie Goreng", "Mie Aceh", "Mie Kocok", "Mie Ayam"), 1, "Mie Aceh adalah makanan khas Aceh yang disajikan dengan kuah kari kental dan rempah-rempah.", QuestionCategory.MAKANAN, DifficultyLevel.NORMAL),
        Question("Bakpia adalah makanan khas dari kota mana?", R.drawable.img_icon_app, listOf("Solo", "Semarang", "Yogyakarta", "Malang"), 2, "Bakpia adalah makanan khas Yogyakarta yang terkenal dengan isian kacang hijau.", QuestionCategory.MAKANAN, DifficultyLevel.NORMAL),
        Question("Bika Ambon adalah makanan khas dari kota mana?", R.drawable.img_icon_app, listOf("Ambon", "Medan", "Makassar", "Manado"), 1, "Bika Ambon adalah makanan khas Medan, meskipun namanya Ambon.", QuestionCategory.MAKANAN, DifficultyLevel.NORMAL),
        Question("Nasi Uduk adalah makanan khas dari daerah mana?", R.drawable.img_icon_app, listOf("Sunda", "Betawi", "Jawa", "Madura"), 1, "Nasi Uduk adalah makanan khas Betawi yang dimasak dengan santan.", QuestionCategory.MAKANAN, DifficultyLevel.NORMAL),
        Question("Pecel adalah makanan yang menggunakan bumbu apa?", R.drawable.img_icon_app, listOf("Santan", "Kacang", "Kecap", "Terasi"), 1, "Pecel adalah makanan yang menggunakan bumbu kacang.", QuestionCategory.MAKANAN, DifficultyLevel.NORMAL),

        // =====================================================
        // === SOAL SULIT - Pengetahuan daerah kurang umum ===
        // =====================================================
        Question("Kota manakah yang dijuluki 'Kota Seribu Sungai'?", R.drawable.img_icon_app, listOf("Palembang", "Banjarmasin", "Pontianak", "Samarinda"), 1, "Banjarmasin memiliki banyak sungai yang membelah kota.", QuestionCategory.KOTA, DifficultyLevel.SULIT),
        Question("Kota manakah yang dijuluki 'Kota Khatulistiwa'?", R.drawable.img_icon_app, listOf("Palembang", "Banjarmasin", "Pontianak", "Samarinda"), 2, "Pontianak dilewati oleh garis khatulistiwa.", QuestionCategory.KOTA, DifficultyLevel.SULIT),
        Question("Apa julukan untuk kota Palembang?", R.drawable.img_icon_app, listOf("Kota Lumpia", "Kota Bakpia", "Kota Pempek", "Kota Rendang"), 2, "Palembang dikenal dengan julukan Kota Pempek.", QuestionCategory.KOTA, DifficultyLevel.SULIT),
        Question("Apa julukan untuk kota Padang?", R.drawable.img_icon_app, listOf("Kota Lumpia", "Kota Bakpia", "Kota Pempek", "Kota Rendang"), 3, "Padang dikenal dengan julukan Kota Rendang.", QuestionCategory.KOTA, DifficultyLevel.SULIT),
        Question("Kota manakah yang dijuluki 'Kota Batik'?", R.drawable.img_icon_app, listOf("Solo", "Pekalongan", "Cirebon", "Yogyakarta"), 1, "Pekalongan dijuluki Kota Batik karena menjadi pusat industri batik yang terkenal di Indonesia.", QuestionCategory.KOTA, DifficultyLevel.SULIT),
        Question("Kota manakah yang dijuluki 'Kota Serambi Mekah'?", R.drawable.img_icon_app, listOf("Aceh", "Padang", "Makassar", "Banjarmasin"), 0, "Aceh dijuluki Serambi Mekah karena masyarakatnya yang religius dan Islam sebagai landasan budaya.", QuestionCategory.KOTA, DifficultyLevel.SULIT),
        Question("Ibukota Provinsi Kalimantan Timur adalah?", R.drawable.img_icon_app, listOf("Banjarmasin", "Samarinda", "Pontianak", "Palangkaraya"), 1, "Samarinda adalah ibukota Provinsi Kalimantan Timur.", QuestionCategory.KOTA, DifficultyLevel.SULIT),
        Question("Ibukota Provinsi Sulawesi Utara adalah?", R.drawable.img_icon_app, listOf("Makassar", "Manado", "Gorontalo", "Palu"), 1, "Manado adalah ibukota Provinsi Sulawesi Utara.", QuestionCategory.KOTA, DifficultyLevel.SULIT),
        Question("Ibukota Provinsi Papua adalah?", R.drawable.img_icon_app, listOf("Merauke", "Jayapura", "Timika", "Sorong"), 1, "Jayapura adalah ibukota Provinsi Papua.", QuestionCategory.KOTA, DifficultyLevel.SULIT),
        Question("Ibukota Provinsi Maluku adalah?", R.drawable.img_icon_app, listOf("Ambon", "Ternate", "Tual", "Saumlaki"), 0, "Ambon adalah ibukota Provinsi Maluku.", QuestionCategory.KOTA, DifficultyLevel.SULIT),
        Question("Kota manakah yang dijuluki 'Kota Santri'?", R.drawable.img_icon_app, listOf("Kudus", "Demak", "Cirebon", "Gresik"), 0, "Kudus dijuluki Kota Santri karena banyaknya pesantren dan tradisi keislaman.", QuestionCategory.KOTA, DifficultyLevel.SULIT),
        Question("Ibukota Provinsi Nusa Tenggara Timur adalah?", R.drawable.img_icon_app, listOf("Mataram", "Kupang", "Labuan Bajo", "Ende"), 1, "Kupang adalah ibukota Provinsi Nusa Tenggara Timur.", QuestionCategory.KOTA, DifficultyLevel.SULIT),
        Question("Kota manakah yang dijuluki 'Kota Udang'?", R.drawable.img_icon_app, listOf("Cirebon", "Indramayu", "Karawang", "Subang"), 0, "Cirebon dijuluki Kota Udang karena hasil laut udangnya yang melimpah.", QuestionCategory.KOTA, DifficultyLevel.SULIT),
        Question("Ibukota Provinsi Gorontalo adalah?", R.drawable.img_icon_app, listOf("Manado", "Makassar", "Gorontalo", "Palu"), 2, "Gorontalo adalah ibukota Provinsi Gorontalo.", QuestionCategory.KOTA, DifficultyLevel.SULIT),
        Question("Papeda adalah makanan khas dari daerah mana?", R.drawable.img_icon_app, listOf("Sulawesi", "Maluku", "Papua", "NTT"), 2, "Papeda adalah makanan khas Papua yang terbuat dari sagu dan biasanya disajikan dengan ikan kuah kuning.", QuestionCategory.MAKANAN, DifficultyLevel.SULIT),
        Question("Makanan khas Solo yang mirip dengan Gudeg adalah?", R.drawable.img_icon_app, listOf("Serabi", "Nasi Liwet", "Tengkleng", "Selat Solo"), 1, "Nasi Liwet adalah makanan khas Solo yang berupa nasi gurih dengan lauk ayam, telur, dan sayur.", QuestionCategory.MAKANAN, DifficultyLevel.SULIT),
        Question("Coto Makassar adalah makanan khas dari daerah mana?", R.drawable.img_icon_app, listOf("Manado", "Makassar", "Gorontalo", "Palu"), 1, "Coto Makassar adalah makanan khas Makassar yang berupa sup daging dan jeroan dengan kuah kacang.", QuestionCategory.MAKANAN, DifficultyLevel.SULIT),
        Question("Sate Lilit adalah makanan khas dari daerah mana?", R.drawable.img_icon_app, listOf("Jawa", "Bali", "Lombok", "Madura"), 1, "Sate Lilit adalah makanan khas Bali yang terbuat dari daging cincang yang dililitkan pada batang serai.", QuestionCategory.MAKANAN, DifficultyLevel.SULIT),
        Question("Ayam Betutu adalah makanan khas dari daerah mana?", R.drawable.img_icon_app, listOf("Jakarta", "Bali", "Makassar", "Manado"), 1, "Ayam Betutu adalah makanan khas Bali yang berupa ayam panggang dengan bumbu rempah khas.", QuestionCategory.MAKANAN, DifficultyLevel.SULIT),
        Question("Makanan khas Manado yang pedas dan terbuat dari ikan adalah?", R.drawable.img_icon_app, listOf("Ikan Bakar", "Cakalang Fufu", "Pindang", "Pepes Ikan"), 1, "Cakalang Fufu adalah ikan cakalang asap yang merupakan makanan khas Manado.", QuestionCategory.MAKANAN, DifficultyLevel.SULIT),
        Question("Bakso Malang terkenal karena apa?", R.drawable.img_icon_app, listOf("Kuahnya yang manis", "Isian baksonya yang beragam", "Dagingnya yang tebal", "Mienya yang kenyal"), 1, "Bakso Malang terkenal karena isian baksonya yang beragam seperti telur, mie, dan daging.", QuestionCategory.MAKANAN, DifficultyLevel.SULIT),
        Question("Laksa adalah makanan khas dari daerah mana di Indonesia?", R.drawable.img_icon_app, listOf("Betawi", "Makassar", "Palembang", "Yogyakarta"), 0, "Laksa adalah makanan khas Betawi yang berupa mie dengan kuah santan kuning.", QuestionCategory.MAKANAN, DifficultyLevel.SULIT),
        Question("Tahu Gejrot adalah makanan khas dari daerah mana?", R.drawable.img_icon_app, listOf("Bandung", "Cirebon", "Semarang", "Surabaya"), 1, "Tahu Gejrot adalah makanan khas Cirebon yang berupa tahu goreng dengan kuah asam pedas manis.", QuestionCategory.MAKANAN, DifficultyLevel.SULIT),
        Question("Sate Padang memiliki ciri khas kuah berwarna apa?", R.drawable.img_icon_app, listOf("Coklat", "Kuning", "Merah", "Hitam"), 1, "Sate Padang memiliki ciri khas kuah kuning kental yang dibuat dari tepung beras dan rempah.", QuestionCategory.MAKANAN, DifficultyLevel.SULIT),
        Question("Makanan khas Banjarmasin yang berupa kue dari tepung beras adalah?", R.drawable.img_icon_app, listOf("Soto Banjar", "Ketupat Kandangan", "Wadai Lamang", "Nasi Kuning"), 2, "Wadai Lamang adalah kue tradisional khas Banjarmasin yang terbuat dari tepung beras dan santan.", QuestionCategory.MAKANAN, DifficultyLevel.SULIT),
        Question("Tinutuan adalah makanan khas dari daerah mana?", R.drawable.img_icon_app, listOf("Makassar", "Manado", "Gorontalo", "Ambon"), 1, "Tinutuan atau bubur Manado adalah makanan khas Manado yang berisi berbagai sayuran.", QuestionCategory.MAKANAN, DifficultyLevel.SULIT),
        Question("Plecing Kangkung adalah makanan khas dari daerah mana?", R.drawable.img_icon_app, listOf("Bali", "Lombok", "Sumbawa", "Flores"), 1, "Plecing Kangkung adalah makanan khas Lombok yang berupa kangkung dengan sambal tomat pedas.", QuestionCategory.MAKANAN, DifficultyLevel.SULIT),
        Question("Sei adalah makanan khas dari daerah mana?", R.drawable.img_icon_app, listOf("Papua", "Maluku", "NTT", "NTB"), 2, "Sei adalah daging asap khas NTT yang biasanya menggunakan daging sapi atau babi.", QuestionCategory.MAKANAN, DifficultyLevel.SULIT),
        Question("Kapurung adalah makanan khas dari daerah mana?", R.drawable.img_icon_app, listOf("Sulawesi Selatan", "Sulawesi Utara", "Sulawesi Tengah", "Sulawesi Tenggara"), 0, "Kapurung adalah makanan khas Sulawesi Selatan yang terbuat dari sagu.", QuestionCategory.MAKANAN, DifficultyLevel.SULIT),
        Question("Rujak Cingur adalah makanan khas dari kota mana?", R.drawable.img_icon_app, listOf("Semarang", "Solo", "Surabaya", "Malang"), 2, "Rujak Cingur adalah makanan khas Surabaya yang menggunakan cingur (hidung sapi) sebagai bahan utama.", QuestionCategory.MAKANAN, DifficultyLevel.SULIT)
    )

    // Mengacak soal setiap kali kuis dimulai
    private lateinit var questions: List<Question>
    private lateinit var currentDifficulty: DifficultyLevel

    private var currentQuestionIndex = 0
    private var selectedAnswerIndex = -1
    private var score = 0
    private var correctAnswers = 0
    private var wrongAnswers = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_materi)

        // Mengambil tingkat kesulitan dari intent (default NORMAL jika tidak ada)
        val difficultyName = intent.getStringExtra("DIFFICULTY_LEVEL") ?: "NORMAL"
        currentDifficulty = try {
            DifficultyLevel.valueOf(difficultyName)
        } catch (e: IllegalArgumentException) {
            DifficultyLevel.NORMAL
        }
        
        // Filter soal berdasarkan tingkat kesulitan dan acak
        val filteredQuestions = allQuestions.filter { it.difficulty == currentDifficulty }
        
        // Tentukan jumlah soal berdasarkan level
        val questionCount = when (currentDifficulty) {
            DifficultyLevel.MUDAH -> 5
            DifficultyLevel.NORMAL -> 10
            DifficultyLevel.SULIT -> 15
        }
        
        // Ambil soal secara acak sesuai jumlah yang ditentukan
        questions = filteredQuestions.shuffled().take(questionCount)

        tvTitle = findViewById(R.id.title)
        tvQuestionCounter = findViewById(R.id.tv_question_counter)
        tvQuestion = findViewById(R.id.tv_question)
        tvDifficultyLabel = findViewById(R.id.tv_difficulty_label)

        btnAnswer1 = findViewById(R.id.btn_answer_1)
        btnAnswer2 = findViewById(R.id.btn_answer_2)
        btnAnswer3 = findViewById(R.id.btn_answer_3)
        btnAnswer4 = findViewById(R.id.btn_answer_4)
        cvFeedback = findViewById(R.id.cv_feedback)
        tvFeedbackTitle = findViewById(R.id.tv_feedback_title)
        tvFeedbackDescription = findViewById(R.id.tv_feedback_description)
        btnNextQuestion = findViewById(R.id.btn_next_question)
        bottomNavigationView = findViewById(R.id.bottom_navigation)
        tvScore = findViewById(R.id.tv_score)
        
        // Set label tingkat kesulitan
        tvDifficultyLabel.text = currentDifficulty.name

        btnAnswer1.setOnClickListener(this)
        btnAnswer2.setOnClickListener(this)
        btnAnswer3.setOnClickListener(this)
        btnAnswer4.setOnClickListener(this)
        btnNextQuestion.setOnClickListener(this)

        setupBottomNavigation()
        displayQuestion(questions[currentQuestionIndex])
    }

    private fun setupBottomNavigation() {
        bottomNavigationView.selectedItemId = R.id.navigation_materi
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                    true
                }
                R.id.navigation_materi -> {
                    true
                }
                R.id.navigation_profil -> {
                    // Ganti dengan ProfilActivity jika sudah ada
                    // startActivity(Intent(this, ProfilActivity::class.java))
                    // finish()
                    true
                }
                else -> false
            }
        }
    }

    private fun displayQuestion(question: Question) {
        // Update judul berdasarkan kategori soal
        tvTitle.text = when (question.category) {
            QuestionCategory.KOTA -> "Kuis Kota"
            QuestionCategory.MAKANAN -> "Kuis Makanan"
        }
        
        tvQuestionCounter.text = "Soal ${currentQuestionIndex + 1}/${questions.size}"
        tvQuestion.text = question.questionText

        btnAnswer1.text = question.options[0]
        btnAnswer2.text = question.options[1]
        btnAnswer3.text = question.options[2]
        btnAnswer4.text = question.options[3]

        resetAnswerButtonStyles()
        cvFeedback.visibility = View.GONE
        btnNextQuestion.visibility = View.GONE
        selectedAnswerIndex = -1
    }

    private fun resetAnswerButtonStyles() {
        val buttons = listOf(btnAnswer1, btnAnswer2, btnAnswer3, btnAnswer4)
        for (button in buttons) {
            button.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.white))
            button.setTextColor(ContextCompat.getColor(this, R.color.black))
        }
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.btn_answer_1 -> handleAnswer(0)
            R.id.btn_answer_2 -> handleAnswer(1)
            R.id.btn_answer_3 -> handleAnswer(2)
            R.id.btn_answer_4 -> handleAnswer(3)
            R.id.btn_next_question -> handleNextQuestion()
        }
    }

    private fun handleAnswer(selectedIndex: Int) {
        if (selectedAnswerIndex != -1) return // Mencegah penggantian jawaban

        selectedAnswerIndex = selectedIndex
        val currentQuestion = questions[currentQuestionIndex]
        val isCorrect = selectedIndex == currentQuestion.correctAnswerIndex

        val buttons = listOf(btnAnswer1, btnAnswer2, btnAnswer3, btnAnswer4)
        val correctColor = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.green))
        val wrongColor = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.red))

        // Tampilkan jawaban yang benar dengan warna hijau
        buttons[currentQuestion.correctAnswerIndex].backgroundTintList = correctColor

        if (isCorrect) {
            score += 50
            correctAnswers++
            tvScore.text = score.toString()
            tvFeedbackTitle.text = "Jawaban Benar!"
            cvFeedback.setCardBackgroundColor(ContextCompat.getColor(this, R.color.green))

        } else {
            wrongAnswers++
            // Jika salah, tandai pilihan yang salah dengan warna merah
            buttons[selectedIndex].backgroundTintList = wrongColor
            tvFeedbackTitle.text = "Jawaban Salah"
            cvFeedback.setCardBackgroundColor(ContextCompat.getColor(this, R.color.red))
        }

        tvFeedbackDescription.text = currentQuestion.correctAnswerDescription
        cvFeedback.visibility = View.VISIBLE

        if (currentQuestionIndex < questions.size - 1) {
            btnNextQuestion.text = "Soal Selanjutnya"
        } else {
            btnNextQuestion.text = "Lihat Hasil"
        }
        btnNextQuestion.visibility = View.VISIBLE
    }

    private fun handleNextQuestion() {
        currentQuestionIndex++
        if (currentQuestionIndex < questions.size) {
            displayQuestion(questions[currentQuestionIndex])
        } else {
            // Arahkan ke halaman hasil kuis
            navigateToSelamat()
        }
    }

    private fun navigateToSelamat() {
        val intent = Intent(this, SelamatActivity::class.java).apply {
            putExtra("SCORE", score)
            putExtra("CORRECT_ANSWERS", correctAnswers)
            putExtra("WRONG_ANSWERS", wrongAnswers)
            putExtra("TOTAL_QUESTIONS", questions.size)
        }
        startActivity(intent)
        finish()
    }
}
package com.example.duitify.ui.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import com.example.duitify.data.preferences.AppLanguage
import java.util.Locale
private val translations = listOf(
    "About Duitify" to "Tentang Duitify",
    "About the application" to "Tentang aplikasi",
    "Account Created" to "Akun Dibuat",
    "Account Details" to "Detail Akun",
    "Account Preferences" to "Preferensi Akun",
    "Already have an account? " to "Sudah punya akun? ",
    "Amount" to "Nominal",
    "Analysis" to "Analisis",
    "App Notifications" to "Notifikasi Aplikasi",
    "App Preferences" to "Preferensi Aplikasi",
    "Appearance" to "Tampilan",
    "Application Name" to "Nama Aplikasi",
    "At least 8 characters" to "Minimal 8 karakter",
    "Back" to "Kembali",
    "Bahasa Indonesia" to "Bahasa Indonesia",
    "Benefits" to "Manfaat",
    "Cancel" to "Batal",
    "Category" to "Kategori",
    "Category Details" to "Detail Kategori",
    "Category Name" to "Nama Kategori",
    "Choose a category" to "Pilih kategori",
    "Choose the language used throughout Duitify." to "Pilih bahasa yang digunakan di seluruh Duitify.",
    "Compared to previous month" to "Dibandingkan bulan sebelumnya",
    "Confirm Password" to "Konfirmasi Kata Sandi",
    "Create Account" to "Buat Akun",
    "Create Your Account" to "Buat Akun Anda",
    "Create a password" to "Buat kata sandi",
    "Currency" to "Mata Uang",
    "Currency Code" to "Kode Mata Uang",
    "Currency Details" to "Detail Mata Uang",
    "Currency is Fixed" to "Mata Uang Tidak Dapat Diubah",
    "Currency Name" to "Nama Mata Uang",
    "Dark" to "Gelap",
    "Developer Credits" to "Kredit Pengembang",
    "Done" to "Selesai",
    "Edit Profile" to "Edit Profil",
    "Edit Transaction" to "Edit Transaksi",
    "Email" to "Email",
    "Email Address" to "Alamat Email",
    "Email address cannot be changed." to "Alamat email tidak dapat diubah.",
    "Enable or disable app notifications." to "Aktifkan atau nonaktifkan notifikasi aplikasi.",
    "Enter your full name" to "Masukkan nama lengkap",
    "Expense" to "Pengeluaran",
    "Financial Insight" to "Wawasan Keuangan",
    "Financial Statistics" to "Statistik Keuangan",
    "Follow your device settings" to "Ikuti pengaturan perangkat",
    "Full Name" to "Nama Lengkap",
    "Go Back" to "Kembali",
    "Good Morning," to "Selamat Pagi,",
    "Heatmap" to "Peta Intensitas",
    "Income" to "Pemasukan",
    "Income vs Expense" to "Pemasukan vs Pengeluaran",
    "Indonesian Rupiah" to "Rupiah Indonesia",
    "Information" to "Informasi",
    "Language" to "Bahasa",
    "Learn more about our application" to "Pelajari lebih lanjut tentang aplikasi kami",
    "Light" to "Terang",
    "Log in" to "Masuk",
    "Log in to continue using Duitify." to "Masuk untuk terus menggunakan Duitify.",
    "Login" to "Masuk",
    "Logout" to "Keluar",
    "Manage your account and preferences" to "Kelola akun dan preferensi Anda",
    "Manage your application settings" to "Kelola pengaturan aplikasi",
    "Manage your personal details" to "Kelola informasi pribadi Anda",
    "Monthly Comparison" to "Perbandingan Bulanan",
    "Monthly Report" to "Laporan Bulanan",
    "Monthly overview" to "Ringkasan bulanan",
    "More" to "Lainnya",
    "Net Balance" to "Saldo Bersih",
    "Notifications" to "Notifikasi",
    "Password" to "Kata Sandi",
    "Personal Information" to "Informasi Pribadi",
    "Platform" to "Platform",
    "Preferred Currency" to "Mata Uang Pilihan",
    "Profile" to "Profil",
    "Re-enter your password" to "Masukkan ulang kata sandi",
    "Reset filter" to "Atur ulang filter",
    "Save Changes" to "Simpan Perubahan",
    "Save Changes" to "Simpan Perubahan",
    "Save" to "Simpan",
    "Security" to "Keamanan",
    "Select a category to see details" to "Pilih kategori untuk melihat detail",
    "Settings" to "Pengaturan",
    "Statistics" to "Statistik",
    "Submit" to "Kirim",
    "Symbol" to "Simbol",
    "System Default" to "Sesuai Sistem",
    "Take Control of Your Money." to "Kendalikan Keuangan Anda.",
    "This currency is active for your account" to "Mata uang ini aktif untuk akun Anda",
    "This currency is fixed after account creation and cannot be changed. This keeps transaction and report values consistent." to "Mata uang ditentukan saat pembuatan akun dan tidak dapat diubah. Hal ini menjaga konsistensi nilai transaksi dan laporan keuangan.",
    "This currency will be fixed after account creation." to "Mata uang ini tidak dapat diubah setelah akun dibuat.",
    "Time" to "Waktu",
    "Total Balance" to "Total Saldo",
    "Total Expense" to "Total Pengeluaran",
    "Total Income" to "Total Pemasukan",
    "Total Transactions" to "Total Transaksi",
    "Transaction Details" to "Detail Transaksi",
    "Transaction History" to "Riwayat Transaksi",
    "Transaction Type" to "Jenis Transaksi",
    "Unknown Currency" to "Mata Uang Tidak Diketahui",
    "Update your personal information" to "Perbarui informasi pribadi Anda",
    "Use the dark appearance" to "Gunakan tampilan gelap",
    "Use the light appearance" to "Gunakan tampilan terang",
    "Version" to "Versi",
    "View your account details" to "Lihat detail akun Anda",
    "Welcome back" to "Selamat datang kembali",
    "Welcome to Duitify!" to "Selamat datang di Duitify!",
    "Your account currency" to "Mata uang akun Anda",
    "Your account currency: \$currency" to "Mata uang akun Anda: \$currency",
    "Your currency is fixed after account creation." to "Mata uang Anda ditetapkan setelah akun dibuat.",
    "Your financial overview" to "Ringkasan keuangan Anda",
    "Your financial journey starts here." to "Perjalanan finansial Anda dimulai di sini.",
    "Your finances are balanced" to "Keuangan Anda seimbang",
    "Your finances look healthy!" to "Keuangan Anda terlihat sehat!",
    "Your biggest expense this month" to "Pengeluaran terbesar Anda bulan ini",
    "Your preferences are saved automatically." to "Preferensi Anda disimpan otomatis.",
    "A little reflection on your finances" to "Sedikit refleksi tentang keuangan Anda",
    "Account" to "Akun",
    "Add Category" to "Tambah Kategori",
    "Add Income" to "Tambah Pemasukan",
    "Add transaction" to "Tambah transaksi",
    "Add Transaction" to "Tambahkan Transaksi",
    "All" to "Semua",
    "All categories" to "Semua kategori",
    "All months" to "Semua bulan",
    "Application Information" to "Informasi aplikasi",
    "Are you sure you want to delete this category?" to "Apakah kamu yakin ingin menghapus kategori ini?",
    "Are you sure you want to log out?" to "Apakah Anda yakin ingin keluar dari akun?",
    "Bar" to "Batang",
    "Cash Flow Chart" to "Grafik Arus Keuangan",
    "Category Summary" to "Ringkasan Kategori",
    "Category name" to "Nama kategori",
    "Choose currency" to "Pilih mata uang",
    "Choose a category that matches the transaction type." to "Pilih kategori yang sesuai dengan jenis transaksi.",
    "Create an account to personalize your experience and keep your financial journey organized." to "Buat akun untuk mempersonalisasi pengalaman dan mengatur perjalanan finansial Anda.",
    "Delete" to "Hapus",
    "Delete Category" to "Hapus Kategori",
    "Delete Transaction" to "Hapus Transaksi",
    "Delete Transaction?" to "Hapus Transaksi?",
    "Difference between income and expenses" to "Selisih pemasukan dan pengeluaran",
    "Donut" to "Donat",
    "Expense categories will appear here." to "Kategori pengeluaran akan muncul di sini.",
    "Expenses are higher than income" to "Pengeluaran lebih besar dari pemasukan",
    "Expenses by Category" to "Pengeluaran Berdasarkan Kategori",
    "Expenses this month" to "Pengeluaran bulan ini",
    "Expense" to "Pengeluaran",
    "Financial Summary" to "Ringkasan Keuangan",
    "Financial activity will appear here." to "Aktivitas keuangan akan muncul di sini.",
    "Understand your financial progress." to "Pahami perkembangan kondisi keuanganmu.",
    "Income and expenses are balanced" to "Pemasukan dan pengeluaran seimbang",
    "Income is higher than expenses" to "Pemasukan lebih besar dari pengeluaran",
    "Income this month" to "Pemasukan bulan ini",
    "Income" to "Pemasukan",
    "Income vs Expense" to "Pemasukan vs Pengeluaran",
    "Income vs Expenses" to "Pemasukan vs Pengeluaran",
    "Manage Categories" to "Kelola Kategori",
    "Manage app preferences" to "Atur preferensi aplikasi",
    "Manage income and expense categories" to "Atur kategori pemasukan dan pengeluaran",
    "Manage your financial categories" to "Atur kategori keuanganmu",
    "Manage your financial information" to "Kelola informasi keuanganmu",
    "Monthly Spending Intensity" to "Intensitas Pengeluaran Bulanan",
    "No chart data yet" to "Belum ada data grafik",
    "No expense categories yet" to "Belum ada kategori pengeluaran",
    "No expenses yet" to "Belum ada pengeluaran",
    "No financial activity yet" to "Belum ada aktivitas keuangan",
    "No income categories yet" to "Belum ada kategori pemasukan",
    "No transactions found" to "Transaksi tidak ditemukan",
    "No transactions this month. Add transactions to see your financial status." to "Belum ada transaksi pada bulan ini. Tambahkan transaksi untuk melihat kondisi keuanganmu.",
    "No transactions yet" to "Belum ada transaksi",
    "Open categories" to "Buka kategori",
    "Previous month" to "Bulan sebelumnya",
    "Next month" to "Bulan berikutnya",
    "Personalize your profile" to "Personalisasi profil Anda",
    "Save Changes" to "Simpan Perubahan",
    "Select a category to view its details" to "Pilih kategori untuk melihat detailnya",
    "See why" to "Lihat alasan",
    "Search" to "Cari",
    "Search transactions..." to "Cari transaksi...",
    "Show password" to "Tampilkan password",
    "Something went wrong." to "Terjadi kesalahan.",
    "Spending has exceeded your total income this month." to "Pengeluaranmu sudah melebihi total pemasukan bulan ini.",
    "The primary currency used for all financial records in your account." to "Mata uang utama yang digunakan untuk seluruh pencatatan keuangan akunmu.",
    "This category has no transactions yet." to "Belum ada transaksi untuk kategori ini.",
    "This transaction will be permanently deleted. Are you sure you want to continue?" to "Transaksi ini akan dihapus secara permanen. Kamu yakin ingin melanjutkan?",
    "Time" to "Waktu",
    "Total Balance" to "Total Saldo",
    "Total Expenses" to "Total Pengeluaran",
    "Total Income" to "Total Pemasukan",
    "Total transaction amount" to "Total nominal transaksi",
    "Track all your financial activity." to "Pantau seluruh aktivitas keuanganmu.",
    "Transaction added successfully!" to "Penambahan transaksi berhasil!",
    "Transaction changes saved successfully!" to "Perubahan transaksi berhasil disimpan!",
    "Transaction deleted successfully." to "Transaksi berhasil dihapus.",
    "Transaction successful!" to "Transaksi berhasil!",
    "Transactions you add will appear here." to "Transaksi yang kamu tambahkan akan muncul di sini.",
    "Up to 3 additional categories" to "Maksimal 3 kategori tambahan",
    "View a more detailed financial summary." to "Lihat rangkuman keuangan lebih lengkap.",
    "View details" to "Lihat detail",
    "Why are you \$statusTitle?" to "Mengapa kamu \$statusTitle?",
    "Yes" to "Ya",
    "No" to "Tidak",
    "Your expenses use \$expensePercentage% of your total income this month." to "Pengeluaranmu menggunakan \$expensePercentage% dari total pemasukan bulan ini.",
    "You have no income this month, but you have recorded expenses." to "Kamu belum memiliki pemasukan bulan ini, tetapi sudah mencatat pengeluaran.",
    "Add transactions to see your analysis." to "Tambahkan transaksi untuk melihat analisis.",
    "Add transactions to see your financial status." to "Tambahkan transaksi untuk melihat kondisi keuanganmu.",
    "Add a note (optional)" to "Tambahkan catatan (opsional)",
    "Categories will appear here when available." to "Kategori akan muncul setelah tersedia.",
    "Choose your preferred currency" to "Pilih mata uang yang Anda inginkan",
    "Duitify Member" to "Anggota Duitify",
    "Duitify User" to "Pengguna Duitify",
    "Expenses this month" to "Pengeluaran bulan ini",
    "Financial Statistics" to "Statistik Keuangan",
    "Income this month" to "Pemasukan bulan ini",
    "Manage your account and preferences" to "Kelola akun dan preferensi Anda",
    "No data yet" to "Belum ada data",
    "No transactions match your search" to "Tidak ada transaksi yang sesuai",
    "Profile updated successfully!" to "Profil berhasil diperbarui!",
    "Account created successfully!" to "Akun berhasil dibuat!",
    "Success" to "Berhasil",
    "Transaction Amount" to "Nominal Transaksi",
    "Transaction List" to "Daftar Transaksi",
    "Transaction Summary" to "Ringkasan Transaksi",
    "Transaction type" to "Jenis transaksi",
    "Welcome" to "Selamat datang",
    "Your expenses have exceeded your total income this month." to "Pengeluaranmu sudah melebihi total pemasukan bulan ini.",
    "Your personal information is stored locally on this device. You can update your name through the Edit Profile feature." to "Informasi pribadi Anda disimpan secara lokal di perangkat ini. Anda dapat memperbarui nama melalui fitur Edit Profil.",
    "Your spending is higher than your income this month. Review your expenses to improve your financial balance." to "Pengeluaranmu lebih besar daripada pemasukan bulan ini. Coba evaluasi kembali pengeluaran agar keuangan lebih seimbang.",
    "Your income and expenses are equal this month. Keep tracking your cash flow." to "Total pemasukan dan pengeluaranmu sama pada bulan ini. Tetap pantau arus keuanganmu.",
    "Your income is higher than your expenses this month. Keep up your good financial habits." to "Pemasukanmu lebih besar daripada pengeluaran bulan ini. Pertahankan kebiasaan mengelola keuangan yang baik.",
    "Your account currency: \$currency" to "Mata uang akun Anda: \$currency",
    "Account currency" to "Mata uang akun",
    "Currency Details" to "Detail Mata Uang",
    "Currency is Fixed" to "Mata Uang Tidak Dapat Diubah",
    "Use at least 8 characters." to "Gunakan minimal 8 karakter.",
    "Done" to "Selesai",
    "Login" to "Masuk",
    "Logout" to "Keluar"
).toMap()

private val additionalTranslations = mapOf(
    "Your month at a glance" to "Ringkasan bulan ini",
    "7 days · See all →" to "7 hari · Lihat semua →",
    "Top spending category" to "Kategori pengeluaran tertinggi",
    "No expenses this month" to "Belum ada pengeluaran bulan ini",
    "Recent transactions" to "Transaksi terbaru",
    "See all →" to "Lihat semua →",
    "Financial statistics" to "Statistik keuangan",
    "See monthly analysis" to "Lihat analisis bulanan",
    "View your financial overview" to "Lihat ringkasan keuangan",
    "Guest" to "Tamu",
    "Customize how Duitify looks on your device." to "Sesuaikan tampilan Duitify di perangkat Anda.",
    "Financial Analysis" to "Analisis Keuangan",
    "Low" to "Rendah",
    "High" to "Tinggi",
    "Saving" to "Hemat",
    "Overspending" to "Boros",
    "Add Transaction" to "Tambahkan Transaksi",
    "Edit Category" to "Edit Kategori",
    "← Back" to "← Kembali",
    "No categories for this transaction type yet." to "Belum ada kategori untuk jenis transaksi ini.",
    "This transaction will be permanently deleted. Are you sure you want to continue?" to "Transaksi ini akan dihapus secara permanen. Kamu yakin ingin melanjutkan?",
    "Savings" to "Tabungan",
    "Create an account to personalize your experience and keep your financial journey organized." to "Buat akun untuk mempersonalisasi pengalaman dan mengatur perjalanan finansial Anda.",
    "Choose a category to see details" to "Pilih kategori untuk melihat detailnya",
    "Currency Code" to "Kode Mata Uang",
    "Currency Name" to "Nama Mata Uang",
    "Example Format" to "Contoh Format",
    "Date" to "Tanggal",
    "Developer" to "Pengembang",
    "Failed to delete transaction:" to "Gagal menghapus transaksi:",
    "Failed to save transaction:" to "Gagal menyimpan transaksi:",
    "Failed to save category." to "Gagal menyimpan kategori.",
    "Failed to update category." to "Gagal memperbarui kategori.",
    "Failed to delete category. It may be in use by existing transactions." to "Kategori gagal dihapus. Kategori mungkin digunakan oleh transaksi yang sudah ada.",
    "Failed to update transaction:" to "Gagal memperbarui transaksi:",
    "Manage your account and preferences" to "Kelola akun dan preferensi Anda",
    "Keep your finances organized" to "Atur keuangan Anda",
    "Duitify is a personal finance tracking app that helps users record income and expenses, monitor their finances, and understand their financial habits." to "Duitify adalah aplikasi pencatatan keuangan pribadi yang membantu pengguna mencatat pemasukan dan pengeluaran, memantau kondisi keuangan, serta memahami kebiasaan finansial mereka.",
    "Malaysian Ringgit" to "Ringgit Malaysia",
    "Singapore Dollar" to "Dolar Singapura",
    "US Dollar" to "Dolar AS",
    "YOUR ACCOUNT CURRENCY" to "MATA UANG AKUN ANDA",
    "Currency is set when the account is created and cannot be changed. This keeps transaction and financial report values consistent." to "Mata uang ditentukan saat pembuatan akun dan tidak dapat diubah. Hal ini menjaga konsistensi nilai transaksi dan laporan keuanganmu.",
    "Full name is required." to "Nama lengkap wajib diisi.",
    "Email is required." to "Email wajib diisi.",
    "Invalid email format." to "Format email tidak valid.",
    "Password is required." to "Password wajib diisi.",
    "Password must be at least 8 characters." to "Password minimal 8 karakter.",
    "Password confirmation is required." to "Konfirmasi password wajib diisi.",
    "Passwords do not match." to "Password tidak cocok.",
    "Incorrect email or password." to "Email atau password salah.",
    "Login failed. Please try again." to "Login gagal. Silakan coba lagi.",
    "Registration failed. Please try again." to "Registrasi gagal. Silakan coba lagi.",
    "Logout failed. Please try again." to "Logout gagal. Silakan coba lagi.",
    "Failed to update profile." to "Gagal memperbarui profil.",
    "The category could not be found or created." to "Kategori tidak berhasil ditemukan atau dibuat.",
    "Transaction amount must be greater than zero." to "Nominal transaksi harus lebih dari nol.",
    "Salary" to "Gaji",
    "Investment" to "Investasi",
    "Scholarship" to "Beasiswa",
    "Shopping" to "Belanja",
    "Entertainment" to "Hiburan",
    "Bills" to "Tagihan",
    "Mon" to "Sen",
    "Tue" to "Sel",
    "Wed" to "Rab",
    "Thu" to "Kam",
    "Fri" to "Jum",
    "Sat" to "Sab",
    "Sun" to "Min",
    "Jan" to "Jan",
    "Feb" to "Feb",
    "Mar" to "Mar",
    "Apr" to "Apr",
    "May" to "Mei",
    "Jun" to "Jun",
    "Jul" to "Jul",
    "Aug" to "Agu",
    "Sep" to "Sep",
    "Oct" to "Okt",
    "Nov" to "Nov",
    "Dec" to "Des",
    "January" to "Januari",
    "February" to "Februari",
    "March" to "Maret",
    "April" to "April",
    "May" to "Mei",
    "June" to "Juni",
    "July" to "Juli",
    "August" to "Agustus",
    "September" to "September",
    "October" to "Oktober",
    "November" to "November",
    "December" to "Desember",
    "Monday" to "Senin",
    "Tuesday" to "Selasa",
    "Wednesday" to "Rabu",
    "Thursday" to "Kamis",
    "Friday" to "Jumat",
    "Saturday" to "Sabtu",
    "Sunday" to "Minggu"
)

private val allTranslations = translations + additionalTranslations

private val indonesianToEnglish = allTranslations.entries.associate { (english, indonesian) ->
    indonesian to english
}

private val sourceAliases = mapOf(
    "Masuk" to "Income",
    "Keluar" to "Expense"
)

fun localizedString(text: String, language: AppLanguage): String {
    val english = sourceAliases[text] ?: indonesianToEnglish[text] ?: text
    when (language) {
        AppLanguage.ENGLISH -> {
            if (english != text || text in allTranslations) return english
        }
        AppLanguage.INDONESIAN -> {
            allTranslations[english]?.let { return it }
        }
    }
    return translateDynamicText(text, language) ?: text
}

private fun translateDynamicText(text: String, language: AppLanguage): String? {
    val arrowLabel = Regex("""^([↑↓])\s*(Income|Expense|Pemasukan|Pengeluaran)$""")
        .matchEntire(text)
    if (arrowLabel != null) {
        val label = when (language) {
            AppLanguage.ENGLISH -> when (arrowLabel.groupValues[2]) {
                "Pemasukan" -> "Income"
                "Pengeluaran" -> "Expense"
                else -> arrowLabel.groupValues[2]
            }
            AppLanguage.INDONESIAN -> when (arrowLabel.groupValues[2]) {
                "Income" -> "Pemasukan"
                "Expense" -> "Pengeluaran"
                else -> arrowLabel.groupValues[2]
            }
        }
        return "${arrowLabel.groupValues[1]} $label"
    }

    val englishGreeting = Regex("""^Good Morning, (.+)!$""").matchEntire(text)
    if (language == AppLanguage.INDONESIAN && englishGreeting != null) {
        val name = englishGreeting.groupValues[1]
        return "Selamat Pagi, ${if (name == "Guest") "Tamu" else name}!"
    }

    val indonesianGreeting = Regex("""^Selamat Pagi, (.+)!$""").matchEntire(text)
    if (language == AppLanguage.ENGLISH && indonesianGreeting != null) {
        val name = indonesianGreeting.groupValues[1]
        return "Good Morning, ${if (name == "Tamu") "Guest" else name}!"
    }

    val indonesianCount = Regex("""^(\d+) transaksi( tercatat)?$""").matchEntire(text)
    if (language == AppLanguage.ENGLISH && indonesianCount != null) {
        val count = indonesianCount.groupValues[1]
        val recorded = indonesianCount.groupValues[2].isNotEmpty()
        val noun = if (count == "1") "transaction" else "transactions"
        return "$count $noun${if (recorded) " recorded" else ""}"
    }

    val englishCount = Regex("""^(\d+) transactions?( recorded)?$""").matchEntire(text)
    if (language == AppLanguage.INDONESIAN && englishCount != null) {
        val count = englishCount.groupValues[1]
        val recorded = englishCount.groupValues[2].isNotEmpty()
        return "$count transaksi${if (recorded) " tercatat" else ""}"
    }

    val categories = Regex("""^(\d+) kategori tersedia$""").matchEntire(text)
    if (language == AppLanguage.ENGLISH && categories != null) {
        return "${categories.groupValues[1]} categories available"
    }

    val statusQuestion = Regex("""^Mengapa kamu (.+)\?$""").matchEntire(text)
    if (language == AppLanguage.ENGLISH && statusQuestion != null) {
        val status = when (statusQuestion.groupValues[1]) {
            "Hemat" -> "saving"
            "Boros" -> "overspending"
            else -> statusQuestion.groupValues[1]
        }
        return "Why are you $status?"
    }

    val percentage = Regex("""^(\d+)% dari total pengeluaran$""").matchEntire(text)
    if (language == AppLanguage.ENGLISH && percentage != null) {
        return "${percentage.groupValues[1]}% of total expenses"
    }

    val expensePercentage = Regex(
        """^Pengeluaranmu menggunakan (\d+)% dari total pemasukan bulan ini\.$"""
    ).matchEntire(text)
    if (language == AppLanguage.ENGLISH && expensePercentage != null) {
        return "Your expenses use ${expensePercentage.groupValues[1]}% of your total income this month."
    }

    val accountCurrency = Regex("""^Mata uang akun(?: Anda)?: (.+)$""").matchEntire(text)
    if (language == AppLanguage.ENGLISH && accountCurrency != null) {
        return "Your account currency: ${accountCurrency.groupValues[1]}"
    }

    val englishAccountCurrency = Regex("""^Your account currency: (.+)$""").matchEntire(text)
    if (language == AppLanguage.INDONESIAN && englishAccountCurrency != null) {
        return "Mata uang akun Anda: ${englishAccountCurrency.groupValues[1]}"
    }

    val isDateLabel = Regex(
        """^(?:[\p{L}.]+, )?\d{1,2} [\p{L}.]+ \d{2,4}$|^[\p{L}.]+ \d{2,4}$"""
    ).matches(text)
    if (!isDateLabel) return null

    val sourceWords = if (language == AppLanguage.ENGLISH) {
        allTranslations.entries.map { it.value to it.key }
    } else {
        allTranslations.entries.map { it.key to it.value }
    }
    var localized = text
    sourceWords
        .filter { (source, target) -> source != target && source.matches(Regex("""[\p{L}.]+""")) }
        .sortedByDescending { it.first.length }
        .forEach { (source, target) ->
            localized = localized.replace(
                Regex("""\b${Regex.escape(source)}\b"""),
                target
            )
        }
    return localized.takeIf { it != text }
}

@Composable
fun localizedString(text: String): String {
    val locales = LocalConfiguration.current.locales
    val languageTag = if (locales.isEmpty()) Locale.getDefault().language else locales[0].language
    val language = if (languageTag == "id") {
        AppLanguage.INDONESIAN
    } else {
        AppLanguage.ENGLISH
    }
    return localizedString(text, language)
}

@Composable
fun LocalizedText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    style: TextStyle = LocalTextStyle.current
) {
    val locales = LocalConfiguration.current.locales
    val languageTag = if (locales.isEmpty()) Locale.getDefault().language else locales[0].language
    val language = if (languageTag == "id") {
        AppLanguage.INDONESIAN
    } else {
        AppLanguage.ENGLISH
    }

    MaterialText(
        text = localizedString(text, language),
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        onTextLayout = onTextLayout,
        style = style
    )
}

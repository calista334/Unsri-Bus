package com.example.buskampus.logic

import android.util.Patterns
import com.example.buskampus.data.AppDao
import com.example.buskampus.data.Role
import com.example.buskampus.data.User

/** Login, pendaftaran akun, dan pembuatan akun sopir. */
object AuthService {

    suspend fun login(dao: AppDao, email: String, password: String): User? {
        val user = dao.cariUserByEmail(email.trim().lowercase()) ?: return null
        return if (user.passwordHash == Util.hash(password)) user else null
    }

    /** Pendaftaran publik: hanya boleh Mahasiswa atau Pegawai/Dosen. */
    suspend fun daftar(
        dao: AppDao,
        nama: String,
        email: String,
        password: String,
        noHp: String,
        role: String
    ): Hasil {
        if (role != Role.MAHASISWA && role != Role.PEGAWAI) {
            return Hasil(false, "Peran tidak valid")
        }
        return buatAkun(dao, nama, email, password, noHp, role)
    }

    /** Dipakai admin untuk menambah akun sopir. */
    suspend fun tambahSopir(
        dao: AppDao,
        nama: String,
        email: String,
        noHp: String,
        password: String
    ): Hasil {
        return buatAkun(dao, nama, email, password, noHp, Role.SOPIR)
    }

    private suspend fun buatAkun(
        dao: AppDao,
        nama: String,
        email: String,
        password: String,
        noHp: String,
        role: String
    ): Hasil {
        val namaBersih = nama.trim()
        val emailBersih = email.trim().lowercase()
        val hpBersih = noHp.trim()

        if (namaBersih.isEmpty()) return Hasil(false, "Nama wajib diisi")
        if (!Patterns.EMAIL_ADDRESS.matcher(emailBersih).matches()) return Hasil(false, "Format email tidak valid")
        if (password.length < 6) return Hasil(false, "Password minimal 6 karakter")
        if (hpBersih.length < 10) return Hasil(false, "Nomor HP minimal 10 digit")
        if (dao.cariUserByEmail(emailBersih) != null) return Hasil(false, "Email sudah terdaftar")

        dao.insertUser(
            User(
                nama = namaBersih,
                email = emailBersih,
                passwordHash = Util.hash(password),
                role = role,
                noHp = hpBersih
            )
        )
        return Hasil(true, "Akun berhasil dibuat")
    }
}

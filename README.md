# Dokumentasi Sistem Pakar Deteksi Penyakit

Nama    : Dimas Reza Ardhana
NRP     : 3124600102
Kelas   : 2 D4 IT D

## Pendahuluan

Sistem Pakar Deteksi Penyakit adalah aplikasi berbasis Java dengan antarmuka grafis untuk membantu proses diagnosis penyakit berdasarkan gejala yang dipilih pengguna.

## Backstory

Pada tugas sistem pakar ini saya menggunakan java dengan library yaitu gson untuk import knowledge dari file json. Saya membuat sistem seperti ini agar knowledge dapat diintegrasikan dengan database atau aplikasi lain tanpa harus mengubah kodebase. Alasan lainnya yaitu karena saya tidak ingin menulis conditional yang terlalu mengikat (if dan else atau switch). saya melihat bahwa sistem seperti itu kurang efisien dan mengurangi readability kode.

Kode dibuat dengan bantuan ai untuk kode tampilan dan algoritma inference engine utama. knowledge juga diimport oleh ai dengan tambahan gejala opsional untuk penyakit tertentu. desain arsitektur utama seperti class dan method dibuat oleh saya sendiri. saya melakukan hal tersebut karena saya menyukai proses desain dibandingkan menuliskan kode repetitif.

## Tampilan UI

![alt text](img/UI.png)

## Diagram Knowledge Base

![Diagram Knowledge Base](img/knowledgebase.png)

## Fitur Utama

- Tampilan GUI berbasis Java Swing
- Pemilihan gejala melalui checkbox
- Pengaturan confidence threshold
- Hasil diagnosis berdasarkan skor kecocokan
- Pembacaan basis pengetahuan dari file JSON

## Struktur Folder

```text
DeteksiPenyakitRule/
├── src/
│   ├── App.java
│   ├── DiagnosisResult.java
│   ├── ExpertSystemFrame.java
│   ├── JsonParser.java
│   ├── KnowledgeBase.java
│   └── DataFormat/
│       ├── Disease.java
│       └── Symptom.java
├── bin/
├── lib/
├── knowledge.json
└── README.md
```

## Deskripsi Kelas

### 1. App.java

Kelas utama yang menjadi titik awal aplikasi.

Fungsi:
- Menjalankan aplikasi melalui method main
- Memuat basis pengetahuan dari file knowledge.json
- Membuka tampilan utama ExpertSystemFrame

Contoh alur awal:

```java
KnowledgeBase kb = JsonParser.load("knowledge.json");
new ExpertSystemFrame(kb).setVisible(true);
```

### 2. ExpertSystemFrame.java

Kelas antarmuka grafis utama aplikasi (extends JFrame).

Fungsi:
- Menampilkan daftar gejala dalam bentuk checkbox
- Menangani input pengguna
- Menjalankan proses diagnosis
- Menampilkan hasil diagnosis
- Menyediakan tombol reset untuk mengulang input

Komponen penting:
- symptomCheckboxes untuk menyimpan checkbox gejala
- thresholdSpinner untuk nilai ambang confidence
- resultArea untuk menampilkan hasil

### 3. KnowledgeBase.java

Kelas penyimpanan data inti sistem.

Fungsi:
- Menyimpan daftar gejala (List<Symptom>)
- Menyimpan daftar penyakit (List<Disease>)
- Menyediakan getter getSymptoms() dan getDiseases()

Peran:
- Menjadi sumber data utama saat proses diagnosis berjalan

### 4. JsonParser.java

Kelas untuk membaca file JSON menjadi objek Java.

Fungsi:
- Memuat knowledge base dari file
- Mengubah JSON menjadi objek KnowledgeBase dengan Gson
- Memvalidasi data agar tidak kosong

Validasi yang dilakukan:
- Knowledge base tidak null
- Daftar gejala tidak kosong
- Daftar penyakit tidak kosong

### 5. DiagnosisResult.java

Kelas model hasil diagnosis.

Atribut:
- disease (objek Disease)
- score (nilai confidence bertipe double)

Fungsi:
- Menyimpan satu hasil diagnosis
- Menyediakan getter untuk disease dan score

### 6. Disease.java

Kelas model data penyakit pada package DataFormat.

Atribut:
- id
- name
- required (gejala wajib)
- optional (gejala tambahan)
- minRequiredMatch (batas minimal gejala wajib yang harus cocok)

Fungsi:
- Menjadi representasi aturan penyakit pada basis pengetahuan

### 7. Symptom.java

Kelas model data gejala pada package DataFormat.

Atribut:
- id
- name

Fungsi:
- Menjadi representasi gejala yang dapat dipilih pengguna

## Relasi Antar Kelas

- App menggunakan JsonParser
- App membuat ExpertSystemFrame
- ExpertSystemFrame menggunakan KnowledgeBase
- ExpertSystemFrame menghasilkan DiagnosisResult
- DiagnosisResult mereferensikan Disease
- KnowledgeBase menyimpan kumpulan Symptom dan Disease
- JsonParser mengembalikan KnowledgeBase

## UML (PlantUML)

```plantuml
@startuml DeteksiPenyakit
!theme plain

package "DeteksiPenyakit" {
    class App {
        + main(String[] args): void
    }

    class ExpertSystemFrame {
        - kb: KnowledgeBase
        - symptomCheckboxes: Map<Integer, JCheckBox>
        - resultArea: JTextArea
        - thresholdSpinner: JSpinner
        + ExpertSystemFrame(KnowledgeBase)
        - runDiagnosis(): void
        - resetForm(): void
    }

    class KnowledgeBase {
        - symptoms: List<Symptom>
        - diseases: List<Disease>
        + getSymptoms(): List<Symptom>
        + getDiseases(): List<Disease>
    }

    class JsonParser {
        + {static} load(String path): KnowledgeBase
        - {static} validate(KnowledgeBase): void
    }

    class DiagnosisResult {
        - disease: Disease
        - score: double
        + DiagnosisResult(Disease, double)
        + getDisease(): Disease
        + getScore(): double
    }
}

package "DataFormat" {
    class Disease {
        - id: int
        - name: String
        - required: List<Integer>
        - optional: List<Integer>
        - minRequiredMatch: int
        + getId(): int
        + getName(): String
        + getRequired(): List<Integer>
        + getOptional(): List<Integer>
        + getMinRequiredMatch(): int
    }

    class Symptom {
        - id: int
        - name: String
        + getId(): int
        + getName(): String
    }
}

' Relationships
App --> JsonParser : uses
App --> ExpertSystemFrame : creates
ExpertSystemFrame --> KnowledgeBase : uses
ExpertSystemFrame --> DiagnosisResult : produces
DiagnosisResult *-- Disease : references
KnowledgeBase *-- Symptom : contains
KnowledgeBase *-- Disease : contains
JsonParser --> KnowledgeBase : returns

' Notes
note right of ExpertSystemFrame
  Extends JFrame
  Manages GUI and diagnosis workflow
end note

note right of JsonParser
  Loads and validates knowledge base
  from JSON file
end note

@enduml
```

### Alternatif UML (Gambar)

Jika renderer PlantUML tidak aktif di platform yang digunakan, gunakan gambar UML berikut:

![Diagram UML](img/UML.png)

## Format Data knowledge.json

Contoh format:

```json
{
	"symptoms": [
		{ "id": 1, "name": "Mual" },
		{ "id": 2, "name": "Muntah" },
		{ "id": 3, "name": "Diare" }
	],
	"diseases": [
		{
			"id": 1,
			"name": "Gastroenteritis",
			"required": [1, 2],
			"optional": [3],
			"minRequiredMatch": 2
		}
	]
}
```

## Cara Menjalankan

### Opsi 1: Jalankan dari VS Code

- Buka project
- Pastikan dependency Gson tersedia
- Jalankan App.java

### Opsi 2: Jalankan dari terminal

Jalankan command berikut dari root project.

Windows:

```bash
javac -cp "lib/*;src" -d bin src/**/*.java
java -cp "bin;lib/*" App
```

Linux atau macOS:

```bash
javac -cp "lib/*:src" -d bin src/**/*.java
java -cp "bin:lib/*" App
```

## Alur Penggunaan Aplikasi

1. Buka aplikasi
2. Pilih gejala pasien
3. Atur confidence threshold jika diperlukan
4. Klik tombol Diagnosa
5. Lihat hasil diagnosis di area hasil
6. Klik Reset untuk mengulang

## Ringkasan Proses Diagnosis

Sistem akan:
- Mengambil gejala yang dipilih pengguna
- Membandingkan dengan gejala required dan optional tiap penyakit
- Menghitung skor kecocokan
- Mengurutkan hasil dari skor tertinggi
- Menampilkan hasil yang memenuhi threshold

## Troubleshooting

Masalah umum dan solusi:

- knowledge.json gagal dibaca:
	- Pastikan file berada di root project
	- Pastikan format JSON valid
- Hasil diagnosis tidak muncul:
	- Pilih minimal 1 gejala
	- Turunkan threshold jika terlalu tinggi
- Kompilasi gagal:
	- Pastikan semua file ada di src
	- Pastikan library Gson sudah ditambahkan

## Informasi

- Bahasa: Java
- UI: Swing
- Format data: JSON



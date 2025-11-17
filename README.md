1. Screenshot Testing
### TEST-BE-1-1
![TEST-BE-1-1](p09-test/TEST-BE-1-1.jpeg)

### TEST-BE-1-2
![TEST-BE-1-2](p09-test/TEST-BE-1-2.jpeg)

### TEST-BE-2-1
![TEST-BE-2-1](p09-test/TEST-BE-2-1.jpeg)

### TEST-BE-2-2
![TEST-BE-2-2](p09-test/TEST-BE-2-2.jpeg)

### TEST CROSS BE1-BE-2
![TEST CROSS BE1-BE-2](p09-test/TEST%20CROSS%20BE1-BE-2.jpeg)

### TEST CROSS BE1-BE2-1
![TEST CROSS BE1-BE2-1](p09-test/TEST%20CROSS%20BE1-BE2-1.jpeg)

### TEST FE
![TEST FE](p09-test/TEST%20FE.jpeg)


2. 
![diagram 1](p09-test/2.jpeg)
Pipeline ini adalah alur deployment minimalis yang fokus pada kecepatan rilis dari kode sumber ke klaster Kubernetes.
- Build: Kode Spring Boot dikompilasi menjadi file .jar (artefak).
- Docker Push: Artefak .jar dibungkus menjadi Docker Image dan didorong ke registry.
- Deploy: Melalui SSH ke EC2, kubectl apply dijalankan untuk memperbarui deployment di K3s, menarik image baru tersebut agar aplikasi berjalan.


3. 
![diagram 2](p09-test/3.jpeg)
Pipeline ini dirancang untuk memastikan kualitas dan keamanan sebelum rilis, serta memisahkan lingkungan deployment.
- Build: Sama, kode dikompilasi.
- Test: (Perbaikan) Menjalankan Unit Test dan Integration Test. Jika tes gagal, pipeline berhenti total.
- Security Scan: (Perbaikan) Memindai Docker Image yang baru dibuat untuk kerentanan (vulnerability).
- Docker Push: Hanya berjalan jika Test dan Scan sukses.
- Deploy to Staging: (Perbaikan) Aplikasi di-deploy ke lingkungan Staging terpisah untuk verifikasi akhir.
- Deploy to Production: (Perbaikan) Deployment ke produksi memerlukan persetujuan manual setelah Staging diverifikasi aman.


4. Elastic IP di EC2
Elastic IP dipakai supaya alamat publik instance tidak berubah saat restart. Jika tidak dikaitkan, IP akan berganti otomatis dan service yang bergantung pada IP tetap (akses GitLab runner, pipeline deploy, DNS, dsb.) akan gagal terhubung.

5. Perbedaan Docker dan Kubernetes
Docker berfungsi untuk membuat dan menjalankan container.
Kubernetes mengatur container-container tersebut: deployment, scaling, auto-restart, dan load balancing. Intinya Docker = unitnya, Kubernetes = pengelolanya.

6. Proses paling penting di pipeline
Bagian paling penting biasanya build dan deploy. Di tahap ini aplikasi benar-benar berubah dari source code menjadi image dan akhirnya berjalan di server/cluster. Kalau tahap ini gagal, semua proses setelahnya juga tidak berguna.

7. Kegunaan lima file konfigurasi
Tiga file di folder k8s:
deployment.yaml -> mendefinisikan cara aplikasi dijalankan di cluster (replica, container image, port).
service.yaml -> membuka akses ke deployment agar bisa diakses oleh komponen lain.
ingress.yaml -> mengatur routing domain/URL menuju service tertentu.
Dua file di .gitlab-ci.yml:
secret.yaml -> menyimpan environment variables sensitif (password DB, token, dsb.).
config.yaml -> konfigurasi umum yang tidak sensitif (nama database, host, dsb.).

8. Bagian start-on-restart diterapkan di mana?
Untuk Docker database maupun deployment Kubernetes, fitur start-on-restart muncul karena:
Docker Compose / Docker run biasanya menggunakan restart: always.
Kubernetes Deployment secara otomatis melakukan self-healing; jika pod mati, Kubernetes akan membuat pod baru tanpa menunggu manual.
Jadi sistem restart otomatis ini diterapkan di Docker config dan Deployment Kubernetes melalui mekanisme internal mereka masing-masing.

9. Keuntungan memakai Kubernetes dibanding run image langsung di server
- Bisa auto-restart kalau container mati.
- Scaling jauh lebih mudah.
- Rolling update rapi tanpa downtime.
- Monitoring dan management lebih terstruktur.
- Aplikasi tetap stabil meskipun node bermasalah.
- Run langsung di server lebih sederhana, tetapi jauh lebih rawan error dan tidak resilient.

10. 
### ClusterIP
- Service hanya bisa diakses di dalam cluster Kubernetes.
- Tidak membuka port ke luar.
- Cocok untuk komunikasi internal antar-service.

## NodePort
- Membuka port di setiap node, sehingga service bisa diakses dari luar lewat <nodeIP>:<nodePort>.
- Lebih terbuka, tapi kurang aman dan kurang fleksibel.

### LoadBalancer
- Membuat load balancer eksternal (biasanya oleh cloud provider).
- Paling cocok untuk aplikasi production yang butuh akses publik stabil.

Kenapa ClusterIP yang dipakai di praktikum?
Karena aplikasi di praktikum hanya perlu akses internal melalui Ingress, bukan langsung expose service ke publik. Selain itu lebih sederhana dan cukup untuk kebutuhan deployment yang disimulasikan.



11. Pelajaran terpenting dari deployment otomatis & penerapan CI/CD di proyek lain
Pelajaran paling penting adalah bahwa otomatisasi membuat proses deploy jauh lebih konsisten, cepat, dan mengurangi error. Perubahan code bisa langsung ter-build, ter-test, dan ter-deploy tanpa langkah manual yang rawan salah. btw perlu 20++ commit for it to works :)

Konsep CI/CD bisa diterapkan di proyek lain untuk:
- memastikan setiap perubahan code sudah lulus tes,
- menjaga kualitas code,
- mempercepat workflow tim,
- dan meminimalkan risiko saat rilis fitur baru.

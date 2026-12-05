# Türkiye Ansiklopedisi (Android, Kotlin + Jetpack Compose)

Çevrimdışı çalışan dijital ansiklopedi. Aşama 1 (bu sürüm): çalışan uygulama iskeleti + okuma sistemi + Osmanlı kitabının ilk paketi.

## Derleme
1. Android Studio (Koala veya üstü) ile `TurkiyeAnsiklopedisi` klasörünü aç. Gradle 8.7 ve bağımlılıklar otomatik iner (internet gerekir).
2. Cihazda: Build > Build APK(s). Çıktı: `app/build/outputs/apk/debug/app-debug.apk`.
3. Release APK: Build > Generate Signed Bundle / APK. (Release derlemesi şimdilik debug anahtarıyla imzalıdır; kişisel kurulum içindir.)
Derleme hatası olursa Android Studio'daki hata metnini bana gönder, düzelteyim.

## Mimari
- `data/` Room veritabanı (kitaplar, bölümler, ilerleme, yer imleri, favoriler, geçmiş), `PackParser` + `ContentImporter`.
- `ui/` Compose ekranları: Kitaplık, Kategori, Kitap, Okuyucu, Arama.
- İçerik `app/src/main/assets/books/*.txt` dosyalarından açılışta yerel veritabanına aktarılır; sürümü artan paket eskisinin yerine geçer, okuma ilerlemesi korunur.
- Uygulama içinden `+` düğmesiyle telefondan yeni .txt kitap paketi eklenebilir.

## Kitap paketi biçimi
`ContentImporter.kt` dosyasının başındaki açıklamaya bak. Başlık satırları `@id`, `@category`, `@title`... ; bölümler `# `, alt başlıklar `## `, kalın `**x**`, madde `- `, kaynakça `@kaynaklar`.
Kategori kodları: osmanli, cumhuriyet, cumhurbaskanlari, siyaset, ekonomi, darbeler, din_toplum, dunya, genel_kultur.

## Bilinen sınırlar
- "Sayfa numarası" bölüm içi karakter sayısından tahmin edilir (gerçek sayfalama yok).
- Arama şimdilik düz metin taramasıdır; içerik büyüyünce FTS tablosuna geçilmeli.
- Kod bu ortamda derlenmedi; ilk derlemede küçük düzeltmeler gerekebilir.
- İçerikler derleme niteliğindedir; kaynakçadaki eserlerle doğrulanmalıdır. Güncel ekonomi/siyaset verileri için güncelleme tarihi ve resmî kaynaklar (TÜİK, TCMB, TBMM) esas alınmalıdır.

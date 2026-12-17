# iOS Launcher (Samsung Galaxy S26 FE - Android)

Bu proje, bilgisayarınıza Android Studio kurmadan doğrudan **GitHub Actions** üzerinden otomatik `.apk` üretebilmeniz için hazırlanmıştır.

## Özellikler
- iOS tarzı yumuşatılmış kare (squircle) uygulama ikonları ve 4 sütunlu sayfalı ana ekran
- Cam efektli (glassmorphism) alt Dock
- **Spotlight Arama** ("Ara" butonu ile anlık uygulama arama)
- **Uygulama Arşivi (App Library)** (en sağ sayfada alfabetik arama ve liste)
- **Denetim Merkezi (Control Center)** (sağ üst kısayol ile Wi-Fi, Bluetooth, Ayarlar ve Medya Sesi kontrolü)
- Sistem duvar kağıdını doğrudan arka planda gösterme

## GitHub Üzerinden APK Alma Adımları
1. GitHub'da yeni bir depo (Repository) oluşturun (ör. `ios-launcher`).
2. Bu ZIP dosyasını açın ve içindeki tüm dosya/klasörleri (`.github` klasörü dahil) GitHub deponuza yükleyin.
3. Deponuzda üst menüden **Actions** sekmesine girin. `Build iOS Launcher APK` işinin yeşil tik almasını bekleyin (yaklaşık 2-3 dakika).
4. İşin içine tıklayın, en alttaki **Artifacts** bölümünden **`iOS-Launcher-APK`** dosyasına tıklayıp indirin, içindeki `app-debug.apk` dosyasını telefonunuza kurun.

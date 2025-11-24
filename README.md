# Görev Yönetimi (Task Management)

Modern ve kullanıcı dostu bir Android görev yönetim uygulaması. Görevlerinizi kolayca takip edin, önceliklendirinve notlarınızı yönetin.

## 📱 Özellikler

### 🔐 Güvenlik
- **Şifre Korumalı Giriş**: Uygulamanız güvenli şekilde korunur
- **Kalıcı Oturum**: Bir kez giriş yapın, çıkış yapmadığınız sürece tekrar şifre girmenize gerek yok
- **E-posta ile Şifre Kurtarma**: Şifrenizi unuttuysanız kolayca kurtarın

### ✅ Görev Yönetimi
- **Görev Ekleme**: Başlık, açıklama ve öncelik seviyesiyle yeni görevler oluşturun
- **Görev Düzenleme**: Mevcut görevlerinizi güncelleyin
- **Görev Silme**: Tamamlanan veya istenmeyen görevleri silin
- **Görev Tamamlama**: Görevleri tamamlandı olarak işaretleyin

### 🎨 Akıllı Renk Kodlama
Görevler yaşlarına göre otomatik olarak renklenir:
- **Yeşil**: Yeni görevler (1 aydan az)
- **Sarı**: Orta yaşlı görevler (1-2 ay arası)
- **Kırmızı**: Eski görevler (2 aydan fazla)

### 📝 Gelişmiş Not Sistemi
- **Zaman Damgalı Notlar**: Her not eklendiğinde otomatik tarih/saat eklenir
- **Not Geçmişi**: Notlar birbirinin üzerine yazmaz, ayırıcılarla eklenir
- **Genişleyen Metin Alanı**: Uzun notlar için otomatik genişleyen görünüm

### 📊 Dashboard
- **Açık Görev Sayacı**: Ana ekranda bekleyen görevlerin sayısını görün
- **Tamamlanan Görevler**: Ayrı sekmede tamamlanan görevleri inceleyin
- **Hızlı Erişim**: Görevlere dokunarak detaylarını hemen görüntüleyin

### 🎯 Modern Kullanıcı Arayüzü
- **Material Design**: Google'ın Material Design prensipleriyle tasarlandı
- **Swipe Actions**: Görevleri kaydırarak hızlıca düzenleyin veya silin
- **Kullanıcı Dostu İkonlar**: Basit ve anlaşılır simgeler
- **Responsive Tasarım**: Farklı ekran boyutlarına uyumlu

## 🛠️ Teknik Detaylar

### Kullanılan Teknolojiler
- **Dil**: Kotlin
- **Minimum SDK**: API 24 (Android 7.0)
- **Target SDK**: API 34 (Android 14)
- **Mimari Bileşenleri**:
  - **Room Database**: Yerel veri saklama
  - **LiveData & ViewModel**: Reaktif veri yönetimi
  - **View Binding**: Tip güvenli view erişimi
  - **Material Components**: Modern UI bileşenleri

### Bağımlılıklar
```gradle
- AndroidX Core KTX: 1.12.0
- AppCompat: 1.6.1
- Material Components: 1.11.0
- ConstraintLayout: 2.1.4
- Room: 2.6.1
- Lifecycle: 2.7.0
```

## 📥 Kurulum

### Gereksinimler
- Android Studio Arctic Fox veya daha yeni
- JDK 8 veya üzeri
- Android SDK 34
- Gradle 8.13.1

### Adımlar

1. **Depoyu Klonlayın**
```bash
git clone https://github.com/[kullanıcı-adınız]/gorev_yonetimi.git
cd gorev_yonetimi
```

2. **Android Studio'da Açın**
   - Android Studio'yu başlatın
   - "Open an Existing Project" seçeneğini tıklayın
   - Klonladığınız dizini seçin

3. **Projeyi Derleyin**
   - Android Studio otomatik olarak gradle senkronizasyonunu başlatacak
   - Tüm bağımlılıkların indirilmesini bekleyin
   - Build → Make Project

4. **Uygulamayı Çalıştırın**
   - Bir Android cihaz bağlayın veya emülatör başlatın
   - Run → Run 'app'

## 🎮 Kullanım

### İlk Giriş
1. Uygulamayı ilk açtığınızda bir şifre belirlemeniz istenecek
2. E-posta adresinizi (şifre kurtarma için) girin
3. Şifrenizi oluşturun

### Görev Ekleme
1. Ana ekranda **+** butonuna dokunun
2. Görev başlığını girin
3. Açıklama ekleyin (opsiyonel)
4. Öncelik seviyesini seçin (Düşük, Orta, Yüksek)
5. **Kaydet** butonuna dokunun

### Görev Düzenleme
1. Görev listesinde bir göreve dokunun
2. Detay ekranında **Düzenle** ikonuna dokunun
3. Değişiklikleri yapın
4. **Kaydet** butonuna dokunun

### Görev Tamamlama
- Açık görevler listesinde görevi **sağa kaydırın**
- Veya detay ekranında **Tamamla** butonuna dokunun

### Görev Silme
- Tamamlanan görevler listesinde görevi **sağa kaydırın**
- Onay kutusunda **Sil** seçeneğini onaylayın

## 📁 Proje Yapısı

```
gorev_yonetimi/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/gorevyonetimi/
│   │   │   │   ├── data/
│   │   │   │   │   ├── AppDatabase.kt       # Room veritabanı
│   │   │   │   │   ├── Task.kt              # Görev modeli
│   │   │   │   │   └── TaskDao.kt           # Veritabanı işlemleri
│   │   │   │   ├── ui/
│   │   │   │   │   ├── LoginActivity.kt     # Giriş ekranı
│   │   │   │   │   ├── MainActivity.kt      # Ana ekran
│   │   │   │   │   ├── AddTaskActivity.kt   # Görev ekleme
│   │   │   │   │   ├── TaskDetailActivity.kt# Görev detay
│   │   │   │   │   └── TasksAdapter.kt      # RecyclerView adapter
│   │   │   │   └── GorevYonetimiApp.kt      # Application sınıfı
│   │   │   ├── res/
│   │   │   │   ├── layout/                  # XML layout dosyaları
│   │   │   │   ├── drawable/                # İkonlar ve görseller
│   │   │   │   ├── values/                  # Renkler, stringler, stiller
│   │   │   │   └── xml/                     # Ayar dosyaları
│   │   │   └── AndroidManifest.xml
│   │   └── build.gradle
│   └── build.gradle
├── gradle/
├── build.gradle
└── settings.gradle
```

## 🎨 Ekran Görüntüleri

_(Ekran görüntülerini buraya ekleyebilirsiniz)_

## 🔄 Versiyon Geçmişi

### v1.0 (Mevcut)
- ✅ Temel görev yönetimi (ekleme, düzenleme, silme)
- ✅ Şifre korumalı giriş
- ✅ Kalıcı oturum
- ✅ Yaşa göre renk kodlama
- ✅ Zaman damgalı notlar
- ✅ Swipe actions
- ✅ Görev önceliklendirme

## 🚀 Gelecek Özellikler

- [ ] Görev kategorileri
- [ ] Hatırlatıcılar ve bildirimler
- [ ] Karanlık tema
- [ ] Görev arama ve filtreleme
- [ ] Görevleri dışa aktarma (PDF, Excel)
- [ ] Bulut senkronizasyonu
- [ ] Alt görevler (checklist)
- [ ] Görev etiketleri

## 🤝 Katkıda Bulunma

Katkılarınızı bekliyoruz! Lütfen şu adımları takip edin:

1. Bu depoyu fork edin
2. Yeni bir branch oluşturun (`git checkout -b feature/yeni-ozellik`)
3. Değişikliklerinizi commit edin (`git commit -am 'Yeni özellik eklendi'`)
4. Branch'inizi push edin (`git push origin feature/yeni-ozellik`)
5. Pull Request oluşturun

## 📝 Lisans

Bu proje MIT lisansı altında lisanslanmıştır. Detaylar için [LICENSE](LICENSE) dosyasına bakın.

## 👨‍💻 Geliştirici

**[Adınız]** - [GitHub Profiliniz](https://github.com/[kullanıcı-adınız])

## 📞 İletişim

Sorularınız veya önerileriniz için:
- E-posta: [e-posta-adresiniz]
- GitHub Issues: [Proje Issues Sayfası](https://github.com/[kullanıcı-adınız]/gorev_yonetimi/issues)

## 🙏 Teşekkürler

- Material Design ikonları için Google'a teşekkürler
- Android Jetpack kütüphaneleri için Android ekibine teşekkürler

---

⭐ Bu projeyi beğendiyseniz yıldız vermeyi unutmayın!

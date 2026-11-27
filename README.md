# Yazılım Test Mühendisliği - Rest Assured Otomatik Regresyon Test Projesi

Bu proje, **Yazılım Test Mühendisliği** dersi proje ödevi kapsamında geliştirilmiştir. REST mimarisine sahip web servislerinin otomatik regresyon testlerini gerçekleştirmek amacıyla **Java**, **Maven**, **JUnit 5** ve **Rest Assured** kütüphanesi kullanılmıştır.

---

## 🎯 Projenin Amacı ve Kapsamı

Canlı ortamdaki REST servislerinin doğruluğunu, yanıt sürelerini ve veri bütünlüğünü otomatik test senaryoları ile sürekli kontrol etmektir. Projede test hedefi olarak endüstri standardı **ReqRes API** (`https://reqres.in`) kullanılmıştır.

### Ödev Gereksinimleri Uyumluluk Tablosu

| Gereksinim | Durum | Projedeki Karşılığı |
| :--- | :---: | :--- |
| **Java / Maven / JUnit Mimarisi** | ✅ | Maven tabanlı proje yapısı, JUnit 5 (Jupiter) motoru |
| **Rest Assured Kütüphanesi** | ✅ | Rest Assured 5.4.0 ile fluent test yazımı (`given-when-then`) |
| **Status Code Kontrolü** | ✅ | 200 OK, 201 Created ve 404 Not Found durum kodlarının doğrulanması |
| **Response Body Değer Kontrolleri** | ✅ | Hamcrest matcher'ları (`equalTo`, `notNullValue`, `hasSize`) ile alan kontrolleri |
| **Response Time (Yanıt Süresi) Kontrolü** | ✅ | `.time(lessThan(3000L))` ile servis performans/yanıt süresi kontrolü |
| **GET İsteği Örneği** | ✅ | `GET /api/users/2` ve `GET /api/users?page=2` |
| **POST İsteği Örneği** | ✅ | `POST /api/users` ile kullanıcı kaydı |
| **Request Body Kullanımı** | ✅ | `UserRequest` POJO nesnesi üzerinden JSON request body gönderimi |
| **Regresyon Testi Pratikleri** | ✅ | `TestBase` ile konfigürasyon ayrımı, POJO modelleme, loglama |

---

## 🏗️ Proje Mimarisi ve Dizin Yapısı

```text
ÖDEV/
├── pom.xml                                     # Maven bağımlılıkları ve konfigürasyonu
├── README.md                                   # Proje dokümantasyonu
├── .gitignore                                  # Git hariç tutma kuralları
└── src/
    └── test/
        └── java/
            └── com/
                └── testengineering/
                    ├── base/
                    │   └── TestBase.java       # Temel ayarlar, Base URI ve Specification yapılandırmaları
                    ├── models/
                    │   └── UserRequest.java   # POST istekleri için JSON veri modeli (POJO)
                    └── tests/
                        └── UserRegressionTests.java # Otomatik regresyon test senaryoları
```

---

## 🧪 Test Senaryoları (Test Cases)

### 1. TC01: Tekil Kullanıcı Bilgisi Getirme (`GET /api/users/2`)
* **Amaç:** Var olan bir kullanıcının bilgilerinin eksiksiz ve hızlı döndüğünün doğrulanması.
* **Kontroller:**
  * HTTP Durum Kodu: `200 OK`
  * Yanıt Süresi: `< 3000 ms`
  * JSON Body Alanları: `id = 2`, `email = janet.weaver@reqres.in`, `first_name = Janet`, `last_name = Weaver`.

### 2. TC02: Yeni Kullanıcı Oluşturma (`POST /api/users`)
* **Amaç:** Gövdesinde (Body) JSON verisi içeren bir istekle yeni kayıt oluşturulması.
* **Request Body:**
  ```json
  {
    "name": "Fatih Ölmez",
    "job": "Yazılım Geliştirme"
  }
  ```
* **Kontroller:**
  * HTTP Durum Kodu: `201 Created`
  * Yanıt Süresi: `< 3000 ms`
  * JSON Body Alanları: Gönderilen `name` ve `job` değerlerinin aynen dönmesi, sistem tarafından dinamik oluşturulan `id` ve `createdAt` alanlarının boş olmaması.

### 3. TC03: Kullanıcı Listeleme ve Sayfalama (`GET /api/users?page=2`)
* **Amaç:** Sorgu parametresi (`queryParam`) ile liste çekme ve koleksiyon doğrulaması.
* **Kontroller:** `page = 2`, liste boyutunun 0'dan büyük olması, dönen tüm elemanların geçerli bir `id` değerine sahip olması.

### 4. TC04: Negatif Test - Var Olmayan Kullanıcı (`GET /api/users/23`)
* **Amaç:** Servisin hata yönetiminin (Negative Testing) regresyon kontrolü.
* **Kontroller:** HTTP Durum Kodu: `404 Not Found`, Boş JSON objesi (`{}`).

---

## 💻 Kurulum ve Çalıştırma (Visual Studio Code)

### 1. VS Code ile Açma
1. Visual Studio Code uygulamasını açın.
2. `File` -> `Open Folder...` adımı ile bu **ÖDEV** klasörünü seçin.
3. VS Code'da **"Extension Pack for Java"** eklentisinin kurulu olduğundan emin olun.

### 2. Testleri VS Code Üzerinden Çalıştırma
* Sol taraftaki test tüpü simgesine (**Testing**) tıklayın.
* `UserRegressionTests` sınıfının veya tek tek test metotlarının yanındaki **Play (▶)** butonuna basarak testleri çalıştırabilirsiniz.
* Testler tamamlandığında tüm senaryoların yeşil tik (**Passed**) aldığını görebilirsiniz.

### 3. Terminalden Çalıştırma
Terminal sekmesini açıp proje dizinindeyken:
```bash
mvn test
```
komutunu girerek tüm regresyon test paketini koşturabilirsiniz.

---

## 🛠️ Kullanılan Teknolojiler ve Sürümler
* **Java:** 17+
* **Rest Assured:** 5.4.0
* **JUnit Jupiter (JUnit 5):** 5.10.2
* **Hamcrest:** 2.2
* **Jackson Databind:** 2.17.0

---

## 📊 Proje Sunumu
* **Sunum Dosyası:** [24118035-Fatih-Olmez.pptx](24118035-Fatih-Olmez.pptx)
* **Sunum Konusu:** Yapay Zeka Destekli Yazılım Test Mühendisliği
* **Hazırlayan:** Fatih Ölmez (24118035)


# Java Kurulum ve Test Çalıştırma Talimatları

## 1. Java 17 Yükleme

### Seçenek A: Microsoft OpenJDK (Önerilen)
1. https://learn.microsoft.com/en-us/java/openjdk/download adresine gidin
2. **OpenJDK 17 LTS** için **Windows x64 MSI** dosyasını indirin
3. İndirdiğiniz `.msi` dosyasını çalıştırın
4. Kurulum sihirbazını takip edin (varsayılan ayarlar ile devam edin)

### Seçenek B: Adoptium (Eclipse Temurin)
1. https://adoptium.net/temurin/releases/ adresine gidin
2. **Version: 17 LTS** seçin
3. **Operating System: Windows** seçin
4. **Architecture: x64** seçin
5. **.msi** paketini indirin ve yükleyin

## 2. Java Kurulumunu Doğrulama

PowerShell'i **yeniden açın** (JAVA_HOME environment variable'ın yüklenmesi için) ve şu komutu çalıştırın:

```powershell
java -version
```

Çıktı şöyle olmalı:
```
openjdk version "17.0.x" ...
```

## 3. Testleri Çalıştırma

Java yüklendikten sonra, proje dizininde şu komutları çalıştırın:

### Windows (PowerShell):
```powershell
.\mvnw.cmd clean test
```

### Alternatif (Maven yüklüyse):
```powershell
mvn clean test
```

## 4. Test Sonuçları

Testler çalıştıktan sonra:

- **Konsol çıktısı**: Test sonuçlarını gösterir
- **Rapor dosyaları**: `target/surefire-reports/` klasöründe

### Beklenen Çıktı:
```
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.example.repository.UserRepositoryTest
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.example.repository.OrderRepositoryTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
...
[INFO] Results:
[INFO] 
[INFO] Tests run: 69, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
```

## 5. Sorun Giderme

### Java bulunamadı hatası:
```powershell
# JAVA_HOME'u manuel ayarlayın
$env:JAVA_HOME = "C:\Program Files\Microsoft\jdk-17.0.x"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

### Maven wrapper çalışmıyor:
```powershell
# Maven'i direkt yükleyin: https://maven.apache.org/download.cgi
# Veya Maven wrapper'ı güncelleyin
.\mvnw.cmd -N io.takari:maven:wrapper
```

## 6. Hızlı Test

Tek bir test sınıfını çalıştırmak için:
```powershell
.\mvnw.cmd test -Dtest=UserRepositoryTest
```

Belirli bir test method'unu çalıştırmak için:
```powershell
.\mvnw.cmd test -Dtest=UserRepositoryTest#shouldSaveUser
```

## 7. Test Coverage Raporu

JaCoCo coverage raporu için:
```powershell
.\mvnw.cmd clean test jacoco:report
```

Rapor: `target/site/jacoco/index.html`

---

## ⚡ Hızlı Başlangıç

1. Java 17'yi yükleyin (yukarıdaki linklerden)
2. PowerShell'i **yeniden açın**
3. Proje dizinine gidin:
   ```powershell
   cd c:\Users\ydoga\OneDrive\Desktop\samples\spring-boot-kafka-postgres
   ```
4. Testleri çalıştırın:
   ```powershell
   .\mvnw.cmd clean test
   ```

**Not**: İlk çalıştırmada Maven tüm bağımlılıkları indirecektir, bu birkaç dakika sürebilir.

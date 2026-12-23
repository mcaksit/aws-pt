# Temporary AWS Live Demo Evidence

> **English presentation:** [Home Service Platform — AWS Live Demo Presentation](aws-live-demo-presentation.md)

Bu doküman, Home Service Request API'nin AWS üzerindeki geçici canlı demo ortamını uçtan uca açıklar. Ortam `us-west-2` bölgesinde yalnızca sentetik demo verileri, smoke testleri ve teknik kanıt üretmek için çalıştırılmış; kanıtlar alındıktan sonra maliyet ve güvenlik amacıyla silinmiştir.

Görsellerdeki hesap numarası, ARN, repository URI, veritabanı ve load balancer adresleri, VPC kimliği ve private IP gibi ortama özel bilgiler maskelenmiştir. Maskelenmemiş kaynak görseller repoda tutulmaz; `docs/demo-assets/raw/` yolu Git tarafından izlenmez.

## Büyük Resim: Bir İstek Sistemde Nasıl İlerliyor?

```mermaid
flowchart LR
    U[Presenter / API istemcisi<br/>Kullanıcı veya Swagger] -->|HTTP isteği| ALB[Application Load Balancer]
    ALB --> TG[Target Group]
    TG --> ECS[ECS Service]
    ECS --> TASK[Fargate Task<br/>Spring Boot container]
    TASK --> RDS[(Private RDS<br/>PostgreSQL)]
    TASK --> CW[CloudWatch Logs]
    ECR[ECR<br/>Docker image] --> TASK
    SM[Secrets Manager<br/>DB credentials] --> TASK
```

Akışın sade karşılığı şöyledir:

1. Kullanıcı API'ye bir HTTP isteği gönderir.
2. ALB isteği kabul eder ve sağlıklı hedeflerin bulunduğu target group'a yönlendirir.
3. Target group, isteği ECS üzerinde çalışan Spring Boot container'ına iletir.
4. Uygulama gerektiğinde private RDS PostgreSQL veritabanına erişir.
5. Uygulama logları CloudWatch'a gönderilir; her istek correlation ID ile takip edilir.
6. ECS task'ı çalıştıracağı Docker image'ını ECR'dan alır; veritabanı parolasını kaynak koddan değil Secrets Manager'dan edinir.

Bu yapıdaki bileşenlerin her biri farklı bir sorumluluğu üstlenir. Böylece uygulama kodu, trafik yönlendirme, çalışma ortamı, veri saklama, secret yönetimi ve gözlemlenebilirlik birbirinden ayrılır.

Buradaki **Presenter**, bir AWS servisi değildir; isteği başlatan sunum/istemci katmanını
ifade eder. Bu bir web arayüzü, mobil uygulama, Swagger UI veya başka bir servis olabilir.
Kısaltılmış `Presenter → ALB → ECS task` anlatımı, kullanıcının doğrudan container'a
bağlanmadığını; isteğin önce kontrollü giriş noktası ALB'ye, ardından yalnızca sağlıklı
ECS task'ına gittiğini anlatır.

## 1. API Yüzeyi: Swagger UI

![Maskelenmiş Swagger UI üzerinde Home Service Request API operasyonları](demo-assets/redacted/01-swagger-api-redacted.png)

### Görselde ne var?

Swagger UI, uygulamanın sunduğu HTTP endpoint'lerini etkileşimli biçimde listeler. Demo sırasında API'nin istek oluşturma, arama, detay görüntüleme ve concurrency-safe claim işlemleri buradan çalıştırılmıştır. Geçici ALB adresi maskelenmiştir.

### Terimler

- **API:** Başka bir istemcinin uygulamayla tanımlı kurallar üzerinden iletişim kurmasını sağlar.
- **REST:** Kaynakların HTTP metodlarıyla yönetildiği API yaklaşımıdır. Örneğin `GET` veri okur, `POST` yeni işlem başlatır.
- **Endpoint:** API'nin belirli bir işi yapan adresidir.
- **OpenAPI:** Endpoint'lerin giriş, çıkış ve hata modellerini makine tarafından okunabilir biçimde tarif eden standarttır.
- **Swagger UI:** OpenAPI tanımını kullanıcıların deneyebileceği web arayüzüne çevirir.
- **DTO:** API'ye giren veya API'den çıkan veri biçimidir; veritabanı entity'sini doğrudan dışarı açmamaya yardım eder.

### Projede neden ihtiyaç duyuldu?

API'nin sadece derlenmesi yeterli değildir. İstemcinin hangi endpoint'i hangi veriyle çağıracağını anlaması ve ekiplerin sözleşmeyi kolayca doğrulaması gerekir. Swagger, bu sözleşmeyi görünür ve denenebilir hale getirdi.

### Bu kanıt neyi gösteriyor?

Uygulamanın AWS üzerindeki çalışan adresine erişilebildiğini ve HTTP sözleşmesinin yayınlandığını gösterir. Tek başına performans, yetkisiz erişim direnci veya tüm iş kurallarının doğru olduğunu kanıtlamaz; bunlar test ve güvenlik kontrolleriyle ayrıca doğrulanır.

## 2. Başarılı ve Sınırlandırılmış Arama

![HTTP 200 ve sentetik bir HEATING talebi gösteren Swagger yanıtı](demo-assets/redacted/02-search-success.png)

### Görselde ne var?

Arama endpoint'i HTTP `200` döndürmüş; sentetik `HEATING` kategorisindeki Tempe kaydı ve sayfalama bilgileri görüntülenmiştir. UUID ve correlation ID gerçek bir kişiye değil demo trafiğine aittir.

### Terimler

- **HTTP 200:** İsteğin uygulama tarafından başarıyla işlendiğini belirtir.
- **Pagination / sayfalama:** Büyük sonuç listesini küçük sayfalara böler; hem istemciyi hem veritabanını korur.
- **Projection:** İhtiyaç duyulan alanların seçilmesidir. Gereksiz veri taşınmasını azaltır.
- **Stable sorting:** Aynı sorgunun tutarlı sırayla sonuç vermesini sağlar; güvenilir sayfalama için önemlidir.
- **Correlation ID:** Tek bir isteğin uygulama boyunca bıraktığı logları birbirine bağlayan kimliktir.

### Projede neden ihtiyaç duyuldu?

Ev hizmeti talepleri kategori, konum ve durum gibi alanlarla aranır. Sonuç sayısı büyüdüğünde tüm kayıtları tek seferde döndürmek kaynak tüketimini artırır. Bu nedenle arama sınırları, sayfalama ve tutarlı sıralama uygulandı.

### Bu kanıt neyi gösteriyor?

ALB üzerinden gelen gerçek bir isteğin container tarafından işlenip veri katmanından sonuç üretebildiğini gösterir. Kullanılan veri sentetiktir.

## 3. Runtime Health: Uygulama Gerçekten Hazır mı?

![Actuator health endpoint üzerinde UP, liveness ve readiness grupları](demo-assets/redacted/03-health-check.png)

### Görselde ne var?

Spring Boot Actuator uygulama durumunu `UP` olarak raporlamış; `liveness` ve `readiness` health grupları erişilebilir durumdadır.

### Terimler

- **Spring Boot Actuator:** Uygulamanın health ve operasyonel bilgilerini sunan modüldür.
- **Health check:** Bir bileşenin çalışır durumda olup olmadığını kontrol eder.
- **Liveness:** Süreç yaşıyor mu? Başarısızsa platform task'ı yeniden başlatabilir.
- **Readiness:** Uygulama şu anda trafik kabul etmeye hazır mı? Hazır değilse ALB o hedefe istek göndermez.

### Projede neden ihtiyaç duyuldu?

Bir Java sürecinin çalışıyor olması, veritabanı bağlantıları tamamlanmadan veya uygulama başlatılmadan trafik almaya hazır olduğu anlamına gelmez. ECS ve ALB'nin otomatik karar verebilmesi için makinece okunabilir health endpoint'leri gerekir.

### Bu kanıt neyi gösteriyor?

Çalışan task'ın health endpoint'lerine cevap verdiğini gösterir. Bu, tüm iş endpoint'lerinin hatasız olduğu anlamına gelmez; runtime hazırlığının temel kanıtıdır.

## 4. CloudFormation: Altyapının Kodla Kurulması

![Registry ve application CloudFormation stack'lerinin tamamlandığı ekran](demo-assets/redacted/04-cloudformation-stacks.png)

### Görselde ne var?

İki geçici stack başarılı biçimde oluşturulmuştur:

- `home-service-registry-demo`: Private ECR repository'sini yönetir.
- `home-service-application-demo`: Ağ, ALB, ECS Fargate, RDS, Secrets Manager, CloudWatch, IAM rolleri ve security group'ları yönetir.

### Terimler

- **Infrastructure as Code (IaC):** Altyapıyı konsolda elle tıklamak yerine kodla tanımlar.
- **CloudFormation:** AWS kaynaklarını YAML/JSON template üzerinden oluşturan AWS servisidir.
- **Template:** Hangi kaynakların, hangi ayarlarla kurulacağını tarif eden dosyadır.
- **Stack:** Bir template'ten birlikte oluşturulup yönetilen kaynak grubudur.
- **Parameter:** Ortama göre değişebilen girdidir; örneğin image tag.
- **Output:** Oluşturulan ALB adresi gibi stack'in dışarı sunduğu sonuçtur.

### Projede neden ihtiyaç duyuldu?

Elle kurulan altyapı tekrar üretilemez ve ayar farklılıklarına açıktır. CloudFormation ile demo ortamı aynı tanımdan kurulabilir, gözden geçirilebilir ve kontrollü sırayla silinebilir hale geldi. Registry ile uygulama stack'inin ayrılması, image yükleme adımını application deployment'ından ayırdı.

### Bu kanıt neyi gösteriyor?

Tanımlanan AWS mimarisinin gerçekten oluşturulabildiğini gösterir. Template'in her olası production senaryosuna uygun olduğunu tek başına kanıtlamaz.

## 5. ECS Fargate: Container Nerede Çalışıyor?

![Bir active service ve bir running task gösteren maskelenmiş ECS ekranı](demo-assets/redacted/05-ecs-service-redacted.png)

### Görselde ne var?

ECS cluster aktiftir; bir service ve bir çalışan task vardır. Desired count `1`, running count `1`, pending count `0` ve deployment başarılıdır.

### Terimler

- **ECS (Elastic Container Service):** Docker container'larını çalıştıran ve yöneten AWS servisidir.
- **Cluster:** Service ve task'ların mantıksal çalışma grubudur.
- **Task definition:** Image, CPU, bellek, port, environment ve log ayarlarını tarif eden şablondur.
- **Task:** Task definition'ın çalışan bir örneğidir; burada Spring Boot container'ıdır.
- **Service:** İstenen sayıda task'ın sürekli çalışmasını sağlar; task kapanırsa yenisini başlatır.
- **Desired count:** Çalışması istenen task sayısıdır.
- **Pending:** Başlatılması beklenen task sayısıdır.
- **Fargate:** EC2 sunucusu yönetmeden container çalıştırmayı sağlayan serverless compute seçeneğidir.

### Projede neden ihtiyaç duyuldu?

Container image'ını yalnızca üretmek değil; yeniden başlatma, deployment ve health yönetimiyle güvenilir biçimde çalıştırmak gerekir. ECS Service bu yaşam döngüsünü, Fargate ise sunucu işletme yükünü üstlendi.

### Bu kanıt neyi gösteriyor?

Uygulamanın bir Fargate task'ında çalıştığını ve service'in istenen sayıya ulaştığını gösterir. Demo yalnızca bir task kullandığı için yüksek erişilebilirlik veya yatay ölçekleme kanıtı değildir.

## 6. ECR: Immutable Image ve Güvenlik Taraması

![ECR image ayrıntıları ve vulnerability scan özeti](demo-assets/redacted/06-ecr-scan-redacted.png)

### Görselde ne var?

ARM64 application image'ı benzersiz bir demo tag'iyle private ECR repository'sine yüklenmiş ve scan-on-push taraması tamamlanmıştır. Ekran alındığı anda tarama `1 critical`, `14 high`, `12 medium`, `1 low` bulgu göstermiştir. Bu sonuç gizlenmemiş; iyileştirme ihtiyacının kanıtı olarak korunmuştur.

Bu ilk taramadan sonra base image ve bağımlılıklar güncellenmiştir. Son yerel Trivy doğrulamasında Alpine katmanında critical/high bulgu kalmamış, Java tarafında high bulgu kalmamış; bağlama göre değerlendirilmesi gereken iki Spring MVC bulgusu belgelenmiştir.

### Terimler

- **Docker image:** Uygulama, JVM ve gerekli dosyaların çalıştırılabilir paketidir.
- **ECR (Elastic Container Registry):** Docker image'larının AWS içindeki private registry'sidir.
- **Image tag:** Image'a verilen okunabilir sürüm etiketidir.
- **Digest:** Image içeriğinden üretilen değişmez kimliktir; içerik değişirse digest değişir.
- **Immutable:** Aynı etiketin başka içerikle üzerine yazılmasını engeller.
- **Vulnerability scan:** İşletim sistemi ve uygulama bağımlılıklarını bilinen CVE'lere karşı tarar.
- **CVE:** Kamuya açıklanmış güvenlik açığının standart kimliğidir.
- **Severity:** Critical, high, medium ve low gibi risk önceliğidir.

### Projede neden ihtiyaç duyuldu?

ECS kaynak kodu değil image çalıştırır. Image'ın saklanacağı, sürümünün izlenebileceği ve deploy edilen içeriğin değişmediğinin doğrulanabileceği bir registry gerekir. Tarama da kullanılan base image veya bağımlılıklardaki bilinen açıkları görünür kılar.

### Bu kanıt neyi gösteriyor?

Build edilen image'ın ECR'a gönderildiğini, task tarafından çekildiğini ve güvenlik taramasının gerçekten çalıştığını gösterir. Scan'in `Complete` olması, sıfır açık anlamına gelmez; sayıların incelenmesi ve düzeltmelerin yeniden doğrulanması gerekir.

## 7. CloudWatch: Çalışan Sistemi Nasıl Gözlemliyoruz?

![CloudWatch Logs Analytics içinde correlation ID taşıyan istek kayıtları](demo-assets/redacted/07-cloudwatch-logs-redacted.png)

### CloudWatch nedir?

**Amazon CloudWatch**, AWS kaynakları ve uygulamalar için merkezi gözlemleme servisidir. Sistemin yalnızca çalışıp çalışmadığını değil, çalışırken ne yaptığını anlamaya yardım eder.

CloudWatch tek bir özellik değildir:

- **Logs:** Uygulama ve platform loglarını merkezi yerde toplar.
- **Metrics:** CPU, bellek, request count veya hata oranı gibi sayısal zaman serileridir.
- **Dashboard:** İlgili metrikleri tek ekranda gösterir.
- **Alarm:** Bir metrik eşik aştığında alarm durumuna geçer ve bağlanmışsa bildirim/aksiyon üretir.
- **Logs Insights / Log Analytics:** Çok sayıdaki log arasında sorgu çalıştırmayı sağlar.
- **Log group:** Aynı uygulama veya amaçtaki logların üst grubudur.
- **Log stream:** Belirli bir task/container örneğinin log akışıdır.
- **Retention:** Logların kaç gün tutulacağını belirler; maliyet ve veri yaşam süresini kontrol eder.

### Görselde ne var?

ECS container logları `/ecs/home-service-platform` log group'una ulaşmıştır. Bir saatlik sorguda health-check trafiği dahil yüzlerce kayıt bulunmuş ve bir kayıt açılarak `@timestamp`, `@logStream` ile `@message` alanları görülmüştür. Demo log group'u maliyet ve veri ömrünü sınırlamak için bir günlük retention kullanmıştır.

Log mesajındaki örnek:

```text
http_request_completed method=GET path=/actuator/health status=200 durationMs=3
```

Bu kayıt, hangi endpoint'in çağrıldığını, yanıt kodunu ve süresini gösterir. Aynı mesajdaki correlation ID, bir isteğin farklı log satırlarının birlikte aranmasını sağlar.

### Projede neden ihtiyaç duyuldu?

Container içine SSH ile girip log bakmak kalıcı veya ölçeklenebilir değildir; task yeniden başladığında yerel log kaybolabilir. CloudWatch logları task'tan ayırıp merkezi hale getirir. Böylece hata araştırma, health-check takibi ve istek korelasyonu yapılabilir.

### Bu kanıt neyi gösteriyor?

Uygulama loglarının container'dan CloudWatch'a ulaştığını ve correlation ID'nin bu yol boyunca korunduğunu gösterir. Alarmın bir bildirim kanalına ulaştığını veya tam dağıtık tracing yapıldığını göstermez; bunlar sonraki olgunluk adımlarıdır.

## 8. RDS PostgreSQL: Veriler Nerede Tutuluyor?

![Available durumundaki ve internet erişimi kapalı RDS PostgreSQL özeti](demo-assets/redacted/08-rds-private-redacted.png)

### Görselde ne var?

PostgreSQL instance `Available` durumundadır; sınıfı `db.t4g.micro`, availability zone'u `us-west-2b` ve internet access gateway ayarı kapalıdır. Oluşturulan identifier ve endpoint maskelenmiştir.

### Terimler

- **RDS (Relational Database Service):** PostgreSQL gibi ilişkisel veritabanlarını yönetilen servis olarak sunar.
- **DB instance:** Çalışan veritabanı sunucusudur.
- **Instance class:** Veritabanının CPU ve bellek kapasitesini belirler.
- **Availability Zone (AZ):** Bir AWS region içindeki bağımsız veri merkezi grubudur.
- **Private database:** İnternetten doğrudan erişilemeyen, VPC içinden kontrollü erişilen veritabanıdır.
- **Security group:** Hangi kaynağın hangi porta ulaşabileceğini belirleyen stateful sanal firewall'dur.
- **Connection pool:** Her sorguda yeni bağlantı açmak yerine bağlantıları tekrar kullanır.
- **Flyway migration:** Veritabanı şemasını versiyonlu SQL değişiklikleriyle oluşturur ve günceller.

### Projede neden ihtiyaç duyuldu?

Talep, kullanıcı ve claim durumu kalıcı tutulmalıdır. RDS bakım işlerinin bir bölümünü AWS'ye devreder. Veritabanının public olmaması saldırı yüzeyini azaltır; yalnızca ECS security group'undan PostgreSQL portu `5432` erişimine izin verilir. Kullanıcı adı ve parola kaynak kodda tutulmaz, Secrets Manager tarafından üretilir.

### Bu kanıt neyi gösteriyor?

Uygulamanın private ve erişilebilir bir PostgreSQL instance'ıyla çalıştığını gösterir. Demo maliyet odaklı tek AZ kullanmıştır; Multi-AZ failover, yedekten dönüş veya disaster recovery testi kanıtlanmış değildir.

## 9. ALB ve Target Group: İstek Doğru Task'a Nasıl Gidiyor?

![HTTP 8080 üzerinde bir healthy target gösteren target group ekranı](demo-assets/redacted/09-target-health-redacted.png)

### Görselde ne var?

Application Load Balancer'a bağlı target group içinde HTTP `8080` portunda kayıtlı bir private IP hedefi vardır. Hedef `Healthy`; unhealthy, initial, draining ve unused sayıları sıfırdır.

### Terimler

- **ALB (Application Load Balancer):** HTTP/HTTPS isteklerini karşılar ve uygun backend'e dağıtır.
- **Listener:** ALB'nin dışarıdan hangi port/protokolde istek kabul edeceğini tanımlar.
- **Target group:** İstek gönderilebilecek backend hedeflerinin grubudur.
- **Target:** Burada ECS Fargate task'ının private IP'si ve `8080` portudur.
- **Healthy:** ALB health check'lerinin başarılı olduğunu ve hedefin trafik alabileceğini belirtir.
- **Initial:** Hedef henüz health kontrolünden geçmektedir.
- **Draining:** Hedef kaldırılırken mevcut bağlantıların kontrollü bitmesi beklenmektedir.

### Projede neden ihtiyaç duyuldu?

Fargate task'larının private IP'si deployment sırasında değişebilir. Kullanıcının bu IP'yi bilmesi yerine sabit giriş noktası ALB olur. ECS yeni task'ı target group'a kaydeder; ALB yalnızca health check'i geçen task'a trafik gönderir.

Security group zinciri de erişimi katmanlandırır:

```text
İnternet / izinli istemci
        ↓
ALB security group
        ↓ yalnızca uygulama portu
ECS security group
        ↓ yalnızca PostgreSQL 5432
RDS security group
```

### Bu kanıt neyi gösteriyor?

ALB'nin çalışan task'ı bulduğunu ve health check sonucu trafik verebilir durumda olduğunu gösterir. Demo HTTP kullanmıştır; production için domain, ACM sertifikası, HTTPS listener ve HTTP-to-HTTPS redirect eklenmelidir.

## Cleanup ve Maliyet Kontrolü

Kanıtlar alındıktan sonra bağımlılık sırasıyla önce application stack, sonra registry stack silinmiştir. Son envanter kontrolünde `us-west-2` içinde projeyle eşleşen aktif CloudFormation stack'i, ECR repository, ECS cluster, RDS instance, load balancer, target group, etiketli VPC, CloudWatch log group/dashboard/alarm veya Secrets Manager secret kalmadığı doğrulanmıştır.

AWS Budget maliyeti görünür kılar ve alarm üretir; kaynakları otomatik durdurduğu varsayılmamalıdır. Bu nedenle esas maliyet kontrolü kaynakları envanterleyip silmek ve silme sonrası tekrar doğrulamaktır.

## Bu Çalışmada Neler Öğrenildi?

- Bir HTTP isteğinin ALB'den ECS task'ına, oradan uygulama ve RDS katmanına nasıl ilerlediği.
- Docker image, ECR repository, image tag ve digest arasındaki fark.
- ECS cluster, service, task definition, task ve Fargate sorumluluklarının ayrımı.
- Liveness ile readiness kontrollerinin neden farklı olduğu.
- Public giriş katmanı ile private uygulama/veritabanı katmanlarının ayrılması.
- Security group'ların kaynak-temelli erişim zinciri olarak kullanılması.
- Secret bilgisinin kaynak kod yerine Secrets Manager'da yönetilmesi.
- CloudFormation ile tekrar üretilebilir ve silinebilir altyapı kurulması.
- CloudWatch Logs, metrics, dashboard ve alarm kavramlarının farklı görevleri.
- Correlation ID ile tek bir isteğin loglar içinde izlenmesi.
- Vulnerability scan sonucunda `Complete` ifadesinin sıfır açık anlamına gelmediği.
- Demo ortamının çalıştırılması kadar kontrollü cleanup ve maliyet doğrulamasının da önemli olduğu.

## Bu Çalışmada Neler Uygulandı?

- Java 21 Spring Boot uygulaması için multi-stage Docker build ve non-root runtime.
- ARM64 image'ın ECR'a benzersiz tag ile gönderilmesi ve vulnerability scan.
- CloudFormation ile VPC, public/private subnet, route ve security group kurulumu.
- ALB, target group, health check ve ECS Fargate service entegrasyonu.
- Private PostgreSQL RDS ve Secrets Manager tabanlı credential yönetimi.
- Flyway ile versiyonlu veritabanı migration'ları.
- Actuator liveness/readiness endpoint'leri.
- CloudWatch log group, kısa retention, correlation-aware structured loglar, dashboard ve alarm tanımları.
- Timeout, retry ve circuit breaker kullanan dış servis sınırı.
- JPA transaction, concurrency yaklaşımı ve idempotent davranışlar.
- JWT tabanlı rol ve kaynak sahipliği kontrolleri.
- CloudFormation lint/validate, uygulama testleri, smoke testleri ve cleanup envanteri.
- Doğrulanmış `76` otomatik test ile iş kuralları ve teknik davranışların regresyon kontrolü.
- Dependency/base-image güncellemesi ve yeniden güvenlik taraması.

## Eğitim Gap'lerine Hitap Ediyor mu?

Evet. Bu proje, yalnızca CRUD ekranı olmaktan çıkarak Java backend, veritabanı, AWS deployment, güvenlik, resilience ve observability konularını aynı çalışan akışta buluşturan güçlü bir **focused capstone** olmuştur. Ancak bir konunun müfredatta bulunması ile production seviyesinde eksiksiz uygulanmış olması aynı şey değildir.

| Gap alanı | Projedeki karşılığı | Değerlendirme |
|---|---|---|
| Core Java ve Java 21 | Katmanlı uygulama kodu, domain modeli, exception ve testler | Güçlü; virtual threads ve JVM tuning ayrıca derinleştirilebilir |
| Spring Boot | Configuration, validation, Actuator, security, profiles | Güçlü |
| REST API tasarımı | DTO, hata modeli, pagination, OpenAPI/Swagger | Güçlü |
| JPA ve PostgreSQL | Mapping, migration, transaction ve sorgular | Güçlü |
| Concurrency | Claim akışı, locking ve idempotency yaklaşımı | Güçlü |
| Microservice prensipleri | Modül sınırları ve dış availability HTTP boundary | Uygun temel; birden fazla bağımsız servis deploy edilmedi |
| Resilience | Timeout, retry ve circuit breaker | Güçlü temel |
| AWS | ECR, ECS Fargate, ALB, RDS, Secrets Manager, CloudWatch | Uçtan uca hands-on uygulandı |
| DevOps / IaC | Docker, CloudFormation, validate, deploy ve cleanup | Güçlü |
| Observability | Health, merkezi log, correlation ID, dashboard/alarm | Güçlü temel; distributed tracing ve alarm bildirimi sonraki adım |
| Security | Private RDS, SG zinciri, secrets, JWT rol/sahiplik, image scan | Güçlü temel; HTTPS ve gerçek IdP entegrasyonu eksik |
| System design | Katman sorumlulukları, trade-off ve failure-mode dokümantasyonu | Güçlü |
| Scalability | ALB + ECS service ölçekleme zemini | Kısmi; autoscaling ve load test henüz uygulanmadı |
| High availability / recovery | Yönetilen servisler ve health replacement zemini | Kısmi; demo tek task ve single-AZ RDS kullandı, restore testi yok |
| Scheduled workloads | Müfredatta yer alıyor | EventBridge/Scheduler uygulaması henüz yok |
| Mortgage batch processing | Ayrı eğitim dokümanı olarak kaydedildi | Spring Batch/job restartability uygulaması henüz yok |
| AI destekli geliştirme | Kanıt, karar ve doğrulama odaklı çalışma biçimi | Uygulandı; çıktılar test ve taramalarla doğrulandı |

### Sonuç

Proje; backend geliştirme, sistem tasarımı, AWS, DevOps, güvenlik, resilience ve troubleshooting gap'lerinin büyük bölümüne doğrudan hitap ediyor. Özellikle kodun gerçek AWS kaynaklarına deploy edilmesi, private veritabanıyla çalışması, gözlemlenmesi, güvenlik taramasından geçirilmesi ve sonunda temizlenmesi önemli bir uçtan uca kanıt.

Projenin bugün için en doğru tanımı **production-aware çalışan demo**dur; tam bir production referansı değildir. Bir sonraki olgunluk adımları şunlardır:

1. HTTPS + ACM sertifikası ve gerçek identity provider entegrasyonu.
2. En az iki ECS task, service autoscaling ve yük testi.
3. Multi-AZ RDS, backup/restore ve failure recovery tatbikatı.
4. Alarm bildirim kanalı ve OpenTelemetry tabanlı distributed tracing.
5. EventBridge ile zamanlanmış iş ve mortgage senaryosu için Spring Batch uygulaması.

Bu eksikler mevcut çalışmayı geçersiz kılmaz; projenin hangi seviyeyi gerçekten kanıtladığını ve bir sonraki öğrenme/development adımını açık biçimde gösterir.

# AWS Basics and Demo Evidence Guide

This guide explains the project's AWS services in beginner-friendly Turkish and
defines which screenshots are safe to keep for the project presentation.

## Önce Büyük Resim

```text
Geliştirici
   | Docker image push
   v
ECR (image deposu)
   | image pull
   v
ECS Service -> Fargate Task (Spring Boot container)
   ^                       |
   | HTTP                  | SQL
ALB                        v
   ^                    RDS PostgreSQL
   |
Sunum yapan kişinin IP adresi

Secrets Manager -> ECS task başlangıcında DB kullanıcı adı/parolası
ECS stdout/stderr -> CloudWatch Logs
CloudFormation -> yukarıdaki kaynakların tamamını oluşturur ve siler
IAM Identity Center + SSO + MFA -> insanın AWS hesabına güvenli girişi
```

## Temel Kavramlar

### Region nedir?

Region, AWS kaynaklarının bulunduğu coğrafi bölgedir. Bu proje yalnızca
`us-west-2` (**US West / Oregon**) kullanır. Tek Region seçmek kaynakları bulmayı,
maliyeti takip etmeyi ve demo sonunda her şeyi silmeyi kolaylaştırır.

### IAM Identity Center, SSO ve MFA nedir?

- **IAM Identity Center**, AWS kullanıcılarını ve hesap yetkilerini merkezi olarak
  yönetir. Bu projede günlük kullanım için root hesabının yerine kullanılır.
- **SSO (Single Sign-On)**, bir kez giriş yapıp atanmış AWS hesabına ve role geçici
  oturumla erişmektir. `home-service` CLI profili kalıcı access key saklamaz;
  tarayıcıdan onaylanan, süresi dolan bir SSO oturumu kullanır.
- **Permission set**, kullanıcının hesap içinde hangi yetkilere sahip olacağını
  tanımlayan hazır yetki paketidir. Geçici bootstrap kullanıcısında
  `AdministratorAccess` vardır; uygulamanın ECS rolüne bu geniş yetki verilmez.
- **MFA**, parola dışında ikinci doğrulamadır. Authenticator uygulamasındaki kısa
  süreli kod, parola ele geçirilse bile hesabı korumaya yardımcı olur.

### Docker image, ECR, ECS ve Fargate nedir?

- **Docker image**, Java uygulaması ve onu çalıştırmak için gereken Java runtime'ın
  sürümlenmiş paketidir. Çalışan program değil, programın kapalı kutu kalıbıdır.
- **ECR (Elastic Container Registry)**, bu image'ların AWS içindeki özel deposudur.
  Git kaynak kodunu, ECR ise çalıştırılacak container paketini saklar.
- **ECS (Elastic Container Service)**, hangi image'ın kaç kopya çalışacağını takip
  eden container yöneticisidir.
- **Fargate**, ECS container'ı için sunucu sağlar; EC2 makinesi kurup yönetmek
  gerekmez. Çalışan Fargate task süreye bağlı ücret oluşturabilir.
- **Task definition**, image, CPU, RAM, port, environment, secret, health check ve
  log ayarlarını anlatan çalıştırma tarifidir.
- **Task**, bu tariften gerçekten başlatılmış çalışan container örneğidir.
- **Service**, istenen task sayısını korur; task bozulursa yenisini başlatır.

### ECR taraması ne anlatır?

`ScanOnPush`, image gönderilince içindeki bilinen paket açıklarını tarar. “Scan
complete” yalnızca taramanın bittiğini söyler; sıfır bulgu anlamına gelmez. Bulgu
varsa CVE, etkilenen paket, kurulu sürüm ve varsa düzeltilmiş sürüm incelenir.
Uygulama kodunda hata bulunmasıyla image'ın işletim sistemi paketinde açık
bulunması aynı şey değildir, fakat ikisi de yayın kararından önce değerlendirilir.

### ALB, VPC, subnet ve security group nedir?

- **VPC**, projenin AWS içindeki özel ağıdır.
- **Subnet**, VPC'nin daha küçük ağ parçalarıdır. Bu demoda ALB ve ECS public
  subnet'lerde, RDS ise internet rotası olmayan database subnet'lerindedir.
- **Security group**, sanal firewall'dur. Demo trafiği yalnızca şu zincirde akar:
  sunum IP'si -> ALB port 80 -> ECS port 8080 -> RDS port 5432.
- **ALB (Application Load Balancer)**, tarayıcının ulaştığı geçici giriş kapısıdır.
  Sağlıklı ECS task'ına HTTP isteği iletir. Bu demo HTTPS/domain kurmadığı için
  uzun süreli production yayını değildir.

### RDS, Secrets Manager ve CloudWatch nedir?

- **RDS PostgreSQL**, yönetilen ilişkisel veritabanıdır. `PubliclyAccessible=false`
  olduğu için internetten doğrudan bağlanılamaz.
- **Secrets Manager**, database kullanıcı adı ve parolasını Git'e yazmadan saklar.
  ECS task başlarken değerleri alır. Secret value asla ekran görüntüsüne alınmaz.
- **CloudWatch Logs**, uygulamanın stdout/stderr loglarını toplar. Bu demoda saklama
  süresi yalnızca bir gündür.
- **CloudWatch alarm/dashboard**, CPU gibi metrikleri izler ve temel operasyon
  görünümü sağlar.

### CloudFormation ve YAML ne yapar?

CloudFormation, AWS altyapısını kod olarak tanımlar. YAML dosyası “hangi kaynak,
hangi ayarla, hangi kaynağa bağlı?” sorularını yanıtlar. Stack oluşturulunca AWS
bu kaynakları sırayla kurar; stack silinince template'te tutma talimatı olmayan
kaynakları kaldırır. Template validation kaynak oluşturmaz; deployment oluşturur
ve ücret riski başlatır.

## Güvenli Ekran Görüntüsü Planı

Sunum için aşağıdaki kanıtlar yeterlidir. Her görüntüde tarayıcı adres çubuğunu ve
sağ üst kullanıcı menüsünü kadraj dışında bırakın.

1. **Swagger UI:** endpoint listesi ve proje başlığı.
2. **API business flow:** create, read, patch, submit, search ve claim işlemlerinin
   HTTP durumları. Yalnızca sentetik müşteri verisi kullanın.
3. **Health:** `/actuator/health` yanıtında `UP`.
4. **ECS cluster overview:** `1 active service`, `1 running task`, `0 pending`.
5. **ECS service / target health:** service stable ve target `Healthy`.
6. **RDS summary:** status `Available`, `Publicly accessible: No`, encryption on.
7. **CloudWatch log event:** uygulamanın başladığını veya güvenli
   `http_request_completed` kaydını gösteren birkaç satır.
8. **ECR image and scan summary:** immutable demo tag, image size ve scan result.
   Bulgular varsa saklamayın; “tespit edildi ve değerlendirildi” diye açıklayın.
9. **CloudFormation stacks:** registry ve application stack durumları
   `CREATE_COMPLETE` veya `UPDATE_COMPLETE`.

### Paylaşmadan önce kapatılacak alanlar

- 12 haneli AWS account ID
- ARN içindeki account ID ve role/session ayrıntıları
- kişisel e-posta ve IAM Identity Center kullanıcı adı
- AWS access portal URL'si ve Identity Center instance/store ID'leri
- ECR repository URI'sinin account ID içeren başı
- RDS endpoint, database username ve tüm secret alanları
- public IP, private task IP ve uzun resource ID'leri
- gerçek müşteri adı, adresi, telefon numarası veya açıklaması

### Hiç çekilmeyecek ekranlar

- Secrets Manager **Retrieve secret value** sonucu
- access key, secret access key, session token veya CLI cache içeriği
- database parolası ya da ECS secret'ın çözülmüş değeri
- MFA QR kodu, seed'i veya authenticator tek kullanımlık kodu
- billing sayfasındaki kişisel/ödeme bilgileri

Gönderilen mevcut ECR, ECS ve CloudWatch görüntülerinde account ID/ARN/URI
göründüğü için bunların dışarıya paylaşılacak kopyaları kırpılmalı veya opak bir
kutuyla kapatılmalıdır. Blur yerine tam opak kapatma tercih edilir; zayıf blur bazı
durumlarda okunabilir kalabilir.

## Demo Sonu Temizliği

1. Önce application stack silinir; ECS, ALB, RDS, secret, log group ve network bu
   stack'e bağlıdır.
2. Application stack tamamen `DELETE_COMPLETE` olduktan sonra registry stack
   silinir. `EmptyOnDelete: true`, kalan image'ları da repository ile kaldırır.
3. ECR, ECS, RDS, EC2 Load Balancers, Secrets Manager, CloudWatch log groups ve
   CloudFormation ekranlarında demo kaynaklarının kalmadığı doğrulanır.
4. Çarşamba sunumundan önce aynı iki stack yeniden kurulur, yalnızca o anki sunum
   IP'sine `/32` erişim verilir ve sunum biter bitmez aynı temizleme yapılır.


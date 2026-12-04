
# Лабораторная работа № 6
## Создание цепочки сертификатов и настройка HTTPS

### Информация о студенте

- Университет: МТУСИ
- Группа: BAS2402
- Номер студенческого билета: 1BAS24013

## 1. Цель работы

Создание собственной цепочки сертификатов на основе предоставленного центра сертификации, настройка защищённого соединения HTTPS в приложении Spring Boot и проверка работы протокола TLS 1.3.

## 2. Используемые технологии

- Java 27
- Spring Boot 4.2.0
- Spring Security
- Maven
- H2 Database
- JWT
- Keytool
- OpenSSL
- TLS 1.3
- Git

## 3. Цепочка сертификатов

В ходе выполнения работы сформирована цепочка из четырёх сертификатов:

```text
RBPO Root CA
    |
    v
RBPO Issuing CA
    |
    v
Student Issuing CA 1BAS24013
    |
    v
localhost-1BAS24013
```

| Сертификат | Размер ключа RSA | Алгоритм подписи | PathLen |
|---|---|---|---|
| RBPO Root CA | 4096 бит | SHA384withRSA | 2 |
| RBPO Issuing CA | 4096 бит | SHA384withRSA | 1 |
| Student Issuing CA | 3072 бит | SHA384withRSA | 0 |
| Серверный сертификат | 2048 бит | SHA256withRSA | — |

## 4. Проверка сертификатов преподавателя

Отпечаток SHA-256 корневого сертификата:

```text
9A:D6:EC:24:B4:E6:18:A8:2C:4B:F7:E1:9C:8A:F3:F4:E0:22:68:03:A3:97:74:5C:98:79:F7:DC:06:11:36:DF
```

Отпечаток SHA-256 промежуточного сертификата:

```text
CB:5A:38:65:37:04:ED:D8:FA:96:4E:89:7E:FE:53:C4:9C:BD:1B:5C:C4:E2:88:F3:73:0F:92:FB:FC:76:E6:7F
```

Оба отпечатка совпали со значениями, предоставленными преподавателем.

## 5. Создание промежуточного CA

Для создания собственного центра сертификации использовалась утилита keytool.

```bash
keytool -genkeypair \
-alias student-ca \
-keyalg RSA \
-keysize 3072 \
-sigalg SHA384withRSA \
-validity 40 \
-dname "CN=Student Issuing CA 1BAS24013, OU=BAS2402, O=MTUCI, C=RU" \
-ext "BC:critical=ca:true,pathlen:0" \
-ext "KU:critical=keyCertSign,cRLSign" \
-keystore certificates/student-ca.p12 \
-storetype PKCS12
```

После генерации ключей был создан запрос CSR, подписанный промежуточным центром сертификации преподавателя.

Для собственного CA установлены ограничения:

- CA: true;
- PathLen: 0;
- KeyUsage: keyCertSign, cRLSign;
- срок действия: 40 дней.

## 6. Создание серверного сертификата

Серверный сертификат подписан собственным промежуточным CA.

Параметры итогового сертификата:

- CN: localhost-1BAS24013;
- RSA: 2048 бит;
- алгоритм подписи: SHA256withRSA;
- срок действия: 30 дней;
- BasicConstraints: CA=false;
- KeyUsage: digitalSignature, keyEncipherment;
- ExtendedKeyUsage: serverAuth;
- SAN DNS: localhost;
- SAN IP: 127.0.0.1.

Команда подписания запроса:

```bash
keytool -gencert \
-alias student-ca \
-keystore certificates/student-ca.p12 \
-storetype PKCS12 \
-infile certificates/server.csr \
-outfile certificates/server.crt \
-rfc \
-validity 30 \
-sigalg SHA256withRSA \
-ext "BC:critical=ca:false" \
-ext "KU:critical=digitalSignature,keyEncipherment" \
-ext "EKU=serverAuth" \
-ext "SAN=dns:localhost,ip:127.0.0.1"
```

В серверном хранилище сформирована полная цепочка сертификатов:

```text
Entry type: PrivateKeyEntry
Certificate chain length: 4
```

## 7. Настройка HTTPS

В файл `src/main/resources/application.properties` добавлена конфигурация:

```properties
server.port=8443
server.ssl.enabled=true
server.ssl.key-store=file:./certificates/server.p12
server.ssl.key-store-type=PKCS12
server.ssl.key-store-password=${SSL_KEYSTORE_PASSWORD}
server.ssl.key-alias=server
server.ssl.enabled-protocols=TLSv1.3
```

Приложение доступно по адресу:

https://localhost:8443

## 8. Проверка цепочки сертификатов

Для криптографической проверки использовалась команда:

```bash
openssl verify \
-CAfile certificates/course-root-ca.crt \
-untrusted certificates/student-ca.crt \
-purpose sslserver \
-verify_hostname localhost \
certificates/server.crt
```

Результат:

```text
certificates/server.crt: OK
```

## 9. Настройка доверия в macOS

Корневой сертификат RBPO Root CA импортирован в приложение Keychain Access (Связка ключей).

Для сертификата установлено доверие при SSL-подключениях.

После настройки доверия предупреждение браузера о недоверенном сертификате исчезло.

После завершения демонстрации лабораторной работы рекомендуется удалить доверие к учебному корневому CA.

## 10. Запуск приложения

Для запуска необходим локально созданный файл `certificates/server.p12` с полной цепочкой сертификатов.

Установить переменные окружения в терминале macOS (zsh):

```bash
read -s "SSL_KEYSTORE_PASSWORD?Введите пароль от server.p12: "
export SSL_KEYSTORE_PASSWORD

export JWT_SECRET="$(openssl rand -hex 16)"
```

Запустить приложение:

```bash
sh mvnw spring-boot:run
```

При успешном запуске:

```text
Tomcat started on port 8443 (https)
Started JwtSessionManagementApplication
```

## 11. Тестирование HTTPS

Команда проверки:

```bash
curl -v \
--cacert certificates/course-root-ca.crt \
https://localhost:8443/
```

Полученный результат:

```text
SSL connection using TLSv1.3
AEAD-CHACHA20-POLY1305-SHA256
CN=localhost-1BAS24013
SSL certificate verify ok.
```

Для корневого адреса приложение возвращает HTTP 403, поскольку доступ к ресурсу ограничен настройками Spring Security. Это не является ошибкой TLS.

## 12. Проверка REST API

### Регистрация пользователя

```bash
curl -i \
--cacert certificates/course-root-ca.crt \
-X POST https://localhost:8443/auth/register \
-H "Content-Type: application/json" \
-d '{
  "username": "tls_test_user",
  "password": "TlsTest2026",
  "deviceId": "macbook-tls-test"
}'
```

Результат: HTTP 201 Created.

### Авторизация пользователя

```bash
curl -i \
--cacert certificates/course-root-ca.crt \
-X POST https://localhost:8443/auth/login \
-H "Content-Type: application/json" \
-d '{
  "username": "tls_test_user",
  "password": "TlsTest2026",
  "deviceId": "macbook-tls-test"
}'
```

Результат: HTTP 200 OK.

В ходе тестирования до финального перевыпуска сертификата были успешно получены Access Token и Refresh Token. После перевыпуска дополнительно проверена корректность HTTPS-соединения.

## 13. Безопасность

Для защиты конфиденциальных данных:

- пароль серверного хранилища передаётся через переменную окружения;
- JWT-секрет передаётся через переменную окружения;
- закрытые ключи исключены из Git;
- хранилища PKCS12 не публикуются;
- локальная база данных исключена из репозитория.

Для запуска после клонирования репозитория необходимо отдельно подготовить локальные сертификаты и серверное хранилище.

Проект предназначен для учебного использования.

## 14. Результаты работы

| Проверка | Результат |
|---|---|
| Проверка отпечатков сертификатов | Успешно |
| Создание промежуточного CA | Успешно |
| Создание серверного сертификата | Успешно |
| Формирование цепочки из 4 сертификатов | Успешно |
| Проверка цепочки через OpenSSL | OK |
| Запуск HTTPS-сервера | Успешно |
| Использование TLS 1.3 | Подтверждено |
| Проверка сертификата клиента curl | Успешно |
| Регистрация пользователя | HTTP 201 |
| Авторизация пользователя | HTTP 200 |
| Финальная проверка обновлённого сертификата | Успешно |

## 15. Вывод

В ходе лабораторной работы создан собственный промежуточный центр сертификации, выпущен серверный сертификат и сформирована полная цепочка доверия из четырёх сертификатов.

В существующем приложении Spring Boot настроено защищённое соединение с использованием HTTPS и протокола TLS 1.3.

Корректность цепочки подтверждена средствами keytool и OpenSSL. Работоспособность HTTPS и REST API подтверждена практическим тестированием.

Цель лабораторной работы достигнута.

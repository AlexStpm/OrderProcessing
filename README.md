# Order Processing

Учебный проект обработки заказов интернет-магазина на Spring Boot, Apache Kafka и PostgreSQL. Приложение состоит из четырёх Maven-модулей и микросервисов: `orders`, `payment`, `shipping`, `notifications`.

## Как проходит заказ

1. **Orders** принимает заказ по HTTP, сохраняет его со статусом `NEW` и публикует событие в `new_orders`.
2. **Payment** читает `new_orders`, сохраняет успешный платёж и публикует событие в `payed_orders`.
3. **Shipping** читает `payed_orders`, сохраняет отгрузку и публикует событие в `sent_orders`.
4. **Notifications** читает `sent_orders` и сохраняет запись об уведомлении.

Оплата и отгрузка в этом проекте симулируются. Уведомление записывается в БД и лог.

## Требования

- Docker Desktop с Docker Compose
- JDK 25 и Maven для запуска приложений вне Docker

## Настройка

В корне есть файл `.env.example`:

```dotenv
POSTGRES_USER=postgres
POSTGRES_PASSWORD=local_postgres_password
POSTGRES_PORT=15432

ORDERS_DB_PASSWORD=local_orders_password
PAYMENT_DB_PASSWORD=local_payment_password
SHIPPING_DB_PASSWORD=local_shipping_password
NOTIFICATIONS_DB_PASSWORD=local_notifications_password

KAFKA_PARTITIONS=3
KAFKA_CONSUMER_CONCURRENCY=3
```

## Запуск

Только инфраструктура — Kafka и PostgreSQL:

```powershell
docker compose up -d
docker compose ps
```

Инфраструктура и все приложения:

```powershell
docker compose --profile apps up --build -d
docker compose --profile apps ps
```

Orders доступен по адресу `http://localhost:8080`. Kafka доступна на `localhost:9092`, PostgreSQL — на `localhost:15432`.

Логи приложений:

```powershell
docker compose --profile apps logs -f orders payment shipping notifications
```

Остановить контейнеры, сохранив данные:

```powershell
docker compose down
```

Команда `docker compose down -v` также удалит тома Kafka и PostgreSQL с данными.

## Проверка заказа

Создать заказ из PowerShell:

```powershell
$body = @{
    userId = 987654321
    itemId = 123456789
    currency = "USD"
    totalAmount = 12.34
} | ConvertTo-Json

$response = Invoke-WebRequest `
    -UseBasicParsing `
    -Method Post `
    -Uri "http://localhost:8080/api/orders" `
    -ContentType "application/json" `
    -Body $body

$response.StatusCode
$response.Content | ConvertFrom-Json | Format-List
```

Ожидается HTTP `201` и ответ со статусом `NEW`. Обработка Kafka асинхронная: через некоторое время статус заказа должен стать `SHIPPED`.

Последние записи в базах сервисов:

```powershell
docker compose exec postgres psql -U orders_user -d orders -c "SELECT id, user_id, item_id, status FROM orders ORDER BY id DESC LIMIT 10;"
docker compose exec postgres psql -U payment_user -d payments -c "SELECT id, order_id, user_id, status FROM payments ORDER BY id DESC LIMIT 10;"
docker compose exec postgres psql -U shipping_user -d shippings -c "SELECT id, order_id, user_id, status FROM shipments ORDER BY id DESC LIMIT 10;"
docker compose exec postgres psql -U notifications_user -d notifications -c "SELECT id, order_id, user_id FROM notifications ORDER BY id DESC LIMIT 10;"
```

Для успешно обработанного заказа ожидаются статусы `SHIPPED` в Orders и Shipping, `COMPLETED` в Payment, а также запись в Notifications.

Список топиков и число партиций:

```powershell
docker compose exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:29092 --list
docker compose exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:29092 --describe --topic new_orders
```

## Партиции и обработка ошибок

Количество партиций задаётся `KAFKA_PARTITIONS`, параллелизм потребителей — `KAFKA_CONSUMER_CONCURRENCY`. Kafka использует `orderId` как ключ: события одного заказа попадают в одну партицию, а события разных заказов распределяются между партициями стандартным партиционером Kafka. Это даёт параллельную обработку разных заказов.

При ошибке Spring Kafka повторяет обработку с экспоненциальной задержкой. После исчерпания попыток сообщение отправляется в соответствующий `*-dlt` топик.

Изменение `KAFKA_PARTITIONS` не меняет число партиций уже созданных топиков: Compose создаёт топики только при их отсутствии.


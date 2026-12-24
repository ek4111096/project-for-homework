#!/usr/bin/env bash
set -Eeuo pipefail

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
COMPOSE_FILE="$PROJECT_DIR/infra/docker_compose/docker-compose.yml"
TEST_IMAGE="nbank-tests"
TIMESTAMP="$(date '+%Y%m%d_%H%M%S')"
TEST_OUTPUT_DIR="$PROJECT_DIR/test-output/docker-compose-$TIMESTAMP"

COMPOSE=(docker compose -f "$COMPOSE_FILE" -f "$PROJECT_DIR/infra/docker_compose/compose.tests.yml")

cleanup() {
    local exit_code=$?
    echo
    echo ">>> Останавливаем тестовое окружение Docker Compose..."
    if "${COMPOSE[@]}" down; then
        echo ">>> Окружение остановлено."
    else
        echo "ПРЕДУПРЕЖДЕНИЕ: не удалось корректно остановить все сервисы Compose."
        if [[ $exit_code -eq 0 ]]; then exit_code=1; fi
    fi
    if [[ $exit_code -eq 0 ]]; then
        echo ">>> Все тесты завершились успешно."
    else
        echo ">>> Прогон завершился с ошибкой (код: $exit_code)."
        echo ">>> Логи тестов: $TEST_OUTPUT_DIR/logs/run.log"
    fi
    exit "$exit_code"
}

trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

echo ">>> Проверяем доступность Docker..."
docker info >/dev/null

echo ">>> Создаём каталоги для результатов тестирования..."
mkdir -p "$TEST_OUTPUT_DIR/logs" \
         "$TEST_OUTPUT_DIR/results" \
         "$TEST_OUTPUT_DIR/report" \
         "$TEST_OUTPUT_DIR/allure-results"

echo ">>> Собираем Docker-образ с API и UI автотестами..."
docker build -t "$TEST_IMAGE" "$PROJECT_DIR"

echo ">>> Загружаем образ браузера Chrome для Selenoid..."
docker pull selenoid/vnc:chrome_128.0

echo ">>> Поднимаем тестовое окружение..."
"${COMPOSE[@]}" up -d --build --force-recreate
echo ">>> Проверяем запущенный образ Selenoid..."
"${COMPOSE[@]}" images selenoid
"${COMPOSE[@]}" ps selenoid
"${COMPOSE[@]}" logs selenoid
echo ">>> Docker API на хосте:"
docker version

echo ">>> Переменные Docker внутри Selenoid:"
"${COMPOSE[@]}" exec -T selenoid sh -c 'env | grep -E "DOCKER|API" || true'

wait_for_url() {
    local url="$1"
    local description="$2"
    local attempts="${3:-60}"

    echo ">>> Ожидаем готовности: $description ($url)"
    for ((i = 1; i <= attempts; i++)); do
        if curl --silent --show-error --fail "$url" >/dev/null 2>&1; then
            echo ">>> $description готов."
            return 0
        fi
        sleep 2
    done

    echo "ОШИБКА: $description не стал доступен за $((attempts * 2)) секунд."
    "${COMPOSE[@]}" ps
    return 1
}

wait_for_url "http://localhost:4111/actuator/health" "Backend"
# Стандартная учётная запись из миграции Flyway V3 тестового образа.
echo ">>> Проверяем вход администратора..."
login_status=$(curl -sS --max-time 15 -o /dev/null -w '%{http_code}' \
    -H 'Content-Type: application/json' \
    --data '{"username":"admin","password":"admin"}' \
    http://localhost:4111/api/v1/auth/login)
if [[ "$login_status" != 200 ]]; then
    echo "ОШИБКА: вход администратора вернул HTTP $login_status. Проверьте миграции Flyway в логах nbank." >&2
    "${COMPOSE[@]}" logs nbank | grep -i flyway || true
    exit 1
fi
echo ">>> Вход администратора успешен (HTTP 200)."
wait_for_url "http://localhost:3000" "Frontend через Nginx"
wait_for_url "http://localhost:4444/status" "Selenoid"

echo ">>> Запускаем все API и UI тесты в отдельном контейнере..."
set +e
docker run --rm \
    --network nbank-network \
    -p 8081:8081 \
    -v "$TEST_OUTPUT_DIR/logs:/app/logs" \
    -v "$TEST_OUTPUT_DIR/results:/app/target/surefire-reports" \
    -v "$TEST_OUTPUT_DIR/report:/app/target/site" \
    -v "$TEST_OUTPUT_DIR/allure-results:/app/target/allure-results" \
    -e APIBASEURL="http://nbank:4111" \
    -e UIBASEURL="http://nginx:80" \
    -e UIREMOTE="http://selenoid:4444/wd/hub" \
    -e SELENOID_URL="http://selenoid:4444" \
    -e SELENOID_UI_URL="http://selenoid-ui:8080" \
    -e DB_URL="jdbc:postgresql://postgres:5432/nbank" \
    "$TEST_IMAGE" \
    mvn test 2>&1 | tee "$TEST_OUTPUT_DIR/logs/run.log"
TEST_EXIT_CODE=${PIPESTATUS[0]}
set -e
echo ">>> Логи Selenoid после выполнения тестов:"
"${COMPOSE[@]}" logs selenoid

echo ">>> Результаты сохранены в: $TEST_OUTPUT_DIR"
echo ">>> Surefire reports: $TEST_OUTPUT_DIR/results"
echo ">>> Allure results: $TEST_OUTPUT_DIR/allure-results"

exit "$TEST_EXIT_CODE"

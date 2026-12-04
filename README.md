# MAKAK MANOR 6.0 — Grand Definitive Edition

1500 уровней, 20 комнат и территорий, 410 заданий, 250 сюжетных эпизодов, локальные профили MAKAK ID. Офлайн-PWA без рекламы; облачная синхронизация не активна.

[Играть на GitHub Pages](https://makakaplay.github.io/Makak-Manor/) · [APK в релизах](https://github.com/makakaplay/Makak-Manor/releases)

Готовый пакет 6.0 хранится в `release60-parts/`. Для восстановления: `cat release60-parts/part-*.bin > MAKAK_MANOR_6.0_GITHUB.zip`. GitHub Actions проверяет SHA-256, распаковывает PWA и публикует APK. Старые исходники 4.0 сохранены отдельно в прежних путях.

## Исходники 6.0

Полный оригинальный архив исходников, ресурсов, Android-проекта и тестов хранится в [`source60-parts/`](source60-parts/). Из корня репозитория выполните:

```sh
cat source60-parts/part-*.bin > MAKAK_MANOR_v6.0_NEON_SOURCE.zip
echo '97d69b0fa25e9f085054091f3b1baa764f3290372afb04bc6b1ccb2693e207cb  MAKAK_MANOR_v6.0_NEON_SOURCE.zip' | sha256sum -c -
unzip -q MAKAK_MANOR_v6.0_NEON_SOURCE.zip -d manor-source-6.0
```

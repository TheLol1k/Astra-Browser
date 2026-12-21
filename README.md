<div align="center">

<img src="outputs/Astra/astra.svg" alt="Логотип Astra" width="80" height="80" />

# Astra Browser

**Две экспериментальные версии браузера для Windows и Linux x86‑64**<br />
Собственное оформление, гибкие вкладки, контроль ОЗУ и независимые профили

<p>
  <img src="https://img.shields.io/badge/Windows_x64-161626?style=for-the-badge&logo=windows&logoColor=bda4ff" alt="Windows x64" />
  <img src="https://img.shields.io/badge/Linux_x86--64-161626?style=for-the-badge&logo=linux&logoColor=bda4ff" alt="Linux x86-64" />
  <img src="https://img.shields.io/badge/Android-161626?style=for-the-badge&logo=android&logoColor=bda4ff" alt="Android" />
  <img src="https://img.shields.io/badge/Gecko_%26_Chromium-161626?style=for-the-badge&logo=firefox&logoColor=bda4ff" alt="Gecko и Chromium" />
  <a href="work/setup/MPL.txt"><img src="https://img.shields.io/badge/License-MPL_2.0-bda4ff?style=for-the-badge&labelColor=161626" alt="MPL 2.0" /></a>
</p>

<p>
  <a href="#сравнение-версий">Версии</a> •
  <a href="#скриншоты">Скриншоты</a> •
  <a href="#установщик-windows">Установщик</a> •
  <a href="#запуск-astra-lite-из-исходников">Запуск из исходников</a> •
  <a href="#устройство-проекта">Устройство проекта</a> •
  <a href="#статус-и-лицензии">Лицензии</a>
</p>

</div>

---

## Сравнение версий

У каждой версии собственный профиль, независимые настройки и отдельная оптимизация памяти — их можно использовать по отдельности или установить сразу обе.

| | [Astra Browser](outputs/Astra) | [Astra Lite](outputs/Astra-Lite) |
| --- | --- | --- |
| **Движок** | Firefox / Gecko | Qt WebEngine / Chromium |
| **Назначение** | Полноценный повседневный браузер | Максимально лёгкая версия с низким расходом ОЗУ |
| **Память** | Индикатор ОЗУ и управление выгрузкой вкладок | Индикатор ОЗУ дерева процессов и автовыгрузка фоновых вкладок |
| **Расширения** | Поддержка Firefox Add-ons | Частичная поддержка Manifest V3 |
| **Особенности** | Разделение вкладок (Split View), режим **YLite** | Оболочка на PySide6, защита вкладок с несохранёнными формами |
| **Оформление** | 8 акцентных цветов, темы обоев, 4 позиции вкладок, часы и быстрый доступ | 8 акцентных цветов, темы обоев, 4 позиции вкладок, часы и быстрый доступ |

---

## Скриншоты

### Astra Browser

<p align="center">
  <img src="docs/Astra-Browser.png" alt="Стартовая страница Astra Browser" width="100%" />
  <br />
  <sub><em>Astra Browser — стартовая страница с темой «Орбита», панель вкладок, кнопка YLite и индикатор ОЗУ</em></sub>
</p>

### Astra Lite

<p align="center">
  <img src="docs/Astra-Lite-Luna.png" alt="Стартовая страница Astra Lite" width="100%" />
  <br />
  <sub><em>Astra Lite — облегчённая версия с темой «Луна», минимальным потреблением ОЗУ и панелью быстрого доступа</em></sub>
</p>

### Astra Android

<p align="center">
  <img src="docs/Astra-Android.jpg" alt="Astra Android" width="320" />
  <br />
  <sub><em>Astra Android</em></sub>
</p>

---

## Установщик Windows

**Astra Setup Duo** позволяет установить **Astra Browser**, **Astra Lite** или обе версии сразу, а также заранее выбрать акцентный цвет интерфейса.

<p align="center">
  <img src="docs/Astra-Setup-Duo.png" alt="Установщик Astra Setup Duo" width="88%" />
  <br />
  <sub><em>Astra Setup Duo — выбор версии браузера и акцентного цвета при установке на Windows x64</em></sub>
</p>

Для предпросмотра окна установщика выполните из папки [work/setup/duo](work/setup/duo) в PowerShell 7 под Windows:

```powershell
./build.ps1 -Preview
```

---

## Запуск Astra Lite из исходников

Понадобятся **Python 3.12**, графическое окружение и виртуальное окружение Python. Из корня репозитория в активированном окружении выполните:

```sh
python -m pip install -r outputs/Astra-Lite/requirements.txt
python outputs/Astra-Lite/lite.py ./example/Profile
```

> [!TIP]
> Для быстрой проверки запуска добавьте флаг `--smoke` и используйте отдельный пустой профиль.

> [!NOTE]
> После выгрузки фоновой вкладки она перезагружается при повторном открытии. Для важных страниц включите **«Не выгружать эту вкладку»** в меню индикатора ОЗУ.

---

## Устройство проекта

| Папка | Описание |
| --- | --- |
| [outputs/Astra](outputs/Astra) | Лаунчер на Rust, конфигурация Firefox (`astra.cfg`, `user.js`, `userChrome.css`), модули браузера и стартовая страница. Для запуска нужен совместимый дистрибутив Firefox с интегрированными модулями Astra. |
| [outputs/Astra-Lite](outputs/Astra-Lite) | Лаунчер на Rust, оболочка на PySide6 (`lite.py`), модуль замера ОЗУ (`memory.py`) и стартовая страница. |
| [work/linux](work/linux) | Сценарии упаковки AppImage для Linux x86‑64 (требуются Linux-сборка Firefox, Python standalone, колёса PySide6, загрузчик AppImage и `sqfstar`). |
| [work/setup/duo](work/setup/duo) | Установщик **Astra Setup Duo** для Windows x64 на WPF + NSIS. Контрольные суммы рассчитываются автоматически при сборке. |

---

## Статус и лицензии

Репозиторий содержит исходный код и сценарии упаковки. Готовые сборки, пользовательские профили и сторонние движки в Git не включены. Автообновления браузеров не настроены.

**Astra** — независимый проект. Для компонентов Mozilla и изменений к ним действуют условия [MPL 2.0](work/setup/MPL.txt). У Python, Qt, Chromium и остальных зависимостей собственные лицензии.

---

<div align="center">

### Сделано с помощью

<p>
  <img src="https://img.shields.io/badge/Gemini_4_Neon-161626?style=for-the-badge&logo=googlegemini&logoColor=bda4ff" alt="Gemini 4 Neon" />
  <img src="https://img.shields.io/badge/GPT--6.3_Astra-161626?style=for-the-badge&logo=openai&logoColor=bda4ff" alt="GPT-6.3 Astra" />
</p>

</div>

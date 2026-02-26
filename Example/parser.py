"""Парсинг главной страницы seasonvar.ru."""

import html as html_module
import os
import re
from http.cookiejar import MozillaCookieJar
from urllib.parse import urljoin

import requests
from bs4 import BeautifulSoup

from models import NewsBlock, SeriesItem

BASE_URL = "https://seasonvar.ru/"
PLAYER_URL_TEMPLATE = "https://angrycdn.net/player/{id}/"
# Основной постер; при 404 можно попробовать oblojka/small/{id}.jpg
POSTER_URL_TEMPLATE = "https://cdn.bigsv.ru/oblojka/{id}.jpg"
POSTER_SMALL_URL_TEMPLATE = "https://cdn.bigsv.ru/oblojka/small/{id}.jpg"

USER_AGENT = (
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
    "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
)
SEASON_PATTERN = re.compile(r"\((\d+)\s*сезон\)", re.IGNORECASE)


def _get_cookie_file_path() -> str:
    """Путь к файлу с сохранёнными куками (в каталоге приложения в APPDATA/домашней папке)."""
    base = os.environ.get("APPDATA") or os.environ.get("XDG_CONFIG_HOME") or os.path.expanduser("~")
    return os.path.join(base, "SeasonvarDT", "cookies.txt")


# Сессия с куками (после логина запросы идут с авторизацией)
_session = requests.Session()
_session.headers.update({"User-Agent": USER_AGENT})
_cookie_jar = MozillaCookieJar(_get_cookie_file_path())
_session.cookies = _cookie_jar


def load_cookies() -> None:
    """Загружает куки из файла (если есть). Вызывать при старте приложения."""
    path = _get_cookie_file_path()
    if os.path.exists(path):
        try:
            _cookie_jar.load(path, ignore_discard=True, ignore_expires=True)
        except Exception:
            pass


def save_cookies() -> None:
    """Сохраняет куки сессии в файл. Вызывать после успешного входа."""
    path = _get_cookie_file_path()
    os.makedirs(os.path.dirname(path), exist_ok=True)
    try:
        _cookie_jar.save(path, ignore_discard=True, ignore_expires=True)
    except Exception:
        pass


def is_logged_in_from_html(html: str) -> bool:
    """По HTML главной страницы определяет, выполнен ли вход (нет формы входа)."""
    soup = BeautifulSoup(html, "html.parser")
    login_form = soup.find("form", attrs={"action": re.compile(r"mod=login")})
    return login_form is None


def fetch_page(url: str = BASE_URL, timeout: int = 15) -> str:
    """Загружает HTML страницы. Кодировка UTF-8. Использует общую сессию (с куками после логина)."""
    resp = _session.get(url, timeout=timeout)
    resp.raise_for_status()
    resp.encoding = "utf-8"
    return resp.text


def login(login_str: str, password: str, timeout: int = 15) -> tuple[bool, str]:
    """
    Отправляет форму входа на seasonvar.ru.
    Возвращает (True, None) при успехе, (False, сообщение_об_ошибке) при неудаче.
    """
    if not login_str.strip() or not password:
        return False, "Введите логин и пароль"
    try:
        _session.get(BASE_URL + "?mod=login", timeout=timeout)
        resp = _session.post(
            BASE_URL + "?mod=login",
            data={"login": login_str.strip(), "password": password},
            timeout=timeout,
            allow_redirects=True,
        )
        resp.encoding = "utf-8"
        # Успех: редирект на главную (нет mod=login в URL) или в теле нет формы входа
        soup = BeautifulSoup(resp.text, "html.parser")
        login_form = soup.find("form", attrs={"action": re.compile(r"mod=login")})
        if "mod=login" in resp.url and login_form:
            return False, "Неверный логин или пароль"
        save_cookies()
        return True, ""
    except requests.RequestException as e:
        return False, str(e)


def logout() -> None:
    """Сбрасывает авторизацию: очищает куки сессии и файл с куками. При необходимости GET на ?mod=logout."""
    _session.cookies.clear()
    path = _get_cookie_file_path()
    if os.path.exists(path):
        try:
            os.remove(path)
        except Exception:
            pass
    try:
        _session.get(BASE_URL + "?mod=logout", timeout=5)
    except Exception:
        pass


RESUME_URL = BASE_URL + "resume"
SERIAL_ID_PATTERN = re.compile(r"serial-(\d+)-", re.IGNORECASE)


def fetch_resume_page(timeout: int = 15) -> str:
    """Загружает страницу «На чём остановились». Использует сессию (нужен успешный логин)."""
    resp = _session.get(RESUME_URL, timeout=timeout)
    resp.raise_for_status()
    resp.encoding = "utf-8"
    return resp.text


def parse_resume_list(html: str) -> list[dict]:
    """
    Парсит страницу /resume: список сериалов из блока div.pgs-marks-bn.
    Возвращает список dict с ключами: title, player_url, url, id.
    """
    soup = BeautifulSoup(html, "html.parser")
    container = soup.find("div", class_="pgs-marks-bn")
    if not container:
        return []
    items: list[dict] = []
    for a in container.select('a[href*="serial-"]'):
        href = a.get("href", "")
        m = SERIAL_ID_PATTERN.search(href)
        if not m:
            continue
        sid = m.group(1)
        url = urljoin(BASE_URL, href)
        title = html_module.unescape(a.get_text(separator=" ", strip=True))
        player_url = PLAYER_URL_TEMPLATE.format(id=sid)
        items.append({"id": sid, "title": title, "url": url, "player_url": player_url})
    return items


def parse_resume_list_from_tab(html: str, tab: str) -> list[dict]:
    """
    Парсит страницу /resume: список сериалов из блока li[data-tabr="<tab>"].
    Для marks-nonew, marks-want, marks-watched: внутри li ищутся div.pgs-marks-el,
    в каждом — ссылка a[href*="serial-"] и заголовок в .pgs-marks-name.
    Возвращает список dict с ключами: title, player_url, url, id.
    """
    soup = BeautifulSoup(html, "html.parser")
    li = soup.find("li", attrs={"data-tabr": tab})
    if not li:
        return []
    items: list[dict] = []
    for el in li.select("div.pgs-marks-el"):
        a = el.select_one('a[href*="serial-"]')
        if not a:
            continue
        href = a.get("href", "")
        m = SERIAL_ID_PATTERN.search(href)
        if not m:
            continue
        sid = m.group(1)
        url = urljoin(BASE_URL, href.split("#")[0])
        name_el = el.select_one(".pgs-marks-name")
        title = html_module.unescape(name_el.get_text(strip=True)) if name_el else html_module.unescape(a.get_text(separator=" ", strip=True))
        player_url = PLAYER_URL_TEMPLATE.format(id=sid)
        items.append({"id": sid, "title": title, "url": url, "player_url": player_url})
    return items


def _resume_items_to_blocks(raw: list[dict], block_title: str) -> list[NewsBlock]:
    """Преобразует список dict (id, title, url, player_url) в один NewsBlock с SeriesItem."""
    items: list[SeriesItem] = []
    for it in raw:
        sid = it.get("id", "")
        items.append(
            SeriesItem(
                id=sid,
                url=it.get("url", ""),
                title=it.get("title", "—"),
                season=1,
                episode_str="",
                player_url=it.get("player_url", PLAYER_URL_TEMPLATE.format(id=sid)),
                poster_url=POSTER_URL_TEMPLATE.format(id=sid),
            )
        )
    return [NewsBlock(date=block_title, items=items)]


def parse_resume_blocks(html: str) -> list[NewsBlock]:
    """
    Парсит страницу /resume (блок pgs-marks-bn) в формат блоков для главного окна.
    Один блок с заголовком «На чём остановились» и списком SeriesItem.
    """
    raw = parse_resume_list(html)
    return _resume_items_to_blocks(raw, "На чём остановились")


def parse_resume_blocks_from_tab(html: str, tab: str, block_title: str) -> list[NewsBlock]:
    """
    Парсит страницу /resume из блока li[data-tabr="<tab>"] в формат блоков для главного окна.
    tab: marks-nonew, marks-want или marks-watched; block_title — заголовок блока.
    """
    raw = parse_resume_list_from_tab(html, tab)
    return _resume_items_to_blocks(raw, block_title)


def parse_season_from_news_w(news_w) -> int:
    """Извлекает номер сезона из div.news-w. Если нет — возвращает 1."""
    if not news_w:
        return 1
    text = news_w.get_text(separator=" ", strip=True)
    match = SEASON_PATTERN.search(text)
    return int(match.group(1)) if match else 1


def parse_series_list(html: str) -> list[NewsBlock]:
    """Парсит HTML и возвращает список блоков по датам."""
    soup = BeautifulSoup(html, "html.parser")
    blocks: list[NewsBlock] = []

    for news_div in soup.select("div.news"):
        head = news_div.find("div", class_="news-head")
        date_str = (head.get_text(strip=True)) if head else ""

        items: list[SeriesItem] = []
        for a in news_div.select("a[href][data-id]"):
            sid = a.get("data-id")
            href = a.get("href", "")
            if not sid:
                continue
            url = urljoin(BASE_URL, href) if href.startswith("/") or "://" not in href else href

            news_w = a.find("div", class_="news-w")
            news_n = a.find("div", class_="news_n")
            news_s = a.find("span", class_="news_s")

            season = parse_season_from_news_w(news_w)
            title = (news_n.get_text(strip=True)) if news_n else ""
            episode_str = (news_s.get_text(strip=True)) if news_s else ""

            player_url = PLAYER_URL_TEMPLATE.format(id=sid)
            poster_url = POSTER_URL_TEMPLATE.format(id=sid)

            items.append(
                SeriesItem(
                    id=sid,
                    url=url,
                    title=title,
                    season=season,
                    episode_str=episode_str,
                    player_url=player_url,
                    poster_url=poster_url,
                )
            )

        if date_str or items:
            blocks.append(NewsBlock(date=date_str, items=items))

    return blocks


def fetch_series_page(url: str, timeout: int = 15) -> str:
    """Загружает HTML страницы сериала. Использует общую сессию."""
    resp = _session.get(url, timeout=timeout)
    resp.raise_for_status()
    resp.encoding = "utf-8"
    return resp.text


def parse_series_description(html: str) -> str:
    """Извлекает описание сериала со страницы (meta description или p[itemprop=description])."""
    soup = BeautifulSoup(html, "html.parser")
    meta = soup.find("meta", attrs={"name": "description"})
    if meta and meta.get("content"):
        return html_module.unescape(meta["content"].strip())
    p = soup.find("p", attrs={"itemprop": "description"})
    if p:
        return html_module.unescape(p.get_text(separator=" ", strip=True))
    return ""


def parse_series_info(html: str) -> dict:
    """Извлекает описание, жанр, страну, год и рейтинги со страницы сериала."""
    soup = BeautifulSoup(html, "html.parser")
    out = {
        "description": parse_series_description(html),
        "genre": "",
        "country": "",
        "year": "",
        "imdb": "",
        "kinopoisk": "",
    }
    genre_span = soup.find("span", itemprop="genre")
    if genre_span:
        out["genre"] = html_module.unescape(genre_span.get_text(strip=True))

    for div in soup.select("div.pgs-sinfo_list"):
        text = div.get_text(separator=" ", strip=True)
        if "Страна:" in text:
            m = re.search(r"Страна:\s*(.+)", text)
            if m:
                out["country"] = m.group(1).strip()
        if "Вышел:" in text:
            m = re.search(r"Вышел:\s*(\d+)", text)
            if m:
                out["year"] = m.group(1)
        if "IMDB:" in text:
            m = re.search(r"IMDB:\s*([\d.]+)", text)
            if m:
                out["imdb"] = m.group(1)
        if "КиноПоиск:" in text:
            m = re.search(r"КиноПоиск:\s*([\d.]+)", text)
            if m:
                out["kinopoisk"] = m.group(1)

    return out

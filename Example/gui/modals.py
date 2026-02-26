"""Модальные окна: инфо о сериале (постер + описание), вход на сайт."""

import threading
import webbrowser

import customtkinter as ctk

from models import SeriesItem
from parser import fetch_series_page, login as do_login, parse_series_info

from gui.widgets import _download_poster_to_cache

BIG_POSTER_SIZE = (220, 330)


def show_login_modal(parent: ctk.CTk, on_success=None) -> None:
    """Открывает модальное окно входа на seasonvar.ru (логин и пароль)."""
    modal = ctk.CTkToplevel(parent)
    modal.title("Вход")
    modal.geometry("400x340")
    modal.transient(parent)
    modal.grab_set()

    ctk.CTkLabel(modal, text="Вход на seasonvar.ru", font=ctk.CTkFont(size=14, weight="bold")).pack(pady=(12, 8))

    login_var = ctk.StringVar()
    password_var = ctk.StringVar()
    ctk.CTkLabel(modal, text="Логин", anchor="w").pack(fill="x", padx=16, pady=(4, 0))
    login_entry = ctk.CTkEntry(modal, textvariable=login_var, width=360)
    login_entry.pack(padx=16, pady=2)
    ctk.CTkLabel(modal, text="Пароль", anchor="w").pack(fill="x", padx=16, pady=(8, 0))
    password_entry = ctk.CTkEntry(modal, textvariable=password_var, show="*", width=360)
    password_entry.pack(padx=16, pady=2)

    status_label = ctk.CTkLabel(modal, text="", font=ctk.CTkFont(size=11), text_color=("gray50", "gray50"))
    status_label.pack(pady=6)

    def submit() -> None:
        status_label.configure(text="Проверка…")
        parent.update_idletasks()

        def try_login() -> None:
            ok, err = do_login(login_var.get(), password_var.get())
            def done() -> None:
                if not modal.winfo_exists():
                    return
                if ok:
                    status_label.configure(text="Вход выполнен.")
                    if on_success:
                        on_success()
                    modal.after(800, modal.destroy)
                else:
                    status_label.configure(text=err or "Ошибка входа", text_color=("red", "orange"))

            parent.after(0, done)

        threading.Thread(target=try_login, daemon=True).start()

    ctk.CTkButton(modal, text="Войти", command=submit).pack(pady=10)
    ctk.CTkButton(modal, text="Отмена", command=modal.destroy, fg_color="gray").pack(pady=(0, 12))


def _show_poster_in_modal(poster_label: ctk.CTkLabel, path: str | None) -> None:
    """Установить большое изображение постера в модальном окне (вызывать из главного потока)."""
    if not path or not poster_label.winfo_exists():
        return
    from pathlib import Path
    from PIL import Image
    try:
        p = Path(path)
        if not p.exists():
            return
        pil_image = Image.open(path).convert("RGB")
        pil_image.load()
        img = ctk.CTkImage(light_image=pil_image, dark_image=pil_image, size=BIG_POSTER_SIZE)
        poster_label.configure(image=img, text="")
        poster_label._big_image = img
        poster_label.update_idletasks()
    except Exception:
        pass


def show_poster_info_modal(parent: ctk.CTk, item: SeriesItem) -> None:
    """Открывает модальное окно с постером слева и справа: описание, жанр, страна, год, рейтинги."""
    modal = ctk.CTkToplevel(parent)
    modal.title(item.title or "Сериал")
    modal.geometry("620x480")
    modal.transient(parent)
    modal.grab_set()

    top = ctk.CTkFrame(modal, fg_color="transparent")
    top.pack(fill="x", padx=16, pady=12)
    ctk.CTkLabel(
        top,
        text=item.title or "Сериал",
        font=ctk.CTkFont(size=16, weight="bold"),
        anchor="w",
        wraplength=520,
    ).pack(anchor="w")
    ctk.CTkLabel(
        top,
        text=f"Сезон {item.season}  ·  {item.episode_str}",
        font=ctk.CTkFont(size=12),
        text_color=("gray40", "gray60"),
        anchor="w",
    ).pack(anchor="w")

    content = ctk.CTkFrame(modal, fg_color="transparent")
    content.pack(fill="both", expand=True, padx=16, pady=8)

    # Слева — постер
    poster_placeholder = ctk.CTkLabel(
        content,
        text="Загрузка постера…",
        width=BIG_POSTER_SIZE[0],
        height=BIG_POSTER_SIZE[1],
        fg_color=("gray85", "gray25"),
        corner_radius=8,
    )
    poster_placeholder.pack(side="left", padx=(0, 16))

    # Справа — инфо и описание
    right = ctk.CTkFrame(content, fg_color="transparent")
    right.pack(side="left", fill="both", expand=True)

    info_font = ctk.CTkFont(size=12)
    info_color = ("gray40", "gray60")
    genre_label = ctk.CTkLabel(right, text="Жанр: —", font=info_font, anchor="w", text_color=info_color)
    genre_label.pack(anchor="w")
    country_label = ctk.CTkLabel(right, text="Страна: —", font=info_font, anchor="w", text_color=info_color)
    country_label.pack(anchor="w")
    year_label = ctk.CTkLabel(right, text="Вышел: —", font=info_font, anchor="w", text_color=info_color)
    year_label.pack(anchor="w")
    imdb_label = ctk.CTkLabel(right, text="IMDB: —", font=info_font, anchor="w", text_color=info_color)
    imdb_label.pack(anchor="w")
    kp_label = ctk.CTkLabel(right, text="КиноПоиск: —", font=info_font, anchor="w", text_color=info_color)
    kp_label.pack(anchor="w")

    ctk.CTkLabel(right, text="", height=8, fg_color="transparent").pack(anchor="w")
    desc_label = ctk.CTkLabel(
        right,
        text="Загрузка…",
        font=info_font,
        anchor="w",
        justify="left",
        wraplength=320,
    )
    desc_label.pack(fill="x", anchor="w")

    def update_info(info: dict) -> None:
        if not genre_label.winfo_exists():
            return
        genre_label.configure(text=f"Жанр: {info.get('genre') or '—'}")
        country_label.configure(text=f"Страна: {info.get('country') or '—'}")
        year_label.configure(text=f"Вышел: {info.get('year') or '—'}")
        imdb_label.configure(text=f"IMDB: {info.get('imdb') or '—'}")
        kp_label.configure(text=f"КиноПоиск: {info.get('kinopoisk') or '—'}")
        desc_label.configure(text=info.get("description") or "Описание недоступно.")

    def load_page() -> None:
        try:
            html = fetch_series_page(item.url)
            info = parse_series_info(html)
            parent.after(0, lambda: update_info(info))
        except Exception:
            parent.after(0, lambda: update_info({"description": "Не удалось загрузить данные."}))

    threading.Thread(target=load_page, daemon=True).start()

    def load_big_poster() -> None:
        path = _download_poster_to_cache(item.poster_url, item.id)
        parent.after(0, lambda: _show_poster_in_modal(poster_placeholder, path))

    threading.Thread(target=load_big_poster, daemon=True).start()

    ctk.CTkButton(modal, text="Закрыть", command=modal.destroy).pack(pady=12)

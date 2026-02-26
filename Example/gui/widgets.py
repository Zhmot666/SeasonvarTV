"""Виджеты списка сериалов по датам."""

import tempfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
from typing import Callable

import customtkinter as ctk
import requests

from models import NewsBlock, SeriesItem

POSTER_CACHE_DIR = Path(tempfile.gettempdir()) / "seasonvar_posters"
POSTER_SIZE = (50, 75)
USER_AGENT = (
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
    "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
)


def _truncate(s: str, max_len: int = 80) -> str:
    if len(s) <= max_len:
        return s
    return s[: max_len - 3] + "..."


def _download_poster_to_cache(poster_url: str, sid: str) -> str | None:
    """Скачивает постер в кэш (сначала основной URL, при 404 — small). Возвращает путь или None."""
    POSTER_CACHE_DIR.mkdir(parents=True, exist_ok=True)
    path = POSTER_CACHE_DIR / f"{sid}.jpg"
    if path.exists():
        return str(path.resolve())

    headers = {"User-Agent": USER_AGENT, "Referer": "https://seasonvar.ru/"}
    urls_to_try = [poster_url]
    if "oblojka/" in poster_url and "oblojka/small/" not in poster_url:
        urls_to_try.append(poster_url.replace("oblojka/", "oblojka/small/"))

    for url in urls_to_try:
        try:
            r = requests.get(url, headers=headers, timeout=15)
            r.raise_for_status()
            path.write_bytes(r.content)
            return str(path.resolve())
        except Exception:
            continue
    return None


def _set_poster_on_label(label: ctk.CTkLabel, path: str | None) -> None:
    """В главном потоке: установить изображение постера на label. CTkImage принимает только PIL.Image."""
    if not path or not Path(path).exists():
        return
    if not label.winfo_exists():
        return
    try:
        from PIL import Image

        pil_image = Image.open(path).convert("RGB")
        pil_image.load()
        img = ctk.CTkImage(light_image=pil_image, dark_image=pil_image, size=POSTER_SIZE)
        label.configure(image=img, text="")
        label._poster_image = img
        label.update_idletasks()
    except Exception:
        pass


class SeriesListWidget(ctk.CTkScrollableFrame):
    """Прокручиваемый список блоков по датам с сериалами."""

    def __init__(
        self,
        master,
        on_poster_click: Callable[[SeriesItem], None] | None = None,
        on_title_click: Callable[[SeriesItem], None] | None = None,
        **kwargs,
    ):
        super().__init__(master, **kwargs)
        self._on_poster_click = on_poster_click or (lambda _: None)
        self._on_title_click = on_title_click or (lambda _: None)
        self._executor = ThreadPoolExecutor(max_workers=4)

    def set_blocks(self, blocks: list[NewsBlock]) -> None:
        """Отрисовать список по блокам (дата + элементы)."""
        for w in self.winfo_children():
            w.destroy()

        for block in blocks:
            date_label = ctk.CTkLabel(
                self,
                text=block.date or "(без даты)",
                font=ctk.CTkFont(weight="bold", size=14),
                anchor="w",
            )
            date_label.pack(fill="x", padx=8, pady=(12, 4))

            for item in block.items:
                self._pack_series_row(item)

    def _pack_series_row(self, item: SeriesItem) -> None:
        line = f"{_truncate(item.title)}  ·  Сезон {item.season}  ·  {item.episode_str}"
        root = self.winfo_toplevel()

        row = ctk.CTkFrame(self, fg_color="transparent")
        row.pack(fill="x", padx=12, pady=2)

        poster_label = ctk.CTkLabel(
            row,
            text="…",
            width=POSTER_SIZE[0],
            height=POSTER_SIZE[1],
            fg_color=("gray85", "gray25"),
            corner_radius=4,
        )
        poster_label.pack(side="left", padx=(0, 10), pady=4)

        btn = ctk.CTkButton(
            row,
            text=line,
            anchor="w",
            fg_color="transparent",
            text_color=("gray10", "gray90"),
            hover_color=("gray75", "gray25"),
            command=lambda i=item: self._on_title_click(i),
        )
        btn.pack(side="left", fill="x", expand=True)

        def _on_poster(_event=None, i=item) -> None:
            self._on_poster_click(i)

        def _on_title(_event=None, i=item) -> None:
            self._on_title_click(i)

        poster_label.bind("<Button-1>", _on_poster)

        def _load_and_show(poster_url: str, sid: str, pl: ctk.CTkLabel, root_widget) -> None:
            path = _download_poster_to_cache(poster_url, sid)
            root_widget.after(0, lambda: _set_poster_on_label(pl, path))

        self._executor.submit(
            _load_and_show,
            item.poster_url,
            item.id,
            poster_label,
            root,
        )

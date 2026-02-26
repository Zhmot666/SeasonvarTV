"""Главное окно приложения."""

import threading
import webbrowser

import customtkinter as ctk
from tkinter import messagebox

from gui.modals import show_login_modal, show_poster_info_modal
from gui.widgets import SeriesListWidget
from models import NewsBlock, SeriesItem
from parser import (
    fetch_page,
    fetch_resume_page,
    is_logged_in_from_html,
    load_cookies,
    logout as do_logout,
    parse_resume_blocks,
    parse_resume_blocks_from_tab,
    parse_series_list,
)

RESUME_URL = "https://seasonvar.ru/resume"


def run_app() -> None:
    ctk.set_appearance_mode("dark")
    ctk.set_default_color_theme("blue")

    app = ctk.CTk()
    app.title("Seasonvar — список сериалов")
    app.geometry("920x720")
    app.minsize(520, 400)

    load_cookies()

    _logged_in = [False]  # mutable to allow closure updates

    # Верхний ряд: Обновить, Вход/Выход
    top = ctk.CTkFrame(app, fg_color="transparent")
    top.pack(fill="x", padx=10, pady=(10, 4))

    btn_refresh = ctk.CTkButton(top, text="Обновить")
    btn_refresh.pack(side="right", padx=5)
    btn_login = ctk.CTkButton(top, text="Вход")
    btn_login.pack(side="right", padx=5)

    # Второй ряд: Главная + при входе — На чём остановились, Нет новых серий, Хочу посмотреть, Посмотрел
    nav = ctk.CTkFrame(app, fg_color="transparent")
    nav.pack(fill="x", padx=10, pady=(0, 8))

    btn_main = ctk.CTkButton(nav, text="Главная")
    btn_resume = ctk.CTkButton(nav, text="На чём остановились")
    btn_no_new = ctk.CTkButton(nav, text="Нет новых серий")
    btn_want = ctk.CTkButton(nav, text="Хочу посмотреть")
    btn_watched = ctk.CTkButton(nav, text="Посмотрел")

    def on_poster_click(item: SeriesItem) -> None:
        show_poster_info_modal(app, item)

    def on_title_click(item: SeriesItem) -> None:
        webbrowser.open(item.player_url)

    list_widget = SeriesListWidget(
        app,
        on_poster_click=on_poster_click,
        on_title_click=on_title_click,
    )
    list_widget.pack(fill="both", expand=True, padx=10, pady=(0, 10))

    status_row = ctk.CTkFrame(app, fg_color="transparent")
    status_row.pack(fill="x", padx=10, pady=(0, 10))
    status = ctk.CTkLabel(status_row, text="Загрузка...", anchor="w")
    status.pack(side="left")
    login_status_frame = ctk.CTkFrame(status_row, fg_color="transparent")
    login_status_frame.pack(side="right")
    login_dot = ctk.CTkLabel(
        login_status_frame, text="", width=8, height=8, fg_color=("gray40", "gray50"), corner_radius=4
    )
    login_dot.pack(side="left", padx=(0, 6))
    login_status = ctk.CTkLabel(
        login_status_frame, text="", anchor="e", font=ctk.CTkFont(size=11), text_color=("gray50", "gray60")
    )
    login_status.pack(side="left")

    list_placeholder = ctk.CTkLabel(
        list_widget, text="Подготовка списка…", font=ctk.CTkFont(size=13), text_color=("gray50", "gray50")
    )
    list_placeholder.pack(pady=40)

    def load_data() -> tuple[list[NewsBlock] | None, bool]:
        """Загружает главную страницу и список блоков. Возвращает (blocks или None, признак входа по кукам)."""
        status.configure(text="Загрузка seasonvar.ru...")
        app.update()
        try:
            html = fetch_page()
            logged_in = is_logged_in_from_html(html)
            blocks = parse_series_list(html)
            status.configure(text=f"Загружено блоков: {len(blocks)}, сериалов: {sum(len(b.items) for b in blocks)}")
            return blocks, logged_in
        except Exception as e:
            messagebox.showerror("Ошибка", f"Не удалось загрузить страницу:\n{e}")
            status.configure(text="Ошибка загрузки")
            return None, False

    def on_refresh() -> None:
        blocks, logged_in = load_data()
        if blocks is not None:
            list_widget.set_blocks(blocks)
        _logged_in[0] = logged_in
        update_login_ui(logged_in)

    def on_main() -> None:
        on_refresh()

    def on_resume() -> None:
        status.configure(text="Загрузка «На чём остановились»…")
        app.update()

        def load() -> None:
            try:
                html = fetch_resume_page()
                blocks = parse_resume_blocks(html)
                n = sum(len(b.items) for b in blocks)
                def done() -> None:
                    list_widget.set_blocks(blocks)
                    status.configure(text=f"На чём остановились: загружено сериалов — {n}")
                app.after(0, done)
            except Exception as e:
                def fail() -> None:
                    messagebox.showerror("Ошибка", f"Не удалось загрузить список:\n{e}")
                    status.configure(text="Ошибка загрузки «На чём остановились»")
                app.after(0, fail)

        threading.Thread(target=load, daemon=True).start()

    def on_load_marks_tab(tab: str, block_title: str) -> None:
        status.configure(text=f"Загрузка «{block_title}»…")
        app.update()

        def load() -> None:
            try:
                html = fetch_resume_page()
                blocks = parse_resume_blocks_from_tab(html, tab, block_title)
                n = sum(len(b.items) for b in blocks)
                def done() -> None:
                    list_widget.set_blocks(blocks)
                    status.configure(text=f"{block_title}: загружено сериалов — {n}")
                app.after(0, done)
            except Exception as e:
                def fail() -> None:
                    messagebox.showerror("Ошибка", f"Не удалось загрузить список:\n{e}")
                    status.configure(text=f"Ошибка загрузки «{block_title}»")
                app.after(0, fail)

        threading.Thread(target=load, daemon=True).start()

    def on_login() -> None:
        show_login_modal(app, on_success=on_login_success)

    def on_login_success() -> None:
        _logged_in[0] = True
        update_login_ui(True)
        on_refresh()

    def on_logout() -> None:
        do_logout()
        _logged_in[0] = False
        update_login_ui(False)

    def update_login_ui(logged_in: bool) -> None:
        if logged_in:
            btn_login.configure(text="Выход", command=on_logout)
            login_status.configure(text="Вы вошли на seasonvar.ru")
            login_dot.configure(fg_color=("green", "#2d8a2d"))
            btn_main.pack(side="left", padx=(0, 5))
            btn_resume.pack(side="left", padx=5)
            btn_no_new.pack(side="left", padx=5)
            btn_want.pack(side="left", padx=5)
            btn_watched.pack(side="left", padx=5)
        else:
            btn_login.configure(text="Вход", command=on_login)
            login_status.configure(text="Вход не выполнен")
            login_dot.configure(fg_color=("red", "#cc3333"))
            btn_resume.pack_forget()
            btn_no_new.pack_forget()
            btn_want.pack_forget()
            btn_watched.pack_forget()
            btn_main.pack(side="left", padx=(0, 5))

    btn_refresh.configure(command=on_refresh)
    btn_main.configure(command=on_main)
    btn_resume.configure(command=on_resume)
    btn_no_new.configure(command=lambda: on_load_marks_tab("marks-nonew", "Нет новых серий"))
    btn_want.configure(command=lambda: on_load_marks_tab("marks-want", "Хочу посмотреть"))
    btn_watched.configure(command=lambda: on_load_marks_tab("marks-watched", "Посмотрел"))
    update_login_ui(False)

    blocks, logged_in = load_data()
    _logged_in[0] = logged_in
    update_login_ui(logged_in)
    if blocks is not None:
        def show_list():
            list_placeholder.destroy()
            list_widget.set_blocks(blocks)
            app.update_idletasks()
        app.after_idle(show_list)
    else:
        status.configure(text="Нажмите «Обновить» для повтора")

    app.mainloop()

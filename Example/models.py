"""Модели данных для парсера Seasonvar."""

from dataclasses import dataclass


@dataclass
class SeriesItem:
    """Один элемент списка сериалов (обновление по дате)."""
    id: str
    url: str
    title: str
    season: int
    episode_str: str
    player_url: str
    poster_url: str


@dataclass
class NewsBlock:
    """Блок новостей за одну дату."""
    date: str
    items: list[SeriesItem]

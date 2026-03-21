/* ============================
   SERIES DATA — реальный контент seasonvar.ru
   ============================ */
const SERIES_DATA = [
  {
    id: 'monarch-monsters',
    title: 'Монарх: Наследие монстров',
    originalTitle: 'Monarch: Legacy of Monsters',
    year: 2023,
    rating: 7.5,
    seasons: 2,
    episodes: 14,
    genres: ['scifi', 'thriller'],
    genreLabels: ['Фантастика', 'Триллер', 'Приключения'],
    network: 'Apple TV+',
    country: 'США',
    desc: 'После Годзиллы, опустошившего Сан-Франциско, братья и сёстры обнаруживают, что их отец скрывал связь с тайной организацией «Монарх», изучающей гигантских монстров.',
    gradient: 'linear-gradient(135deg, #0a1a0a 0%, #1a2e0a 50%, #0d2015 100%)',
    new: true,
    source: 'Seasonvar.ru',
    voices: ['RuDub', 'Субтитры', 'LostFilm'],
    episodeData: [
      { title: 'На плечах гигантов', dur: '47 мин' },
      { title: 'Пробуждение', dur: '51 мин' },
      { title: 'Операция "Ярость"', dur: '44 мин' },
      { title: 'Глубже', dur: '48 мин' },
    ]
  },
  {
    id: 'invincible',
    title: 'Неуязвимый',
    originalTitle: 'Invincible',
    year: 2021,
    rating: 8.9,
    seasons: 4,
    episodes: 36,
    genres: ['scifi', 'anime'],
    genreLabels: ['Анимация', 'Фантастика', 'Боевик'],
    network: 'Amazon Prime',
    country: 'США',
    desc: 'Марк Грэйсон — обычный подросток, пока не проявляются его суперспособности. Но отец скрывает тёмную тайну, которая изменит всё.',
    gradient: 'linear-gradient(135deg, #1a0505 0%, #2d0a0a 50%, #1a1505 100%)',
    new: true,
    source: 'Seasonvar.ru',
    voices: ['Субтитры', 'AniDub'],
    episodeData: [
      { title: 'Всё то, чем папа сказал мне не быть', dur: '46 мин' },
      { title: 'Тут нет ничего хорошего', dur: '43 мин' },
      { title: 'Теперь ты видишь', dur: '38 мин' },
    ]
  },
  {
    id: 'jojo-bizarre',
    title: 'Невероятные приключения ДжоДжо',
    originalTitle: "JoJo's Bizarre Adventure",
    year: 2012,
    rating: 8.6,
    seasons: 7,
    episodes: 190,
    genres: ['anime'],
    genreLabels: ['Аниме', 'Боевик', 'Приключения'],
    network: 'TV Tokyo',
    country: 'Япония',
    desc: 'Многопоколенческая история семьи Джостаров, каждый член которой сталкивается со сверхъестественными противниками, используя уникальные способности.',
    gradient: 'linear-gradient(135deg, #1a0515 0%, #2d0a2d 50%, #0d0a1a 100%)',
    new: true,
    source: 'Seasonvar.ru',
    voices: ['AniDub', 'Субтитры'],
    episodeData: [
      { title: 'Том Том Человек', dur: '24 мин' },
      { title: 'Тренировка начинается', dur: '24 мин' },
    ]
  },
  {
    id: 'high-potential',
    title: 'Высокий потенциал',
    originalTitle: 'High Potential',
    year: 2024,
    rating: 7.8,
    seasons: 2,
    episodes: 27,
    genres: ['crime', 'drama'],
    genreLabels: ['Криминал', 'Драма', 'Комедия'],
    network: 'ABC',
    country: 'США',
    desc: 'Мать-одиночка с невероятным умом помогает полицейскому детективному отделу раскрывать сложные дела, которые другие не могут решить.',
    gradient: 'linear-gradient(135deg, #05100a 0%, #0a1e14 50%, #050d15 100%)',
    new: true,
    source: 'Seasonvar.ru',
    voices: ['Субтитры', 'LostFilm'],
    episodeData: [
      { title: 'Пилот', dur: '43 мин' },
      { title: 'Стакан вдвое полнее', dur: '41 мин' },
    ]
  },
  {
    id: 'chicago-med',
    title: 'Медики Чикаго',
    originalTitle: 'Chicago Med',
    year: 2015,
    rating: 7.4,
    seasons: 10,
    episodes: 195,
    genres: ['drama'],
    genreLabels: ['Драма', 'Медицина'],
    network: 'NBC',
    country: 'США',
    desc: 'Жизнь и работа медицинского персонала экстренного отделения крупнейшей больницы Чикаго — Чикагского медицинского центра Центральной больницы.',
    gradient: 'linear-gradient(135deg, #05050f 0%, #0a0a1e 50%, #050f10 100%)',
    new: false,
    source: 'Seasonvar.ru',
    voices: ['LostFilm', 'RuDub', 'Субтитры'],
    episodeData: [
      { title: 'Первое, не навреди', dur: '42 мин' },
      { title: 'Ложь всегда всплывает', dur: '43 мин' },
      { title: 'Человек в маске', dur: '44 мин' },
    ]
  },
  {
    id: 'chicago-fire',
    title: 'Пожарные Чикаго',
    originalTitle: 'Chicago Fire',
    year: 2012,
    rating: 7.8,
    seasons: 13,
    episodes: 270,
    genres: ['drama'],
    genreLabels: ['Драма', 'Экшн'],
    network: 'NBC',
    country: 'США',
    desc: 'Будни пожарных и спасателей отряда 51 пожарной части Чикаго — их профессиональная жизнь, дружба, личные отношения и трагедии.',
    gradient: 'linear-gradient(135deg, #1a0500 0%, #2d1000 50%, #1a0500 100%)',
    new: false,
    source: 'Seasonvar.ru',
    voices: ['LostFilm', 'Субтитры'],
    episodeData: [
      { title: 'Честь и долг', dur: '43 мин' },
      { title: 'Игра с огнём', dur: '44 мин' },
    ]
  },
  {
    id: 'chicago-pd',
    title: 'Полиция Чикаго',
    originalTitle: 'Chicago P.D.',
    year: 2014,
    rating: 7.9,
    seasons: 12,
    episodes: 235,
    genres: ['crime', 'drama'],
    genreLabels: ['Криминал', 'Драма'],
    network: 'NBC',
    country: 'США',
    desc: 'Детективное подразделение полиции Чикаго расследует самые жёсткие преступления города — от убийств до торговли людьми.',
    gradient: 'linear-gradient(135deg, #050a15 0%, #0a1525 50%, #050510 100%)',
    new: false,
    source: 'Seasonvar.ru',
    voices: ['RuDub', 'LostFilm', 'Субтитры'],
    episodeData: [
      { title: 'Своих не бросаем', dur: '43 мин' },
      { title: 'Цена справедливости', dur: '42 мин' },
    ]
  },
  {
    id: 'yellowstone-marshals',
    title: 'Йеллоустоун: Маршалы',
    originalTitle: 'Yellowstone Marshals',
    year: 2025,
    rating: 7.2,
    seasons: 1,
    episodes: 8,
    genres: ['drama', 'crime'],
    genreLabels: ['Вестерн', 'Драма', 'Криминал'],
    network: 'Paramount+',
    country: 'США',
    desc: 'Спин-офф вселенной Йеллоустоуна о двух маршалах США, расследующих преступления на Диком Западе.',
    gradient: 'linear-gradient(135deg, #1a1005 0%, #2d2000 50%, #1a0a00 100%)',
    new: true,
    source: 'Seasonvar.ru',
    voices: ['Субтитры'],
    episodeData: [
      { title: 'Пилот', dur: '49 мин' },
      { title: 'Погоня', dur: '47 мин' },
    ]
  },
  {
    id: 'the-rookie',
    title: 'Новобранец',
    originalTitle: 'The Rookie',
    year: 2018,
    rating: 8.1,
    seasons: 7,
    episodes: 130,
    genres: ['crime', 'drama'],
    genreLabels: ['Криминал', 'Драма', 'Комедия'],
    network: 'ABC',
    country: 'США',
    desc: 'Мужчина средних лет после жизненных перемен становится самым возрастным новобранцем полицейского департамента Лос-Анджелеса.',
    gradient: 'linear-gradient(135deg, #0a050f 0%, #150a20 50%, #05050f 100%)',
    new: false,
    source: 'Seasonvar.ru',
    voices: ['LostFilm', 'Субтитры'],
    episodeData: [
      { title: 'Первый день', dur: '42 мин' },
      { title: 'Доверие', dur: '43 мин' },
      { title: 'Честь', dur: '41 мин' },
    ]
  },
  {
    id: 'deadlock',
    title: 'Дэдлок',
    originalTitle: 'Deadlock',
    year: 2024,
    rating: 7.6,
    seasons: 2,
    episodes: 16,
    genres: ['thriller', 'crime'],
    genreLabels: ['Триллер', 'Криминал'],
    network: 'Paramount+',
    country: 'США',
    desc: 'Переговорщик по кризисным ситуациям работает с самыми опасными преступниками, балансируя между законом и моралью.',
    gradient: 'linear-gradient(135deg, #0f0510 0%, #1e0a20 50%, #100510 100%)',
    new: true,
    source: 'Seasonvar.ru',
    voices: ['Субтитры'],
    episodeData: [
      { title: 'Без выхода', dur: '44 мин' },
      { title: 'Красная линия', dur: '46 мин' },
    ]
  },
  {
    id: 'moshenniky',
    title: 'Мошенники',
    originalTitle: 'Moshenniky',
    year: 2025,
    rating: 7.0,
    seasons: 1,
    episodes: 24,
    genres: ['crime', 'comedy'],
    genreLabels: ['Криминал', 'Комедия'],
    network: 'СТС',
    country: 'Россия',
    desc: 'Команда аферистов высшего класса берётся за дерзкие схемы, оставаясь на шаг впереди закона и конкурентов.',
    gradient: 'linear-gradient(135deg, #0a1005 0%, #151a00 50%, #0a0500 100%)',
    new: false,
    source: 'Seasonvar.ru',
    voices: ['Greb&Creative', 'Субтитры'],
    episodeData: [
      { title: 'Первое дело', dur: '45 мин' },
      { title: 'Двойная игра', dur: '44 мин' },
    ]
  },
  {
    id: 'jujutsu-kaisen',
    title: 'Магическая битва',
    originalTitle: 'Jujutsu Kaisen',
    year: 2020,
    rating: 8.7,
    seasons: 3,
    episodes: 62,
    genres: ['anime'],
    genreLabels: ['Аниме', 'Боевик', 'Фантастика'],
    network: 'MBS',
    country: 'Япония',
    desc: 'Старшеклассник Юдзи Итадори проглатывает палец могущественного Проклятого духа, чтобы спасти друзей, и оказывается втянут в мир магов.',
    gradient: 'linear-gradient(135deg, #050010 0%, #0a0525 50%, #100005 100%)',
    new: true,
    source: 'Seasonvar.ru',
    voices: ['AniDub', 'Субтитры'],
    episodeData: [
      { title: 'Рюомен Сукуна', dur: '24 мин' },
      { title: 'Для кого живёт сила', dur: '24 мин' },
      { title: 'Город Сенджу', dur: '24 мин' },
    ]
  },
];

/* Новинки — лента обновлений (имитация главной seasonvar) */
const UPDATES_FEED = [
  { date: '20 марта 2026', items: [
    { seriesId: 'jujutsu-kaisen', season: 3, episode: 11, voice: 'AniDub' },
    { seriesId: 'high-potential', season: 2, episode: 15, voice: 'Субтитры' },
    { seriesId: 'chicago-pd', season: 12, episode: 15, voice: 'RuDub' },
    { seriesId: 'chicago-fire', season: 13, episode: 15, voice: 'LostFilm' },
    { seriesId: 'chicago-med', season: 10, episode: 15, voice: 'LostFilm' },
    { seriesId: 'yellowstone-marshals', season: 1, episode: 2, voice: 'Субтитры' },
  ]},
  { date: '19 марта 2026', items: [
    { seriesId: 'monarch-monsters', season: 2, episode: 4, voice: 'RuDub' },
    { seriesId: 'invincible', season: 4, episode: 3, voice: 'Субтитры' },
    { seriesId: 'deadlock', season: 2, episode: 6, voice: 'Субтитры' },
    { seriesId: 'the-rookie', season: 7, episode: 11, voice: 'LostFilm' },
    { seriesId: 'jojo-bizarre', season: 7, episode: 1, voice: 'AniDub' },
  ]},
  { date: '18 марта 2026', items: [
    { seriesId: 'moshenniky', season: 1, episode: 22, voice: 'Greb&Creative' },
    { seriesId: 'chicago-pd', season: 12, episode: 14, voice: 'RuDub' },
    { seriesId: 'high-potential', season: 2, episode: 14, voice: 'Субтитры' },
  ]},
];

const HERO_SLIDES = ['monarch-monsters', 'invincible', 'jujutsu-kaisen', 'chicago-pd'];
let currentHeroIdx = 0;
let heroInterval = null;
let favorites = new Set();

/* ============================
   POSTER GENERATOR
   ============================ */
function createPosterElement(series, width = 140, height = 200) {
  const div = document.createElement('div');
  div.style.cssText = `width:${width ? width + 'px' : '100%'};height:${height}px;background:${series.gradient};position:relative;overflow:hidden;flex-shrink:0;`;

  const titleEl = document.createElement('div');
  titleEl.style.cssText = `position:absolute;top:12px;left:12px;right:12px;font-family:'Cabinet Grotesk',sans-serif;font-weight:800;font-size:${width && width > 120 ? 13 : 11}px;color:rgba(255,255,255,0.92);line-height:1.25;text-shadow:0 1px 8px rgba(0,0,0,0.8);`;
  titleEl.textContent = series.title;
  div.appendChild(titleEl);

  const genreEl = document.createElement('div');
  genreEl.style.cssText = `position:absolute;bottom:8px;left:8px;font-size:9px;font-weight:700;background:rgba(0,0,0,0.55);color:rgba(255,255,255,0.75);padding:2px 7px;border-radius:4px;letter-spacing:0.06em;`;
  genreEl.textContent = series.genreLabels[0].toUpperCase();
  div.appendChild(genreEl);

  // Country badge
  const countryEl = document.createElement('div');
  countryEl.style.cssText = `position:absolute;bottom:8px;right:8px;font-size:9px;font-weight:600;background:rgba(0,0,0,0.45);color:rgba(255,255,255,0.6);padding:2px 6px;border-radius:4px;`;
  countryEl.textContent = series.country || '';
  div.appendChild(countryEl);

  if (series.new) {
    const newEl = document.createElement('div');
    newEl.style.cssText = `position:absolute;top:8px;right:8px;font-size:9px;font-weight:800;background:#e44d6b;color:white;padding:2px 7px;border-radius:4px;letter-spacing:0.05em;`;
    newEl.textContent = 'NEW';
    div.appendChild(newEl);
  }
  return div;
}

/* ============================
   HERO BANNER
   ============================ */
function renderHero(idx) {
  const s = SERIES_DATA.find(x => x.id === HERO_SLIDES[idx]);
  if (!s) return;

  const bg = document.getElementById('hero-bg');
  const title = document.getElementById('hero-title');
  const meta = document.getElementById('hero-meta');
  const desc = document.getElementById('hero-desc');

  bg.style.background = s.gradient;
  title.textContent = s.title;
  meta.textContent = `${s.year} · ${s.genreLabels.join(', ')} · ${s.network}`;
  desc.textContent = s.desc;

  document.querySelectorAll('.hero-dot').forEach((d, i) => {
    d.classList.toggle('active', i === idx);
  });
}

function initHero() {
  renderHero(0);
  document.querySelectorAll('.hero-dot').forEach(dot => {
    dot.addEventListener('click', () => {
      currentHeroIdx = parseInt(dot.dataset.idx);
      renderHero(currentHeroIdx);
      resetHeroInterval();
    });
  });
  heroInterval = setInterval(() => {
    currentHeroIdx = (currentHeroIdx + 1) % HERO_SLIDES.length;
    renderHero(currentHeroIdx);
  }, 5000);
}

function resetHeroInterval() {
  clearInterval(heroInterval);
  heroInterval = setInterval(() => {
    currentHeroIdx = (currentHeroIdx + 1) % HERO_SLIDES.length;
    renderHero(currentHeroIdx);
  }, 5000);
}

/* ============================
   CARDS
   ============================ */
function createSeriesCard(series, showProgress = false) {
  const card = document.createElement('div');
  card.className = 'series-card';
  card.style.width = '140px';
  card.onclick = () => showDetail(series.id);

  const poster = createPosterElement(series, 140, 200);
  const info = document.createElement('div');
  info.className = 'series-card-info';

  let progressHTML = '';
  if (showProgress) {
    const pct = Math.floor(Math.random() * 70) + 15;
    progressHTML = `<div class="series-card-progress"><div class="series-card-progress-bar" style="width:${pct}%"></div></div>`;
  }

  info.innerHTML = `
    <div class="series-card-title">${series.title}</div>
    <div class="series-card-meta">${series.year} · Сез. ${series.seasons}</div>
    <div class="series-card-rating">★ ${series.rating}</div>
    ${progressHTML}
  `;

  card.appendChild(poster);
  card.appendChild(info);
  return card;
}

function createCatalogCard(series) {
  const card = document.createElement('div');
  card.className = 'catalog-card';
  card.onclick = () => showDetail(series.id);

  const poster = createPosterElement(series, null, 190);
  poster.style.width = '100%';

  const info = document.createElement('div');
  info.className = 'series-card-info';
  info.innerHTML = `
    <div class="series-card-title">${series.title}</div>
    <div class="series-card-meta">${series.year} · ${series.country || ''}</div>
    <div class="series-card-rating">★ ${series.rating}</div>
  `;

  card.appendChild(poster);
  card.appendChild(info);
  return card;
}

/* ============================
   UPDATES FEED (новинки)
   ============================ */
function renderUpdatesFeed() {
  const feed = document.getElementById('updates-feed');
  if (!feed) return;
  feed.innerHTML = '';

  UPDATES_FEED.forEach(day => {
    const dateHeader = document.createElement('div');
    dateHeader.className = 'feed-date-header';
    dateHeader.textContent = day.date;
    feed.appendChild(dateHeader);

    const row = document.createElement('div');
    row.className = 'feed-row';

    day.items.forEach(upd => {
      const s = SERIES_DATA.find(x => x.id === upd.seriesId);
      if (!s) return;

      const item = document.createElement('div');
      item.className = 'feed-item';
      item.onclick = () => showDetail(s.id);
      item.innerHTML = `
        <div class="feed-item-poster">${createPosterThumb(s)}</div>
        <div class="feed-item-info">
          <div class="feed-item-title">${s.title}</div>
          <div class="feed-item-season">Сезон ${upd.season}, серия ${upd.episode}</div>
          <div class="feed-item-voice">${upd.voice}</div>
        </div>
      `;
      // Replace poster placeholder with actual element
      const thumbContainer = item.querySelector('.feed-item-poster');
      thumbContainer.innerHTML = '';
      const posterEl = createPosterElement(s, 56, 80);
      posterEl.style.borderRadius = '6px';
      thumbContainer.appendChild(posterEl);

      row.appendChild(item);
    });

    feed.appendChild(row);
  });
}

function createPosterThumb(series) { return ''; }

/* ============================
   POPULATE ROWS
   ============================ */
function populateRows() {
  const continueRow = document.getElementById('continue-row');
  const continueIds = ['monarch-monsters', 'chicago-pd', 'deadlock', 'high-potential', 'jujutsu-kaisen'];
  continueIds.forEach(id => {
    const s = SERIES_DATA.find(x => x.id === id);
    if (s) continueRow.appendChild(createSeriesCard(s, true));
  });

  const trendingRow = document.getElementById('trending-row');
  const trending = ['invincible', 'jojo-bizarre', 'the-rookie', 'yellowstone-marshals', 'chicago-fire'];
  trending.forEach(id => {
    const s = SERIES_DATA.find(x => x.id === id);
    if (s) trendingRow.appendChild(createSeriesCard(s));
  });

  const topRatedRow = document.getElementById('toprated-row');
  [...SERIES_DATA]
    .sort((a, b) => b.rating - a.rating)
    .slice(0, 6)
    .forEach(s => topRatedRow.appendChild(createSeriesCard(s)));

  renderUpdatesFeed();
}

/* ============================
   CATALOG
   ============================ */
let currentFilter = 'all';
let currentSort = 'rating';
let catalogSearchQuery = '';

function populateCatalog() {
  const grid = document.getElementById('catalog-grid');
  grid.innerHTML = '';

  let filtered = SERIES_DATA.filter(s => {
    const matchFilter = currentFilter === 'all' || s.genres.includes(currentFilter);
    const matchSearch = !catalogSearchQuery ||
      s.title.toLowerCase().includes(catalogSearchQuery) ||
      s.originalTitle.toLowerCase().includes(catalogSearchQuery) ||
      (s.country || '').toLowerCase().includes(catalogSearchQuery);
    return matchFilter && matchSearch;
  });

  if (currentSort === 'rating') filtered.sort((a,b) => b.rating - a.rating);
  else if (currentSort === 'year') filtered.sort((a,b) => b.year - a.year);
  else if (currentSort === 'name') filtered.sort((a,b) => a.title.localeCompare(b.title, 'ru'));
  else if (currentSort === 'new') filtered.sort((a,b) => (b.new ? 1 : 0) - (a.new ? 1 : 0));

  document.getElementById('results-count').textContent = `${filtered.length} сериал${plural(filtered.length)}`;
  filtered.forEach(s => grid.appendChild(createCatalogCard(s)));
}

function plural(n) {
  if (n % 10 === 1 && n % 100 !== 11) return '';
  if (n % 10 >= 2 && n % 10 <= 4 && (n % 100 < 10 || n % 100 >= 20)) return 'а';
  return 'ов';
}

/* ============================
   SEARCH
   ============================ */
function populateSearchResults(query) {
  const results = document.getElementById('search-results');
  const suggestions = document.getElementById('search-suggestions');
  if (!query) {
    results.innerHTML = '';
    suggestions.style.display = '';
    return;
  }
  suggestions.style.display = 'none';
  const q = query.toLowerCase();
  const found = SERIES_DATA.filter(s =>
    s.title.toLowerCase().includes(q) ||
    s.originalTitle.toLowerCase().includes(q) ||
    s.genreLabels.some(g => g.toLowerCase().includes(q)) ||
    (s.country || '').toLowerCase().includes(q)
  );
  if (found.length === 0) {
    results.innerHTML = `<p style="color:var(--color-text-faint);font-size:var(--text-sm);text-align:center;padding:var(--space-8);">Ничего не найдено по запросу «${query}»</p>`;
    return;
  }
  results.innerHTML = '';
  const grid = document.createElement('div');
  grid.className = 'catalog-grid';
  found.forEach(s => grid.appendChild(createCatalogCard(s)));
  results.appendChild(grid);
}

/* ============================
   FAVORITES
   ============================ */
function renderFavorites() {
  const grid = document.getElementById('favorites-grid');
  const empty = document.getElementById('favorites-empty');
  grid.innerHTML = '';
  if (favorites.size === 0) {
    empty.style.display = 'flex';
    grid.style.display = 'none';
    return;
  }
  empty.style.display = 'none';
  grid.style.display = '';
  favorites.forEach(id => {
    const s = SERIES_DATA.find(x => x.id === id);
    if (s) grid.appendChild(createCatalogCard(s));
  });
}

/* ============================
   NAVIGATION
   ============================ */
function navigateTo(page) {
  document.querySelectorAll('.nav-item').forEach(n => n.classList.toggle('active', n.dataset.page === page));
  document.querySelectorAll('.page').forEach(p => p.classList.toggle('active', p.id === `page-${page}`));
  if (page === 'catalog') populateCatalog();
  if (page === 'favorites') renderFavorites();
}

/* ============================
   DETAIL VIEW
   ============================ */
function showDetail(id) {
  const s = SERIES_DATA.find(x => x.id === id);
  if (!s) return;

  const overlay = document.getElementById('detail-overlay');
  overlay.classList.add('open');

  const hero = document.getElementById('detail-hero');
  hero.style.background = s.gradient;
  hero.innerHTML = `
    <div style="position:absolute;inset:0;background:${s.gradient};"></div>
    <div style="position:absolute;top:16px;left:16px;right:48px;font-family:'Cabinet Grotesk',sans-serif;font-size:28px;font-weight:800;color:rgba(255,255,255,0.9);text-shadow:0 2px 20px rgba(0,0,0,0.6);line-height:1.15;">${s.title}</div>
    <div style="position:absolute;bottom:16px;left:16px;font-size:11px;color:rgba(255,255,255,0.55);letter-spacing:0.03em;">${s.originalTitle}</div>
  `;

  document.getElementById('detail-title').textContent = s.title;
  document.getElementById('detail-meta').textContent = `${s.year} · ${s.country || ''} · ${s.network}`;
  document.getElementById('detail-rating').textContent = `★ ${s.rating}`;
  document.getElementById('detail-seasons').textContent = s.seasons;
  document.getElementById('detail-year').textContent = s.year;
  document.getElementById('detail-episodes').textContent = s.episodes;

  const genresEl = document.getElementById('detail-genres');
  genresEl.innerHTML =
    s.genreLabels.map(g => `<span class="genre-tag">${g}</span>`).join('') +
    `<span class="genre-tag" style="color:var(--color-primary);border-color:var(--color-primary);">${s.source}</span>`;

  document.getElementById('detail-desc').textContent = s.desc;

  // Voices selector
  const voicesEl = document.getElementById('detail-voices');
  if (voicesEl) {
    voicesEl.innerHTML = '';
    (s.voices || []).forEach((v, i) => {
      const btn = document.createElement('button');
      btn.className = `voice-btn${i === 0 ? ' active' : ''}`;
      btn.textContent = v;
      btn.onclick = () => {
        voicesEl.querySelectorAll('.voice-btn').forEach(b => b.classList.remove('active'));
        btn.classList.add('active');
      };
      voicesEl.appendChild(btn);
    });
  }

  // Seasons tabs
  const seasonsEl = document.getElementById('seasons-tabs');
  seasonsEl.innerHTML = '';
  for (let i = 1; i <= s.seasons; i++) {
    const tab = document.createElement('button');
    tab.className = `season-tab${i === 1 ? ' active' : ''}`;
    tab.textContent = `Сезон ${i}`;
    tab.onclick = () => {
      document.querySelectorAll('.season-tab').forEach(t => t.classList.remove('active'));
      tab.classList.add('active');
    };
    seasonsEl.appendChild(tab);
  }

  // Episodes
  const epList = document.getElementById('episodes-list');
  epList.innerHTML = '';
  s.episodeData.forEach((ep, i) => {
    const item = document.createElement('div');
    item.className = 'episode-item';
    item.innerHTML = `
      <div class="episode-num">${i+1}</div>
      <div class="episode-info">
        <div class="episode-title">${ep.title}</div>
        <div class="episode-dur">${ep.dur}</div>
      </div>
      <div class="episode-play">
        <svg width="12" height="12" viewBox="0 0 24 24" fill="white"><polygon points="5 3 19 12 5 21 5 3"/></svg>
      </div>
    `;
    epList.appendChild(item);
  });

  // Bookmark
  const bmBtn = document.getElementById('detail-bookmark');
  bmBtn.classList.toggle('active', favorites.has(id));
  bmBtn.onclick = () => {
    if (favorites.has(id)) {
      favorites.delete(id);
      bmBtn.classList.remove('active');
    } else {
      favorites.add(id);
      bmBtn.classList.add('active');
    }
  };
}

function closeDetail() {
  document.getElementById('detail-overlay').classList.remove('open');
}

/* ============================
   INIT
   ============================ */
document.addEventListener('DOMContentLoaded', () => {
  initHero();
  populateRows();

  document.querySelectorAll('.nav-item').forEach(item => {
    item.addEventListener('click', () => navigateTo(item.dataset.page));
  });

  document.getElementById('quick-search').addEventListener('input', e => {
    const q = e.target.value.trim().toLowerCase();
    if (q.length > 1) {
      navigateTo('search');
      document.getElementById('full-search').value = e.target.value;
      populateSearchResults(q);
    }
  });

  document.getElementById('full-search').addEventListener('input', e => {
    populateSearchResults(e.target.value.trim().toLowerCase());
  });

  document.querySelectorAll('.suggestion-chip').forEach(chip => {
    chip.addEventListener('click', () => {
      const q = chip.textContent.toLowerCase();
      document.getElementById('full-search').value = chip.textContent;
      populateSearchResults(q);
    });
  });

  document.getElementById('catalog-search').addEventListener('input', e => {
    catalogSearchQuery = e.target.value.trim().toLowerCase();
    populateCatalog();
  });

  document.querySelectorAll('.filter-chip').forEach(chip => {
    chip.addEventListener('click', () => {
      document.querySelectorAll('.filter-chip').forEach(c => c.classList.remove('active'));
      chip.classList.add('active');
      currentFilter = chip.dataset.filter;
      populateCatalog();
    });
  });

  document.getElementById('sort-select').addEventListener('change', e => {
    currentSort = e.target.value;
    populateCatalog();
  });

  document.querySelectorAll('.toggle').forEach(toggle => {
    toggle.addEventListener('click', () => toggle.classList.toggle('active'));
  });

  document.querySelectorAll('.quality-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      document.querySelectorAll('.quality-btn').forEach(b => b.classList.remove('active'));
      btn.classList.add('active');
    });
  });

  document.querySelectorAll('.see-all').forEach(btn => {
    btn.addEventListener('click', () => navigateTo('catalog'));
  });

  document.getElementById('detail-overlay').addEventListener('click', e => {
    if (e.target === e.currentTarget) closeDetail();
  });

  window.showDetail = showDetail;
  window.closeDetail = closeDetail;
});
